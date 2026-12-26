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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import com.lespri.app.domain.Formats
import com.lespri.app.domain.PengecualianLogic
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
import com.lespri.app.ui.ScreenColumn
import com.lespri.app.ui.SectionCard
import com.lespri.app.ui.TimeField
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
    val detailTagihan = vm.detailTagihan.collectAsStateWithLifecycle()
    val detailHonor = vm.detailPembayaranHonor.collectAsStateWithLifecycle()

    val j = jadwal.find { it.id == jadwalId }
    if (j == null) {
        EmptyNotice("Jadwal tidak ditemukan.")
        return
    }
    val existing = pengecualian.find { it.id == id }
    val m = murid.find { it.id == j.muridId }

    var tanggal by remember(id) { mutableStateOf(existing?.tanggal ?: tanggalArg.orEmpty()) }
    var jenis by remember(id) { mutableStateOf(existing?.jenis ?: PengecualianLogic.LIBUR) }
    var penggantiTanggal by remember(id) { mutableStateOf(existing?.penggantiTanggal.orEmpty()) }
    var penggantiJamMulai by remember(id) { mutableStateOf(existing?.penggantiJamMulai ?: j.jamMulai) }
    var penggantiJamSelesai by remember(id) { mutableStateOf(existing?.penggantiJamSelesai ?: j.jamSelesai) }
    var jamSelesaiManual by remember(id) { mutableStateOf(existing?.penggantiJamSelesai != null) }
    var penggantiTutorId by remember(id) { mutableStateOf(existing?.penggantiTutorId.orEmpty()) }
    var penggantiTarif by remember(id) { mutableStateOf(existing?.penggantiTarif?.toString().orEmpty()) }
    var penggantiHonor by remember(id) { mutableStateOf(existing?.penggantiHonor?.toString().orEmpty()) }
    var penggantiLokasi by remember(id) { mutableStateOf(existing?.penggantiLokasi.orEmpty()) }
    var catatan by remember(id) { mutableStateOf(existing?.catatan.orEmpty()) }
    var submitting by remember(id) { mutableStateOf(false) }
    var showDeleteConfirm by remember { mutableStateOf(false) }

    // Kunci edit/hapus karena sudah ada Presensi (tanggal asal atau sesi pengganti).
    val originPresensi = existing != null && presensi.any { it.jadwalId == jadwalId && it.tanggal == existing.tanggal }
    val penggantiPresensi = if (existing == null) null else presensi.firstOrNull { it.sesiKey == existing.id }
    val penggantiTerkunci = penggantiPresensi != null &&
        (detailTagihan.value.any { it.presensiId == penggantiPresensi.id } || detailHonor.value.any { it.presensiId == penggantiPresensi.id })
    val lockMessage: String? = when {
        penggantiTerkunci -> "Pengecualian terkunci karena Presensi sesi pengganti sudah masuk tagihan atau pembayaran honor."
        originPresensi || penggantiPresensi != null -> "Pengecualian tidak dapat diubah/dihapus karena sudah ada Presensi. Hapus Presensi lebih dulu."
        else -> null
    }
    val locked = lockMessage != null

    ScreenColumn {
        Text(
            if (existing == null) "Atur Pengecualian" else "Ubah Pengecualian",
            style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold
        )
        SectionCard("Jadwal") {
            LabelValue("Jadwal", "${Formats.namaHari(j.hari)} ${Formats.jam(j.jamMulai)}–${Formats.jam(j.jamSelesai)}")
            LabelValue("Murid", m?.nama ?: "-")
            LabelValue("Mata pelajaran", vm.mapelName(j.mapelId))
            LabelValue("Tutor", vm.tutorName(j.tutorId))
        }
        if (existing == null && j.status != "Aktif") {
            AlertBanner("Pengecualian hanya dapat dibuat untuk jadwal Aktif.", tone = InfoTone.Warning)
        }
        if (lockMessage != null) {
            AlertBanner(lockMessage, tone = InfoTone.Warning)
        }

        if (existing == null) {
            DateField("Tanggal kemunculan *", tanggal, { tanggal = it })
        } else {
            LabelValue("Tanggal kemunculan", Formats.tanggalIndonesiaPanjang(existing.tanggal))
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
                PengecualianLogic.LIBUR -> "Libur = libur terjadwal. Sesi pada tanggal tersebut dibatalkan tanpa pengganti."
                PengecualianLogic.BATAL -> "Batal = pembatalan ad-hoc. Efeknya sama dengan Libur, hanya label riwayat yang berbeda."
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
                "Murid dan mapel mengikuti jadwal. Tanggal pengganti boleh jatuh pada hari pola yang sama selama jam tidak beririsan dengan jam rutin.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(6.dp))
            Text("Pengaturan Pengganti (opsional)", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
            val tutorOptions = listOf("" to "Ikut jadwal (${vm.tutorName(j.tutorId)})") +
                tutor.filter { it.status == "Aktif" }.map { it.id to it.nama }
            DropdownField("Tutor pengganti", tutorOptions, penggantiTutorId, { penggantiTutorId = it })
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                AppTextField(
                    "Tarif pengganti", penggantiTarif, { penggantiTarif = it.filter { c -> c.isDigit() } },
                    numeric = true, modifier = Modifier.weight(1f),
                    supportingText = if (penggantiTarif.isBlank()) "Kosong = ${Formats.rupiah(j.tarifMurid)}" else Formats.parseRupiah(penggantiTarif)?.let { Formats.rupiah(it) }
                )
                AppTextField(
                    "Honor pengganti", penggantiHonor, { penggantiHonor = it.filter { c -> c.isDigit() } },
                    numeric = true, modifier = Modifier.weight(1f),
                    supportingText = if (penggantiHonor.isBlank()) "Kosong = ${Formats.rupiah(j.honorTutor)}" else Formats.parseRupiah(penggantiHonor)?.let { Formats.rupiah(it) }
                )
            }
            AppTextField("Lokasi pengganti", penggantiLokasi, { penggantiLokasi = it })
            InfoNote(
                "Nilai yang dikosongkan mengikuti jadwal. Validasi tutor/kompetensi/ketersediaan/bentrok memakai tutor pengganti bila diisi.",
                tone = InfoTone.Neutral
            )
        }
        AppTextField("Catatan (opsional)", catatan, { catatan = it }, singleLine = false)

        if (existing != null && existing.riwayatPerubahan.isNotBlank()) {
            Spacer(Modifier.height(6.dp))
            SectionCard("Riwayat Perubahan") {
                Text(existing.riwayatPerubahan, style = MaterialTheme.typography.bodySmall)
            }
        }

        Spacer(Modifier.height(10.dp))
        Button(
            onClick = {
                val t = if (penggantiTarif.isBlank()) null else Formats.parseRupiah(penggantiTarif)
                val h = if (penggantiHonor.isBlank()) null else Formats.parseRupiah(penggantiHonor)
                if (penggantiTarif.isNotBlank() && t == null) { vm.showSnack("Tarif pengganti tidak valid."); return@Button }
                if (penggantiHonor.isNotBlank() && h == null) { vm.showSnack("Honor pengganti tidak valid."); return@Button }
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
                    if (saved != null) nav.popBackStack()
                }
            },
            enabled = !submitting && !locked && !(existing == null && j.status != "Aktif"),
            modifier = Modifier.fillMaxWidth()
        ) { Text(if (submitting) "Menyimpan..." else "Simpan") }

        if (existing != null) {
            Spacer(Modifier.height(6.dp))
            DangerOutlinedButton(
                text = "Hapus Pengecualian",
                onClick = { showDeleteConfirm = true },
                enabled = !locked,
                modifier = Modifier.fillMaxWidth()
            )
        }
        Spacer(Modifier.height(16.dp))
    }

    if (showDeleteConfirm && existing != null) {
        val teks = if (existing.jenis == PengecualianLogic.PINDAH) {
            "Kemunculan rutin ${Formats.tanggalIndonesia(existing.tanggal)} akan aktif lagi dan sesi pengganti ${Formats.tanggalIndonesia(existing.penggantiTanggal.orEmpty())} dihapus. Pengingat dijadwalkan ulang."
        } else {
            "Kemunculan rutin ${Formats.tanggalIndonesia(existing.tanggal)} akan aktif lagi bila masih akan datang. Pengingat dijadwalkan ulang."
        }
        ConfirmDialog(
            title = "Hapus Pengecualian?",
            text = teks,
            confirmLabel = "Hapus",
            onConfirm = { vm.deletePengecualian(existing.id) { nav.popBackStack() } },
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

    var mulai by remember { mutableStateOf("") }
    var selesai by remember { mutableStateOf("") }
    var cakupan by remember { mutableStateOf("Semua") }
    var selectedIds by remember { mutableStateOf(setOf<String>()) }
    var filterTutor by remember { mutableStateOf("Semua") }
    var catatan by remember { mutableStateOf("") }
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
        Text("Libur Rentang Tanggal", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        DateField("Tanggal Mulai *", mulai, { mulai = it })
        DateField("Tanggal Selesai *", selesai, { selesai = it })
        Text("Maksimal 90 hari per sekali simpan.", style = MaterialTheme.typography.bodySmall)

        Spacer(Modifier.height(6.dp))
        Text("Cakupan Jadwal *", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            FilterChip(selected = cakupan == "Semua", onClick = { cakupan = "Semua" }, label = { Text("Semua Jadwal Aktif") })
            FilterChip(selected = cakupan == "Sebagian", onClick = { cakupan = "Sebagian" }, label = { Text("Pilih Sebagian") })
        }

        if (cakupan == "Sebagian") {
            val tutorOptions = listOf("Semua" to "Semua") + tutor.map { it.id to it.nama }
            DropdownField("Filter Tutor", tutorOptions, filterTutor, { filterTutor = it })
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
                        Text("${vm.mapelName(j.mapelId)} · Tutor: ${vm.tutorName(j.tutorId)}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
            Text("Filter Tutor hanya membantu memilih; simpan tetap memakai jadwal yang dicentang.", style = MaterialTheme.typography.bodySmall)
        }

        Spacer(Modifier.height(6.dp))
        AppTextField("Catatan (opsional)", catatan, { catatan = it }, singleLine = false)

        if (mulaiDate != null && selesaiDate != null && !selesaiDate.isBefore(mulaiDate)) {
            InfoNote(
                "Pratinjau: $previewDibuat pertemuan akan ditandai Libur • $previewDilewati tanggal dilewati (sudah ada Presensi/pengecualian).",
                tone = InfoTone.Info
            )
        }

        Spacer(Modifier.height(10.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            TextButton(onClick = { nav.popBackStack() }, modifier = Modifier.weight(1f)) { Text("Batal") }
            Button(
                onClick = {
                    submitting = true
                    vm.savePengecualianBatch(targetJadwal.map { it.id }, mulai, selesai, catatan) { ok ->
                        submitting = false
                        if (ok) nav.popBackStack()
                    }
                },
                enabled = !submitting,
                modifier = Modifier.weight(1f)
            ) { Text(if (submitting) "Menyimpan..." else "Simpan") }
        }
        if (previewDibuat == 0 && mulaiDate != null && selesaiDate != null) {
            Text(
                "Bila hasil pertemuan baru = 0, simpan ditolak dengan pesan. Satu simpan membuat banyak baris Libur.",
                style = MaterialTheme.typography.bodySmall
            )
        }
        Spacer(Modifier.height(16.dp))
    }
}
