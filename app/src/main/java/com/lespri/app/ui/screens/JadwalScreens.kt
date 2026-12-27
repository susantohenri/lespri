package com.lespri.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import com.lespri.app.domain.AttendanceLogic
import com.lespri.app.domain.CutiLogic
import com.lespri.app.domain.Formats
import com.lespri.app.domain.JadwalBatchSaveOutcome
import com.lespri.app.domain.JadwalInput
import com.lespri.app.domain.PengecualianLogic
import com.lespri.app.domain.ScheduleLogic
import com.lespri.app.domain.TutorOption
import com.lespri.app.ui.AccordionCard
import com.lespri.app.ui.AlertBanner
import com.lespri.app.ui.AppTextField
import com.lespri.app.ui.AppViewModel
import com.lespri.app.ui.ConfirmDialog
import com.lespri.app.ui.ChipRow
import com.lespri.app.ui.DangerOutlinedButton
import com.lespri.app.ui.DropdownField
import com.lespri.app.ui.EmptyNotice
import com.lespri.app.ui.InfoNote
import com.lespri.app.ui.InfoTone
import com.lespri.app.ui.LabelValue
import com.lespri.app.ui.RowItem
import com.lespri.app.ui.TimeField
import com.lespri.app.ui.addOneHour
import com.lespri.app.ui.jenjangKelasLabel
import com.lespri.app.ui.ScreenColumn
import com.lespri.app.ui.ScreenWithFab
import com.lespri.app.ui.ReminderCard
import com.lespri.app.ui.SearchableDropdownField
import com.lespri.app.ui.SectionCard
import com.lespri.app.ui.rememberAccordionState
import com.lespri.app.ui.rememberFormDraft
import com.lespri.app.ui.segmentedErrorText
import com.lespri.app.domain.DetailRingkasan
import java.time.LocalDate
import java.time.LocalDateTime

@Composable
fun JadwalScreen(vm: AppViewModel, nav: NavHostController) {
    val jadwal by vm.jadwal.collectAsStateWithLifecycle()
    val murid by vm.murid.collectAsStateWithLifecycle()
    val tutor by vm.tutor.collectAsStateWithLifecycle()
    val mapel by vm.mapel.collectAsStateWithLifecycle()
    val presensi by vm.presensi.collectAsStateWithLifecycle()
    val ketidakhadiran by vm.ketidakhadiran.collectAsStateWithLifecycle()
    val pengecualian by vm.pengecualian.collectAsStateWithLifecycle()
    val fromDash by vm.fromDashboard.collectAsStateWithLifecycle()
    val fHari by vm.jadwalFilterHari.collectAsState()
    val fTutor by vm.jadwalFilterTutor.collectAsState()
    val fMurid by vm.jadwalFilterMurid.collectAsState()
    val fMapel by vm.jadwalFilterMapel.collectAsState()
    val fStatus by vm.jadwalFilterStatus.collectAsState()
    val fTanpaTutor by vm.jadwalFilterTanpaTutor.collectAsState()
    var showFilter by remember { mutableStateOf(false) }
    val activeFilterCount = listOf(fHari != "Semua", fStatus != "Semua", fTutor != "Semua", fMurid != "Semua", fMapel != "Semua", fTanpaTutor).count { it }

    val today = LocalDate.now().dayOfWeek.value
    val now = LocalDateTime.now()

    val baseFiltered = jadwal.filter { j ->
        (fHari == "Semua" || j.hari == fHari.toIntOrNull()) &&
            (fStatus == "Semua" || j.status == fStatus) &&
            (fMurid == "Semua" || j.muridId == fMurid) &&
            (fMapel == "Semua" || j.mapelId == fMapel) &&
            when (fTutor) {
                "Semua" -> true
                "NONE" -> j.tutorId == null
                else -> j.tutorId == fTutor
            } &&
            (!fTanpaTutor || j.tutorId == null)
    }
    val shown = baseFiltered.sortedWith(compareBy({ it.hari }, { it.jamMulai }))

    ScreenWithFab("Tambah Jadwal", { nav.navigate("jadwal_form") }) {
        OutlinedButton(onClick = { nav.navigate("libur_rentang") }, modifier = Modifier.fillMaxWidth()) {
            Text("Libur Beberapa Tanggal")
        }
        if (fromDash == "jadwal") {
            SectionCard("Dari Dashboard: Jadwal") {
                Text("Filter awal dari Dashboard: Status Aktif · Tutor Belum ada tutor.")
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedButton(onClick = {
                        vm.jadwalFilterStatus.value = "Semua"
                        vm.jadwalFilterTutor.value = "Semua"
                        vm.jadwalFilterTanpaTutor.value = false
                    }) { Text("Hapus filter") }
                    OutlinedButton(onClick = { vm.clearFromDashboard() }) { Text("Tutup") }
                }
            }
        }
        val filterSummary = "Filter aktif: Hari $fHari · Tutor ${if (fTutor == "NONE") "Belum ada tutor" else if (fTutor == "Semua") "Semua" else vm.tutorName(fTutor)} · Status $fStatus"
        Row(Modifier.fillMaxWidth(), verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
            OutlinedButton(onClick = { showFilter = !showFilter }) { Text(if (showFilter) "Tutup" else "Filter ($activeFilterCount)") }
            if (!showFilter && activeFilterCount > 0) {
                Text(filterSummary, style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(start = 8.dp))
            }
        }
        if (activeFilterCount > 0) {
            OutlinedButton(onClick = {
                vm.jadwalFilterHari.value = "Semua"
                vm.jadwalFilterStatus.value = "Semua"
                vm.jadwalFilterTutor.value = "Semua"
                vm.jadwalFilterMurid.value = "Semua"
                vm.jadwalFilterMapel.value = "Semua"
                vm.jadwalFilterTanpaTutor.value = false
            }, modifier = Modifier.fillMaxWidth()) { Text("Hapus filter") }
        }
        if (showFilter) {
            Text(filterSummary, style = MaterialTheme.typography.bodySmall)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                val hariOptions = listOf("Semua" to "Semua") + (1..7).map { it.toString() to Formats.namaHari(it) }
                DropdownField("Hari", hariOptions, fHari, { vm.jadwalFilterHari.value = it }, modifier = Modifier.weight(1f))
                val statusOptions = listOf("Semua" to "Semua", "Aktif" to "Aktif", "Nonaktif" to "Nonaktif")
                DropdownField("Status", statusOptions, fStatus, { vm.jadwalFilterStatus.value = it }, modifier = Modifier.weight(1f))
            }
            val tutorOptions = listOf("Semua" to "Semua", "NONE" to "Belum ada tutor") + tutor.map { it.id to it.nama }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                SearchableDropdownField("Tutor", tutorOptions, fTutor, { id ->
                    vm.jadwalFilterTutor.value = id
                    vm.jadwalFilterTanpaTutor.value = false
                }, modifier = Modifier.weight(1f))
                val muridOptions = listOf("Semua" to "Semua") + murid.map { it.id to it.nama }
                SearchableDropdownField("Murid", muridOptions, fMurid, { vm.jadwalFilterMurid.value = it }, modifier = Modifier.weight(1f))
            }
            val mapelOptions = listOf("Semua" to "Semua") + mapel.map { it.id to it.nama }
            SearchableDropdownField("Mapel", mapelOptions, fMapel, { vm.jadwalFilterMapel.value = it })
            if (fTanpaTutor) Text("Hanya jadwal tanpa tutor", style = MaterialTheme.typography.bodySmall)
        }

        // Sesi pengganti yang jatuh hari ini (5.6 #8: aksi Pindah lagi / Batal).
        val todayDateObj = LocalDate.now()
        val todayIso = todayDateObj.toString()
        val penggantiHariIni = PengecualianLogic.effectiveOccurrencesForDate(jadwal, pengecualian, todayDateObj)
            .filter { it.pengganti }
        if (penggantiHariIni.isNotEmpty()) {
            Text("Sesi Pengganti Hari Ini", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 8.dp))
            for (occ in penggantiHariIni) {
                val j = jadwal.find { it.id == occ.jadwalId } ?: continue
                val m = murid.find { it.id == j.muridId }
                val ex = pengecualian.find { it.id == occ.pengecualianId }
                val tutorId = if (ex != null) PengecualianLogic.effectivePenggantiTutor(j, ex) else j.tutorId
                val end = Formats.parseTime(occ.jamSelesai)
                val ended = end != null && !LocalDateTime.of(todayDateObj, end).isAfter(now)
                val sudahDiisi = presensi.any { it.jadwalId == j.id && it.tanggal == todayIso && it.sesiKey == occ.pengecualianId }
                val absenStatus = ketidakhadiran.find { it.jadwalId == j.id && it.tanggal == todayIso && it.sesiKey == occ.pengecualianId }?.status
                RowItem(
                    title = "Sesi Pengganti ${Formats.jam(occ.jamMulai)}–${Formats.jam(occ.jamSelesai)} · ${m?.nama ?: "-"}" + if (absenStatus != null) " · $absenStatus" else "",
                    titleAnnotated = segmentedErrorText(
                        "Sesi Pengganti ${Formats.jam(occ.jamMulai)}–${Formats.jam(occ.jamSelesai)} · ${m?.nama ?: "-"}" to false,
                        (if (absenStatus != null) " · $absenStatus" else "") to (absenStatus != null && AttendanceLogic.isTidakHadir(absenStatus))
                    ),
                    subtitle = "${vm.mapelName(j.mapelId)} · Tutor: ${vm.tutorName(tutorId)} · Sesi pengganti dari ${occ.tanggalAsal?.let { Formats.tanggalIndonesia(it.toString()) } ?: "-"}",
                    subtitleAnnotated = segmentedErrorText(
                        "${vm.mapelName(j.mapelId)} · Tutor: " to false,
                        vm.tutorName(tutorId) to (tutorId == null),
                        " · Sesi pengganti dari ${occ.tanggalAsal?.let { Formats.tanggalIndonesia(it.toString()) } ?: "-"}" to false
                    ),
                    onClick = { nav.navigate("jadwal_detail/${j.id}") },
                    trailing = {
                        Column(horizontalAlignment = androidx.compose.ui.Alignment.End) {
                            Button(
                                onClick = { nav.navigate("presensi_form?jadwalId=${j.id}&tanggal=$todayIso&sesiKey=${occ.pengecualianId}") },
                                enabled = ended && !sudahDiisi && absenStatus == null
                            ) { Text(if (sudahDiisi) "Sudah diisi" else if (absenStatus != null) "Sudah dicatat" else if (ended) "Catat Kehadiran" else "Sesi belum selesai", maxLines = 1) }
                            OutlinedButton(onClick = { nav.navigate("pengecualian_form?jadwalId=${j.id}&id=${occ.pengecualianId}") }) {
                                Text("Ubah Pengganti / Batalkan Sesi", maxLines = 1)
                            }
                        }
                    }
                )
            }
        }

        if (shown.isEmpty()) EmptyNotice("Tidak ada jadwal yang cocok.")
        for (j in shown) {
            val m = murid.find { it.id == j.muridId }
            val todayDate = LocalDate.now()
            val createdAt = Formats.parseIsoDateTime(j.createdAt)
            val eligible = ScheduleLogic.occurrenceTodayAfterCreation(j.hari, j.jamSelesai, createdAt, todayDate)
            val endedEligible = ScheduleLogic.occurrenceEndedSinceCreation(j.hari, j.jamSelesai, createdAt, todayDate, now)
            val hasPresensiHariIni = presensi.any { it.jadwalId == j.id && it.tanggal == todayDate.toString() && it.sesiKey == PengecualianLogic.KEY_REGULER }
            val absenHariIni = ketidakhadiran.find { it.jadwalId == j.id && it.tanggal == todayDate.toString() && it.sesiKey == PengecualianLogic.KEY_REGULER }?.status
            val started = ScheduleLogic.occurrenceStarted(j.hari, j.jamMulai, todayDate, now)
            val exHariIni = pengecualian.find { it.jadwalId == j.id && it.tanggal == todayDate.toString() }
            RowItem(
                title = "${Formats.namaHari(j.hari)} ${Formats.jam(j.jamMulai)}–${Formats.jam(j.jamSelesai)} · ${m?.nama ?: "-"}" + if (exHariIni != null) " · ${exHariIni.jenis}" else if (absenHariIni != null) " · $absenHariIni" else "",
                titleAnnotated = segmentedErrorText(
                    "${Formats.namaHari(j.hari)} ${Formats.jam(j.jamMulai)}–${Formats.jam(j.jamSelesai)} · ${m?.nama ?: "-"}" to false,
                    (if (exHariIni != null) " · ${exHariIni.jenis}" else if (absenHariIni != null) " · $absenHariIni" else "") to (exHariIni == null && absenHariIni != null && AttendanceLogic.isTidakHadir(absenHariIni))
                ),
                subtitle = "${vm.mapelName(j.mapelId)} · Tutor: ${vm.tutorName(j.tutorId)} · ${j.status}",
                subtitleAnnotated = segmentedErrorText(
                    "${vm.mapelName(j.mapelId)} · Tutor: " to false,
                    vm.tutorName(j.tutorId) to (j.tutorId == null),
                    " · ${j.status}" to false
                ),
                onClick = { nav.navigate("jadwal_detail/${j.id}") },
                trailing = {
                    val aturTutor = fromDash == "jadwal" || (fTanpaTutor && j.status == "Aktif")
                    val adalahHariIni = j.status == "Aktif" && j.hari == today
                    Column(horizontalAlignment = androidx.compose.ui.Alignment.End) {
                        if (aturTutor) {
                            OutlinedButton(onClick = { nav.navigate("jadwal_form?id=${j.id}") }) { Text("Atur Tutor") }
                            if (adalahHariIni) Spacer(Modifier.height(4.dp))
                        }
                        if (adalahHariIni && eligible && exHariIni == null) {
                            Button(
                                onClick = { nav.navigate("presensi_form?jadwalId=${j.id}&tanggal=$todayDate") },
                                enabled = endedEligible && !hasPresensiHariIni && absenHariIni == null
                            ) { Text(if (hasPresensiHariIni) "Sudah diisi" else if (absenHariIni != null) "Sudah dicatat" else if (endedEligible) "Catat Kehadiran" else if (started) "Sesi belum selesai" else "Belum mulai", maxLines = 1) }
                        }
                    }
                }
            )
        }
        Spacer(Modifier.height(16.dp))
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun JadwalFormScreen(vm: AppViewModel, nav: NavHostController, id: String?, prefillMuridId: String?) {
    val jadwal by vm.jadwal.collectAsStateWithLifecycle()
    val murid by vm.murid.collectAsStateWithLifecycle()
    val mapel by vm.mapel.collectAsStateWithLifecycle()
    val existing = jadwal.find { it.id == id }

    val draftPrefix = "jadwal_form:${id ?: "new"}:${prefillMuridId ?: ""}"
    var muridId by rememberFormDraft(vm.formDrafts, "$draftPrefix:muridId") { existing?.muridId ?: prefillMuridId ?: "" }
    var mapelId by rememberFormDraft(vm.formDrafts, "$draftPrefix:mapelId") { existing?.mapelId ?: "" }
    var hari by rememberFormDraft(vm.formDrafts, "$draftPrefix:hari") { existing?.hari?.toString() ?: "" }
    var selectedHari by rememberFormDraft(vm.formDrafts, "$draftPrefix:selectedHari") { setOf<Int>() }
    var submitting by remember(id) { mutableStateOf(false) }
    var submitErrors by remember(id) { mutableStateOf<List<String>>(emptyList()) }
    var jamMulai by rememberFormDraft(vm.formDrafts, "$draftPrefix:jamMulai") { existing?.jamMulai ?: "" }
    var jamSelesai by rememberFormDraft(vm.formDrafts, "$draftPrefix:jamSelesai") { existing?.jamSelesai ?: "" }
    var jamSelesaiManual by rememberFormDraft(vm.formDrafts, "$draftPrefix:jamSelesaiManual") { existing?.jamSelesai?.isNotBlank() ?: false }
    var tarif by rememberFormDraft(vm.formDrafts, "$draftPrefix:tarif") { existing?.tarifMurid?.toString() ?: "" }
    var honor by rememberFormDraft(vm.formDrafts, "$draftPrefix:honor") { existing?.honorTutor?.toString() ?: "" }
    var lokasi by rememberFormDraft(vm.formDrafts, "$draftPrefix:lokasi") { existing?.lokasi ?: "" }
    var catatan by rememberFormDraft(vm.formDrafts, "$draftPrefix:catatan") { existing?.catatan ?: "" }
    var tutorId by rememberFormDraft(vm.formDrafts, "$draftPrefix:tutorId") { existing?.tutorId ?: "" }
    var tutorNama by rememberFormDraft(vm.formDrafts, "$draftPrefix:tutorNama") { existing?.tutorId?.let { vm.tutorName(it) } ?: "Belum ada tutor" }
    var alasanPerubahan by rememberFormDraft(vm.formDrafts, "$draftPrefix:alasanPerubahan") { "" }
    var showTutorPicker by remember { mutableStateOf(false) }
    var tutorOptions by remember { mutableStateOf<List<TutorOption>>(emptyList()) }
    var quickAddMapel by rememberFormDraft(vm.formDrafts, "$draftPrefix:quickAddMapel") { false }
    var newMapelName by rememberFormDraft(vm.formDrafts, "$draftPrefix:newMapelName") { "" }
    var lokasiEdited by rememberFormDraft(vm.formDrafts, "$draftPrefix:lokasiEdited") { existing?.lokasi?.isNotBlank() ?: false }

    LaunchedEffect(hari, selectedHari, jamMulai, jamSelesai, mapelId, muridId, id) {
        val jamValid = ScheduleLogic.validTimeRange(jamMulai, jamSelesai)
        if (id == null) {
            val days = selectedHari.sorted()
            if (days.isEmpty() || !jamValid) {
                tutorOptions = emptyList()
            } else {
                val jenjangId = murid.find { it.id == muridId }?.jenjangId
                vm.getTutorOptionsForDays(days, jamMulai, jamSelesai, mapelId, jenjangId, id) { options ->
                    if (selectedHari.sorted() == days) tutorOptions = options
                }
            }
        } else {
            val h = hari.toIntOrNull()
            if (h != null && jamValid) {
                val jenjangId = murid.find { it.id == muridId }?.jenjangId
                vm.getTutorOptions(h, jamMulai, jamSelesai, mapelId, jenjangId, id) { options -> tutorOptions = options }
            } else tutorOptions = emptyList()
        }
    }

    fun buildInput(): JadwalInput? {
        val t = Formats.parseRupiah(tarif)
        val h = Formats.parseRupiah(honor)
        if (muridId.isBlank()) { vm.showSnack("Murid wajib dipilih."); return null }
        if (mapelId.isBlank()) { vm.showSnack("Mata pelajaran wajib dipilih."); return null }
        if (hari.isBlank()) { vm.showSnack("Hari wajib dipilih."); return null }
        if (!ScheduleLogic.validTimeRange(jamMulai, jamSelesai)) { vm.showSnack("Jam selesai harus setelah jam mulai."); return null }
        if (t == null) { vm.showSnack("Tarif murid wajib diisi."); return null }
        if (h == null) { vm.showSnack("Honor tutor wajib diisi (boleh 0)."); return null }
        val muridAlamat = murid.find { it.id == muridId }?.alamat ?: ""
        return JadwalInput(
            id = id, muridId = muridId, mapelId = mapelId, tutorId = tutorId.ifBlank { null },
            hari = hari.toInt(), jamMulai = jamMulai.trim(), jamSelesai = jamSelesai.trim(),
            tarifMurid = t, honorTutor = h,
            lokasi = if (lokasi.isBlank()) muridAlamat else lokasi.trim(),
            catatan = catatan, alasanPerubahan = alasanPerubahan
        )
    }

    fun buildBatchInputs(): List<JadwalInput>? {
        val t = Formats.parseRupiah(tarif)
        val h = Formats.parseRupiah(honor)
        if (muridId.isBlank()) { vm.showSnack("Murid wajib dipilih."); return null }
        if (mapelId.isBlank()) { vm.showSnack("Mata pelajaran wajib dipilih."); return null }
        if (selectedHari.isEmpty()) { vm.showSnack("Hari wajib dipilih."); return null }
        if (!ScheduleLogic.validTimeRange(jamMulai, jamSelesai)) { vm.showSnack("Jam selesai harus setelah jam mulai."); return null }
        if (t == null) { vm.showSnack("Tarif murid wajib diisi."); return null }
        if (h == null) { vm.showSnack("Honor tutor wajib diisi (boleh 0)."); return null }
        val muridAlamat = murid.find { it.id == muridId }?.alamat ?: ""
        val lokasiFinal = if (lokasi.isBlank()) muridAlamat else lokasi.trim()
        return selectedHari.sorted().map { day ->
            JadwalInput(
                id = null, muridId = muridId, mapelId = mapelId, tutorId = tutorId.ifBlank { null },
                hari = day, jamMulai = jamMulai.trim(), jamSelesai = jamSelesai.trim(),
                tarifMurid = t, honorTutor = h, lokasi = lokasiFinal, catatan = catatan, alasanPerubahan = ""
            )
        }
    }

    fun submitBatch() {
        val inputs = buildBatchInputs() ?: return
        submitting = true
        submitErrors = emptyList()
        vm.saveJadwalBatch(inputs) { outcome ->
            submitting = false
            when (outcome) {
                is JadwalBatchSaveOutcome.Ok -> {
                    vm.formDrafts.clearPrefix("$draftPrefix:")
                    if (outcome.result.ids.size == 1) {
                        vm.showSnack("Jadwal disimpan.")
                        nav.navigate("jadwal_detail/${outcome.result.ids.first()}") { popUpTo("jadwal_form") { inclusive = true } }
                    } else {
                        vm.showSnack("${outcome.result.ids.size} jadwal disimpan (${Formats.namaHariList(outcome.result.hari)}).")
                        nav.navigate("jadwal") { popUpTo("jadwal_form") { inclusive = true } }
                    }
                }
                is JadwalBatchSaveOutcome.Invalid -> {
                    submitErrors = outcome.validation.days.filter { !it.isValid }.flatMap { day ->
                        day.blockingMessages.map { "${Formats.namaHari(day.hari)}: $it" }
                    }
                    if (submitErrors.isNotEmpty()) vm.showSnack(submitErrors.first())
                }
                is JadwalBatchSaveOutcome.Err -> vm.showSnack(outcome.message)
            }
        }
    }

    fun submit(input: JadwalInput) {
        vm.checkJadwal(input) { validation ->
            val blocking = validation.errors.filterNot { it.startsWith("Tutor tidak tersedia pada waktu jadwal") }
            if (blocking.isNotEmpty()) { vm.showSnack(blocking.first()); return@checkJadwal }
            if (validation.tutorUnavailable) {
                vm.showSnack("Tutor tidak tersedia pada waktu jadwal. Ubah waktu jadwal atau pilih tutor lain.")
                return@checkJadwal
            }
            if (validation.hasConflict) {
                val detail = validation.conflicts.firstOrNull()
                val info = if (detail == null) "" else " (${Formats.namaHari(detail.hari)} ${Formats.jam(detail.jamMulai)}–${Formats.jam(detail.jamSelesai)}, murid ${vm.muridName(detail.muridId)}, tutor ${vm.tutorName(detail.tutorId)})"
                vm.showSnack("Jadwal bentrok dengan jadwal lain pada hari dan jam yang sama$info. Ubah hari atau jam jadwal.")
                return@checkJadwal
            }
            vm.saveJadwal(input) { savedId ->
                if (savedId != null) {
                    vm.formDrafts.clearPrefix("$draftPrefix:")
                    if (id == null) nav.navigate("jadwal_detail/$savedId") { popUpTo("jadwal_form") { inclusive = true } }
                    else nav.popBackStack()
                }
            }
        }
    }

    ScreenColumn {
        Text(if (id == null) "Tambah Jadwal" else "Ubah Jadwal", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        val muridForPick = murid.filter { it.status == "Aktif" || it.id == existing?.muridId }
        val muridOptions = listOf("" to "Pilih murid") + muridForPick.map { it.id to muridDisplayLabel(it.nama, vm.jenjangName(it.jenjangId), it.kelas) }
        SearchableDropdownField("Murid", muridOptions, muridId, { newId ->
            muridId = newId
            val m = murid.find { it.id == newId }
            if (!lokasiEdited && m != null) lokasi = m.alamat
        }, required = true)
        val mapelOptions = listOf("" to "Pilih mata pelajaran") + mapel.map { it.id to it.nama }
        SearchableDropdownField("Mata pelajaran", mapelOptions, mapelId, { mapelId = it }, required = true)
        OutlinedButton(onClick = { quickAddMapel = !quickAddMapel }) { Text("Mapel tidak ada di daftar? Tambah") }
        if (quickAddMapel) {
            AppTextField("Nama mata pelajaran baru", newMapelName, { newMapelName = it }, required = true)
            Button(onClick = {
                vm.findOrCreateMapel(newMapelName) { newId ->
                    if (newId != null) { mapelId = newId; newMapelName = ""; quickAddMapel = false }
                }
            }) { Text("Simpan mapel") }
        }
        if (id == null) {
            Text("Hari *", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
            Text("Boleh pilih lebih dari satu hari", style = MaterialTheme.typography.bodySmall)
            Spacer(Modifier.height(4.dp))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                for (d in 1..7) {
                    FilterChip(
                        selected = d in selectedHari,
                        onClick = {
                            selectedHari = if (d in selectedHari) selectedHari - d else selectedHari + d
                            submitErrors = emptyList()
                        },
                        label = { Text(Formats.namaHari(d)) }
                    )
                }
            }
        } else {
            val hariOptions = listOf("" to "Pilih hari") + (1..7).map { it.toString() to Formats.namaHari(it) }
            DropdownField("Hari", hariOptions, hari, { hari = it; submitErrors = emptyList() }, required = true)
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            TimeField("Jam mulai", jamMulai, { newStart ->
                jamMulai = newStart
                if (!jamSelesaiManual) addOneHour(newStart)?.let { jamSelesai = it }
            }, required = true, modifier = Modifier.weight(1f))
            TimeField("Jam selesai", jamSelesai, { jamSelesai = it; jamSelesaiManual = true }, required = true, modifier = Modifier.weight(1f),
                error = if (jamMulai.isNotBlank() && jamSelesai.isNotBlank() && !ScheduleLogic.validTimeRange(jamMulai, jamSelesai)) "Harus setelah jam mulai" else null)
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            AppTextField("Tarif murid", tarif, { tarif = it.filter { c -> c.isDigit() } }, required = true, numeric = true, modifier = Modifier.weight(1f), supportingText = Formats.parseRupiah(tarif)?.let { Formats.rupiah(it) })
            AppTextField("Honor tutor", honor, { honor = it.filter { c -> c.isDigit() } }, required = true, numeric = true, modifier = Modifier.weight(1f), supportingText = Formats.parseRupiah(honor)?.let { Formats.rupiah(it) })
        }
        OutlinedButton(onClick = { showTutorPicker = true }, modifier = Modifier.fillMaxWidth()) { Text("Tutor: $tutorNama") }
        AppTextField("Lokasi belajar", lokasi, { lokasi = it; lokasiEdited = true })
        AppTextField("Catatan", catatan, { catatan = it }, singleLine = false)
        if (id != null) AppTextField("Alasan perubahan jadwal", alasanPerubahan, { alasanPerubahan = it })
        Spacer(Modifier.height(8.dp))
        if (submitErrors.isNotEmpty()) {
            AlertBanner(
                text = "Jadwal belum disimpan:\n" + submitErrors.joinToString("\n"),
                tone = InfoTone.Error
            )
            Spacer(Modifier.height(6.dp))
        }
        Button(onClick = {
            if (id == null) {
                submitBatch()
            } else {
                val input = buildInput() ?: return@Button
                submit(input)
            }
        }, enabled = !submitting, modifier = Modifier.fillMaxWidth()) { Text(if (submitting) "Menyimpan..." else "Simpan") }
        Spacer(Modifier.height(16.dp))
    }

    if (showTutorPicker) {
        AlertDialog(
            onDismissRequest = { showTutorPicker = false },
            title = { Text("Pilih Tutor") },
            text = {
                Column {
                    TextButton(onClick = { tutorId = ""; tutorNama = "Belum ada tutor"; showTutorPicker = false }) { Text("Belum ada tutor (kosongkan)") }
                    if (selectedHari.size > 1) {
                        Text("Ketersediaan diperiksa untuk: ${Formats.namaHariList(selectedHari.toList())}.", style = MaterialTheme.typography.bodySmall)
                    }
                    if (tutorOptions.isEmpty()) {
                        Text("Isi hari dan jam yang benar dulu untuk melihat ketersediaan tutor.", style = MaterialTheme.typography.bodySmall)
                    }
                    for (opt in tutorOptions) {
                        val selected = opt.tutorId == tutorId
                        TextButton(
                            onClick = {
                                tutorId = opt.tutorId; tutorNama = opt.nama; showTutorPicker = false
                            },
                            enabled = opt.tersedia
                        ) {
                            Text(opt.nama + (if (opt.alasan.isNotBlank()) " — ${opt.alasan}" else "") + (if (selected) " ✓" else ""))
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { showTutorPicker = false }) { Text("Tutup") } }
        )
    }

}

@Composable
fun JadwalDetailScreen(vm: AppViewModel, nav: NavHostController, id: String) {
    val jadwal by vm.jadwal.collectAsStateWithLifecycle()
    val murid by vm.murid.collectAsStateWithLifecycle()
    val tutor by vm.tutor.collectAsStateWithLifecycle()
    val presensi by vm.presensi.collectAsStateWithLifecycle()
    val ketidakhadiran by vm.ketidakhadiran.collectAsStateWithLifecycle()
    val pengecualian by vm.pengecualian.collectAsStateWithLifecycle()
    var confirmDelete by remember { mutableStateOf(false) }
    var confirmStatus by remember { mutableStateOf(false) }
    val j = jadwal.find { it.id == id }
    if (j == null) {
        EmptyNotice("Jadwal tidak ditemukan.")
        return
    }
    val m = murid.find { it.id == j.muridId }
    val t = tutor.find { it.id == j.tutorId }
    val now = LocalDateTime.now()
    val createdAt = Formats.parseIsoDateTime(j.createdAt)
    val exceptionsJadwal = pengecualian.filter { it.jadwalId == id }
    val lastEnded = PengecualianLogic.effectiveLastEndedOccurrence(j, exceptionsJadwal, createdAt, now)
    val presensiJadwal = presensi.filter { it.jadwalId == id }.sortedByDescending { it.tanggal }
    val ketidakhadiranJadwal = ketidakhadiran.filter { it.jadwalId == id }.sortedByDescending { it.tanggal }
    val lastEndedSesiKey = lastEnded?.let { PengecualianLogic.sesiKeyFor(it.pengganti, it.pengecualianId) }
    val hasPresensiLast = lastEnded != null && presensiJadwal.any {
        it.tanggal == lastEnded.tanggal.toString() && it.sesiKey == lastEndedSesiKey
    }
    val hasAbsenLast = lastEnded != null && ketidakhadiranJadwal.any {
        it.tanggal == lastEnded.tanggal.toString() && it.sesiKey == lastEndedSesiKey
    }
    val muridCuti = m?.status == CutiLogic.CUTI
    val blokirAktifkan = j.status != "Aktif" && muridCuti
    val phone = t?.telepon?.let { Formats.normalizePhone(it) }
    val acc = rememberAccordionState(id)

    ScreenColumn {
        AccordionCard(
            title = "Detail Jadwal",
            summary = "${Formats.namaHari(j.hari)} ${Formats.jam(j.jamMulai)}–${Formats.jam(j.jamSelesai)} · ${m?.nama ?: "-"} · ${j.status}",
            expanded = acc.isOpen(0),
            onToggle = { acc.toggle(0) }
        ) {
            LabelValue("Hari", Formats.namaHari(j.hari))
            LabelValue("Jam", "${Formats.jam(j.jamMulai)}–${Formats.jam(j.jamSelesai)}")
            LabelValue("Murid", if (m == null) "-" else muridDisplayLabel(m.nama, vm.jenjangName(m.jenjangId), m.kelas))
            LabelValue("Mata pelajaran", vm.mapelName(j.mapelId))
            LabelValue("Tutor", vm.tutorName(j.tutorId), valueColor = if (j.tutorId == null) MaterialTheme.colorScheme.error else Color.Unspecified)
            LabelValue("Tarif murid", Formats.rupiah(j.tarifMurid))
            LabelValue("Honor tutor", Formats.rupiah(j.honorTutor))
            LabelValue("Margin per pertemuan", Formats.rupiah(j.tarifMurid - j.honorTutor))
            LabelValue("Lokasi belajar", j.lokasi.ifBlank { m?.alamat ?: "" })
            LabelValue("Status", j.status + if (j.nonaktifKarenaCuti) " sementara (karena cuti)" else "")
            LabelValue("Catatan", j.catatan)
            LabelValue("Dibuat", Formats.tanggalIndonesia(j.createdAt))
        }

        if (blokirAktifkan) {
            Spacer(Modifier.height(4.dp))
            InfoNote(
                "Murid sedang cuti sampai ${m?.cutiKembali?.let { Formats.tanggalIndonesia(it) } ?: "-"}. Aktifkan lagi murid dulu untuk mengaktifkan jadwal ini.",
                tone = InfoTone.Info
            )
        }

        if (j.status == "Aktif") {
            if (j.tutorId == null || phone == null) {
                Spacer(Modifier.height(6.dp))
                AlertBanner(
                    text = "Pengingat WhatsApp tidak dijadwalkan: ${if (j.tutorId == null) "tutor belum diisi" else "nomor WhatsApp tutor tidak valid"}.",
                    tone = InfoTone.Error
                )
            } else {
                val plans = PengecualianLogic.nextRemindersWithExceptions(j, exceptionsJadwal, now)
                val punyaTutor = j.tutorId != null || exceptionsJadwal.any { it.jenis == PengecualianLogic.PINDAH && it.penggantiTutorId != null }
                Spacer(Modifier.height(6.dp))
                ReminderCard(title = "Pengingat berikutnya") {
                    if (plans.isEmpty()) Text("Tidak ada pengingat terjadwal.", style = MaterialTheme.typography.bodySmall)
                    for (p in plans) {
                        val label = if (p.pengganti) "Sesi pengganti · " else ""
                        Text(
                            "$label${if (p.type == "rem30") "30 menit sebelum" else "saat selesai"} ${Formats.tanggalIndonesia(p.tanggal.toString())} ${Formats.jam("%02d:%02d".format(p.waktu.hour, p.waktu.minute))}",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
                Spacer(Modifier.height(6.dp))
            }
        }

        Spacer(Modifier.height(4.dp))
        if (lastEnded != null && j.status == "Aktif" && !hasPresensiLast && !hasAbsenLast) {
            Button(
                onClick = {
                    val sesiKeyParam = if (lastEnded.pengganti) "&sesiKey=${lastEnded.pengecualianId}" else ""
                    nav.navigate("presensi_form?jadwalId=${j.id}&tanggal=${lastEnded.tanggal}$sesiKeyParam")
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Catat Kehadiran ${Formats.tanggalIndonesia(lastEnded.tanggal.toString())}" + if (lastEnded.pengganti) " (Sesi Pengganti)" else "")
            }
            Spacer(Modifier.height(4.dp))
        }
        if (j.status == "Aktif") {
            OutlinedButton(onClick = { nav.navigate("pengecualian_form?jadwalId=${j.id}") }, modifier = Modifier.fillMaxWidth()) {
                Text("Atur Libur / Batal / Pindah")
            }
            Spacer(Modifier.height(4.dp))
        }
        Button(onClick = { nav.navigate("jadwal_form?id=${j.id}") }, modifier = Modifier.fillMaxWidth()) { Text("Ubah") }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            OutlinedButton(onClick = { confirmStatus = true }, enabled = !blokirAktifkan, modifier = Modifier.weight(1f)) { Text(if (j.status == "Aktif") "Nonaktifkan" else "Aktifkan") }
            DangerOutlinedButton(text = "Hapus", onClick = { confirmDelete = true }, modifier = Modifier.weight(1f))
        }

        AccordionCard(
            title = "Libur, Batal, Pindah & Sesi Pengganti",
            summary = DetailRingkasan.pengecualian(exceptionsJadwal.size),
            expanded = acc.isOpen(1),
            onToggle = { acc.toggle(1) }
        ) {
            if (exceptionsJadwal.isEmpty()) EmptyNotice("Belum ada sesi yang diliburkan, dibatalkan, atau dipindahkan.")
            for (ex in exceptionsJadwal) {
                val subtitle = buildString {
                    if (ex.jenis == PengecualianLogic.PINDAH) {
                        append("Sesi pengganti: ${Formats.tanggalIndonesiaPanjang(ex.penggantiTanggal.orEmpty())} ${Formats.jam(ex.penggantiJamMulai.orEmpty())}–${Formats.jam(ex.penggantiJamSelesai.orEmpty())}")
                        val tutorOverride = ex.penggantiTutorId?.let { " · Tutor ${vm.tutorName(it)}" } ?: ""
                        val tarifHonor = listOfNotNull(
                            ex.penggantiTarif?.let { "Tarif ${Formats.rupiah(it)}" },
                            ex.penggantiHonor?.let { "Honor ${Formats.rupiah(it)}" }
                        ).joinToString(" · ")
                        if (tutorOverride.isNotEmpty()) append(tutorOverride)
                        if (tarifHonor.isNotEmpty()) append(" · $tarifHonor")
                        if (!ex.penggantiLokasi.isNullOrBlank()) append(" · Lokasi ${ex.penggantiLokasi}")
                    } else {
                        append("Tidak ada pengganti")
                    }
                    if (ex.catatan.isNotBlank()) append(" · ${ex.catatan}")
                }
                RowItem(
                    title = "${Formats.tanggalIndonesiaPanjang(ex.tanggal)} · ${ex.jenis}",
                    subtitle = subtitle,
                    onClick = { nav.navigate("pengecualian_form?jadwalId=${j.id}&id=${ex.id}") }
                )
            }
        }

        AccordionCard(
            title = "Riwayat Kehadiran",
            summary = DetailRingkasan.riwayat(presensiJadwal.size + ketidakhadiranJadwal.size),
            expanded = acc.isOpen(2),
            onToggle = { acc.toggle(2) }
        ) {
            if (presensiJadwal.isEmpty() && ketidakhadiranJadwal.isEmpty()) {
                EmptyNotice("Belum ada riwayat kehadiran untuk jadwal ini.")
            }
            val riwayat = buildList {
                for (p in presensiJadwal) add(Triple(p.tanggal, 0, p.id))
                for (k in ketidakhadiranJadwal) add(Triple(k.tanggal, 1, k.id))
            }.sortedWith(compareByDescending<Triple<String, Int, String>> { it.first }.thenBy { it.second })
            for ((_, jenis, rid) in riwayat) {
                if (jenis == 0) {
                    val p = presensiJadwal.first { it.id == rid }
                    RowItem(
                        title = "${Formats.tanggalIndonesia(p.tanggal)} · Hadir · ${Formats.jam(p.jamMulaiAktual)}–${Formats.jam(p.jamSelesaiAktual)}",
                        subtitle = "Tutor: ${vm.tutorName(p.tutorId)} · Tarif ${Formats.rupiah(p.tarifMurid)} · Honor ${Formats.rupiah(p.honorTutor)} · ${p.catatan.ifBlank { "Tanpa catatan" }}",
                        subtitleAnnotated = segmentedErrorText(
                            "Tutor: " to false,
                            vm.tutorName(p.tutorId) to (p.tutorId == null),
                            " · Tarif ${Formats.rupiah(p.tarifMurid)} · Honor ${Formats.rupiah(p.honorTutor)} · ${p.catatan.ifBlank { "Tanpa catatan" }}" to false
                        ),
                        onClick = { nav.navigate("presensi_form?jadwalId=${j.id}&presensiId=${p.id}&tanggal=${p.tanggal}") }
                    )
                } else {
                    val k = ketidakhadiranJadwal.first { it.id == rid }
                    RowItem(
                        title = "${Formats.tanggalIndonesia(k.tanggal)} · ${k.status}",
                        titleAnnotated = segmentedErrorText(
                            Formats.tanggalIndonesia(k.tanggal) to false,
                            " · ${k.status}" to AttendanceLogic.isTidakHadir(k.status)
                        ),
                        subtitle = "Tidak ditagih dan tidak dihitung honor · ${k.catatan.ifBlank { "Tanpa catatan" }}",
                        onClick = { nav.navigate("presensi_form?jadwalId=${j.id}&tanggal=${k.tanggal}&sesiKey=${k.sesiKey}&ketidakhadiranId=${k.id}") }
                    )
                }
            }
        }
        Spacer(Modifier.height(16.dp))
    }

    if (confirmStatus) {
        ConfirmDialog(
            title = if (j.status == "Aktif") "Nonaktifkan jadwal?" else "Aktifkan jadwal?",
            text = if (j.status == "Aktif") "Jadwal nonaktif tidak dapat diisi presensi baru. Riwayat tetap tersimpan."
            else "Jadwal kembali Aktif bila murid masih Aktif. Pengingat dijadwalkan ulang bila tutor dan nomor valid.",
            onConfirm = { vm.setJadwalStatus(j.id, if (j.status == "Aktif") "Nonaktif" else "Aktif") },
            onDismiss = { confirmStatus = false }
        )
    }
    if (confirmDelete) {
        ConfirmDialog(
            title = "Hapus jadwal?",
            text = "Jadwal yang belum punya presensi akan dihapus permanen. Jadwal yang sudah punya presensi akan disimpan di riwayat. Semua pengingatnya dibatalkan.",
            confirmLabel = "Hapus",
            onConfirm = { vm.deleteJadwal(j.id) { nav.popBackStack() } },
            onDismiss = { confirmDelete = false },
            destructive = true
        )
    }
}

@Composable
fun PresensiFormScreen(
    vm: AppViewModel, nav: NavHostController, jadwalId: String, presensiId: String?,
    tanggalArg: String?, sesiKeyArg: String?, ketidakhadiranId: String? = null
) {
    val jadwal by vm.jadwal.collectAsStateWithLifecycle()
    val murid by vm.murid.collectAsStateWithLifecycle()
    val presensi by vm.presensi.collectAsStateWithLifecycle()
    val ketidakhadiran by vm.ketidakhadiran.collectAsStateWithLifecycle()
    val pengecualian by vm.pengecualian.collectAsStateWithLifecycle()
    val j = jadwal.find { it.id == jadwalId }
    val existing = presensi.find { it.id == presensiId }
    val existingAbsenArg = vm.ketidakhadiranById(ketidakhadiranId)
    val lockedState = androidx.compose.runtime.produceState(initialValue = false, existing?.id) {
        value = if (existing == null) false else vm.isPresensiLocked(existing.id)
    }
    val locked = lockedState.value
    if (j == null) {
        EmptyNotice("Jadwal tidak ditemukan.")
        return
    }
    val m = murid.find { it.id == j.muridId }
    val nowForTanggal = LocalDateTime.now()
    val effectiveSesiKey = existing?.sesiKey ?: existingAbsenArg?.sesiKey
        ?: sesiKeyArg?.takeIf { it.isNotBlank() } ?: PengecualianLogic.KEY_REGULER
    val isPengganti = effectiveSesiKey != PengecualianLogic.KEY_REGULER
    val pengganti = if (isPengganti) pengecualian.find { it.id == effectiveSesiKey && it.jadwalId == jadwalId } else null
    val defaultTanggal = if (pengganti != null) pengganti.penggantiTanggal.orEmpty() else if (isPengganti) tanggalArg.orEmpty() else {
        PengecualianLogic.effectiveLastEndedOccurrence(
            j, pengecualian.filter { it.jadwalId == jadwalId },
            Formats.parseIsoDateTime(j.createdAt), nowForTanggal
        )?.tanggal?.toString().orEmpty()
    }
    val tanggal = existing?.tanggal ?: existingAbsenArg?.tanggal ?: tanggalArg ?: defaultTanggal
    val existingAbsen = if (existing == null) {
        existingAbsenArg ?: ketidakhadiran.find {
            it.jadwalId == jadwalId && it.tanggal == tanggal && it.sesiKey == effectiveSesiKey
        }
    } else null
    val isEditPresensi = existing != null
    val isEditAbsen = existingAbsen != null
    val isEditAny = isEditPresensi || isEditAbsen
    val originException = if (existing == null && existingAbsen == null && !isPengganti) {
        pengecualian.find { it.jadwalId == jadwalId && it.tanggal == tanggal }
    } else null
    val blockedMessage = if (originException != null) {
        "Tanggal ini sudah ditandai ${originException.jenis}. Hapus pengaturan sesi dulu bila ingin mengisi kehadiran."
    } else null
    val defaultJamMulai = when {
        existing != null -> existing.jamMulaiAktual
        pengganti != null -> PengecualianLogic.penggantiJamMulai(j, pengganti)
        else -> j.jamMulai
    }
    val defaultJamSelesai = when {
        existing != null -> existing.jamSelesaiAktual
        pengganti != null -> PengecualianLogic.penggantiJamSelesai(j, pengganti)
        else -> j.jamSelesai
    }
    val draftPrefix = "presensi_form:$jadwalId:${presensiId ?: ketidakhadiranId ?: ""}:${tanggalArg ?: ""}:${sesiKeyArg ?: ""}"
    var jamMulai by rememberFormDraft(vm.formDrafts, "$draftPrefix:jamMulai") { defaultJamMulai }
    var jamSelesai by rememberFormDraft(vm.formDrafts, "$draftPrefix:jamSelesai") { defaultJamSelesai }
    var selectedStatus by rememberFormDraft(vm.formDrafts, "$draftPrefix:status") {
        when {
            existing != null -> AttendanceLogic.HADIR
            existingAbsen != null -> existingAbsen.status
            else -> AttendanceLogic.HADIR
        }
    }
    var catatan by rememberFormDraft(vm.formDrafts, "$draftPrefix:catatan") {
        existing?.catatan ?: existingAbsen?.catatan ?: ""
    }
    var confirmDelete by remember { mutableStateOf(false) }
    var confirmDeleteAbsen by remember { mutableStateOf(false) }
    val jamValid = jamMulai.isNotBlank() && jamSelesai.isNotBlank() && ScheduleLogic.validTimeRange(jamMulai, jamSelesai)
    val modeTidakHadir = selectedStatus != AttendanceLogic.HADIR

    ScreenColumn {
        Text(
            "Kehadiran",
            style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold
        )
        if (pengganti != null) {
            InfoNote(
                "Sesi pengganti dari ${Formats.tanggalIndonesiaPanjang(pengganti.tanggal)}",
                tone = InfoTone.Info
            )
            Spacer(Modifier.height(4.dp))
        }
        SectionCard("Data Sesi (diambil otomatis dari Jadwal)") {
            LabelValue("Tanggal sesi", Formats.tanggalIndonesiaPanjang(tanggal))
            LabelValue("Murid", existing?.let { vm.muridName(it.muridId) } ?: existingAbsen?.let { vm.muridName(it.muridId) } ?: (m?.nama ?: "-"))
            LabelValue("Mata pelajaran", vm.mapelName(existing?.mapelId ?: j.mapelId))
            val tutorEfektif = existing?.tutorId ?: if (pengganti != null) PengecualianLogic.effectivePenggantiTutor(j, pengganti) else j.tutorId
            val tarifEfektif = existing?.tarifMurid ?: if (pengganti != null) PengecualianLogic.effectivePenggantiTarif(j, pengganti) else j.tarifMurid
            val honorEfektif = existing?.honorTutor ?: if (pengganti != null) PengecualianLogic.effectivePenggantiHonor(j, pengganti) else j.honorTutor
            LabelValue("Tutor", vm.tutorName(tutorEfektif), valueColor = if (tutorEfektif == null) MaterialTheme.colorScheme.error else Color.Unspecified)
            LabelValue("Tarif murid", Formats.rupiah(tarifEfektif))
            LabelValue("Honor tutor", Formats.rupiah(honorEfektif))
            if (pengganti != null && !pengganti.penggantiLokasi.isNullOrBlank()) {
                LabelValue("Lokasi", pengganti.penggantiLokasi)
            }
            if (existing == null && existingAbsen == null) {
                Spacer(Modifier.height(6.dp))
                InfoNote(
                    "Data sesi diambil otomatis saat presensi disimpan dan tidak dapat diubah lewat form koreksi.",
                    tone = InfoTone.Neutral
                )
            }
        }
        if (blockedMessage != null) {
            AlertBanner(text = blockedMessage, tone = InfoTone.Error)
        }
        Text("Status kehadiran", style = MaterialTheme.typography.labelMedium)
        if (locked) {
            ChipRow(
                AttendanceLogic.PILIHAN_STATUS.map { it to it },
                selectedStatus,
                { /* terkunci oleh tagihan/honor */ }
            )
        } else {
            ChipRow(
                AttendanceLogic.PILIHAN_STATUS.map { it to it },
                selectedStatus,
                { selectedStatus = it }
            )
        }
        Text("Alpa = tidak hadir tanpa keterangan.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(4.dp))
        if (locked) {
            AlertBanner(
                text = "Presensi ini sudah dipakai di tagihan atau pembayaran honor, jadi tidak bisa diubah. Jika ada yang salah, gunakan pembayaran koreksi (tagihan) atau koreksi honor. Lalu catat penjelasan di luar aplikasi.",
                tone = InfoTone.Warning
            )
        }
        if (modeTidakHadir) {
            InfoNote("Tidak ditagih dan tidak dihitung honor.", tone = InfoTone.Neutral)
            Spacer(Modifier.height(4.dp))
            AppTextField("Catatan (opsional)", catatan, { catatan = it }, singleLine = false, enabled = !locked && blockedMessage == null)
            Spacer(Modifier.height(8.dp))
            if (locked || blockedMessage != null) {
                Text(if (locked) "Data ini tidak bisa diubah." else "Tombol Simpan nonaktif karena sesi ini belum bisa diisi.", style = MaterialTheme.typography.bodySmall)
            } else {
                Button(onClick = {
                    vm.saveKehadiran(
                        jadwalId = jadwalId,
                        tanggal = tanggal,
                        sesiKey = effectiveSesiKey,
                        status = selectedStatus,
                        catatan = catatan,
                        presensiId = existing?.id,
                        ketidakhadiranId = existingAbsen?.id
                    ) {
                        vm.formDrafts.clearPrefix("$draftPrefix:")
                        nav.popBackStack()
                    }
                }, enabled = AttendanceLogic.validPilihanStatus(selectedStatus), modifier = Modifier.fillMaxWidth()) {
                    Text(if (isEditAny) "Simpan Perubahan" else "Simpan Kehadiran")
                }
                if (existing != null) {
                    Spacer(Modifier.height(4.dp))
                    DangerOutlinedButton(text = "Hapus Presensi", onClick = { confirmDelete = true }, modifier = Modifier.fillMaxWidth())
                }
                if (existingAbsen != null) {
                    Spacer(Modifier.height(4.dp))
                    DangerOutlinedButton(text = "Hapus Catatan Kehadiran", onClick = { confirmDeleteAbsen = true }, modifier = Modifier.fillMaxWidth())
                }
            }
        } else {
            TimeField("Jam mulai aktual", jamMulai, { jamMulai = it }, enabled = !locked && blockedMessage == null)
            TimeField("Jam selesai aktual", jamSelesai, { jamSelesai = it }, enabled = !locked && blockedMessage == null,
                error = if (jamMulai.isNotBlank() && jamSelesai.isNotBlank() && !ScheduleLogic.validTimeRange(jamMulai, jamSelesai)) "Harus setelah jam mulai" else null)
            AppTextField("Catatan", catatan, { catatan = it }, singleLine = false, enabled = !locked && blockedMessage == null)
            Spacer(Modifier.height(8.dp))
            if (locked || blockedMessage != null) {
                Text(if (locked) "Data ini tidak bisa diubah." else "Tombol Simpan nonaktif karena sesi ini belum bisa diisi.", style = MaterialTheme.typography.bodySmall)
            } else {
                Button(onClick = {
                    vm.saveKehadiran(
                        jadwalId = jadwalId,
                        tanggal = tanggal,
                        sesiKey = effectiveSesiKey,
                        status = AttendanceLogic.HADIR,
                        jamMulai = jamMulai.trim(),
                        jamSelesai = jamSelesai.trim(),
                        catatan = catatan,
                        presensiId = existing?.id,
                        ketidakhadiranId = existingAbsen?.id
                    ) {
                        vm.formDrafts.clearPrefix("$draftPrefix:")
                        nav.popBackStack()
                    }
                }, enabled = jamValid, modifier = Modifier.fillMaxWidth()) { Text(if (isEditAny) "Simpan Perubahan" else "Simpan Kehadiran") }
                if (existing != null) {
                    Spacer(Modifier.height(4.dp))
                    DangerOutlinedButton(text = "Hapus Presensi", onClick = { confirmDelete = true }, modifier = Modifier.fillMaxWidth())
                }
                if (existingAbsen != null) {
                    Spacer(Modifier.height(4.dp))
                    DangerOutlinedButton(text = "Hapus Catatan Kehadiran", onClick = { confirmDeleteAbsen = true }, modifier = Modifier.fillMaxWidth())
                }
            }
        }
        Spacer(Modifier.height(16.dp))
    }

    if (confirmDelete && existing != null) {
        ConfirmDialog(
            title = "Hapus presensi?",
            text = "Ini untuk memperbaiki salah input, bukan membatalkan sesi. Data presensi dihapus dan sesi itu tampil lagi sebagai belum diisi. Jika data dari jadwal yang salah, perbaiki jadwal lalu isi ulang.",
            confirmLabel = "Hapus",
            onConfirm = {
                vm.formDrafts.clearPrefix("$draftPrefix:")
                vm.deletePresensi(existing.id) { nav.popBackStack() }
            },
            onDismiss = { confirmDelete = false },
            destructive = true
        )
    }
    if (confirmDeleteAbsen && existingAbsen != null) {
        ConfirmDialog(
            title = "Hapus catatan kehadiran?",
            text = "Catatan ${existingAbsen.status} akan dihapus. Sesi ini kembali bisa diisi kehadirannya.",
            confirmLabel = "Hapus",
            onConfirm = {
                vm.formDrafts.clearPrefix("$draftPrefix:")
                vm.deleteKetidakhadiran(existingAbsen.id) { nav.popBackStack() }
            },
            onDismiss = { confirmDeleteAbsen = false },
            destructive = true
        )
    }
}

/** Label pilihan murid: "Nama (SD Kelas 4)". Bagian yang datanya kosong tidak ditampilkan; jika jenjang dan kelas kosong, cukup nama. */
private fun muridDisplayLabel(nama: String, jenjang: String, kelas: String): String {
    val jk = jenjangKelasLabel(jenjang, kelas)
    return if (jk.isEmpty()) nama else "$nama ($jk)"
}
