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
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import com.lespri.app.domain.Billing
import com.lespri.app.domain.Formats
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

@Composable
fun MuridListScreen(vm: AppViewModel, nav: NavHostController) {
    val murid by vm.murid.collectAsStateWithLifecycle()
    val jadwal by vm.jadwal.collectAsStateWithLifecycle()
    val sisaTagihan by vm.sisaTagihanMurid.collectAsStateWithLifecycle()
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
            ChipRow(listOf("Semua" to "Semua", "Aktif" to "Aktif", "Nonaktif" to "Nonaktif"), fStatus, { vm.muridFilterStatus.value = it })
            Text("Status jadwal", style = MaterialTheme.typography.labelMedium)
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
            val tunggakan = sisaTagihan.find { it.muridId == m.id }?.sisa ?: 0
            RowItem(
                title = "${m.nama} · ${m.status}",
                subtitle = listOf(jk, m.telepon.ifBlank { "-" }).filter { it.isNotEmpty() }.joinToString(" · "),
                onClick = { nav.navigate("murid_detail/${m.id}") },
                trailing = {
                    if (fromDash == "murid") {
                        Button(
                            onClick = {
                                if (m.status != "Aktif") {
                                    vm.showSnack("Murid Nonaktif. Aktifkan murid lebih dulu untuk membuat jadwal.")
                                    return@Button
                                }
                                nav.navigate("jadwal_form?muridId=${m.id}")
                            },
                            enabled = m.status == "Aktif"
                        ) { Text("Buat Jadwal") }
                    }
                },
                subtitleExtra = if (tunggakan > 0) {
                    {
                        Text(
                            "Tunggakan ${Formats.rupiah(tunggakan)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                } else null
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
    var nama by remember(id) { mutableStateOf(existing?.nama ?: "") }
    var jenjangId by remember(id) { mutableStateOf(existing?.jenjangId?.toString() ?: "") }
    var kelas by remember(id) { mutableStateOf(existing?.kelas ?: "") }
    var alamat by remember(id) { mutableStateOf(existing?.alamat ?: "") }
    var telepon by remember(id) { mutableStateOf(existing?.telepon ?: "") }
    var catatan by remember(id) { mutableStateOf(existing?.catatan ?: "") }
    var namaWali by remember(id) { mutableStateOf(existing?.namaWali ?: "") }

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
    val presensiBelumDitagih by vm.presensiBelumDitagih.collectAsStateWithLifecycle()
    val tagihan by vm.tagihan.collectAsStateWithLifecycle()
    val pembayaran by vm.pembayaranTagihan.collectAsStateWithLifecycle()
    var confirmDelete by remember { mutableStateOf(false) }
    var confirmStatus by remember { mutableStateOf(false) }
    val m = murid.find { it.id == id }

    if (m == null) {
        EmptyNotice("Murid tidak ditemukan.")
        return
    }
    val jadwalMurid = jadwal.filter { it.muridId == id }
    val bisaDitagih = presensiBelumDitagih.any { it.muridId == id }
    val presensiMurid = presensi.filter { it.muridId == id }.sortedByDescending { it.tanggal }
    val tagihanMurid = tagihan.filter { it.muridId == id }.sortedBy { it.createdAt }
    val bayarIds = tagihanMurid.map { it.id }.toSet()
    val totalTagihan = tagihanMurid.sumOf { it.total }
    val totalBayar = pembayaran.filter { it.tagihanId in bayarIds }.sumOf { it.nominal }

    ScreenColumn {
        SectionCard("Biodata") {
            LabelValue("Nama", m.nama)
            LabelValue("Jenjang", vm.jenjangName(m.jenjangId))
            LabelValue("Kelas", m.kelas)
            LabelValue("Alamat", m.alamat)
            LabelValue("Telepon", m.telepon)
            LabelValue("Nama wali", m.namaWali)
            LabelValue("Catatan", m.catatan)
            LabelValue("Status", m.status)
            Spacer(Modifier.height(6.dp))
            Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Button(onClick = { nav.navigate("murid_form?id=${m.id}") }, modifier = Modifier.fillMaxWidth()) { Text("Ubah") }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedButton(onClick = { confirmStatus = true }, modifier = Modifier.weight(1f)) {
                        Text(if (m.status == "Aktif") "Nonaktifkan" else "Aktifkan")
                    }
                    DangerOutlinedButton(
                        text = "Hapus",
                        onClick = { confirmDelete = true },
                        modifier = Modifier.weight(1f)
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
        Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Button(
                onClick = {
                    if (m.status != "Aktif") vm.showSnack("Murid Nonaktif. Aktifkan murid lebih dulu untuk membuat jadwal.")
                    else nav.navigate("jadwal_form?muridId=${m.id}")
                },
                enabled = m.status == "Aktif",
                modifier = Modifier.fillMaxWidth()
            ) { Text("Buat Jadwal") }
            if (m.status != "Aktif") {
                Text(
                    "Murid Nonaktif. Aktifkan murid lebih dulu untuk membuat jadwal.",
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

        SectionCard("Daftar Jadwal") {
            if (jadwalMurid.isEmpty()) EmptyNotice("Belum ada jadwal untuk murid ini.")
            for (j in jadwalMurid.sortedWith(compareBy({ it.hari }, { it.jamMulai }))) {
                RowItem(
                    title = "${Formats.namaHari(j.hari)} ${Formats.jam(j.jamMulai)}–${Formats.jam(j.jamSelesai)} · ${vm.mapelName(j.mapelId)}",
                    subtitle = "Tutor: ${vm.tutorName(j.tutorId)} · Tarif ${Formats.rupiah(j.tarifMurid)} · Honor ${Formats.rupiah(j.honorTutor)} · ${j.status}",
                    onClick = { nav.navigate("jadwal_detail/${j.id}") }
                )
            }
        }

        SectionCard("Riwayat Pertemuan (Presensi)") {
            if (presensiMurid.isEmpty()) EmptyNotice("Belum ada presensi.")
            for (p in presensiMurid) {
                RowItem(
                    title = "${Formats.tanggalIndonesia(p.tanggal)} · ${vm.mapelName(p.mapelId)}",
                    subtitle = "Tutor: ${vm.tutorName(p.tutorId)} · ${Formats.rupiah(p.tarifMurid)} · ${p.catatan.ifBlank { "Tanpa catatan" }}",
                    onClick = { nav.navigate("presensi_form?jadwalId=${p.jadwalId}&presensiId=${p.id}&tanggal=${p.tanggal}") }
                )
            }
        }

        SectionCard("Tagihan dan Pembayaran") {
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
            title = if (m.status == "Aktif") "Nonaktifkan murid?" else "Aktifkan murid?",
            text = if (m.status == "Aktif") "Semua jadwal murid ini akan ikut Nonaktif. Saat diaktifkan kembali, jadwal tetap Nonaktif dan dapat diaktifkan manual."
            else "Murid kembali Aktif. Jadwal yang Nonaktif tidak otomatis aktif.",
            onConfirm = { vm.setMuridStatus(m.id, if (m.status == "Aktif") "Nonaktif" else "Aktif") },
            onDismiss = { confirmStatus = false }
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
