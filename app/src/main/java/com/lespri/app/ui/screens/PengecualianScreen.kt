package com.lespri.app.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import com.lespri.app.domain.Formats
import com.lespri.app.domain.PengecualianLogic
import com.lespri.app.domain.ScheduleLogic
import com.lespri.app.domain.TutorOption
import com.lespri.app.ui.AlertBanner
import com.lespri.app.ui.AppTextField
import com.lespri.app.ui.AppViewModel
import com.lespri.app.ui.ConfirmDialog
import com.lespri.app.ui.DateField
import com.lespri.app.ui.DangerOutlinedButton
import com.lespri.app.ui.DropdownField
import com.lespri.app.ui.EmptyNotice
import com.lespri.app.ui.InfoNote
import com.lespri.app.ui.InfoTone
import com.lespri.app.ui.LabelValue
import com.lespri.app.ui.segmentedErrorText
import com.lespri.app.ui.rememberFormDraft
import com.lespri.app.ui.ScreenColumn
import com.lespri.app.ui.SectionCard
import com.lespri.app.ui.TimeField
import com.lespri.app.ui.TutorPickerDialog
import com.lespri.app.ui.addOneHour
import java.time.LocalDate

@Composable
fun PengecualianFormScreen(
    vm: AppViewModel,
    nav: NavHostController,
    jadwalId: String,
    tanggalArg: String?,
    id: String?
) {
    val jadwal by vm.jadwal.collectAsStateWithLifecycle()
    val murid by vm.murid.collectAsStateWithLifecycle()
    val tutor by vm.tutor.collectAsStateWithLifecycle()
    val pengecualian by vm.pengecualian.collectAsStateWithLifecycle()
    val presensi by vm.presensi.collectAsStateWithLifecycle()
    val ketidakhadiran by vm.ketidakhadiran.collectAsStateWithLifecycle()
    val detailTagihan = vm.detailTagihan.collectAsStateWithLifecycle()
    val detailHonor = vm.detailPembayaranHonor.collectAsStateWithLifecycle()

    val j = jadwal.find { it.id == jadwalId }
    if (j == null) {
        EmptyNotice("Jadwal tidak ditemukan.")
        return
    }
    val existing = pengecualian.find { it.id == id }
    val m = murid.find { it.id == j.muridId }

    val draftPrefix = "pengecualian_form:$jadwalId:${id ?: "new"}:${tanggalArg ?: ""}"
    var tanggal by rememberFormDraft(vm.formDrafts, "$draftPrefix:tanggal") { existing?.tanggal ?: "" }
    var tanggalDiubahPengguna by rememberFormDraft(vm.formDrafts, "$draftPrefix:tanggalDiubahPengguna") { false }
    var tidakAdaTanggalTersedia by rememberFormDraft(vm.formDrafts, "$draftPrefix:tidakAdaTanggalTersedia") { false }

    LaunchedEffect(
        id, j, pengecualian, presensi, ketidakhadiran, tanggalArg, tanggalDiubahPengguna
    ) {
        if (existing != null) {
            tanggal = existing.tanggal
            tidakAdaTanggalTersedia = false
            return@LaunchedEffect
        }
        if (tanggalDiubahPengguna) return@LaunchedEffect
        val argDate = PengecualianLogic.parseDate(tanggalArg)
        if (argDate != null && PengecualianLogic.tanggalSesiBisaDiproses(j, argDate, pengecualian, presensi, ketidakhadiran)) {
            tanggal = argDate.toString()
            tidakAdaTanggalTersedia = false
        } else {
            val nearest = PengecualianLogic.tanggalSesiTerdekatYangBisaDiproses(
                j, pengecualian, presensi, ketidakhadiran, LocalDate.now()
            )
            tanggal = nearest?.toString().orEmpty()
            tidakAdaTanggalTersedia = nearest == null
        }
    }
    var jenis by rememberFormDraft(vm.formDrafts, "$draftPrefix:jenis") { existing?.jenis ?: PengecualianLogic.LIBUR }
    var penggantiTanggal by rememberFormDraft(vm.formDrafts, "$draftPrefix:penggantiTanggal") { existing?.penggantiTanggal.orEmpty() }
    var penggantiJamMulai by rememberFormDraft(vm.formDrafts, "$draftPrefix:penggantiJamMulai") { existing?.penggantiJamMulai ?: j.jamMulai }
    var penggantiJamSelesai by rememberFormDraft(vm.formDrafts, "$draftPrefix:penggantiJamSelesai") { existing?.penggantiJamSelesai ?: j.jamSelesai }
    var jamSelesaiManual by rememberFormDraft(vm.formDrafts, "$draftPrefix:jamSelesaiManual") { existing?.penggantiJamSelesai != null }
    var penggantiTutorId by rememberFormDraft(vm.formDrafts, "$draftPrefix:penggantiTutorId") { existing?.penggantiTutorId.orEmpty() }
    var penggantiTarif by rememberFormDraft(vm.formDrafts, "$draftPrefix:penggantiTarif") { existing?.penggantiTarif?.toString().orEmpty() }
    var penggantiHonor by rememberFormDraft(vm.formDrafts, "$draftPrefix:penggantiHonor") { existing?.penggantiHonor?.toString().orEmpty() }
    var penggantiLokasi by rememberFormDraft(vm.formDrafts, "$draftPrefix:penggantiLokasi") { existing?.penggantiLokasi.orEmpty() }
    var catatan by rememberFormDraft(vm.formDrafts, "$draftPrefix:catatan") { existing?.catatan.orEmpty() }
    var submitting by remember(id) { mutableStateOf(false) }
    var showDeleteConfirm by remember { mutableStateOf(false) }
    var showTutorPicker by remember { mutableStateOf(false) }
    var tutorOptions by remember { mutableStateOf<List<TutorOption>>(emptyList()) }
    var memuatTutorOptions by remember { mutableStateOf(false) }

    val penggantiWaktuValid = PengecualianLogic.parseDate(penggantiTanggal) != null &&
        ScheduleLogic.validTimeRange(penggantiJamMulai, penggantiJamSelesai)

    LaunchedEffect(
        jenis, jadwalId, penggantiTanggal, penggantiJamMulai, penggantiJamSelesai, id, tutor
    ) {
        if (jenis != PengecualianLogic.PINDAH || !penggantiWaktuValid) {
            tutorOptions = emptyList()
            memuatTutorOptions = false
            return@LaunchedEffect
        }
        val reqTgl = penggantiTanggal
        val reqMulai = penggantiJamMulai
        val reqSelesai = penggantiJamSelesai
        memuatTutorOptions = true
        vm.getTutorOptionsForPengganti(jadwalId, reqTgl, reqMulai, reqSelesai, existing?.id) { options ->
            if (penggantiTanggal == reqTgl && penggantiJamMulai == reqMulai && penggantiJamSelesai == reqSelesai) {
                tutorOptions = options
                memuatTutorOptions = false
            }
        }
    }

    val defaultTutorOpt = j.tutorId?.let { defId -> tutorOptions.firstOrNull { it.tutorId == defId } }
    val ikutJadwalLayak = j.tutorId == null || !penggantiWaktuValid || memuatTutorOptions || (defaultTutorOpt?.tersedia ?: true)
    val ikutJadwalAlasan = if (j.tutorId != null && penggantiWaktuValid && !memuatTutorOptions) {
        defaultTutorOpt?.alasan.orEmpty()
    } else ""
    val selectedTutorOpt = if (penggantiTutorId.isNotBlank()) tutorOptions.firstOrNull { it.tutorId == penggantiTutorId } else null
    val pilihanTutorLayak = when {
        jenis != PengecualianLogic.PINDAH -> true
        !penggantiWaktuValid || memuatTutorOptions -> true
        penggantiTutorId.isBlank() -> ikutJadwalLayak
        else -> selectedTutorOpt?.tersedia ?: false
    }
    val pilihanTutorAlasan = when {
        jenis != PengecualianLogic.PINDAH || !penggantiWaktuValid || memuatTutorOptions -> ""
        penggantiTutorId.isBlank() -> ikutJadwalAlasan
        else -> selectedTutorOpt?.alasan ?: "Tutor tidak ditemukan atau tidak memenuhi syarat"
    }

    // Kunci edit/hapus karena sudah ada Presensi (tanggal asal atau sesi pengganti).
    val originPresensi = existing != null && presensi.any { it.jadwalId == jadwalId && it.tanggal == existing.tanggal }
    val penggantiPresensi = if (existing == null) null else presensi.firstOrNull { it.sesiKey == existing.id }
    val penggantiTerkunci = penggantiPresensi != null &&
        (detailTagihan.value.any { it.presensiId == penggantiPresensi.id } || detailHonor.value.any { it.presensiId == penggantiPresensi.id })
    val lockMessage: String? = when {
        penggantiTerkunci -> "Pengaturan sesi ini tidak bisa diubah atau dihapus karena sesi pengganti sudah ditagihkan atau sudah dibayar honor-nya."
        originPresensi || penggantiPresensi != null -> "Pengaturan sesi ini tidak bisa diubah atau dihapus karena sesi sudah dicatat Hadir. Hapus catatan kehadiran dulu bila ingin mengubahnya."
        else -> null
    }
    val locked = lockMessage != null

    ScreenColumn {
        Text(
            if (existing == null) "Pengaturan Sesi" else "Ubah Pengaturan Sesi",
            style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold
        )
        SectionCard("Jadwal") {
            LabelValue("Jadwal", "${Formats.namaHari(j.hari)} ${Formats.jam(j.jamMulai)}–${Formats.jam(j.jamSelesai)}")
            LabelValue("Murid", m?.nama ?: "-")
            LabelValue("Mata pelajaran", vm.mapelName(j.mapelId))
            LabelValue("Tutor", vm.tutorName(j.tutorId), valueColor = if (j.tutorId == null) MaterialTheme.colorScheme.error else Color.Unspecified)
        }
        if (existing == null && j.status != "Aktif") {
            AlertBanner("Jadwal ini nonaktif. Aktifkan jadwal dulu untuk mengatur libur, batal, atau pindah.", tone = InfoTone.Warning)
        }
        if (lockMessage != null) {
            AlertBanner(lockMessage, tone = InfoTone.Warning)
        }

        if (existing == null) {
            DateField("Tanggal sesi *", tanggal, { tanggal = it; tanggalDiubahPengguna = true; tidakAdaTanggalTersedia = false })
            if (tidakAdaTanggalTersedia) {
                InfoNote("Belum ada tanggal sesi yang bisa diatur dalam 2 tahun ke depan. Pilih tanggal secara manual.", tone = InfoTone.Neutral)
            }
        } else {
            LabelValue("Tanggal sesi", Formats.tanggalIndonesiaPanjang(existing.tanggal))
        }
        Text("Jenis *", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            for ((key, label) in listOf(
                PengecualianLogic.LIBUR to "Libur",
                PengecualianLogic.BATAL to "Batal",
                PengecualianLogic.PINDAH to "Pindah"
            )) {
                FilterChip(selected = jenis == key, onClick = { jenis = key }, label = { Text(label) })
            }
        }
        Text(
            when (jenis) {
                PengecualianLogic.LIBUR -> "Sesi di tanggal ini libur dan tidak diganti."
                PengecualianLogic.BATAL -> "Sesi di tanggal ini dibatalkan (mis. murid berhalangan) dan tidak diganti."
                else -> "Pindah = sesi tanggal asal dibatalkan lalu diganti satu sesi pengganti di tanggal/jam lain."
            },
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        if (jenis == PengecualianLogic.PINDAH) {
            DateField("Tanggal pengganti *", penggantiTanggal, { penggantiTanggal = it })
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                TimeField("Jam mulai pengganti", penggantiJamMulai, { newStart ->
                    penggantiJamMulai = newStart
                    if (!jamSelesaiManual) addOneHour(newStart)?.let { penggantiJamSelesai = it }
                }, required = true, modifier = Modifier.weight(1f))
                TimeField("Jam selesai pengganti", penggantiJamSelesai, { penggantiJamSelesai = it; jamSelesaiManual = true }, required = true, modifier = Modifier.weight(1f))
            }
            Text(
                "Murid dan mapel mengikuti jadwal. Tanggal pengganti boleh di hari yang sama dengan jadwal rutin selama jamnya tidak bentrok.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(6.dp))
            Text("Pengaturan Sesi Pengganti (opsional)", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
            val tutorButtonText = if (penggantiTutorId.isBlank()) {
                segmentedErrorText(
                    "Tutor pengganti: Ikut jadwal (" to false,
                    vm.tutorName(j.tutorId) to (j.tutorId == null),
                    ")" to false
                )
            } else {
                segmentedErrorText("Tutor pengganti: ${vm.tutorName(penggantiTutorId)}" to false)
            }
            OutlinedButton(onClick = { showTutorPicker = true }, modifier = Modifier.fillMaxWidth()) {
                Text(tutorButtonText)
            }
            if (!penggantiWaktuValid) {
                Text(
                    "Isi tanggal dan jam pengganti yang valid dulu untuk melihat kelayakan tutor.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else if (!pilihanTutorLayak && pilihanTutorAlasan.isNotBlank()) {
                Text(
                    "Tutor terpilih tidak layak: $pilihanTutorAlasan. Pilih tutor lain yang memenuhi syarat.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error
                )
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                AppTextField(
                    "Tarif murid pengganti", penggantiTarif, { penggantiTarif = it.filter { c -> c.isDigit() } },
                    numeric = true, modifier = Modifier.weight(1f),
                    supportingText = if (penggantiTarif.isBlank()) "Kosong = ikut jadwal (${Formats.rupiah(j.tarifMurid)})" else Formats.parseRupiah(penggantiTarif)?.let { Formats.rupiah(it) }
                )
                AppTextField(
                    "Honor tutor pengganti", penggantiHonor, { penggantiHonor = it.filter { c -> c.isDigit() } },
                    numeric = true, modifier = Modifier.weight(1f),
                    supportingText = if (penggantiHonor.isBlank()) "Kosong = ikut jadwal (${Formats.rupiah(j.honorTutor)})" else Formats.parseRupiah(penggantiHonor)?.let { Formats.rupiah(it) }
                )
            }
            AppTextField("Lokasi pengganti", penggantiLokasi, { penggantiLokasi = it })
            InfoNote(
                "Isian yang dikosongkan mengikuti jadwal. Jika tutor pengganti diisi, sistem mengecek kompetensi, ketersediaan, dan bentrok jadwalnya. Tutor yang tidak cocok tidak bisa dipilih.",
                tone = InfoTone.Neutral
            )
        }
        AppTextField("Catatan (opsional)", catatan, { catatan = it }, singleLine = false)

        Spacer(Modifier.height(10.dp))
        Button(
            onClick = {
                val t = if (penggantiTarif.isBlank()) null else Formats.parseRupiah(penggantiTarif)
                val h = if (penggantiHonor.isBlank()) null else Formats.parseRupiah(penggantiHonor)
                if (penggantiTarif.isNotBlank() && t == null) { vm.showSnack("Tarif pengganti harus berupa angka rupiah."); return@Button }
                if (penggantiHonor.isNotBlank() && h == null) { vm.showSnack("Honor pengganti harus berupa angka rupiah."); return@Button }
                submitting = true
                vm.savePengecualian(
                    id = existing?.id,
                    jadwalId = jadwalId,
                    tanggal = existing?.tanggal ?: tanggal,
                    jenis = jenis,
                    penggantiTanggal = if (jenis == PengecualianLogic.PINDAH) penggantiTanggal else null,
                    penggantiJamMulai = if (jenis == PengecualianLogic.PINDAH) penggantiJamMulai else null,
                    penggantiJamSelesai = if (jenis == PengecualianLogic.PINDAH) penggantiJamSelesai else null,
                    penggantiTutorId = if (jenis == PengecualianLogic.PINDAH) penggantiTutorId.ifBlank { null } else null,
                    penggantiTarif = if (jenis == PengecualianLogic.PINDAH) t else null,
                    penggantiHonor = if (jenis == PengecualianLogic.PINDAH) h else null,
                    penggantiLokasi = if (jenis == PengecualianLogic.PINDAH) penggantiLokasi.ifBlank { null } else null,
                    catatan = catatan
                ) { saved ->
                    submitting = false
                    if (saved != null) {
                        vm.formDrafts.clearPrefix("$draftPrefix:")
                        nav.popBackStack()
                    }
                }
            },
            enabled = !submitting && !locked && !(existing == null && j.status != "Aktif") && pilihanTutorLayak,
            modifier = Modifier.fillMaxWidth()
        ) { Text(if (submitting) "Menyimpan..." else "Simpan") }

        if (existing != null) {
            Spacer(Modifier.height(6.dp))
            DangerOutlinedButton(
                text = "Hapus Pengaturan Sesi",
                onClick = { showDeleteConfirm = true },
                enabled = !locked,
                modifier = Modifier.fillMaxWidth()
            )
        }
        Spacer(Modifier.height(16.dp))
    }

    if (showTutorPicker) {
        TutorPickerDialog(
            title = "Pilih Tutor Pengganti",
            options = tutorOptions,
            selectedTutorId = penggantiTutorId,
            emptyHint = if (penggantiWaktuValid) "Belum ada data tutor." else "Isi tanggal dan jam pengganti yang benar dulu untuk melihat kelayakan tutor.",
            topOptionLabel = "Ikut jadwal (${vm.tutorName(j.tutorId)})",
            topOptionAnnotated = segmentedErrorText(
                "Ikut jadwal (" to false,
                vm.tutorName(j.tutorId) to (j.tutorId == null),
                ")" to false
            ),
            topOptionEnabled = ikutJadwalLayak,
            topOptionReason = ikutJadwalAlasan,
            onSelect = { penggantiTutorId = it },
            onDismiss = { showTutorPicker = false }
        )
    }

    if (showDeleteConfirm && existing != null) {
        val teks = if (existing.jenis == PengecualianLogic.PINDAH) {
            "Sesi rutin tanggal ${Formats.tanggalIndonesia(existing.tanggal)} akan aktif lagi dan sesi pengganti tanggal ${Formats.tanggalIndonesia(existing.penggantiTanggal.orEmpty())} dihapus. Pengingat akan disesuaikan."
        } else {
            "Sesi rutin tanggal ${Formats.tanggalIndonesia(existing.tanggal)} akan aktif lagi bila jadwalnya belum lewat. Pengingat akan disesuaikan."
        }
        ConfirmDialog(
            title = "Hapus pengaturan sesi ini?",
            text = teks,
            confirmLabel = "Hapus",
            onConfirm = {
                vm.formDrafts.clearPrefix("$draftPrefix:")
                vm.deletePengecualian(existing.id) { nav.popBackStack() }
            },
            onDismiss = { showDeleteConfirm = false },
            destructive = true
        )
    }
}

@Composable
fun LiburRentangScreen(vm: AppViewModel, nav: NavHostController) {
    val jadwal by vm.jadwal.collectAsStateWithLifecycle()
    val murid by vm.murid.collectAsStateWithLifecycle()
    val tutor by vm.tutor.collectAsStateWithLifecycle()
    val presensi by vm.presensi.collectAsStateWithLifecycle()
    val pengecualian by vm.pengecualian.collectAsStateWithLifecycle()

    val draftPrefix = "libur_rentang"
    var mulai by rememberFormDraft(vm.formDrafts, "$draftPrefix:mulai") { "" }
    var selesai by rememberFormDraft(vm.formDrafts, "$draftPrefix:selesai") { "" }
    var cakupan by rememberFormDraft(vm.formDrafts, "$draftPrefix:cakupan") { "Semua" }
    var selectedIds by rememberFormDraft(vm.formDrafts, "$draftPrefix:selectedIds") { setOf<String>() }
    var filterTutor by rememberFormDraft(vm.formDrafts, "$draftPrefix:filterTutor") { "Semua" }
    var catatan by rememberFormDraft(vm.formDrafts, "$draftPrefix:catatan") { "" }
    var submitting by remember { mutableStateOf(false) }

    val activeJadwal = jadwal.filter { it.status == "Aktif" && it.deletedAt == null }
        .sortedWith(compareBy({ it.hari }, { it.jamMulai }))
    val checkedIds = if (cakupan == "Semua") activeJadwal.map { it.id }.toSet() else selectedIds
    val targetJadwal = activeJadwal.filter { it.id in checkedIds }

    val mulaiDate = PengecualianLogic.parseDate(mulai)
    val selesaiDate = PengecualianLogic.parseDate(selesai)
    var previewDibuat = 0
    var previewDilewati = 0
    if (mulaiDate != null && selesaiDate != null && !selesaiDate.isBefore(mulaiDate)) {
        for (j in targetJadwal) {
            for (d in PengecualianLogic.occurrenceDatesInRange(j, mulaiDate, selesaiDate)) {
                val iso = d.toString()
                val ada = presensi.any { it.jadwalId == j.id && it.tanggal == iso } ||
                    pengecualian.any { it.jadwalId == j.id && it.tanggal == iso }
                if (ada) previewDilewati++ else previewDibuat++
            }
        }
    }

    ScreenColumn {
        Text("Libur Beberapa Tanggal", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        DateField("Tanggal Mulai *", mulai, { mulai = it })
        DateField("Tanggal Selesai *", selesai, { selesai = it })
        Text("Pilih rentang maksimal 90 hari.", style = MaterialTheme.typography.bodySmall)

        Spacer(Modifier.height(6.dp))
        Text("Berlaku untuk *", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            FilterChip(selected = cakupan == "Semua", onClick = { cakupan = "Semua" }, label = { Text("Semua jadwal aktif") })
            FilterChip(selected = cakupan == "Sebagian", onClick = { cakupan = "Sebagian" }, label = { Text("Pilih jadwal tertentu") })
        }

        if (cakupan == "Sebagian") {
            val tutorOptions = listOf("Semua" to "Semua") + tutor.map { it.id to it.nama }
            DropdownField("Pilih tutor", tutorOptions, filterTutor, { filterTutor = it })
            OutlinedButton(
                onClick = {
                    val ids = activeJadwal.filter { filterTutor == "Semua" || it.tutorId == filterTutor }.map { it.id }
                    selectedIds = selectedIds + ids
                },
                modifier = Modifier.fillMaxWidth()
            ) { Text("Pilih semua jadwal tutor ini") }
            for (j in activeJadwal.filter { filterTutor == "Semua" || it.tutorId == filterTutor }) {
                val m = murid.find { it.id == j.muridId }
                val checked = j.id in selectedIds
                Row(
                    Modifier.fillMaxWidth().clickable { selectedIds = if (checked) selectedIds - j.id else selectedIds + j.id },
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(checked = checked, onCheckedChange = { selectedIds = if (it) selectedIds + j.id else selectedIds - j.id })
                    Column(Modifier.weight(1f)) {
                        Text("${Formats.namaHari(j.hari)} ${Formats.jam(j.jamMulai)}–${Formats.jam(j.jamSelesai)} · ${m?.nama ?: "-"}", style = MaterialTheme.typography.bodyMedium)
                        Text(
                            segmentedErrorText(
                                "${vm.mapelName(j.mapelId)} · Tutor: " to false,
                                vm.tutorName(j.tutorId) to (j.tutorId == null)
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
            Text("Pilihan tutor hanya menyaring daftar. Yang disimpan tetap jadwal yang dicentang.", style = MaterialTheme.typography.bodySmall)
        }

        Spacer(Modifier.height(6.dp))
        AppTextField("Catatan (opsional)", catatan, { catatan = it }, singleLine = false)

        if (mulaiDate != null && selesaiDate != null && !selesaiDate.isBefore(mulaiDate)) {
            InfoNote(
                "Pratinjau: $previewDibuat pertemuan akan diliburkan. $previewDilewati tanggal dilewati karena sudah ada catatan kehadiran atau pengaturan sesi.",
                tone = InfoTone.Info
            )
        }

        Spacer(Modifier.height(10.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            TextButton(onClick = {
                vm.formDrafts.clearPrefix("$draftPrefix:")
                nav.popBackStack()
            }, modifier = Modifier.weight(1f)) { Text("Batal") }
            Button(
                onClick = {
                    submitting = true
                    vm.savePengecualianBatch(targetJadwal.map { it.id }, mulai, selesai, catatan) { ok ->
                        submitting = false
                        if (ok) {
                            vm.formDrafts.clearPrefix("$draftPrefix:")
                            nav.popBackStack()
                        }
                    }
                },
                enabled = !submitting,
                modifier = Modifier.weight(1f)
            ) { Text(if (submitting) "Menyimpan..." else "Simpan") }
        }
        Text(
            "Semua pertemuan pada rentang ini akan ditandai Libur sekaligus.",
            style = MaterialTheme.typography.bodySmall
        )
        Spacer(Modifier.height(16.dp))
    }
}
