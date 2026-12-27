package com.lespri.app.ui.screens

import android.content.Intent
import android.net.Uri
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
import androidx.compose.material3.TextButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import com.lespri.app.domain.AttendanceLogic
import com.lespri.app.domain.Billing
import com.lespri.app.domain.CutiLogic
import com.lespri.app.domain.DetailRingkasan
import com.lespri.app.domain.Formats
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
import com.lespri.app.ui.RowItem
import com.lespri.app.ui.SummaryBlock
import com.lespri.app.ui.ScreenColumn
import com.lespri.app.ui.ScreenWithFab
import com.lespri.app.ui.SectionCard
import com.lespri.app.ui.WaSender
import com.lespri.app.ui.jenjangKelasLabel
import com.lespri.app.ui.rememberAccordionState
import com.lespri.app.ui.rememberFormDraft
import com.lespri.app.ui.segmentedErrorText
import java.time.LocalDate

@Composable
fun MuridListScreen(vm: AppViewModel, nav: NavHostController) {
    val murid by vm.murid.collectAsStateWithLifecycle()
    val jadwal by vm.jadwal.collectAsStateWithLifecycle()
    val jenjang by vm.jenjang.collectAsStateWithLifecycle()
    val kelas by vm.kelas.collectAsStateWithLifecycle()
    val fromDash by vm.fromDashboard.collectAsStateWithLifecycle()
    val search by vm.muridSearch.collectAsState()
    val fStatus by vm.muridFilterStatus.collectAsState()
    val fJenjang by vm.muridFilterJenjang.collectAsState()
    val fKelas by vm.muridFilterKelas.collectAsState()
    val fJadwal by vm.muridFilterJadwal.collectAsState()
    var showFilter by remember { mutableStateOf(false) }
    val activeFilterCount = listOf(fStatus != "Semua", fJenjang != "Semua", fKelas != "Semua", fJadwal != "Semua").count { it }
    val scope = androidx.compose.runtime.rememberCoroutineScope()

    val filtered = murid.filter { m ->
        val q = search.trim().lowercase()
        (q.isEmpty() || m.nama.lowercase().contains(q) || m.telepon.lowercase().contains(q) ||
            m.namaWali.lowercase().contains(q) ||
            jadwal.any { it.muridId == m.id && vm.mapelName(it.mapelId).lowercase().contains(q) }) &&
            (fStatus == "Semua" || m.status == fStatus) &&
            (fJenjang == "Semua" || m.jenjangId?.toString() == fJenjang) &&
            (fKelas == "Semua" || m.kelas.trim().equals(fKelas.trim(), ignoreCase = true)) &&
            when (fJadwal) {
                "Sudah punya" -> jadwal.any { it.muridId == m.id }
                "Belum punya" -> jadwal.none { it.muridId == m.id }
                else -> true
            }
    }

    ScreenWithFab("Tambah Murid", { nav.navigate("murid_form") }) {
        if (fromDash == "murid") {
            SectionCard("Dari Dashboard: Murid") {
                Text("Filter awal dari Dashboard: Status Aktif · Belum punya jadwal.")
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedButton(onClick = {
                        vm.muridFilterStatus.value = "Semua"
                        vm.muridFilterJadwal.value = "Semua"
                        vm.muridSearch.value = ""
                    }) { Text("Hapus filter") }
                    OutlinedButton(onClick = { vm.clearFromDashboard() }) { Text("Tutup") }
                }
            }
        }
        AppTextField("Cari nama/telepon/wali/mapel", search, { vm.muridSearch.value = it }, clearable = true)
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            OutlinedButton(onClick = { showFilter = !showFilter }) { Text(if (showFilter) "Tutup" else "Filter ($activeFilterCount)") }
            if (!showFilter && activeFilterCount > 0) {
                Text(
                    "Aktif: Status $fStatus · Jenjang ${if (fJenjang == "Semua") "Semua" else vm.jenjangName(fJenjang.toIntOrNull())} · Kelas $fKelas · Jadwal $fJadwal",
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(start = 8.dp)
                )
            }
        }
        if (activeFilterCount > 0 || search.isNotBlank()) {
            OutlinedButton(onClick = {
                vm.muridSearch.value = ""
                vm.muridFilterStatus.value = "Semua"
                vm.muridFilterJenjang.value = "Semua"
                vm.muridFilterKelas.value = "Semua"
                vm.muridFilterJadwal.value = "Semua"
            }, modifier = Modifier.fillMaxWidth()) { Text("Hapus filter") }
        }
        if (showFilter) {
            Text("Status", style = MaterialTheme.typography.labelMedium)
            ChipRow(listOf("Semua" to "Semua", "Aktif" to "Aktif", "Cuti" to "Cuti", "Nonaktif" to "Nonaktif"), fStatus, { vm.muridFilterStatus.value = it })
            Text("Status murid", style = MaterialTheme.typography.labelMedium)
            ChipRow(listOf("Semua" to "Semua", "Sudah punya" to "Sudah punya", "Belum punya" to "Belum punya"), fJadwal, { vm.muridFilterJadwal.value = it })
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                val jOptions = listOf("Semua" to "Semua") + jenjang.map { it.id.toString() to it.nama }
                DropdownField("Jenjang", jOptions, fJenjang, { vm.muridFilterJenjang.value = it }, modifier = Modifier.weight(1f))
                val kOptions = listOf("Semua" to "Semua") + kelas.map { it.nama to it.nama }
                DropdownField("Kelas", kOptions, fKelas, { vm.muridFilterKelas.value = it }, modifier = Modifier.weight(1f))
            }
            if (fromDash == "murid") {
                Text("Filter aktif: Status $fStatus · Jadwal $fJadwal", style = MaterialTheme.typography.bodySmall)
            }
        }

        if (filtered.isEmpty()) EmptyNotice("Tidak ada murid yang cocok dengan filter.")
        for (m in filtered) {
            val jk = jenjangKelasLabel(vm.jenjangName(m.jenjangId), m.kelas)
            val cutiLabel = if (m.status == CutiLogic.CUTI) CutiLogic.labelCuti(m.cutiKembali) else ""
            RowItem(
                title = "${m.nama} · ${m.status}",
                subtitle = listOf(jk, m.telepon.ifBlank { "-" }, cutiLabel).filter { it.isNotEmpty() }.joinToString(" · "),
                onClick = { nav.navigate("murid_detail/${m.id}") },
                trailing = {
                    if (fromDash == "murid") {
                        Button(
                            onClick = {
                                if (m.status != "Aktif") {
                                    vm.showSnack(
                                        if (m.status == CutiLogic.CUTI) "Murid sedang cuti. Akhiri cuti lewat tombol Aktifkan Lagi di detail murid dulu untuk membuat jadwal."
                                        else "Murid Nonaktif. Aktifkan murid lebih dulu untuk membuat jadwal."
                                    )
                                    return@Button
                                }
                                nav.navigate("jadwal_form?muridId=${m.id}")
                            },
                            enabled = m.status == "Aktif"
                        ) { Text("Buat Jadwal") }
                    }
                }
            )
        }
        Spacer(Modifier.height(16.dp))
    }
}

@Composable
fun MuridFormScreen(vm: AppViewModel, nav: NavHostController, id: String?) {
    val murid by vm.murid.collectAsStateWithLifecycle()
    val jenjang by vm.jenjang.collectAsStateWithLifecycle()
    val kelasList by vm.kelas.collectAsStateWithLifecycle()
    val existing = murid.find { it.id == id }
    val draftPrefix = "murid_form:${id ?: "new"}"
    var nama by rememberFormDraft(vm.formDrafts, "$draftPrefix:nama") { existing?.nama ?: "" }
    var jenjangId by rememberFormDraft(vm.formDrafts, "$draftPrefix:jenjangId") { existing?.jenjangId?.toString() ?: "" }
    var kelas by rememberFormDraft(vm.formDrafts, "$draftPrefix:kelas") { existing?.kelas ?: "" }
    var alamat by rememberFormDraft(vm.formDrafts, "$draftPrefix:alamat") { existing?.alamat ?: "" }
    var telepon by rememberFormDraft(vm.formDrafts, "$draftPrefix:telepon") { existing?.telepon ?: "" }
    var catatan by rememberFormDraft(vm.formDrafts, "$draftPrefix:catatan") { existing?.catatan ?: "" }
    var namaWali by rememberFormDraft(vm.formDrafts, "$draftPrefix:namaWali") { existing?.namaWali ?: "" }

    ScreenColumn {
        Text(if (id == null) "Tambah Murid" else "Ubah Murid", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        AppTextField("Nama", nama, { nama = it }, required = true)
        val jOptions = listOf("" to "Pilih jenjang") + jenjang.map { it.id.toString() to it.nama }
        DropdownField("Jenjang", jOptions, jenjangId, { jenjangId = it })
        val kOptions = listOf("" to "Pilih kelas") + kelasList.map { it.nama to it.nama }
        DropdownField("Kelas", kOptions, kelas, { kelas = it })
        InfoNote("Nama bebas, mis. 4A, Mahasiswa, IELTS, CPNS", tone = InfoTone.Neutral)
        AppTextField("Alamat / lokasi belajar", alamat, { alamat = it }, singleLine = false)
        AppTextField("Telepon/WhatsApp", telepon, { telepon = it }, phone = true, supportingText = "Contoh: 0812…")
        AppTextField("Nama wali (opsional)", namaWali, { namaWali = it })
        AppTextField("Catatan", catatan, { catatan = it }, singleLine = false)
        Spacer(Modifier.height(8.dp))
        Button(onClick = {
            vm.saveMurid(id, nama, jenjangId.toIntOrNull(), kelas, alamat, telepon, catatan, namaWali) { savedId ->
                if (savedId != null) {
                    vm.formDrafts.clearPrefix("$draftPrefix:")
                    if (id == null) nav.navigate("murid_detail/$savedId") { popUpTo("murid_form") { inclusive = true } }
                    else nav.popBackStack()
                }
            }
        }, modifier = Modifier.fillMaxWidth()) { Text("Simpan") }
        Spacer(Modifier.height(16.dp))
    }
}

@Composable
fun MuridDetailScreen(vm: AppViewModel, nav: NavHostController, id: String) {
    val context = LocalContext.current
    val murid by vm.murid.collectAsStateWithLifecycle()
    val jadwal by vm.jadwal.collectAsStateWithLifecycle()
    val presensi by vm.presensi.collectAsStateWithLifecycle()
    val ketidakhadiran by vm.ketidakhadiran.collectAsStateWithLifecycle()
    val presensiBelumDitagih by vm.presensiBelumDitagih.collectAsStateWithLifecycle()
    val tagihan by vm.tagihan.collectAsStateWithLifecycle()
    val pembayaran by vm.pembayaranTagihan.collectAsStateWithLifecycle()
    var confirmDelete by remember { mutableStateOf(false) }
    var confirmStatus by remember { mutableStateOf(false) }
    var showCutiDialog by remember { mutableStateOf(false) }
    var showUbahKembali by remember { mutableStateOf(false) }
    var confirmAktifKembali by remember { mutableStateOf(false) }
    var confirmNonaktifCuti by remember { mutableStateOf(false) }
    var tanggalKembali by rememberFormDraft(vm.formDrafts, "murid_detail:$id:tanggalKembali") { "" }
    val m = murid.find { it.id == id }

    if (m == null) {
        EmptyNotice("Murid tidak ditemukan.")
        return
    }
    val jadwalMurid = jadwal.filter { it.muridId == id }
    val bisaDitagih = presensiBelumDitagih.any { it.muridId == id }
    val presensiMurid = presensi.filter { it.muridId == id }.sortedByDescending { it.tanggal }
    val ketidakhadiranMurid = ketidakhadiran.filter { it.muridId == id }.sortedByDescending { it.tanggal }
    val ringkasanKehadiran = AttendanceLogic.ringkasanKehadiran(presensiMurid.size, ketidakhadiranMurid)
    val jadwalAktifCount = jadwalMurid.count { it.status == "Aktif" }
    val blokirJadwalMessage = if (m.status == CutiLogic.CUTI) {
        "Murid sedang cuti. Akhiri cuti lewat tombol Aktifkan Lagi di detail murid dulu untuk membuat jadwal."
    } else {
        "Murid nonaktif. Aktifkan murid lebih dulu untuk membuat jadwal."
    }
    val tagihanMurid = tagihan.filter { it.muridId == id }.sortedBy { it.createdAt }
    val bayarIds = tagihanMurid.map { it.id }.toSet()
    val totalTagihan = tagihanMurid.sumOf { it.total }
    val totalBayar = pembayaran.filter { it.tagihanId in bayarIds }.sumOf { it.nominal }
    val acc = rememberAccordionState(id)
    val biodataSummary = listOf(
        if (m.status == CutiLogic.CUTI) CutiLogic.CUTI else m.status,
        jenjangKelasLabel(vm.jenjangName(m.jenjangId), m.kelas)
    ).filter { it.isNotBlank() }.joinToString(" · ")
    val belumLunasCount = tagihanMurid.count { t ->
        Billing.statusBayar(t.total, pembayaran.filter { it.tagihanId == t.id }.sumOf { it.nominal }) != Billing.STATUS_LUNAS
    }

    ScreenColumn {
        // Aksi utama di luar accordion agar tetap terlihat saat semua bagian tertutup.
        Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Button(
                onClick = {
                    if (m.status != CutiLogic.AKTIF) vm.showSnack(blokirJadwalMessage)
                    else nav.navigate("jadwal_form?muridId=${m.id}")
                },
                enabled = m.status == CutiLogic.AKTIF,
                modifier = Modifier.fillMaxWidth()
            ) { Text("Buat Jadwal") }
            if (m.status != CutiLogic.AKTIF) {
                Text(
                    blokirJadwalMessage,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error
                )
            }
            if (bisaDitagih) Button(onClick = {
                vm.keuanganTab.value = 0
                vm.buatTagihanFilterMurid.value = m.id
                vm.buatTagihanSejak.value = ""
                vm.buatTagihanSampai.value = ""
                vm.setFromDashboard(null)
                nav.navigate("keuangan")
            }, modifier = Modifier.fillMaxWidth()) { Text("Buat Tagihan") }
        }
        AccordionCard(
            title = "Biodata",
            summary = biodataSummary,
            expanded = acc.isOpen(0),
            onToggle = { acc.toggle(0) }
        ) {
            LabelValue("Nama", m.nama)
            LabelValue("Jenjang", vm.jenjangName(m.jenjangId))
            LabelValue("Kelas", m.kelas)
            LabelValue("Alamat", m.alamat)
            LabelValue("Telepon", m.telepon)
            LabelValue("Nama wali", m.namaWali)
            LabelValue("Catatan", m.catatan)
            LabelValue("Status", if (m.status == CutiLogic.CUTI) CutiLogic.labelCuti(m.cutiKembali) else m.status)
            if (m.status == CutiLogic.CUTI) {
                LabelValue("Mulai cuti", m.cutiMulai?.let { Formats.tanggalIndonesia(it) } ?: "-")
                LabelValue("Kembali les", m.cutiKembali?.let { Formats.tanggalIndonesia(it) } ?: "-")
            }
            Spacer(Modifier.height(6.dp))
            Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Button(onClick = { nav.navigate("murid_form?id=${m.id}") }, modifier = Modifier.fillMaxWidth()) { Text("Ubah") }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    when (m.status) {
                        CutiLogic.AKTIF -> OutlinedButton(onClick = { confirmStatus = true }, modifier = Modifier.weight(1f)) {
                            Text("Nonaktifkan")
                        }
                        CutiLogic.CUTI -> OutlinedButton(onClick = { confirmNonaktifCuti = true }, modifier = Modifier.weight(1f)) {
                            Text("Nonaktifkan")
                        }
                        else -> OutlinedButton(onClick = { confirmStatus = true }, modifier = Modifier.weight(1f)) {
                            Text("Aktifkan")
                        }
                    }
                    DangerOutlinedButton(
                        text = "Hapus",
                        onClick = { confirmDelete = true },
                        modifier = Modifier.weight(1f)
                    )
                }
                if (m.status == CutiLogic.AKTIF) {
                    OutlinedButton(
                        onClick = {
                            tanggalKembali = LocalDate.now().plusDays(7).toString()
                            showCutiDialog = true
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("Mulai Cuti") }
                }
                if (m.status == CutiLogic.CUTI) {
                    Button(onClick = { confirmAktifKembali = true }, modifier = Modifier.fillMaxWidth()) { Text("Aktifkan Lagi") }
                    OutlinedButton(
                        onClick = {
                            tanggalKembali = m.cutiKembali.orEmpty()
                            showUbahKembali = true
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("Ubah Tanggal Kembali Les") }
                    InfoNote(
                        "Murid sedang cuti. Jadwal yang dinonaktifkan karena cuti akan aktif lagi saat murid diaktifkan kembali.",
                        tone = InfoTone.Info
                    )
                }
            }
            Spacer(Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                OutlinedButton(
                    onClick = {
                        try {
                            context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:${m.telepon.trim()}")))
                        } catch (e: Exception) {
                            vm.showSnack("Tidak ada aplikasi telepon di HP ini.")
                        }
                    },
                    enabled = m.telepon.isNotBlank(),
                    modifier = Modifier.weight(1f)
                ) { Text("Telepon", maxLines = 1) }
                OutlinedButton(
                    onClick = { WaSender.open(context, m.telepon, "") { vm.showSnack(it) } },
                    enabled = Formats.normalizePhone(m.telepon) != null,
                    modifier = Modifier.weight(1f)
                ) { Text("Kirim WA", maxLines = 1) }
            }
        }
        AccordionCard(
            title = "Daftar Jadwal",
            summary = DetailRingkasan.jadwal(jadwalMurid.size, jadwalAktifCount),
            expanded = acc.isOpen(1),
            onToggle = { acc.toggle(1) }
        ) {
            if (jadwalMurid.isEmpty()) EmptyNotice("Belum ada jadwal untuk murid ini.")
            for (j in jadwalMurid.sortedWith(compareBy({ it.hari }, { it.jamMulai }))) {
                val cutiSuffix = if (j.nonaktifKarenaCuti) " karena cuti" else ""
                RowItem(
                    title = "${Formats.namaHari(j.hari)} ${Formats.jam(j.jamMulai)}–${Formats.jam(j.jamSelesai)} · ${vm.mapelName(j.mapelId)}",
                    subtitle = "Tutor: ${vm.tutorName(j.tutorId)} · Tarif ${Formats.rupiah(j.tarifMurid)} · Honor ${Formats.rupiah(j.honorTutor)} · ${j.status}$cutiSuffix",
                    subtitleAnnotated = segmentedErrorText(
                        "Tutor: " to false,
                        vm.tutorName(j.tutorId) to (j.tutorId == null),
                        " · Tarif ${Formats.rupiah(j.tarifMurid)} · Honor ${Formats.rupiah(j.honorTutor)} · ${j.status}$cutiSuffix" to false
                    ),
                    onClick = { nav.navigate("jadwal_detail/${j.id}") }
                )
            }
        }

        AccordionCard(
            title = "Ringkasan Kehadiran",
            summary = DetailRingkasan.kehadiran(
                ringkasanKehadiran.hadir, ringkasanKehadiran.izin, ringkasanKehadiran.sakit, ringkasanKehadiran.alpa
            ),
            expanded = acc.isOpen(2),
            onToggle = { acc.toggle(2) }
        ) {
            LabelValue("Hadir", ringkasanKehadiran.hadir.toString())
            LabelValue("Izin", ringkasanKehadiran.izin.toString(), valueColor = if (ringkasanKehadiran.izin > 0) MaterialTheme.colorScheme.error else Color.Unspecified)
            LabelValue("Sakit", ringkasanKehadiran.sakit.toString(), valueColor = if (ringkasanKehadiran.sakit > 0) MaterialTheme.colorScheme.error else Color.Unspecified)
            LabelValue("Alpa", ringkasanKehadiran.alpa.toString(), valueColor = if (ringkasanKehadiran.alpa > 0) MaterialTheme.colorScheme.error else Color.Unspecified)
        }

        AccordionCard(
            title = "Riwayat Kehadiran",
            summary = DetailRingkasan.riwayat(presensiMurid.size + ketidakhadiranMurid.size),
            expanded = acc.isOpen(3),
            onToggle = { acc.toggle(3) }
        ) {
            if (presensiMurid.isEmpty() && ketidakhadiranMurid.isEmpty()) {
                EmptyNotice("Belum ada riwayat kehadiran untuk murid ini.")
            }
            val riwayat = buildList {
                for (p in presensiMurid) add(Triple(p.tanggal, 0, p.id))
                for (k in ketidakhadiranMurid) add(Triple(k.tanggal, 1, k.id))
            }.sortedWith(compareByDescending<Triple<String, Int, String>> { it.first }.thenBy { it.second })
            for ((tanggal, jenis, rid) in riwayat) {
                if (jenis == 0) {
                    val p = presensiMurid.first { it.id == rid }
                    RowItem(
                        title = "${Formats.tanggalIndonesia(p.tanggal)} · Hadir · ${vm.mapelName(p.mapelId)}",
                        subtitle = "Tutor: ${vm.tutorName(p.tutorId)} · ${Formats.rupiah(p.tarifMurid)} · ${p.catatan.ifBlank { "Tanpa catatan" }}",
                        subtitleAnnotated = segmentedErrorText(
                            "Tutor: " to false,
                            vm.tutorName(p.tutorId) to (p.tutorId == null),
                            " · ${Formats.rupiah(p.tarifMurid)} · ${p.catatan.ifBlank { "Tanpa catatan" }}" to false
                        ),
                        onClick = { nav.navigate("presensi_form?jadwalId=${p.jadwalId}&presensiId=${p.id}&tanggal=${p.tanggal}") }
                    )
                } else {
                    val k = ketidakhadiranMurid.first { it.id == rid }
                    val j = vm.jadwalAny.value.find { it.id == k.jadwalId }
                    RowItem(
                        title = "${Formats.tanggalIndonesia(k.tanggal)} · ${k.status}",
                        titleAnnotated = segmentedErrorText(
                            Formats.tanggalIndonesia(k.tanggal) to false,
                            " · ${k.status}" to AttendanceLogic.isTidakHadir(k.status)
                        ),
                        subtitle = "${j?.let { vm.mapelName(it.mapelId) } ?: "-"} · ${k.catatan.ifBlank { "Tanpa catatan" }}",
                        onClick = { nav.navigate("presensi_form?jadwalId=${k.jadwalId}&tanggal=${k.tanggal}&sesiKey=${k.sesiKey}&ketidakhadiranId=${k.id}") }
                    )
                }
            }
        }

        AccordionCard(
            title = "Tagihan dan Pembayaran",
            summary = DetailRingkasan.tagihan(tagihanMurid.size, belumLunasCount),
            expanded = acc.isOpen(4),
            onToggle = { acc.toggle(4) }
        ) {
            if (tagihanMurid.isEmpty()) EmptyNotice("Belum ada tagihan.")
            for (t in tagihanMurid) {
                val paid = pembayaran.filter { it.tagihanId == t.id }.sumOf { it.nominal }
                RowItem(
                    title = "${t.nomor} · ${Billing.statusBayar(t.total, paid)}",
                    subtitle = "${Formats.tanggalIndonesia(t.periodeMulai)}–${Formats.tanggalIndonesia(t.periodeAkhir)} · Total ${Formats.rupiah(t.total)} · Dibayar ${Formats.rupiah(paid)}",
                    onClick = { nav.navigate("tagihan_detail/${t.id}") }
                )
            }
            if (tagihanMurid.isNotEmpty()) {
                SummaryBlock(title = "Ringkasan Tagihan") {
                    LabelValue("Total tagihan", Formats.rupiah(totalTagihan))
                    LabelValue("Total pembayaran", Formats.rupiah(totalBayar))
                    LabelValue("Selisih bayar", Formats.rupiah(totalBayar - totalTagihan))
                }
            }
        }
        Spacer(Modifier.height(16.dp))
    }

    if (confirmStatus) {
        ConfirmDialog(
            title = if (m.status == CutiLogic.AKTIF) "Nonaktifkan murid?" else "Aktifkan murid?",
            text = if (m.status == CutiLogic.AKTIF) "Semua jadwal murid ini akan ikut Nonaktif. Saat diaktifkan kembali, jadwal tetap Nonaktif dan dapat diaktifkan manual."
            else "Murid kembali Aktif. Jadwal yang Nonaktif tidak otomatis aktif.",
            onConfirm = { vm.setMuridStatus(m.id, if (m.status == CutiLogic.AKTIF) "Nonaktif" else "Aktif") },
            onDismiss = { confirmStatus = false }
        )
    }
    if (showCutiDialog) {
        val error = CutiLogic.validasiMulaiCuti(tanggalKembali, LocalDate.now())
        AlertDialog(
            onDismissRequest = { showCutiDialog = false },
            title = { Text("Cuti Sementara") },
            text = {
                Column {
                    DateField("Tanggal kembali les", tanggalKembali, { tanggalKembali = it })
                    Text(
                        "$jadwalAktifCount jadwal aktif akan dinonaktifkan selama cuti. Jadwal yang sudah nonaktif sebelumnya tetap nonaktif.",
                        style = MaterialTheme.typography.bodySmall
                    )
                    if (error != null) {
                        Spacer(Modifier.height(4.dp))
                        Text(error, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        vm.formDrafts.clearKey("murid_detail:${m.id}:tanggalKembali")
                        vm.mulaiCutiMurid(m.id, tanggalKembali) { showCutiDialog = false }
                    },
                    enabled = error == null
                ) { Text("Mulai Cuti") }
            },
            dismissButton = { TextButton(onClick = { showCutiDialog = false }) { Text("Batal") } }
        )
    }
    if (showUbahKembali) {
        val error = CutiLogic.validasiUbahTanggalKembali(tanggalKembali, m.cutiMulai, LocalDate.now())
        AlertDialog(
            onDismissRequest = { showUbahKembali = false },
            title = { Text("Ubah Tanggal Kembali Les") },
            text = {
                Column {
                    DateField("Tanggal kembali les", tanggalKembali, { tanggalKembali = it })
                    if (error != null) {
                        Spacer(Modifier.height(4.dp))
                        Text(error, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        vm.formDrafts.clearKey("murid_detail:${m.id}:tanggalKembali")
                        vm.ubahTanggalKembaliCuti(m.id, tanggalKembali) { showUbahKembali = false }
                    },
                    enabled = error == null
                ) { Text("Simpan") }
            },
            dismissButton = { TextButton(onClick = { showUbahKembali = false }) { Text("Batal") } }
        )
    }
    if (confirmAktifKembali) {
        ConfirmDialog(
            title = "Aktifkan lagi murid?",
            text = "Murid akan aktif lagi. Jadwal yang dinonaktifkan karena cuti ikut aktif lagi; jadwal yang sudah nonaktif sebelumnya tetap nonaktif. Riwayat kehadiran, tagihan, dan honor tidak berubah.",
            confirmLabel = "Aktifkan Lagi",
            onConfirm = { vm.aktifkanKembaliMurid(m.id) { confirmAktifKembali = false } },
            onDismiss = { confirmAktifKembali = false }
        )
    }
    if (confirmNonaktifCuti) {
        ConfirmDialog(
            title = "Nonaktifkan murid?",
            text = "Cuti diakhiri dan murid menjadi Nonaktif. Semua jadwal tetap nonaktif dan bisa diaktifkan satu per satu setelah murid aktif kembali.",
            confirmLabel = "Nonaktifkan",
            onConfirm = { vm.setMuridStatus(m.id, CutiLogic.NONAKTIF) },
            onDismiss = { confirmNonaktifCuti = false }
        )
    }
    if (confirmDelete) {
        ConfirmDialog(
            title = "Hapus murid?",
            text = "Murid yang belum punya riwayat jadwal/tagihan akan dihapus permanen. Murid yang masih punya riwayat akan disimpan di riwayat agar tagihan dan honor lama tetap utuh.",
            confirmLabel = "Hapus",
            onConfirm = { vm.deleteMurid(m.id) { nav.popBackStack() } },
            onDismiss = { confirmDelete = false }
        )
    }
}
