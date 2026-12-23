package com.lespri.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import com.lespri.app.domain.Formats
import com.lespri.app.domain.JadwalInput
import com.lespri.app.domain.JadwalValidation
import com.lespri.app.domain.ScheduleLogic
import com.lespri.app.domain.TutorOption
import com.lespri.app.ui.AppTextField
import com.lespri.app.ui.AppViewModel
import com.lespri.app.ui.ChipRow
import com.lespri.app.ui.ConfirmDialog
import com.lespri.app.ui.DropdownField
import com.lespri.app.ui.EmptyNotice
import com.lespri.app.ui.LabelValue
import com.lespri.app.ui.RowItem
import com.lespri.app.ui.TimeField
import com.lespri.app.ui.addOneHour
import com.lespri.app.ui.jenjangKelasLabel
import com.lespri.app.ui.ScreenColumn
import com.lespri.app.ui.SectionCard
import java.time.LocalDate
import java.time.LocalDateTime

@Composable
fun JadwalScreen(vm: AppViewModel, nav: NavHostController) {
    val jadwal by vm.jadwal.collectAsStateWithLifecycle()
    val murid by vm.murid.collectAsStateWithLifecycle()
    val tutor by vm.tutor.collectAsStateWithLifecycle()
    val mapel by vm.mapel.collectAsStateWithLifecycle()
    val presensi by vm.presensi.collectAsStateWithLifecycle()
    val fromDash by vm.fromDashboard.collectAsStateWithLifecycle()
    val view by vm.jadwalView.collectAsState()
    val fHari by vm.jadwalFilterHari.collectAsState()
    val fTutor by vm.jadwalFilterTutor.collectAsState()
    val fMurid by vm.jadwalFilterMurid.collectAsState()
    val fMapel by vm.jadwalFilterMapel.collectAsState()
    val fStatus by vm.jadwalFilterStatus.collectAsState()
    val fTanpaTutor by vm.jadwalFilterTanpaTutor.collectAsState()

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
    val shown = when (view) {
        "Agenda" -> baseFiltered.filter { it.hari == today && it.status == "Aktif" }
        "Mingguan" -> baseFiltered.filter { it.status == "Aktif" }
        else -> baseFiltered
    }.sortedWith(compareBy({ it.hari }, { it.jamMulai }))

    ScreenColumn {
        if (fromDash == "jadwal") {
            SectionCard("Tujuan: Jadwal (Daftar)") {
                Text("Filter awal dari Dashboard: Status Aktif · Tutor Belum ada tutor.")
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedButton(onClick = {
                        vm.jadwalFilterStatus.value = "Semua"
                        vm.jadwalFilterTutor.value = "Semua"
                        vm.jadwalFilterTanpaTutor.value = false
                    }) { Text("Hapus filter") }
                    OutlinedButton(onClick = { vm.clearFromDashboard() }) { Text("Tutup tujuan") }
                }
            }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
            Text("Tampilan", style = MaterialTheme.typography.labelMedium)
            Button(onClick = { nav.navigate("jadwal_form") }, modifier = Modifier.weight(1f)) { Text("Tambah Jadwal") }
        }
        ChipRow(listOf("Agenda" to "Agenda", "Mingguan" to "Mingguan", "Daftar" to "Daftar"), view, { vm.jadwalView.value = it })
        Text("Filter aktif: Hari $fHari · Tutor ${if (fTutor == "NONE") "Belum ada tutor" else if (fTutor == "Semua") "Semua" else vm.tutorName(fTutor)} · Status $fStatus", style = MaterialTheme.typography.bodySmall)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            val hariOptions = listOf("Semua" to "Semua") + (1..7).map { it.toString() to Formats.namaHari(it) }
            DropdownField("Hari", hariOptions, fHari, { vm.jadwalFilterHari.value = it }, modifier = Modifier.weight(1f))
            val statusOptions = listOf("Semua" to "Semua", "Aktif" to "Aktif", "Nonaktif" to "Nonaktif")
            DropdownField("Status", statusOptions, fStatus, { vm.jadwalFilterStatus.value = it }, modifier = Modifier.weight(1f))
        }
        val tutorOptions = listOf("Semua" to "Semua", "NONE" to "Belum ada tutor") + tutor.map { it.id to it.nama }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            DropdownField("Tutor", tutorOptions, fTutor, { id ->
                vm.jadwalFilterTutor.value = id
                vm.jadwalFilterTanpaTutor.value = false
            }, modifier = Modifier.weight(1f))
            val muridOptions = listOf("Semua" to "Semua") + murid.map { it.id to it.nama }
            DropdownField("Murid", muridOptions, fMurid, { vm.jadwalFilterMurid.value = it }, modifier = Modifier.weight(1f))
        }
        val mapelOptions = listOf("Semua" to "Semua") + mapel.map { it.id to it.nama }
        DropdownField("Mapel", mapelOptions, fMapel, { vm.jadwalFilterMapel.value = it })
        if (fTanpaTutor) Text("Filter tambahan: hanya jadwal tanpa tutor", style = MaterialTheme.typography.bodySmall)

        if (shown.isEmpty()) EmptyNotice(
            if (view == "Agenda") "Tidak ada jadwal aktif untuk hari ${Formats.namaHari(today)}." else "Tidak ada jadwal yang cocok."
        )
        for (j in shown) {
            val m = murid.find { it.id == j.muridId }
            val ended = ScheduleLogic.occurrenceEnded(j.hari, j.jamSelesai, LocalDate.now(), now)
            val hasPresensiHariIni = presensi.any { it.jadwalId == j.id && it.tanggal == LocalDate.now().toString() }
            RowItem(
                title = "${Formats.namaHari(j.hari)} ${Formats.jam(j.jamMulai)}–${Formats.jam(j.jamSelesai)} · ${m?.nama ?: "-"}",
                subtitle = "${vm.mapelName(j.mapelId)} · Tutor: ${vm.tutorName(j.tutorId)} · ${j.status}",
                onClick = { nav.navigate("jadwal_detail/${j.id}") },
                trailing = {
                    if (fromDash == "jadwal" || (fTanpaTutor && j.status == "Aktif")) {
                        Button(onClick = { nav.navigate("jadwal_form?id=${j.id}") }) { Text("Atur Tutor") }
                    } else if (view == "Agenda" && j.status == "Aktif") {
                        Button(
                            onClick = { nav.navigate("presensi_form?jadwalId=${j.id}&tanggal=${LocalDate.now()}") },
                            enabled = ended && !hasPresensiHariIni
                        ) { Text(if (hasPresensiHariIni) "Sudah diisi" else if (ended) "Isi Presensi" else "Belum selesai", maxLines = 1) }
                    }
                }
            )
        }
        Spacer(Modifier.height(16.dp))
    }
}

@Composable
fun JadwalFormScreen(vm: AppViewModel, nav: NavHostController, id: String?, prefillMuridId: String?) {
    val jadwal by vm.jadwal.collectAsStateWithLifecycle()
    val murid by vm.murid.collectAsStateWithLifecycle()
    val mapel by vm.mapel.collectAsStateWithLifecycle()
    val existing = jadwal.find { it.id == id }

    var muridId by remember(id) { mutableStateOf(existing?.muridId ?: prefillMuridId ?: "") }
    var mapelId by remember(id) { mutableStateOf(existing?.mapelId ?: "") }
    var hari by remember(id) { mutableStateOf(existing?.hari?.toString() ?: "") }
    var jamMulai by remember(id) { mutableStateOf(existing?.jamMulai ?: "") }
    var jamSelesai by remember(id) { mutableStateOf(existing?.jamSelesai ?: "") }
    var jamSelesaiManual by remember(id) { mutableStateOf(existing?.jamSelesai?.isNotBlank() ?: false) }
    var tarif by remember(id) { mutableStateOf(existing?.tarifMurid?.toString() ?: "") }
    var honor by remember(id) { mutableStateOf(existing?.honorTutor?.toString() ?: "") }
    var lokasi by remember(id) { mutableStateOf(existing?.lokasi ?: "") }
    var catatan by remember(id) { mutableStateOf(existing?.catatan ?: "") }
    var tutorId by remember(id) { mutableStateOf(existing?.tutorId ?: "") }
    var tutorNama by remember(id) { mutableStateOf(existing?.tutorId?.let { vm.tutorName(it) } ?: "Belum ada tutor") }
    var alasanPerubahan by remember(id) { mutableStateOf("") }
    var showTutorPicker by remember { mutableStateOf(false) }
    var tutorOptions by remember { mutableStateOf<List<TutorOption>>(emptyList()) }
    var conflictValidation by remember { mutableStateOf<JadwalValidation?>(null) }
    var overrideReason by remember { mutableStateOf("") }
    var quickAddMapel by remember { mutableStateOf(false) }
    var newMapelName by remember { mutableStateOf("") }
    var lokasiEdited by remember { mutableStateOf(existing?.lokasi?.isNotBlank() ?: false) }

    LaunchedEffect(hari, jamMulai, jamSelesai) {
        val h = hari.toIntOrNull()
        if (h != null && ScheduleLogic.validTimeRange(jamMulai, jamSelesai)) {
            vm.getTutorOptions(h, jamMulai, jamSelesai) { options ->
                tutorOptions = options
                if (tutorId.isNotBlank()) {
                    val opt = options.find { it.tutorId == tutorId }
                    if (opt != null && !opt.tersedia) {
                        // tetap ditandai, validasi saat simpan menolak
                    }
                }
            }
        } else tutorOptions = emptyList()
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

    fun submit(input: JadwalInput, override: String?) {
        vm.checkJadwal(input) { validation ->
            val blocking = validation.errors.filterNot { it.startsWith("Tutor tidak tersedia pada waktu jadwal") }
            if (blocking.isNotEmpty()) { vm.showSnack(blocking.first()); return@checkJadwal }
            if (validation.tutorUnavailable) {
                vm.showSnack("Tutor tidak tersedia pada waktu jadwal. Ubah waktu jadwal atau pilih tutor lain.")
                return@checkJadwal
            }
            if (validation.hasConflict && override.isNullOrBlank()) {
                conflictValidation = validation
                return@checkJadwal
            }
            vm.saveJadwal(input, override) { savedId ->
                conflictValidation = null
                if (savedId != null) {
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
        DropdownField("Murid", muridOptions, muridId, { newId ->
            muridId = newId
            val m = murid.find { it.id == newId }
            if (!lokasiEdited && m != null) lokasi = m.alamat
        }, required = true)
        val mapelOptions = listOf("" to "Pilih mata pelajaran") + mapel.map { it.id to it.nama }
        DropdownField("Mata pelajaran", mapelOptions, mapelId, { mapelId = it }, required = true)
        OutlinedButton(onClick = { quickAddMapel = !quickAddMapel }) { Text("Mapel tidak ada di daftar? Tambah") }
        if (quickAddMapel) {
            AppTextField("Nama mata pelajaran baru", newMapelName, { newMapelName = it }, required = true)
            Button(onClick = {
                vm.findOrCreateMapel(newMapelName) { newId ->
                    if (newId != null) { mapelId = newId; newMapelName = ""; quickAddMapel = false }
                }
            }) { Text("Simpan mapel") }
        }
        val hariOptions = listOf("" to "Pilih hari") + (1..7).map { it.toString() to Formats.namaHari(it) }
        DropdownField("Hari", hariOptions, hari, { hari = it }, required = true)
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
        Button(onClick = {
            val input = buildInput() ?: return@Button
            submit(input, null)
        }, modifier = Modifier.fillMaxWidth()) { Text("Simpan") }
        Spacer(Modifier.height(16.dp))
    }

    if (showTutorPicker) {
        AlertDialog(
            onDismissRequest = { showTutorPicker = false },
            title = { Text("Pilih Tutor") },
            text = {
                Column {
                    TextButton(onClick = { tutorId = ""; tutorNama = "Belum ada tutor"; showTutorPicker = false }) { Text("Belum ada tutor (kosongkan)") }
                    if (tutorOptions.isEmpty()) {
                        Text("Pilih hari dan jam yang valid terlebih dahulu untuk melihat ketersediaan tutor.", style = MaterialTheme.typography.bodySmall)
                    }
                    for (opt in tutorOptions) {
                        val selected = opt.tutorId == tutorId
                        TextButton(
                            onClick = {
                                tutorId = opt.tutorId; tutorNama = opt.nama; showTutorPicker = false
                            },
                            enabled = opt.tersedia
                        ) {
                            Text(opt.nama + (if (!opt.tersedia) " — ${opt.alasan}" else "") + (if (selected) " ✓" else ""))
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { showTutorPicker = false }) { Text("Tutup") } }
        )
    }

    conflictValidation?.let { validation ->
        AlertDialog(
            onDismissRequest = { conflictValidation = null },
            title = { Text("Jadwal Bentrok") },
            text = {
                Column {
                    Text("Jadwal bentrok dengan jadwal lain pada hari dan jam yang sama. Konflik dapat di-override dengan alasan tercatat untuk kondisi darurat.")
                    Spacer(Modifier.height(4.dp))
                    for (c in validation.conflicts) {
                        Text("- ${Formats.namaHari(c.hari)} ${Formats.jam(c.jamMulai)}–${Formats.jam(c.jamSelesai)} (murid ${vm.muridName(c.muridId)}, tutor ${vm.tutorName(c.tutorId)})", style = MaterialTheme.typography.bodySmall)
                    }
                    AppTextField("Alasan override konflik", overrideReason, { overrideReason = it }, required = true)
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (overrideReason.isBlank()) { vm.showSnack("Alasan override konflik wajib diisi."); return@Button }
                    val input = buildInput() ?: return@Button
                    submit(input, overrideReason)
                }) { Text("Simpan dengan override") }
            },
            dismissButton = { TextButton(onClick = { conflictValidation = null }) { Text("Batal") } }
        )
    }
}

@Composable
fun JadwalDetailScreen(vm: AppViewModel, nav: NavHostController, id: String) {
    val jadwal by vm.jadwal.collectAsStateWithLifecycle()
    val murid by vm.murid.collectAsStateWithLifecycle()
    val tutor by vm.tutor.collectAsStateWithLifecycle()
    val presensi by vm.presensi.collectAsStateWithLifecycle()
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
    val lastEnded = ScheduleLogic.lastEndedOccurrence(j.hari, j.jamSelesai, now)
    val presensiJadwal = presensi.filter { it.jadwalId == id }.sortedByDescending { it.tanggal }
    val hasPresensiLast = lastEnded != null && presensiJadwal.any { it.tanggal == lastEnded.toString() }
    val phone = t?.telepon?.let { Formats.normalizePhone(it) }
    val canFill = j.status == "Aktif" && lastEnded != null && !hasPresensiLast

    ScreenColumn {
        SectionCard("Detail Jadwal") {
            LabelValue("Hari", Formats.namaHari(j.hari))
            LabelValue("Jam", "${Formats.jam(j.jamMulai)}–${Formats.jam(j.jamSelesai)}")
            LabelValue("Murid", if (m == null) "-" else muridDisplayLabel(m.nama, vm.jenjangName(m.jenjangId), m.kelas))
            LabelValue("Mata pelajaran", vm.mapelName(j.mapelId))
            LabelValue("Tutor", vm.tutorName(j.tutorId))
            LabelValue("Tarif murid", Formats.rupiah(j.tarifMurid))
            LabelValue("Honor tutor", Formats.rupiah(j.honorTutor))
            LabelValue("Margin per pertemuan", Formats.rupiah(j.tarifMurid - j.honorTutor))
            LabelValue("Lokasi belajar", j.lokasi.ifBlank { m?.alamat ?: "" })
            LabelValue("Status", j.status)
            LabelValue("Catatan", j.catatan)
            LabelValue("Dibuat", Formats.tanggalIndonesia(j.createdAt))
        }

        if (j.status == "Aktif" && (j.tutorId == null || phone == null)) {
            Text("Pengingat WhatsApp tidak dijadwalkan: ${if (j.tutorId == null) "tutor belum diisi" else "nomor WhatsApp tutor tidak valid"}.",
                color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
        } else if (j.status == "Aktif") {
            val plans = ScheduleLogic.nextReminders(j.hari, j.jamMulai, j.jamSelesai, now)
            Text("Pengingat berikutnya: " + plans.joinToString("; ") { "${if (it.type == "rem30") "30 menit sebelum" else "saat selesai"} ${Formats.tanggalIndonesia(it.tanggal.toString())}" }, style = MaterialTheme.typography.bodySmall)
        }

        Spacer(Modifier.height(4.dp))
        Button(
            onClick = { if (lastEnded != null) nav.navigate("presensi_form?jadwalId=${j.id}&tanggal=$lastEnded") },
            enabled = canFill,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(when {
                j.status != "Aktif" -> "Isi presensi (jadwal nonaktif)"
                hasPresensiLast -> "Presensi ${Formats.tanggalIndonesia(lastEnded.toString())} sudah ada"
                lastEnded == null -> "Belum ada sesi berakhir"
                else -> "Isi Presensi ${Formats.tanggalIndonesia(lastEnded.toString())}"
            })
        }
        Spacer(Modifier.height(4.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Button(onClick = { nav.navigate("jadwal_form?id=${j.id}") }, modifier = Modifier.weight(1f)) { Text("Ubah") }
            OutlinedButton(onClick = { nav.navigate("jadwal_form?id=${j.id}") }, modifier = Modifier.weight(1f)) { Text("Ganti Tutor", maxLines = 1) }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            OutlinedButton(onClick = { confirmStatus = true }, modifier = Modifier.weight(1f)) { Text(if (j.status == "Aktif") "Nonaktifkan" else "Aktifkan") }
            OutlinedButton(onClick = { confirmDelete = true }, modifier = Modifier.weight(1f)) { Text("Hapus") }
        }

        SectionCard("Presensi dan Catatan Pertemuan") {
            if (presensiJadwal.isEmpty()) EmptyNotice("Belum ada presensi untuk jadwal ini.")
            for (p in presensiJadwal) {
                RowItem(
                    title = "${Formats.tanggalIndonesia(p.tanggal)} · ${Formats.jam(p.jamMulaiAktual)}–${Formats.jam(p.jamSelesaiAktual)}",
                    subtitle = "Tutor: ${vm.tutorName(p.tutorId)} · Tarif ${Formats.rupiah(p.tarifMurid)} · Honor ${Formats.rupiah(p.honorTutor)} · ${p.catatan.ifBlank { "Tanpa catatan" }}",
                    onClick = { nav.navigate("presensi_form?jadwalId=${j.id}&presensiId=${p.id}&tanggal=${p.tanggal}") }
                )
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
            text = "Jadwal tanpa presensi dihapus permanen. Jadwal berpresensi diarsipkan (soft delete). Seluruh pengingat dibatalkan.",
            confirmLabel = "Hapus",
            onConfirm = { vm.deleteJadwal(j.id) { nav.popBackStack() } },
            onDismiss = { confirmDelete = false }
        )
    }
}

@Composable
fun PresensiFormScreen(vm: AppViewModel, nav: NavHostController, jadwalId: String, presensiId: String?, tanggalArg: String?) {
    val jadwal by vm.jadwal.collectAsStateWithLifecycle()
    val murid by vm.murid.collectAsStateWithLifecycle()
    val presensi by vm.presensi.collectAsStateWithLifecycle()
    val j = jadwal.find { it.id == jadwalId }
    val existing = presensi.find { it.id == presensiId }
    val lockedState = androidx.compose.runtime.produceState(initialValue = false, existing?.id) {
        value = if (existing == null) false else vm.isPresensiLocked(existing.id)
    }
    val locked = lockedState.value
    if (j == null) {
        EmptyNotice("Jadwal tidak ditemukan.")
        return
    }
    val m = murid.find { it.id == j.muridId }
    val tanggal = existing?.tanggal ?: tanggalArg ?: ScheduleLogic.lastEndedOccurrence(j.hari, j.jamSelesai, LocalDateTime.now())?.toString().orEmpty()
    var jamMulai by remember { mutableStateOf(existing?.jamMulaiAktual ?: j.jamMulai) }
    var jamSelesai by remember { mutableStateOf(existing?.jamSelesaiAktual ?: j.jamSelesai) }
    var catatan by remember { mutableStateOf(existing?.catatan ?: "") }
    var confirmDelete by remember { mutableStateOf(false) }

    ScreenColumn {
        Text(if (existing == null) "Isi Presensi" else "Presensi", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        SectionCard("Snapshot Sesi (otomatis dari Jadwal)") {
            LabelValue("Tanggal sesi", Formats.tanggalIndonesiaPanjang(tanggal))
            LabelValue("Murid", existing?.let { vm.muridName(it.muridId) } ?: (m?.nama ?: "-"))
            LabelValue("Mata pelajaran", vm.mapelName(existing?.mapelId ?: j.mapelId))
            LabelValue("Tutor", vm.tutorName(existing?.tutorId ?: j.tutorId))
            LabelValue("Tarif murid", Formats.rupiah(existing?.tarifMurid ?: j.tarifMurid))
            LabelValue("Honor tutor", Formats.rupiah(existing?.honorTutor ?: j.honorTutor))
            if (existing == null) Text("Snapshot diambil otomatis saat presensi disimpan dan tidak dapat diubah lewat form koreksi.", style = MaterialTheme.typography.bodySmall)
        }
        if (locked) {
            Text("Presensi terkunci karena sudah masuk tagihan atau pembayaran honor. Koreksi sisi tagihan lewat pembayaran koreksi, koreksi sisi honor lewat pembayaran koreksi honor, lalu catat penjelasan di luar aplikasi.",
                color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
        }
        TimeField("Jam mulai aktual", jamMulai, { jamMulai = it }, enabled = !locked)
        TimeField("Jam selesai aktual", jamSelesai, { jamSelesai = it }, enabled = !locked,
            error = if (jamMulai.isNotBlank() && jamSelesai.isNotBlank() && !ScheduleLogic.validTimeRange(jamMulai, jamSelesai)) "Harus setelah jam mulai" else null)
        AppTextField("Catatan", catatan, { catatan = it }, singleLine = false)
        Spacer(Modifier.height(8.dp))
        if (locked) {
            Text("Data tidak dapat diubah.", style = MaterialTheme.typography.bodySmall)
        } else {
            Button(onClick = {
                vm.savePresensi(existing?.id, jadwalId, tanggal, jamMulai.trim(), jamSelesai.trim(), catatan) {
                    nav.popBackStack()
                }
            }, modifier = Modifier.fillMaxWidth()) { Text(if (existing == null) "Simpan Presensi" else "Simpan Perubahan") }
            if (existing != null) {
                Spacer(Modifier.height(4.dp))
                OutlinedButton(onClick = { confirmDelete = true }, modifier = Modifier.fillMaxWidth()) { Text("Hapus Presensi") }
                Text("Hapus Presensi adalah koreksi salah input, bukan pembatalan sesi. Kemunculan kembali dianggap belum diisi.", style = MaterialTheme.typography.bodySmall)
            }
        }
        Spacer(Modifier.height(16.dp))
    }

    if (confirmDelete && existing != null) {
        ConfirmDialog(
            title = "Hapus presensi?",
            text = "Record Presensi dihapus dan kemunculan kembali dianggap belum diisi. Jika snapshot salah, perbaiki jadwal lalu isi ulang.",
            confirmLabel = "Hapus",
            onConfirm = { vm.deletePresensi(existing.id) { nav.popBackStack() } },
            onDismiss = { confirmDelete = false }
        )
    }
}

/** Label pilihan murid: "Nama (SD Kelas 4)". Bagian yang datanya kosong tidak ditampilkan; jika jenjang dan kelas kosong, cukup nama. */
private fun muridDisplayLabel(nama: String, jenjang: String, kelas: String): String {
    val jk = jenjangKelasLabel(jenjang, kelas)
    return if (jk.isEmpty()) nama else "$nama ($jk)"
}
