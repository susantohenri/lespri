package com.lespri.app.ui

import android.app.Application
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.lespri.app.LespriApp
import com.lespri.app.data.CsvBackup
import com.lespri.app.data.ImportPreview
import com.lespri.app.data.ImportReport
import com.lespri.app.data.Jadwal
import com.lespri.app.data.Ketidakhadiran
import com.lespri.app.data.KetersediaanTutor
import com.lespri.app.data.KompetensiTutor
import com.lespri.app.data.LespriRepository
import com.lespri.app.data.Murid
import com.lespri.app.data.PembayaranHonor
import com.lespri.app.data.PembayaranTagihan
import com.lespri.app.data.PengecualianSesi
import com.lespri.app.data.Presensi
import com.lespri.app.data.Tagihan
import com.lespri.app.data.Tutor
import com.lespri.app.domain.AttendanceLogic
import com.lespri.app.domain.Billing
import com.lespri.app.domain.FaqLogic
import com.lespri.app.domain.Formats
import com.lespri.app.domain.JadwalBatchSaveOutcome
import com.lespri.app.domain.JadwalInput
import com.lespri.app.domain.JadwalValidation
import com.lespri.app.domain.RepoResult
import com.lespri.app.domain.TutorOption
import com.lespri.app.help.FaqRepository
import com.lespri.app.help.HelpContextBuilder
import com.lespri.app.help.HelpDataReader
import com.lespri.app.help.HelpQueryPlanner
import com.lespri.app.help.HelpService
import com.lespri.app.ui.screens.ChatMessage
import com.lespri.app.ui.screens.ChatRole
import com.lespri.app.ui.screens.HELP_GREETING_OFFLINE
import com.lespri.app.ui.screens.HELP_GREETING_ONLINE
import androidx.compose.runtime.mutableStateListOf
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDateTime

class AppViewModel(application: Application) : AndroidViewModel(application) {
    private val app = application as LespriApp
    val repo: LespriRepository = app.repository
    private val dao = repo.dao
    val csvBackup = CsvBackup(app.database)
    val faqRepository = FaqRepository(application)
    val helpContextBuilder = HelpContextBuilder(
        HelpDataReader(app.database.helpReadOnlyDao()),
        HelpQueryPlanner()
    )
    val helpService = HelpService(faqRepository, helpContextBuilder)

    /** Draft isian form yang disimpan saat berpindah lewat menu bawah/titik tiga. */
    val formDrafts = FormDraftStore()

    // ---------- Asisten Lespri (jawaban terakhir dipertahankan saat pindah menu) ----------
    val helpMessages = mutableStateListOf<ChatMessage>()
    val helpQuestion = MutableStateFlow("")
    val helpLoading = MutableStateFlow(false)
    val helpAskPersonalConfirm = MutableStateFlow<String?>(null)
    private var helpJob: Job? = null

    private fun helpIsOnline(): Boolean = try {
        val cm = getApplication<Application>().getSystemService(android.content.Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val capabilities = cm.getNetworkCapabilities(cm.activeNetwork) ?: return false
        capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    } catch (e: Exception) {
        false
    }

    fun helpEnsureInitialized() {
        if (helpMessages.isEmpty()) helpResetChat()
    }

    fun helpResetChat() {
        val currentOnline = helpIsOnline()
        helpMessages.clear()
        helpQuestion.value = ""
        helpAskPersonalConfirm.value = null
        val greeting = if (currentOnline) HELP_GREETING_ONLINE else HELP_GREETING_OFFLINE
        helpMessages.add(ChatMessage(ChatRole.Bot, greeting, showFaqButton = true))
    }

    fun helpAsk(q: String) {
        val trimmed = q.trim()
        if (trimmed.isEmpty() || helpLoading.value) return
        helpMessages.add(ChatMessage(ChatRole.User, trimmed))
        val botIndex = helpMessages.size
        helpMessages.add(ChatMessage(ChatRole.Bot, "", loading = true))
        helpLoading.value = true
        helpJob?.cancel()
        helpJob = viewModelScope.launch {
            val result = helpService.ask(trimmed)
            helpLoading.value = false
            val stillOnline = helpIsOnline()
            if (botIndex >= helpMessages.size) return@launch
            helpMessages[botIndex] = if (result.text != null) {
                ChatMessage(
                    ChatRole.Bot,
                    result.text,
                    usedDataContext = result.usedDataContext,
                    showFaqButton = true
                )
            } else {
                val errorText = if (!stillOnline)
                    "Sedang offline. Fitur ini butuh internet. Buka FAQ untuk mencari jawaban di Pusat Bantuan lokal."
                else
                    "Layanan bantuan otomatis sedang tidak tersedia. Buka FAQ untuk mencari jawaban."
                ChatMessage(ChatRole.Bot, errorText, failed = true, retryQuestion = trimmed)
            }
        }
    }

    fun helpSend() {
        val q = helpQuestion.value.trim()
        if (q.isEmpty() || helpLoading.value || !helpIsOnline() || helpService.isRateLimited()) return
        helpQuestion.value = ""
        if (FaqLogic.containsPersonalData(q)) {
            helpAskPersonalConfirm.value = q
            return
        }
        helpAsk(q)
    }

    fun helpCancel() {
        helpJob?.cancel()
        helpLoading.value = false
        helpMessages.removeAll { it.loading }
        val last = helpMessages.lastOrNull()
        if (last?.role == ChatRole.User) {
            helpQuestion.value = last.text
            helpMessages.removeAt(helpMessages.lastIndex)
        }
    }

    private val _snack = MutableStateFlow<String?>(null)
    val snack: StateFlow<String?> = _snack.asStateFlow()

    private val _busy = MutableStateFlow(false)
    val busy: StateFlow<Boolean> = _busy.asStateFlow()

    // ---------- Initial dashboard navigation intents ----------
    private val _fromDashboard = MutableStateFlow<String?>(null)
    val fromDashboard: StateFlow<String?> = _fromDashboard.asStateFlow()

    fun setFromDashboard(target: String?) { _fromDashboard.value = target }
    fun clearFromDashboard() { _fromDashboard.value = null }
    fun clearSnack() { _snack.value = null }
    fun showSnack(msg: String) { _snack.value = msg }

    // ---------- Filters (retained while app runs) ----------
    var muridSearch = MutableStateFlow("")
    var muridFilterStatus = MutableStateFlow("Semua")
    var muridFilterJenjang = MutableStateFlow("Semua")
    var muridFilterKelas = MutableStateFlow("Semua")
    var muridFilterJadwal = MutableStateFlow("Semua")

    var tutorSearch = MutableStateFlow("")
    var tutorFilterMapel = MutableStateFlow("Semua")
    var tutorFilterJenjang = MutableStateFlow("Semua")
    var tutorFilterStatus = MutableStateFlow("Semua")

    var jadwalFilterHari = MutableStateFlow("Semua")
    var jadwalFilterTutor = MutableStateFlow("Semua")
    var jadwalFilterMurid = MutableStateFlow("Semua")
    var jadwalFilterMapel = MutableStateFlow("Semua")
    var jadwalFilterStatus = MutableStateFlow("Semua")
    var jadwalFilterTanpaTutor = MutableStateFlow(false)

    var tagihanFilterStatus = MutableStateFlow(Billing.FILTER_BELUM_LUNAS)
    var tagihanFilterMurid = MutableStateFlow("Semua")
    var tagihanSearch = MutableStateFlow("")

    var buatTagihanFilterMurid = MutableStateFlow("Semua")
    var buatTagihanSejak = MutableStateFlow("")
    var buatTagihanSampai = MutableStateFlow("")

    var honorFilterTutor = MutableStateFlow("Semua")
    var honorFilterAwal = MutableStateFlow("")
    var honorFilterAkhir = MutableStateFlow("")

    var keuanganTab = MutableStateFlow(0)

    // ---------- Observable data ----------
    val murid: StateFlow<List<Murid>> = dao.observeMurid().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val muridAny: StateFlow<List<Murid>> = dao.observeMuridAny().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val tutor: StateFlow<List<Tutor>> = dao.observeTutor().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val mapel = dao.observeMapel().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val jadwal: StateFlow<List<Jadwal>> = dao.observeJadwal().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val jadwalAny: StateFlow<List<Jadwal>> = dao.observeJadwalAny().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val presensi: StateFlow<List<Presensi>> = dao.observePresensi().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val ketidakhadiran: StateFlow<List<Ketidakhadiran>> = dao.observeKetidakhadiran().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val pengecualian: StateFlow<List<PengecualianSesi>> = dao.observePengecualian().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val presensiBelumDitagih: StateFlow<List<Presensi>> = dao.observePresensiBelumDitagih().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val presensiBelumDibayarHonor: StateFlow<List<Presensi>> = dao.observePresensiBelumDibayarHonor().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val tagihan: StateFlow<List<Tagihan>> = dao.observeTagihan().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val sisaTagihanMurid: StateFlow<List<com.lespri.app.data.SisaTagihanMurid>> = dao.observeSisaTagihanMurid().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val detailTagihan = dao.observeDetailTagihan().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val pembayaranTagihan: StateFlow<List<PembayaranTagihan>> = dao.observePembayaranTagihan().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val pembayaranHonor: StateFlow<List<PembayaranHonor>> = dao.observePembayaranHonor().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val detailPembayaranHonor = dao.observeDetailPembayaranHonor().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val koreksiHonor = dao.observeKoreksiHonor().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val jenjang = dao.observeJenjang().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val kelas = dao.observeKelas().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val settings: StateFlow<Map<String, String>> = dao.observeSettings()
        .map { list -> list.associate { it.key to it.value } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyMap())
    val kompetensiAll: StateFlow<List<KompetensiTutor>> = dao.observeKompetensiAktifAll().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val kompetensiAny: StateFlow<List<KompetensiTutor>> = dao.observeKompetensiAny().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val ketersediaanAll: StateFlow<List<KetersediaanTutor>> = dao.observeKetersediaanAktifAll().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val disclosureAccepted: StateFlow<Boolean> = repo.disclosureAccepted().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    init {
        viewModelScope.launch {
            repo.ensureSeeded()
            reconcileReminders()
        }
    }

    private suspend fun reconcileReminders() {
        try {
            app.reminderGateway.reconcileAll(dao.getJadwal(), dao.getPengecualian())
            app.reminderGateway.reconcileCuti(dao.getAllMuridAny())
        } catch (e: Exception) { /* abaikan */ }
    }

    // ---------- Helpers ----------
    fun jenjangName(id: Int?): String = jenjang.value.find { it.id == id }?.nama ?: "-"
    fun muridName(id: String?): String = murid.value.find { it.id == id }?.nama ?: "-"
    fun tutorName(id: String?): String = if (id == null) "Belum ada tutor" else tutor.value.find { it.id == id }?.nama ?: "-"
    fun mapelName(id: String?): String = mapel.value.find { it.id == id }?.nama ?: "-"
    fun jadwalById(id: String): Jadwal? = jadwal.value.find { it.id == id }
    fun muridById(id: String): Murid? = murid.value.find { it.id == id }
    fun tutorById(id: String): Tutor? = tutor.value.find { it.id == id }
    fun tagihanById(id: String): Tagihan? = tagihan.value.find { it.id == id }
    fun presensiById(id: String): Presensi? = presensi.value.find { it.id == id }
    fun ketidakhadiranById(id: String?): Ketidakhadiran? = if (id == null) null else ketidakhadiran.value.find { it.id == id }

    fun ketidakhadiranFor(
        jadwalId: String, tanggal: String,
        sesiKey: String = com.lespri.app.domain.PengecualianLogic.KEY_REGULER
    ): Ketidakhadiran? = AttendanceLogic.ketidakhadiranFor(ketidakhadiran.value, jadwalId, tanggal, sesiKey)

    fun kehadiranSudahDicatat(
        jadwalId: String, tanggal: String,
        sesiKey: String = com.lespri.app.domain.PengecualianLogic.KEY_REGULER
    ): Boolean = AttendanceLogic.sudahDicatat(presensi.value, ketidakhadiran.value, jadwalId, tanggal, sesiKey)

    // ---------- Pengecualian (GAP-05) ----------
    fun pengecualianFor(jadwalId: String, tanggal: String): PengecualianSesi? =
        pengecualian.value.firstOrNull { it.jadwalId == jadwalId && it.tanggal == tanggal }

    fun penggantiById(id: String?): PengecualianSesi? =
        if (id == null) null else pengecualian.value.firstOrNull { it.id == id }

    fun pengecualianByJadwal(jadwalId: String): List<PengecualianSesi> =
        pengecualian.value.filter { it.jadwalId == jadwalId }.sortedByDescending { it.tanggal }

    fun penggantiOnDate(tanggal: String): List<PengecualianSesi> =
        pengecualian.value.filter { it.jenis == com.lespri.app.domain.PengecualianLogic.PINDAH && it.penggantiTanggal == tanggal }

    fun totalDibayar(tagihanId: String): Int =
        pembayaranTagihan.value.filter { it.tagihanId == tagihanId }.sumOf { it.nominal }

    fun statusTagihan(t: Tagihan): String = Billing.statusBayar(t.total, totalDibayar(t.id))

    fun totalHonorSetelahKoreksi(phId: String): Int {
        val ph = pembayaranHonor.value.find { it.id == phId } ?: return 0
        val koreksi = koreksiHonor.value.filter { it.pembayaranHonorId == phId }.sumOf { it.nominal }
        return Billing.totalHonorSetelahKoreksi(ph.total, listOf(koreksi))
    }

    fun totalHonorSesi(phId: String): Int =
        detailPembayaranHonor.value.filter { it.pembayaranHonorId == phId }.sumOf { it.honor }

    // ---------- Dashboard numbers ----------
    val dashboardStats: StateFlow<DashboardStats> = kotlinx.coroutines.flow.combine(
        presensiBelumDitagih, presensiBelumDibayarHonor, tagihan, pembayaranTagihan, jadwal, murid, presensi, detailTagihan, settings
    ) { values ->
        @Suppress("UNCHECKED_CAST")
        val presensiBelum = values[0] as List<Presensi>
        @Suppress("UNCHECKED_CAST")
        val honorBelum = values[1] as List<Presensi>
        @Suppress("UNCHECKED_CAST")
        val listTagihan = values[2] as List<Tagihan>
        @Suppress("UNCHECKED_CAST")
        val payments = values[3] as List<PembayaranTagihan>
        @Suppress("UNCHECKED_CAST")
        val listJadwal = values[4] as List<Jadwal>
        @Suppress("UNCHECKED_CAST")
        val listMurid = values[5] as List<Murid>
        @Suppress("UNCHECKED_CAST")
        val lastBackup = values[8] as Map<String, String>
        val paidByTagihan = payments.groupBy { it.tagihanId }.mapValues { e -> e.value.sumOf { it.nominal } }
        val belumLunas = listTagihan.filter { Billing.statusBayar(it.total, paidByTagihan[it.id] ?: 0) != Billing.STATUS_LUNAS }
        val piutang = belumLunas.sumOf { Billing.sisaTagihan(it.total, paidByTagihan[it.id] ?: 0) }
        val honorTerutang = honorBelum.sumOf { it.honorTutor }
        val jadwalTanpaTutor = listJadwal.count { it.status == "Aktif" && it.tutorId == null }
        val muridDenganJadwal = listJadwal.map { it.muridId }.toSet()
        val muridTanpaJadwal = listMurid.count { it.status == "Aktif" && it.id !in muridDenganJadwal }

        val now = LocalDateTime.now()
        val lastBackupStr = lastBackup[LespriRepository.KEY_LAST_BACKUP].orEmpty()
        val lastBackupDate = if (lastBackupStr.isBlank()) null else Formats.parseIsoDateTime(lastBackupStr)?.toLocalDate()
        val backupWarning = lastBackupDate == null || lastBackupDate.isBefore(now.toLocalDate().minusDays(7))
        DashboardStats(
            presensiBelumDitagih = presensiBelum.size,
            tagihanBelumLunasCount = belumLunas.size,
            tagihanBelumLunasTotal = piutang,
            honorTerutang = honorTerutang,
            jadwalTanpaTutor = jadwalTanpaTutor,
            muridTanpaJadwal = muridTanpaJadwal,
            backupWarning = backupWarning,
            totalMurid = listMurid.size
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), DashboardStats())

    // ---------- Actions ----------
    private fun launchAction(onError: (String) -> Unit = { showSnack(it) }, block: suspend () -> Unit) {
        viewModelScope.launch {
            _busy.value = true
            try {
                block()
            } catch (e: Exception) {
                onError(e.message ?: "Ada masalah. Coba lagi.")
            } finally {
                _busy.value = false
            }
        }
    }

    private fun <T> handle(result: RepoResult<T>) {
        when (result) {
            is RepoResult.Ok -> Unit
            is RepoResult.Err -> showSnack(result.message)
        }
    }

    fun saveMapel(id: String?, nama: String, onDone: (String?) -> Unit) {
        launchAction {
            val res = repo.saveMapel(id, nama)
            if (res is RepoResult.Ok) { showSnack("Mata pelajaran disimpan."); onDone(res.data.id) } else handle(res)
        }
    }

    fun findOrCreateMapel(nama: String, onDone: (String?) -> Unit) {
        launchAction {
            val res = repo.findOrCreateMapel(nama)
            if (res is RepoResult.Ok) onDone(res.data.id) else handle(res)
        }
    }

    fun deleteMapel(id: String, onDone: () -> Unit = {}) {
        launchAction {
            val res = repo.deleteMapel(id)
            if (res is RepoResult.Ok) { showSnack("Mata pelajaran dihapus."); onDone() } else handle(res)
        }
    }

    fun saveJenjang(id: Int?, nama: String, onDone: (Int?) -> Unit = {}) {
        launchAction {
            val res = repo.saveJenjang(id, nama)
            if (res is RepoResult.Ok) { showSnack("Jenjang disimpan."); onDone(res.data.id) } else handle(res)
        }
    }

    fun deleteJenjang(id: Int, onDone: () -> Unit = {}) {
        launchAction {
            val res = repo.deleteJenjang(id)
            if (res is RepoResult.Ok) { showSnack("Jenjang dihapus."); onDone() } else handle(res)
        }
    }

    fun saveKelas(id: Int?, nama: String, onDone: (Int?) -> Unit = {}) {
        launchAction {
            val res = repo.saveKelas(id, nama)
            if (res is RepoResult.Ok) { showSnack("Kelas disimpan."); onDone(res.data.id) } else handle(res)
        }
    }

    fun deleteKelas(id: Int, onDone: () -> Unit = {}) {
        launchAction {
            val res = repo.deleteKelas(id)
            if (res is RepoResult.Ok) { showSnack("Kelas dihapus."); onDone() } else handle(res)
        }
    }

    fun saveMurid(id: String?, nama: String, jenjangId: Int?, kelas: String, alamat: String, telepon: String, catatan: String, namaWali: String, onDone: (String?) -> Unit) {
        launchAction {
            val res = repo.saveMurid(id, nama, jenjangId, kelas, alamat, telepon, catatan, namaWali)
            if (res is RepoResult.Ok) { showSnack("Murid disimpan."); onDone(res.data.id) } else handle(res)
        }
    }

    fun setMuridStatus(id: String, status: String) {
        launchAction { handle(repo.setMuridStatus(id, status)) }
    }

    fun mulaiCutiMurid(id: String, tanggalKembali: String, onDone: () -> Unit = {}) {
        launchAction(onError = { showSnack(it); onDone() }) {
            val res = repo.mulaiCutiMurid(id, tanggalKembali)
            if (res is RepoResult.Ok) {
                val n = res.data
                showSnack(if (n == 0) "Cuti dimulai." else "Cuti dimulai. $n jadwal dinonaktifkan sementara.")
                onDone()
            } else {
                handle(res)
                onDone()
            }
        }
    }

    fun ubahTanggalKembaliCuti(id: String, tanggalBaru: String, onDone: () -> Unit = {}) {
        launchAction(onError = { showSnack(it); onDone() }) {
            val res = repo.ubahTanggalKembaliCuti(id, tanggalBaru)
            if (res is RepoResult.Ok) {
                showSnack("Tanggal kembali cuti sudah diubah.")
                onDone()
            } else {
                handle(res)
                onDone()
            }
        }
    }

    fun aktifkanKembaliMurid(id: String, onDone: () -> Unit = {}) {
        launchAction(onError = { showSnack(it); onDone() }) {
            val res = repo.aktifkanKembaliMurid(id)
            if (res is RepoResult.Ok) {
                val n = res.data
                showSnack(if (n == 0) "Murid aktif lagi." else "Murid aktif lagi. $n jadwal diaktifkan lagi.")
                onDone()
            } else {
                handle(res)
                onDone()
            }
        }
    }

    fun deleteMurid(id: String, onDone: () -> Unit) {
        launchAction {
            val res = repo.deleteMurid(id)
            if (res is RepoResult.Ok) { showSnack(res.data); onDone() } else handle(res)
        }
    }

    fun saveTutor(id: String?, nama: String, telepon: String, domisili: String, rekening: String, catatan: String, onDone: (String?) -> Unit) {
        launchAction {
            val res = repo.saveTutor(id, nama, telepon, domisili, rekening, catatan)
            if (res is RepoResult.Ok) { showSnack("Tutor disimpan."); onDone(res.data.id) } else handle(res)
        }
    }

    fun setTutorStatus(id: String, status: String) {
        launchAction {
            val res = repo.setTutorStatus(id, status)
            if (res is RepoResult.Ok) showSnack("Status tutor diperbarui.") else handle(res)
        }
    }

    fun deleteTutor(id: String, onDone: () -> Unit) {
        launchAction {
            val res = repo.deleteTutor(id)
            if (res is RepoResult.Ok) { showSnack(res.data); onDone() } else handle(res)
        }
    }

    fun addKompetensi(tutorId: String, mapelId: String, jenjangId: Int) {
        launchAction {
            val res = repo.addKompetensi(tutorId, mapelId, jenjangId)
            if (res is RepoResult.Ok) showSnack("Kompetensi ditambah.") else handle(res)
        }
    }

    fun deleteKompetensi(id: String) { launchAction { handle(repo.deleteKompetensi(id)) } }

    fun addKetersediaan(tutorId: String, hari: Int, jamMulai: String, jamSelesai: String) {
        launchAction {
            val res = repo.addKetersediaan(tutorId, hari, jamMulai, jamSelesai)
            if (res is RepoResult.Ok) showSnack("Ketersediaan ditambah.") else handle(res)
        }
    }

    fun deleteKetersediaan(id: String) { launchAction { handle(repo.deleteKetersediaan(id)) } }

    fun checkJadwal(input: JadwalInput, onResult: (JadwalValidation) -> Unit) {
        viewModelScope.launch { onResult(repo.checkJadwal(input)) }
    }

    fun getTutorOptions(
        hari: Int, jamMulai: String, jamSelesai: String,
        mapelId: String = "", jenjangId: Int? = null, jadwalId: String? = null,
        onResult: (List<TutorOption>) -> Unit
    ) {
        viewModelScope.launch { onResult(repo.getTutorOptionsFor(hari, jamMulai, jamSelesai, mapelId, jenjangId, jadwalId)) }
    }

    suspend fun isPresensiLocked(presensiId: String): Boolean = repo.isPresensiLocked(presensiId)

    fun saveJadwal(input: JadwalInput, onDone: (String?) -> Unit) {
        launchAction {
            val res = repo.saveJadwal(input)
            if (res is RepoResult.Ok) { showSnack("Jadwal disimpan."); onDone(res.data) } else handle(res)
        }
    }

    /** Simpan batch Tambah Jadwal. onDone selalu dipanggil tepat satu kali; pesan hasil diatur UI. */
    fun saveJadwalBatch(inputs: List<JadwalInput>, onDone: (JadwalBatchSaveOutcome) -> Unit) {
        launchAction(onError = { msg -> onDone(JadwalBatchSaveOutcome.Err(msg)) }) {
            val outcome = try {
                repo.saveJadwalBatch(inputs)
            } catch (e: Exception) {
                JadwalBatchSaveOutcome.Err(e.message ?: "Gagal menyimpan jadwal.")
            }
            onDone(outcome)
        }
    }

    fun getTutorOptionsForDays(
        days: List<Int>, jamMulai: String, jamSelesai: String,
        mapelId: String = "", jenjangId: Int? = null, jadwalId: String? = null,
        onResult: (List<TutorOption>) -> Unit
    ) {
        viewModelScope.launch { onResult(repo.getTutorOptionsForDays(days, jamMulai, jamSelesai, mapelId, jenjangId, jadwalId)) }
    }

    fun getTutorOptionsForPengganti(
        jadwalId: String,
        tanggalPengganti: String,
        jamMulai: String,
        jamSelesai: String,
        pengecualianId: String? = null,
        onResult: (List<TutorOption>) -> Unit
    ) {
        viewModelScope.launch {
            onResult(repo.getTutorOptionsForPengganti(jadwalId, tanggalPengganti, jamMulai, jamSelesai, pengecualianId))
        }
    }

    fun setJadwalStatus(id: String, status: String) {
        launchAction {
            val res = repo.setJadwalStatus(id, status)
            if (res is RepoResult.Ok) showSnack("Status jadwal diperbarui.") else handle(res)
        }
    }

    fun deleteJadwal(id: String, onDone: () -> Unit) {
        launchAction {
            val res = repo.deleteJadwal(id)
            if (res is RepoResult.Ok) { showSnack(res.data); onDone() } else handle(res)
        }
    }

    fun saveKehadiran(
        jadwalId: String,
        tanggal: String,
        sesiKey: String = com.lespri.app.domain.PengecualianLogic.KEY_REGULER,
        status: String,
        jamMulai: String = "",
        jamSelesai: String = "",
        catatan: String = "",
        presensiId: String? = null,
        ketidakhadiranId: String? = null,
        onDone: () -> Unit
    ) {
        launchAction {
            val res = repo.saveKehadiran(
                jadwalId, tanggal, sesiKey, status, jamMulai, jamSelesai, catatan, presensiId, ketidakhadiranId
            )
            if (res is RepoResult.Ok) { showSnack("Kehadiran disimpan."); onDone() } else handle(res)
        }
    }

    fun savePresensi(
        presensiId: String?, jadwalId: String, tanggal: String,
        jamMulai: String, jamSelesai: String, catatan: String,
        sesiKey: String = com.lespri.app.domain.PengecualianLogic.KEY_REGULER,
        onDone: () -> Unit
    ) {
        launchAction {
            val res = repo.savePresensi(presensiId, jadwalId, tanggal, jamMulai, jamSelesai, catatan, sesiKey)
            if (res is RepoResult.Ok) { showSnack("Presensi disimpan."); onDone() } else handle(res)
        }
    }

    fun savePengecualian(
        id: String?, jadwalId: String, tanggal: String, jenis: String,
        penggantiTanggal: String?, penggantiJamMulai: String?, penggantiJamSelesai: String?,
        penggantiTutorId: String?, penggantiTarif: Int?, penggantiHonor: Int?, penggantiLokasi: String?,
        catatan: String, onDone: (String?) -> Unit
    ) {
        launchAction(onError = { msg -> showSnack(msg); onDone(null) }) {
            val res = repo.savePengecualian(
                id, jadwalId, tanggal, jenis, penggantiTanggal, penggantiJamMulai, penggantiJamSelesai,
                penggantiTutorId, penggantiTarif, penggantiHonor, penggantiLokasi, catatan
            )
            if (res is RepoResult.Ok) {
                showSnack(if (id == null) "Pengaturan sesi disimpan." else "Pengaturan sesi diperbarui.")
                onDone(res.data)
            } else {
                handle(res)
                onDone(null)
            }
        }
    }

    fun savePengecualianBatch(
        jadwalIds: List<String>, tanggalMulai: String, tanggalSelesai: String, catatan: String,
        onDone: (Boolean) -> Unit
    ) {
        launchAction(onError = { msg -> showSnack(msg); onDone(false) }) {
            val res = repo.savePengecualianBatch(jadwalIds, tanggalMulai, tanggalSelesai, catatan)
            if (res is RepoResult.Ok) {
                showSnack("${res.data.dibuat} pertemuan ditandai Libur (${res.data.dilewati} dilewati).")
                onDone(true)
            } else {
                handle(res)
                onDone(false)
            }
        }
    }

    fun deletePengecualian(id: String, onDone: () -> Unit) {
        launchAction {
            val res = repo.deletePengecualian(id)
            if (res is RepoResult.Ok) { showSnack("Pengaturan sesi dihapus."); onDone() } else handle(res)
        }
    }

    fun deletePresensi(id: String, onDone: () -> Unit) {
        launchAction {
            val res = repo.deletePresensi(id)
            if (res is RepoResult.Ok) { showSnack("Presensi dihapus."); onDone() } else handle(res)
        }
    }

    fun saveKetidakhadiran(
        id: String?, jadwalId: String, tanggal: String, status: String, catatan: String,
        sesiKey: String = com.lespri.app.domain.PengecualianLogic.KEY_REGULER,
        onDone: () -> Unit
    ) {
        launchAction {
            val res = repo.saveKetidakhadiran(id, jadwalId, tanggal, status, catatan, sesiKey)
            if (res is RepoResult.Ok) { showSnack("Kehadiran disimpan."); onDone() } else handle(res)
        }
    }

    fun deleteKetidakhadiran(id: String, onDone: () -> Unit) {
        launchAction {
            val res = repo.deleteKetidakhadiran(id)
            if (res is RepoResult.Ok) { showSnack("Catatan kehadiran dihapus."); onDone() } else handle(res)
        }
    }

    fun createTagihan(muridId: String, presensiIds: List<String>, catatan: String, onDone: (String?) -> Unit) {
        launchAction {
            val res = repo.createTagihan(muridId, presensiIds, catatan)
            if (res is RepoResult.Ok) { showSnack("Tagihan ${res.data.nomor} diterbitkan."); onDone(res.data.id) } else handle(res)
        }
    }

    fun addPembayaranTagihan(tagihanId: String, nominal: Int, tanggal: String, catatan: String, onDone: () -> Unit = {}) {
        launchAction {
            val res = repo.addPembayaranTagihan(tagihanId, nominal, tanggal, catatan)
            if (res is RepoResult.Ok) { showSnack("Pembayaran dicatat."); onDone() } else handle(res)
        }
    }

    fun addPembayaranHonor(tutorId: String, presensiIds: List<String>, nominal: Int, tanggal: String, onDone: () -> Unit = {}) {
        launchAction {
            val res = repo.addPembayaranHonor(tutorId, presensiIds, nominal, tanggal)
            if (res is RepoResult.Ok) { showSnack("Pembayaran honor dicatat."); onDone() } else handle(res)
        }
    }

    fun addKoreksiHonor(pembayaranHonorId: String, nominal: Int, tanggal: String, catatan: String, onDone: () -> Unit = {}) {
        launchAction {
            val res = repo.addKoreksiHonor(pembayaranHonorId, nominal, tanggal, catatan)
            if (res is RepoResult.Ok) { showSnack("Koreksi honor dicatat."); onDone() } else handle(res)
        }
    }

    fun setTemplate(key: String, value: String) {
        launchAction {
            val res = repo.setTemplate(key, value)
            if (res is RepoResult.Ok) showSnack("Pesan disimpan.") else handle(res)
        }
    }

    fun restoreTemplate(key: String) {
        launchAction { repo.restoreDefaultTemplate(key); showSnack("Pesan dikembalikan ke bawaan.") }
    }

    fun acceptDisclosure() {
        launchAction { repo.setDisclosureAccepted(true) }
    }

    // ---------- Export / Import / Reset ----------
    fun exportBackupTo(uri: Uri, onDone: (Boolean) -> Unit = {}) {
        launchAction {
            if (!repo.hasEnoughStorage(2L * 1024 * 1024)) {
                showSnack("Ruang penyimpanan HP hampir penuh. Hapus file yang tidak perlu, lalu coba lagi.")
                onDone(false); return@launchAction
            }
            val res = csvBackup.exportZip()
            if (res is RepoResult.Ok) {
                try {
                    val bytes = res.data
                    val stream = getApplication<Application>().contentResolver.openOutputStream(uri)
                    if (stream == null) { showSnack("File tidak bisa disimpan ke lokasi itu. Coba pilih lokasi lain."); onDone(false); return@launchAction }
                    stream.use { it.write(bytes) }
                    repo.setSetting(LespriRepository.KEY_LAST_BACKUP, repo.nowIso())
                    showSnack("Backup berhasil disimpan.")
                    onDone(true)
                } catch (e: Exception) {
                    showSnack("Backup gagal disimpan. Coba lagi, atau pilih lokasi lain.")
                    onDone(false)
                }
            } else {
                handle(res); onDone(false)
            }
        }
    }

    fun createBackupBytes(onResult: (ByteArray?) -> Unit) {
        launchAction {
            val res = csvBackup.exportZip()
            when (res) {
                is RepoResult.Ok -> onResult(res.data)
                is RepoResult.Err -> { showSnack(res.message); onResult(null) }
            }
        }
    }

    fun saveBackupBytesToUri(bytes: ByteArray, uri: Uri, onDone: (Boolean) -> Unit) {
        launchAction {
            try {
                val stream = getApplication<Application>().contentResolver.openOutputStream(uri)
                if (stream == null) { showSnack("File tidak bisa disimpan ke lokasi itu. Coba pilih lokasi lain."); onDone(false); return@launchAction }
                stream.use { it.write(bytes) }
                repo.setSetting(LespriRepository.KEY_LAST_BACKUP, repo.nowIso())
                showSnack("Backup berhasil disimpan.")
                onDone(true)
            } catch (e: Exception) {
                showSnack("Backup gagal disimpan. Coba lagi, atau pilih lokasi lain.")
                onDone(false)
            }
        }
    }

    fun shareBackup(onResult: (android.net.Uri?) -> Unit) {
        launchAction {
            if (!repo.hasEnoughStorage(2L * 1024 * 1024)) {
                showSnack("Ruang penyimpanan HP hampir penuh. Hapus file yang tidak perlu, lalu coba lagi.")
                onResult(null); return@launchAction
            }
            val res = csvBackup.exportZip()
            if (res is RepoResult.Ok) {
                try {
                    val dir = java.io.File(getApplication<Application>().cacheDir, "backups").apply { mkdirs() }
                    val file = java.io.File(dir, "lespri_backup_${repo.todayIso()}.zip")
                    file.writeBytes(res.data)
                    val uri = androidx.core.content.FileProvider.getUriForFile(
                        getApplication(), getApplication<Application>().packageName + ".fileprovider", file
                    )
                    repo.setSetting(LespriRepository.KEY_LAST_BACKUP, repo.nowIso())
                    onResult(uri)
                } catch (e: Exception) {
                    showSnack("Backup gagal dibuat. Coba lagi.")
                    onResult(null)
                }
            } else {
                handle(res); onResult(null)
            }
        }
    }

    fun readImportFile(uri: Uri, onResult: (ByteArray?) -> Unit) {
        launchAction {
            try {
                val bytes = getApplication<Application>().contentResolver.openInputStream(uri)?.use { it.readBytes() }
                if (bytes == null) { showSnack("File backup tidak bisa dibuka. Pastikan file .zip berasal dari Lespri."); onResult(null) } else onResult(bytes)
            } catch (e: Exception) {
                showSnack("File backup tidak bisa dibuka. Pastikan file .zip berasal dari Lespri.")
                onResult(null)
            }
        }
    }

    fun previewImport(bytes: ByteArray, onResult: (ImportPreview?) -> Unit) {
        launchAction {
            when (val res = csvBackup.preview(bytes)) {
                is RepoResult.Ok -> onResult(res.data)
                is RepoResult.Err -> { showSnack(res.message); onResult(null) }
            }
        }
    }

    fun runImport(bytes: ByteArray, restore: Boolean, onResult: (ImportReport) -> Unit) {
        launchAction {
            if (!repo.hasEnoughStorage(bytes.size.toLong() * 2)) {
                onResult(ImportReport(false, "Ruang penyimpanan HP hampir penuh. Hapus file yang tidak perlu, lalu coba lagi."))
                return@launchAction
            }
            if (restore) {
                // backup otomatis sebelum restore
                val backup = csvBackup.exportZip()
                if (backup is RepoResult.Ok) {
                    try {
                        val f = java.io.File(repo.dataDir(), "lespri_restore_backup.zip")
                        f.writeBytes(backup.data)
                    } catch (e: Exception) {
                        onResult(ImportReport(false, "Pemulihan dibatalkan karena backup pengaman gagal dibuat. Data lama tidak berubah."))
                        return@launchAction
                    }
                } else {
                    onResult(ImportReport(false, "Pemulihan dibatalkan karena backup pengaman gagal dibuat. Data lama tidak berubah."))
                    return@launchAction
                }
            }
            val report = csvBackup.importZip(bytes, restore)
            if (report.success) {
                repo.ensureSeeded()
                reconcileReminders()
            }
            onResult(report)
        }
    }

    fun resetData(onDone: () -> Unit) {
        launchAction {
            if (!repo.hasEnoughStorage(2L * 1024 * 1024)) {
                showSnack("Ruang penyimpanan HP hampir penuh. Hapus file yang tidak perlu, lalu coba lagi.")
                return@launchAction
            }
            repo.resetAll()
            showSnack("Reset data selesai. Aplikasi kembali kosong.")
            onDone()
        }
    }

    // ---------- WhatsApp links ----------
    suspend fun reminder30Message(jadwal: Jadwal, jamMulaiOverride: String? = null, tutorIdOverride: String? = null): Pair<String?, String> {
        val tutor = (tutorIdOverride ?: jadwal.tutorId)?.let { dao.getTutor(it) }
        val murid = dao.getMurid(jadwal.muridId)
        val template = repo.template(com.lespri.app.domain.WaTemplates.KEY_PENGINGAT_30)
        val lokasi = jadwal.lokasi.ifBlank { murid?.alamat ?: "" }
        val msg = com.lespri.app.domain.WaTemplates.render(
            template,
            mapOf(
                "{nama_tutor}" to (tutor?.nama ?: ""), "{nama_murid}" to (murid?.nama ?: ""),
                "{lokasi}" to lokasi, "{jam:menit}" to Formats.jam(jamMulaiOverride ?: jadwal.jamMulai)
            )
        )
        return (tutor?.telepon?.let { Formats.waLink(it, msg) }) to msg
    }

}

data class DashboardStats(
    val presensiBelumDitagih: Int = 0,
    val tagihanBelumLunasCount: Int = 0,
    val tagihanBelumLunasTotal: Int = 0,
    val honorTerutang: Int = 0,
    val jadwalTanpaTutor: Int = 0,
    val muridTanpaJadwal: Int = 0,
    val backupWarning: Boolean = false,
    val totalMurid: Int = 0
)
