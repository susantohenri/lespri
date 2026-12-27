package com.lespri.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import com.lespri.app.domain.DetailRingkasan
import com.lespri.app.domain.Formats
import com.lespri.app.domain.JadwalInfo
import com.lespri.app.domain.JadwalInput
import com.lespri.app.domain.ScheduleLogic
import com.lespri.app.domain.TutorMatchInput
import com.lespri.app.domain.TutorMatcher
import com.lespri.app.ui.AccordionCard
import com.lespri.app.ui.AppTextField
import com.lespri.app.ui.AppViewModel
import com.lespri.app.ui.ChipRow
import com.lespri.app.ui.ConfirmDialog
import com.lespri.app.ui.DateField
import com.lespri.app.ui.DropdownField
import com.lespri.app.ui.DangerOutlinedButton
import com.lespri.app.ui.EmptyNotice
import com.lespri.app.ui.InfoNote
import com.lespri.app.ui.InfoTone
import com.lespri.app.ui.LabelValue
import com.lespri.app.ui.TimeField
import com.lespri.app.ui.addOneHour
import com.lespri.app.ui.RowItem
import com.lespri.app.ui.ScreenColumn
import com.lespri.app.ui.ScreenWithFab
import com.lespri.app.ui.WaSender
import com.lespri.app.ui.rememberAccordionState
import com.lespri.app.ui.rememberFormDraft
import java.time.LocalDate
import java.time.LocalDateTime

@Composable
fun TutorListScreen(vm: AppViewModel, nav: NavHostController) {
    val tutor by vm.tutor.collectAsStateWithLifecycle()
    val kompetensi by vm.kompetensiAll.collectAsStateWithLifecycle()
    val mapel by vm.mapel.collectAsStateWithLifecycle()
    val jenjang by vm.jenjang.collectAsStateWithLifecycle()
    val search by vm.tutorSearch.collectAsState()
    val fMapel by vm.tutorFilterMapel.collectAsState()
    val fJenjang by vm.tutorFilterJenjang.collectAsState()
    val fStatus by vm.tutorFilterStatus.collectAsState()
    var showFilter by remember { mutableStateOf(false) }
    val activeFilterCount = listOf(fStatus != "Semua", fMapel != "Semua", fJenjang != "Semua").count { it }

    val filtered = tutor.filter { t ->
        val q = search.trim().lowercase()
        (q.isEmpty() || t.nama.lowercase().contains(q) || t.telepon.lowercase().contains(q)) &&
            (fStatus == "Semua" || t.status == fStatus) &&
            (fMapel == "Semua" || kompetensi.any { it.tutorId == t.id && it.mapelId == fMapel }) &&
            (fJenjang == "Semua" || kompetensi.any { it.tutorId == t.id && it.jenjangId == fJenjang.toIntOrNull() })
    }

    ScreenWithFab("Tambah Tutor", { nav.navigate("tutor_form") }) {
        AppTextField("Cari nama/telepon", search, { vm.tutorSearch.value = it }, clearable = true)
        Row(Modifier.fillMaxWidth(), verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
            OutlinedButton(onClick = { showFilter = !showFilter }) { Text(if (showFilter) "Tutup" else "Filter ($activeFilterCount)") }
            if (!showFilter && activeFilterCount > 0) {
                Text(
                    "Aktif: Status $fStatus · Mapel ${if (fMapel == "Semua") "Semua" else vm.mapelName(fMapel)} · Jenjang ${if (fJenjang == "Semua") "Semua" else vm.jenjangName(fJenjang.toIntOrNull())}",
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(start = 8.dp)
                )
            }
        }
        if (activeFilterCount > 0 || search.isNotBlank()) {
            OutlinedButton(onClick = {
                vm.tutorSearch.value = ""
                vm.tutorFilterStatus.value = "Semua"
                vm.tutorFilterMapel.value = "Semua"
                vm.tutorFilterJenjang.value = "Semua"
            }, modifier = Modifier.fillMaxWidth()) { Text("Hapus filter") }
        }
        if (showFilter) {
            Text("Status", style = MaterialTheme.typography.labelMedium)
            ChipRow(listOf("Semua" to "Semua", "Aktif" to "Aktif", "Nonaktif" to "Nonaktif"), fStatus, { vm.tutorFilterStatus.value = it })
            val mapelOptions = listOf("Semua" to "Semua") + mapel.map { it.id to it.nama }
            DropdownField("Mapel", mapelOptions, fMapel, { vm.tutorFilterMapel.value = it })
            val jenjangOptions = listOf("Semua" to "Semua") + jenjang.map { it.id.toString() to it.nama }
            DropdownField("Jenjang", jenjangOptions, fJenjang, { vm.tutorFilterJenjang.value = it })
        }

        if (filtered.isEmpty()) EmptyNotice("Belum ada tutor yang cocok.")
        for (t in filtered) {
            RowItem(
                title = "${t.nama} · ${t.status}",
                subtitle = "Telepon: ${t.telepon.ifBlank { "-" }} · Domisili: ${t.domisili.ifBlank { "-" }}",
                onClick = { nav.navigate("tutor_detail/${t.id}") }
            )
        }
        Spacer(Modifier.height(16.dp))
    }
}

@Composable
fun TutorFormScreen(vm: AppViewModel, nav: NavHostController, id: String?) {
    val tutor by vm.tutor.collectAsStateWithLifecycle()
    val mapel by vm.mapel.collectAsStateWithLifecycle()
    val jenjang by vm.jenjang.collectAsStateWithLifecycle()
    val existing = tutor.find { it.id == id }
    val draftPrefix = "tutor_form:${id ?: "new"}"
    var nama by rememberFormDraft(vm.formDrafts, "$draftPrefix:nama") { existing?.nama ?: "" }
    var telepon by rememberFormDraft(vm.formDrafts, "$draftPrefix:telepon") { existing?.telepon ?: "" }
    var domisili by rememberFormDraft(vm.formDrafts, "$draftPrefix:domisili") { existing?.domisili ?: "" }
    var rekening by rememberFormDraft(vm.formDrafts, "$draftPrefix:rekening") { existing?.rekening ?: "" }
    var catatan by rememberFormDraft(vm.formDrafts, "$draftPrefix:catatan") { existing?.catatan ?: "" }
    var newTutorId by remember { mutableStateOf<String?>(null) }

    ScreenColumn {
        Text(if (id == null) "Tambah Tutor" else "Ubah Tutor", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        AppTextField("Nama", nama, { nama = it }, required = true)
        AppTextField("Telepon", telepon, { telepon = it }, phone = true)
        AppTextField("Domisili", domisili, { domisili = it })
        AppTextField("Rekening bank", rekening, { rekening = it })
        AppTextField("Catatan", catatan, { catatan = it }, singleLine = false)
        Spacer(Modifier.height(8.dp))
        Button(onClick = {
            vm.saveTutor(id, nama, telepon, domisili, rekening, catatan) { savedId ->
                if (savedId != null) {
                    vm.formDrafts.clearPrefix("$draftPrefix:")
                    if (id == null) newTutorId = savedId
                    else nav.popBackStack()
                }
            }
        }, modifier = Modifier.fillMaxWidth()) { Text("Simpan") }
        Spacer(Modifier.height(16.dp))
    }

    newTutorId?.let { tutorId ->
        var selMapel by rememberFormDraft(vm.formDrafts, "tutor_form:$tutorId:kompetensi:mapel") { "" }
        var selJenjang by rememberFormDraft(vm.formDrafts, "tutor_form:$tutorId:kompetensi:jenjang") { "" }
        val finish = {
            vm.formDrafts.clearPrefix("tutor_form:$tutorId:kompetensi:")
            newTutorId = null
            nav.navigate("tutor_detail/$tutorId") { popUpTo("tutor_form") { inclusive = true } }
        }
        AlertDialog(
            onDismissRequest = { finish() },
            title = { Text("Tambah Kompetensi") },
            text = {
                Column {
                    Text("Tutor baru tersimpan. Pilih kompetensi sekarang agar tutor bisa direkomendasikan ke jadwal.", style = MaterialTheme.typography.bodySmall)
                    val options = listOf("" to "Pilih mata pelajaran") + mapel.map { it.id to it.nama }
                    DropdownField("Mata pelajaran", options, selMapel, { selMapel = it })
                    val jOptions = listOf("" to "Pilih jenjang") + jenjang.map { it.id.toString() to it.nama }
                    DropdownField("Jenjang", jOptions, selJenjang, { selJenjang = it })
                }
            },
            confirmButton = {
                Button(onClick = {
                    val jId = selJenjang.toIntOrNull()
                    if (selMapel.isBlank() || jId == null) { vm.showSnack("Pilih mata pelajaran dan jenjang."); return@Button }
                    vm.addKompetensi(tutorId, selMapel, jId)
                    finish()
                }) { Text("Simpan") }
            },
            dismissButton = { TextButton(onClick = { finish() }) { Text("Lewati") } }
        )
    }
}

@Composable
fun TutorDetailScreen(vm: AppViewModel, nav: NavHostController, id: String) {
    val context = LocalContext.current
    val tutor by vm.tutor.collectAsStateWithLifecycle()
    val kompetensiAll by vm.kompetensiAll.collectAsStateWithLifecycle()
    val ketersediaanAll by vm.ketersediaanAll.collectAsStateWithLifecycle()
    val jadwal by vm.jadwal.collectAsStateWithLifecycle()
    val murid by vm.murid.collectAsStateWithLifecycle()
    val mapel by vm.mapel.collectAsStateWithLifecycle()
    val presensi by vm.presensi.collectAsStateWithLifecycle()
    val pembayaranHonor by vm.pembayaranHonor.collectAsStateWithLifecycle()
    val detailHonor by vm.detailPembayaranHonor.collectAsStateWithLifecycle()
    val koreksiHonor by vm.koreksiHonor.collectAsStateWithLifecycle()
    val presensiBelumDibayarHonor by vm.presensiBelumDibayarHonor.collectAsStateWithLifecycle()
    val jenjang by vm.jenjang.collectAsStateWithLifecycle()
    val settings by vm.settings.collectAsStateWithLifecycle()

    var confirmDelete by remember { mutableStateOf(false) }
    var confirmStatus by remember { mutableStateOf(false) }
    var showAddKompetensi by remember { mutableStateOf(false) }
    var showAddKetersediaan by remember { mutableStateOf(false) }
    var assignTarget by remember { mutableStateOf<Pair<com.lespri.app.data.Jadwal, com.lespri.app.domain.MatchResult>?>(null) }
    var koreksiTarget by remember { mutableStateOf<String?>(null) }
    var editKompetensi by remember { mutableStateOf(false) }
    var confirmDeleteKompetensi by remember { mutableStateOf<String?>(null) }
    var confirmDeleteKetersediaan by remember { mutableStateOf<String?>(null) }

    val t = tutor.find { it.id == id }
    if (t == null) {
        EmptyNotice("Tutor tidak ditemukan.")
        return
    }
    val kompetensi = kompetensiAll.filter { it.tutorId == id }
    val ketersediaan = ketersediaanAll.filter { it.tutorId == id }.sortedWith(compareBy({ it.hari }, { it.jamMulai }))
    val jadwalTutor = jadwal.filter { it.tutorId == id && it.status == "Aktif" }
    val phone = Formats.normalizePhone(t.telepon)
    val adaHonorBelumDibayar = presensiBelumDibayarHonor.any { it.tutorId == id }
    val paymentsHonor = pembayaranHonor.filter { it.tutorId == id }.sortedBy { it.tanggal }
    val acc = rememberAccordionState(id)

    // Jadwal cocok diassign
    val now = LocalDateTime.now()
    val matchRows = if (t.status == "Aktif") {
        val aktifJadwal = jadwal.map { JadwalInfo(it.id, it.tutorId, it.muridId, it.hari, it.jamMulai, it.jamSelesai, it.status) }
        val input = TutorMatchInput(
            tutorId = t.id, tutorAktif = t.status == "Aktif",
            kompetensiMapelIds = kompetensi.map { it.mapelId }.toSet(),
            kompetensiJenjang = kompetensi.map { it.mapelId to it.jenjangId }.toSet(),
            slotHari = ketersediaan.map { it.hari to (it.jamMulai to it.jamSelesai) },
            jadwalAktif = aktifJadwal, domisili = t.domisili
        )
        jadwal.filter { it.tutorId == null && it.status == "Aktif" }.mapNotNull { j ->
            val m = murid.find { it.id == j.muridId } ?: return@mapNotNull null
            val nextDate = ScheduleLogic.nextOccurrence(j.hari, now)
            if (nextDate.isBefore(LocalDate.now())) return@mapNotNull null
            val info = JadwalInfo(j.id, j.tutorId, j.muridId, j.hari, j.jamMulai, j.jamSelesai, j.status)
            val res = TutorMatcher.match(input, info, j.mapelId, m.jenjangId, m.alamat, j.lokasi) ?: return@mapNotNull null
            Triple(j, res, nextDate)
        }.sortedWith(compareByDescending<Triple<com.lespri.app.data.Jadwal, com.lespri.app.domain.MatchResult, LocalDate>> { it.second.skor }.thenBy { it.third }.thenBy { j -> murid.find { it.id == j.first.muridId }?.nama ?: "" })
    } else emptyList()

    ScreenColumn {
        // Aksi utama di luar accordion agar tetap terlihat saat semua bagian tertutup.
        if (adaHonorBelumDibayar) {
            Button(onClick = {
                vm.keuanganTab.value = 2
                vm.honorFilterTutor.value = t.id
                vm.honorFilterAwal.value = ""
                vm.honorFilterAkhir.value = ""
                vm.setFromDashboard(null)
                nav.navigate("keuangan")
            }, modifier = Modifier.fillMaxWidth()) { Text("Bayar honor") }
        } else {
            Text("Tidak ada honor belum dibayar untuk tutor ini.", style = MaterialTheme.typography.bodySmall)
        }
        AccordionCard(
            title = "Biodata",
            summary = t.status,
            expanded = acc.isOpen(0),
            onToggle = { acc.toggle(0) }
        ) {
            LabelValue("Nama", t.nama)
            LabelValue("Status", t.status)
            LabelValue("Telepon", t.telepon)
            LabelValue("Domisili", t.domisili)
            LabelValue("Rekening bank", t.rekening)
            LabelValue("Catatan", t.catatan)
            LabelValue("Bergabung", Formats.tanggalIndonesia(t.createdAt))
            Spacer(Modifier.height(6.dp))
            Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Button(onClick = { nav.navigate("tutor_form?id=${t.id}") }, modifier = Modifier.fillMaxWidth()) { Text("Ubah") }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedButton(onClick = { confirmStatus = true }, modifier = Modifier.weight(1f)) {
                        Text(if (t.status == "Aktif") "Nonaktifkan" else "Aktifkan")
                    }
                    DangerOutlinedButton(
                        text = "Hapus",
                        onClick = { confirmDelete = true },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
        AccordionCard(
            title = "Kompetensi",
            summary = DetailRingkasan.kompetensi(kompetensi.size),
            expanded = acc.isOpen(1),
            onToggle = { acc.toggle(1) }
        ) {
            if (kompetensi.isEmpty()) EmptyNotice("Belum ada kompetensi.")
            for (k in kompetensi) {
                RowItem(
                    title = "${vm.mapelName(k.mapelId)} · ${vm.jenjangName(k.jenjangId)}",
                    subtitle = "",
                    trailing = { TextButton(onClick = { confirmDeleteKompetensi = k.id }) { Text("Hapus") } }
                )
            }
            OutlinedButton(onClick = { showAddKompetensi = true }) { Text("Tambah Kompetensi") }
        }

        AccordionCard(
            title = "Ketersediaan",
            summary = DetailRingkasan.ketersediaan(ketersediaan.size),
            expanded = acc.isOpen(2),
            onToggle = { acc.toggle(2) }
        ) {
            if (ketersediaan.isEmpty()) EmptyNotice("Belum ada slot ketersediaan.")
            for (k in ketersediaan) {
                RowItem(
                    title = "${Formats.namaHari(k.hari)} ${Formats.jam(k.jamMulai)}–${Formats.jam(k.jamSelesai)}",
                    subtitle = "",
                    trailing = { TextButton(onClick = { confirmDeleteKetersediaan = k.id }) { Text("Hapus") } }
                )
            }
            OutlinedButton(onClick = { showAddKetersediaan = true }) { Text("Tambah Ketersediaan") }
        }

        AccordionCard(
            title = "Jadwal yang Cocok",
            summary = DetailRingkasan.jadwalCocok(matchRows.size),
            expanded = acc.isOpen(3),
            onToggle = { acc.toggle(3) }
        ) {
            if (t.status != "Aktif") EmptyNotice("Tutor nonaktif tidak dapat rekomendasi jadwal.")
            else if (matchRows.isEmpty()) EmptyNotice("Tidak ada jadwal yang cocok untuk tutor ini.")
            for ((j, res, nextDate) in matchRows) {
                val m = murid.find { it.id == j.muridId }
                RowItem(
                    title = "${Formats.namaHari(j.hari)} ${Formats.jam(j.jamMulai)}–${Formats.jam(j.jamSelesai)} · ${m?.nama ?: "-"}",
                    subtitle = "${vm.mapelName(j.mapelId)} · ${vm.jenjangName(m?.jenjangId)} · Skor ${res.skor} · ${res.alasan.joinToString(", ")} · Berikutnya ${Formats.tanggalIndonesia(nextDate.toString())}",
                    trailing = { Button(onClick = { assignTarget = j to res }) { Text("Tetapkan") } }
                )
            }
        }

        AccordionCard(
            title = "Jadwal Mendatang",
            summary = DetailRingkasan.jadwalMendatang(jadwalTutor.size),
            expanded = acc.isOpen(4),
            onToggle = { acc.toggle(4) }
        ) {
            if (jadwalTutor.isEmpty()) EmptyNotice("Belum ada jadwal untuk tutor ini.")
            for (j in jadwalTutor.sortedWith(compareBy({ it.hari }, { it.jamMulai }))) {
                val m = murid.find { it.id == j.muridId }
                RowItem(
                    title = "${Formats.namaHari(j.hari)} ${Formats.jam(j.jamMulai)}–${Formats.jam(j.jamSelesai)} · ${m?.nama ?: "-"}",
                    subtitle = "${vm.mapelName(j.mapelId)} · ${j.lokasi.ifBlank { m?.alamat ?: "" }} · ${j.status}",
                    onClick = { nav.navigate("jadwal_detail/${j.id}") }
                )
            }
        }

        AccordionCard(
            title = "Riwayat Honor",
            summary = DetailRingkasan.pembayaranHonor(paymentsHonor.size),
            expanded = acc.isOpen(5),
            onToggle = { acc.toggle(5) }
        ) {
            val payments = paymentsHonor
            if (payments.isEmpty()) EmptyNotice("Belum ada pembayaran honor.")
            if (payments.isNotEmpty() && phone == null) {
                Text(
                    "Nomor WhatsApp tutor belum ada atau tidak valid. Perbaiki nomor di data tutor untuk mengirim WA.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error
                )
                Spacer(Modifier.height(6.dp))
            }
            val honorTemplate = settings[com.lespri.app.domain.WaTemplates.KEY_KONFIRMASI_HONOR] ?: com.lespri.app.domain.WaTemplates.DEFAULT_KONFIRMASI_HONOR
            for (ph in payments) {
                val detail = detailHonor.filter { it.pembayaranHonorId == ph.id }
                val sesi = detail.mapNotNull { d -> presensi.find { it.id == d.presensiId } }
                val koreksiList = koreksiHonor.filter { it.pembayaranHonorId == ph.id }.sortedBy { it.tanggal }
                val totalSetelahKoreksi = ph.total + koreksiList.sumOf { it.nominal }
                val totalHonorSesi = detail.sumOf { it.honor }
                val jumlahSesi = detail.size
                val tglAwal = sesi.minOfOrNull { it.tanggal } ?: ""
                val tglAkhir = sesi.maxOfOrNull { it.tanggal } ?: ""
                Column(Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                    RowItem(
                        title = "Pembayaran ${Formats.tanggalIndonesia(ph.tanggal)} · ${Formats.rupiah(totalSetelahKoreksi)}",
                        subtitle = "$jumlahSesi sesi · ${Formats.tanggalIndonesia(tglAwal)}–${Formats.tanggalIndonesia(tglAkhir)} · Selisih ${Formats.rupiah(totalSetelahKoreksi - totalHonorSesi)}"
                    )
                    FilledTonalButton(onClick = {
                        val msg = com.lespri.app.domain.WaTemplates.render(
                            honorTemplate,
                            mapOf(
                                "{nama_tutor}" to t.nama, "{jumlah_sesi}" to jumlahSesi.toString(),
                                "{tanggal_awal}" to Formats.tanggalIndonesia(tglAwal),
                                "{tanggal_akhir}" to Formats.tanggalIndonesia(tglAkhir),
                                "{total}" to Formats.rupiah(totalSetelahKoreksi),
                                "{tanggal_bayar}" to Formats.tanggalIndonesia(ph.tanggal)
                            )
                        )
                        WaSender.open(context, t.telepon, msg) { vm.showSnack(it) }
                    }, enabled = phone != null, modifier = Modifier.fillMaxWidth()) { Text("Kirim konfirmasi honor WA") }
                    if (koreksiList.isNotEmpty()) {
                        for (k in koreksiList) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    "Koreksi ${Formats.tanggalIndonesia(k.tanggal)}: ${Formats.rupiah(k.nominal)} — ${k.catatan.ifBlank { "tanpa catatan" }}",
                                    style = MaterialTheme.typography.bodySmall,
                                    modifier = Modifier.weight(1f)
                                )
                                TextButton(
                                    onClick = {
                                        val msg = com.lespri.app.domain.WaTemplates.render(
                                            honorTemplate,
                                            mapOf(
                                                "{nama_tutor}" to t.nama, "{jumlah_sesi}" to jumlahSesi.toString(),
                                                "{tanggal_awal}" to Formats.tanggalIndonesia(tglAwal),
                                                "{tanggal_akhir}" to Formats.tanggalIndonesia(tglAkhir),
                                                "{total}" to Formats.rupiah(totalSetelahKoreksi),
                                                "{tanggal_bayar}" to Formats.tanggalIndonesia(k.tanggal)
                                            )
                                        )
                                        WaSender.open(context, t.telepon, msg) { vm.showSnack(it) }
                                    },
                                    enabled = phone != null
                                ) { Text("Kirim WA koreksi") }
                            }
                        }
                    }
                    OutlinedButton(onClick = { koreksiTarget = ph.id }, modifier = Modifier.fillMaxWidth()) {
                        Text("Catat pembayaran koreksi honor")
                    }
                }
            }
            if (payments.isNotEmpty()) {
                Spacer(Modifier.height(8.dp))
                InfoNote(
                    text = "Pembayaran honor tidak bisa dihapus agar riwayat tetap jelas. Jika nominalnya salah, gunakan Catat pembayaran koreksi honor. Catatan lama dan rincian sesi tetap tersimpan.",
                    tone = InfoTone.Warning,
                    icon = Icons.Default.Lock
                )
            }
        }
        Spacer(Modifier.height(16.dp))
    }

    if (confirmStatus) {
        ConfirmDialog(
            title = if (t.status == "Aktif") "Nonaktifkan tutor?" else "Aktifkan tutor?",
            text = if (t.status == "Aktif") "Semua jadwal milik tutor ini akan dilepas (Belum ada tutor). Status jadwal tidak berubah dan seluruh pengingatnya dibatalkan."
            else "Tutor kembali Aktif dan muncul di pemilih tutor serta rekomendasi.",
            onConfirm = { vm.setTutorStatus(t.id, if (t.status == "Aktif") "Nonaktif" else "Aktif") },
            onDismiss = { confirmStatus = false }
        )
    }
    confirmDeleteKompetensi?.let { kId ->
        ConfirmDialog(
            title = "Hapus kompetensi?",
            text = "Kompetensi ini akan dihapus dari tutor. Rekomendasi jadwal akan dihitung ulang.",
            confirmLabel = "Hapus",
            onConfirm = { vm.deleteKompetensi(kId) },
            onDismiss = { confirmDeleteKompetensi = null }
        )
    }
    confirmDeleteKetersediaan?.let { kId ->
        ConfirmDialog(
            title = "Hapus ketersediaan?",
            text = "Slot ketersediaan ini akan dihapus dari tutor. Rekomendasi jadwal akan dihitung ulang.",
            confirmLabel = "Hapus",
            onConfirm = { vm.deleteKetersediaan(kId) },
            onDismiss = { confirmDeleteKetersediaan = null }
        )
    }
    if (confirmDelete) {
        ConfirmDialog(
            title = "Hapus tutor?",
            text = "Tutor yang belum punya riwayat jadwal/tagihan akan dihapus permanen. Tutor yang masih punya riwayat akan disimpan di riwayat; honor dan jadwalnya tetap ada.",
            confirmLabel = "Hapus",
            onConfirm = { vm.deleteTutor(t.id) { nav.popBackStack() } },
            onDismiss = { confirmDelete = false }
        )
    }

    if (showAddKompetensi) {
        val draftPrefix = "tutor_detail:$id:kompetensi"
        var selMapel by rememberFormDraft(vm.formDrafts, "$draftPrefix:mapel") { "" }
        var selJenjang by rememberFormDraft(vm.formDrafts, "$draftPrefix:jenjang") { "" }
        var newMapel by rememberFormDraft(vm.formDrafts, "$draftPrefix:newMapel") { "" }
        var quickAdd by rememberFormDraft(vm.formDrafts, "$draftPrefix:quickAdd") { false }
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { showAddKompetensi = false },
            title = { Text("Tambah Kompetensi") },
            text = {
                Column {
                    val options = listOf("" to "Pilih mata pelajaran") + mapel.map { it.id to it.nama }
                    DropdownField("Mata pelajaran", options, selMapel, { selMapel = it })
                    OutlinedButton(onClick = { quickAdd = !quickAdd }) { Text("Mapel tidak ada di daftar? Tambah") }
                    if (quickAdd) {
                        AppTextField("Nama mata pelajaran baru", newMapel, { newMapel = it }, required = true)
                        Button(onClick = {
                            vm.findOrCreateMapel(newMapel) { newId ->
                                if (newId != null) { selMapel = newId; newMapel = ""; quickAdd = false }
                            }
                        }) { Text("Simpan mapel") }
                    }
                    val jOptions = listOf("" to "Pilih jenjang") + jenjang.map { it.id.toString() to it.nama }
                    DropdownField("Jenjang", jOptions, selJenjang, { selJenjang = it })
                }
            },
            confirmButton = {
                Button(onClick = {
                    val mId = selMapel; val jId = selJenjang.toIntOrNull()
                    if (mId.isBlank() || jId == null) { vm.showSnack("Pilih mata pelajaran dan jenjang."); return@Button }
                    vm.formDrafts.clearPrefix("tutor_detail:$id:kompetensi:")
                    vm.addKompetensi(t.id, mId, jId)
                    showAddKompetensi = false
                }) { Text("Simpan") }
            },
            dismissButton = { TextButton(onClick = { showAddKompetensi = false }) { Text("Batal") } }
        )
    }

    if (showAddKetersediaan) {
        val draftPrefix = "tutor_detail:$id:ketersediaan"
        var hari by rememberFormDraft(vm.formDrafts, "$draftPrefix:hari") { "" }
        var mulai by rememberFormDraft(vm.formDrafts, "$draftPrefix:mulai") { "" }
        var selesai by rememberFormDraft(vm.formDrafts, "$draftPrefix:selesai") { "" }
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { showAddKetersediaan = false },
            title = { Text("Tambah Ketersediaan") },
            text = {
                Column {
                    val options = listOf("" to "Pilih hari") + (1..7).map { it.toString() to Formats.namaHari(it) }
                    DropdownField("Hari", options, hari, { hari = it })
                    TimeField("Jam mulai", mulai, { newStart ->
                        mulai = newStart
                        if (selesai.isBlank()) addOneHour(newStart)?.let { selesai = it }
                    })
                    TimeField("Jam selesai", selesai, { selesai = it },
                        error = if (mulai.isNotBlank() && selesai.isNotBlank() && !ScheduleLogic.validTimeRange(mulai, selesai)) "Harus setelah jam mulai" else null)
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (hari.isBlank()) { vm.showSnack("Pilih hari."); return@Button }
                    if (!ScheduleLogic.validTimeRange(mulai, selesai)) { vm.showSnack("Jam selesai harus setelah jam mulai."); return@Button }
                    vm.formDrafts.clearPrefix("tutor_detail:$id:ketersediaan:")
                    vm.addKetersediaan(t.id, hari.toInt(), mulai, selesai)
                    showAddKetersediaan = false
                }) { Text("Simpan") }
            },
            dismissButton = { TextButton(onClick = { showAddKetersediaan = false }) { Text("Batal") } }
        )
    }

    assignTarget?.let { (j, res) ->
        val m = murid.find { it.id == j.muridId }
        ConfirmDialog(
            title = "Tetapkan tutor?",
            text = "Jadwal: ${Formats.namaHari(j.hari)} ${Formats.jam(j.jamMulai)}–${Formats.jam(j.jamSelesai)}\nMurid: ${m?.nama ?: "-"}\nMapel: ${vm.mapelName(j.mapelId)}\nTutor: ${t.nama}\nAlasan: ${res.alasan.joinToString(", ")}",
            confirmLabel = "Tetapkan",
            onConfirm = {
                val input = JadwalInput(
                    id = j.id, muridId = j.muridId, mapelId = j.mapelId, tutorId = t.id,
                    hari = j.hari, jamMulai = j.jamMulai, jamSelesai = j.jamSelesai,
                    tarifMurid = j.tarifMurid, honorTutor = j.honorTutor, lokasi = j.lokasi,
                    catatan = j.catatan, alasanPerubahan = "Tetapkan tutor ${t.nama}"
                )
                vm.checkJadwal(input) { validation ->
                    if (validation.errors.isNotEmpty()) {
                        vm.showSnack(validation.errors.first())
                    } else if (validation.hasConflict) {
                        vm.showSnack("Tutor tidak jadi ditetapkan karena jadwalnya bentrok.")
                    } else {
                        vm.saveJadwal(input) { _ -> }
                    }
                }
            },
            onDismiss = { assignTarget = null }
        )
    }

    koreksiTarget?.let { phId ->
        val ph = pembayaranHonor.find { it.id == phId }
        val draftPrefix = "tutor_detail:$id:koreksi:$phId"
        var nominalText by rememberFormDraft(vm.formDrafts, "$draftPrefix:nominal") { "" }
        var tanggal by rememberFormDraft(vm.formDrafts, "$draftPrefix:tanggal") { LocalDate.now().toString() }
        var catatan by rememberFormDraft(vm.formDrafts, "$draftPrefix:catatan") { "" }
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { koreksiTarget = null },
            title = { Text("Koreksi honor") },
            text = {
                Column {
                    if (ph != null) Text("Pembayaran sebelumnya: ${Formats.tanggalIndonesia(ph.tanggal)} sebesar ${Formats.rupiah(ph.total)}")
                    AppTextField("Nominal koreksi (pakai tanda minus, mis. -50000)", nominalText, { nominalText = it }, required = true)
                    DateField("Tanggal koreksi", tanggal, { tanggal = it })
                    AppTextField("Catatan alasan", catatan, { catatan = it })
                    Text("Pembayaran sebelumnya dan rincian sesi tetap tersimpan. Sesi ini tidak muncul lagi di daftar belum dibayar.", style = MaterialTheme.typography.bodySmall)
                }
            },
            confirmButton = {
                Button(onClick = {
                    val nominal = Formats.parseSignedRupiah(nominalText)
                    if (nominal == null || nominal == 0) { vm.showSnack("Nominal belum benar. Periksa lagi."); return@Button }
                    vm.formDrafts.clearPrefix("$draftPrefix:")
                    vm.addKoreksiHonor(phId, nominal, tanggal, catatan)
                    koreksiTarget = null
                }) { Text("Simpan") }
            },
            dismissButton = { TextButton(onClick = { koreksiTarget = null }) { Text("Batal") } }
        )
    }
}
