package com.lespri.app.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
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
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import com.lespri.app.domain.CutiLogic
import com.lespri.app.domain.Formats
import com.lespri.app.domain.PengecualianLogic
import com.lespri.app.domain.ScheduleLogic
import com.lespri.app.ui.AppViewModel
import com.lespri.app.ui.AccordionCard
import com.lespri.app.ui.ConfirmDialog
import com.lespri.app.ui.EmptyNotice
import com.lespri.app.ui.InfoNote
import com.lespri.app.ui.InfoTone
import com.lespri.app.ui.LabelValue
import com.lespri.app.ui.RowItem
import com.lespri.app.ui.ScreenColumn
import com.lespri.app.ui.SectionCard
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalDateTime

@Composable
fun DashboardScreen(vm: AppViewModel, nav: NavHostController) {
    val stats by vm.dashboardStats.collectAsStateWithLifecycle()
    val jadwal by vm.jadwal.collectAsStateWithLifecycle()
    val murid by vm.murid.collectAsStateWithLifecycle()
    val tutor by vm.tutor.collectAsStateWithLifecycle()
    val presensi by vm.presensi.collectAsStateWithLifecycle()
    val ketidakhadiran by vm.ketidakhadiran.collectAsStateWithLifecycle()
    val pengecualian by vm.pengecualian.collectAsStateWithLifecycle()
    val mapel by vm.mapel.collectAsStateWithLifecycle()
    val tagihan by vm.tagihan.collectAsStateWithLifecycle()
    val presensiBelumDibayarHonor by vm.presensiBelumDibayarHonor.collectAsStateWithLifecycle()
    val pembayaranTagihan by vm.pembayaranTagihan.collectAsStateWithLifecycle()
    val pembayaranHonor by vm.pembayaranHonor.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var nonaktifTarget by remember { mutableStateOf<String?>(null) }
    var cutiTarget by remember { mutableStateOf<String?>(null) }
    var openSection by rememberSaveable { mutableStateOf(0) }

    fun toggleSection(index: Int) {
        openSection = if (openSection == index) -1 else index
    }

    val isEmptyDb = murid.isEmpty() && tutor.isEmpty() && mapel.isEmpty() && jadwal.isEmpty() && presensi.isEmpty() && tagihan.isEmpty()

    // Aksi Cepat: hanya tombol yang relevan dengan kondisi data saat ini.
    val adaMuridAktif = murid.any { it.status == "Aktif" }
    val adaTagihanBelumLunas = stats.tagihanBelumLunasCount > 0
    val adaHonorBelumDibayar = presensiBelumDibayarHonor.any { it.tutorId != null }
    val adaData = murid.isNotEmpty() || tutor.isNotEmpty() || mapel.isNotEmpty() ||
        jadwal.isNotEmpty() || presensi.isNotEmpty() || tagihan.isNotEmpty() ||
        pembayaranTagihan.isNotEmpty() || pembayaranHonor.isNotEmpty()
    val quickActions = buildList<Pair<String, () -> Unit>> {
        if (adaMuridAktif) add("Buat Jadwal" to { nav.navigate("jadwal_form") })
        add("Tambah Murid" to { nav.navigate("murid_form") })
        add("Tambah Tutor" to { nav.navigate("tutor_form") })
        if (adaTagihanBelumLunas) add("Catat Pembayaran" to {
            vm.keuanganTab.value = 1
            vm.tagihanFilterStatus.value = com.lespri.app.domain.Billing.FILTER_BELUM_LUNAS
            vm.tagihanFilterMurid.value = "Semua"
            vm.tagihanSearch.value = ""
            vm.setFromDashboard("tagihan")
            nav.navigate("keuangan")
        })
        if (adaHonorBelumDibayar) add("Bayar Honor Tutor" to {
            vm.keuanganTab.value = 2
            vm.honorFilterTutor.value = "Semua"
            vm.honorFilterAwal.value = ""
            vm.honorFilterAkhir.value = ""
            vm.setFromDashboard("honor")
            nav.navigate("keuangan")
        })
        if (adaData) add("Backup Data" to { nav.navigate("csv") })
    }

    val tindakanCount = listOf(
        stats.presensiBelumDitagih,
        stats.tagihanBelumLunasCount,
        stats.jadwalTanpaTutor,
        stats.muridTanpaJadwal
    ).count { it > 0 } + if (stats.honorTerutang != 0) 1 else 0
    val tindakanSummary = if (tindakanCount == 0) {
        "Tidak ada yang perlu dikerjakan"
    } else {
        "$tindakanCount perlu dikerjakan"
    }

    ScreenColumn {
        // 1. Aksi Cepat (paling atas, terbuka secara default sebagai accordion pertama)
        if (quickActions.isNotEmpty()) {
            AccordionCard(
                title = "Aksi Cepat",
                summary = "${quickActions.size} aksi",
                expanded = openSection == 0,
                onToggle = { toggleSection(0) }
            ) {
                Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    quickActions.forEach { (label, action) ->
                        OutlinedButton(onClick = action, modifier = Modifier.fillMaxWidth()) { Text(label) }
                    }
                }
            }
        }

        if (isEmptyDb) {
            SectionCard("Belum ada data?") {
                Text("Belum ada data. Tambah murid pertama atau pulihkan dari file backup.")
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(onClick = { nav.navigate("murid_form") }) { Text("Tambah Murid") }
                    OutlinedButton(onClick = { nav.navigate("csv") }) { Text("Pulihkan dari Backup") }
                }
            }
        }

        // 2. Jadwal hari ini (occurrence efektif: rutin yang tidak dikecualikan + sesi pengganti)
        val today = LocalDate.now()
        val todayKey = today.toString()
        val now = LocalDateTime.now()
        val todayList = PengecualianLogic.effectiveOccurrencesForDate(jadwal, pengecualian, today)
        data class TodayItem(
            val occ: com.lespri.app.domain.SessionOccurrence,
            val jadwal: com.lespri.app.data.Jadwal,
            val sesiKey: String,
            val eligible: Boolean,
            val ended: Boolean,
            val ongoing: Boolean,
            val started: Boolean,
            val hasPresensi: Boolean,
            val absenStatus: String?
        )
        val todayItems = todayList.mapNotNull { occ ->
            val j = jadwal.find { it.id == occ.jadwalId } ?: return@mapNotNull null
            val sesiKey = PengecualianLogic.sesiKeyFor(occ.pengganti, occ.pengecualianId)
            val createdAt = Formats.parseIsoDateTime(j.createdAt)
            val startTime = Formats.parseTime(occ.jamMulai)
            val endTime = Formats.parseTime(occ.jamSelesai)
            val startDt = startTime?.let { LocalDateTime.of(today, it) }
            val endDt = endTime?.let { LocalDateTime.of(today, it) }
            val eligible = endDt != null && (createdAt == null || !endDt.isBefore(createdAt))
            val ended = endDt != null && !endDt.isAfter(now)
            val ongoing = startDt != null && endDt != null && !now.isBefore(startDt) && now.isBefore(endDt)
            val started = startDt != null && !now.isBefore(startDt)
            val hasPresensi = presensi.any { it.jadwalId == j.id && it.tanggal == todayKey && it.sesiKey == sesiKey }
            val absenStatus = ketidakhadiran.find { it.jadwalId == j.id && it.tanggal == todayKey && it.sesiKey == sesiKey }?.status
            TodayItem(occ, j, sesiKey, eligible, ended, ongoing, started, hasPresensi, absenStatus)
        }
        val belumPresensiCount = todayItems.count { it.eligible && it.ended && !it.hasPresensi && it.absenStatus == null }
        AccordionCard(
            title = "Jadwal Hari Ini (${Formats.namaHari(today.dayOfWeek.value)})",
            summary = "${todayItems.size} sesi · $belumPresensiCount belum presensi",
            expanded = openSection == 1,
            onToggle = { toggleSection(1) }
        ) {
            if (todayItems.isEmpty()) EmptyNotice("Tidak ada jadwal aktif untuk hari ini.")
            for (item in todayItems) {
                val occ = item.occ
                val j = item.jadwal
                val ex = occ.pengecualianId?.let { id -> pengecualian.find { it.id == id } }
                val tutorEfektif = if (occ.pengganti && ex != null) PengecualianLogic.effectivePenggantiTutor(j, ex) else j.tutorId
                val badge = when {
                    item.ongoing && item.eligible -> "Sedang berlangsung"
                    item.absenStatus != null -> item.absenStatus
                    item.eligible && item.ended && !item.hasPresensi -> "Terlewat"
                    else -> null
                }
                val m = murid.find { it.id == j.muridId }
                val t = tutor.find { it.id == tutorEfektif }
                val asalText = occ.tanggalAsal?.let { " · Sesi pengganti dari ${Formats.tanggalIndonesia(it.toString())}" } ?: ""
                RowItem(
                    title = "${Formats.jam(occ.jamMulai)}–${Formats.jam(occ.jamSelesai)} · ${m?.nama ?: "-"}",
                    subtitle = (if (occ.pengganti) "Sesi Pengganti · " else "") + "${vm.mapelName(j.mapelId)} · Tutor: ${vm.tutorName(tutorEfektif)} · ${j.status}$asalText",
                    trailing = {
                        Column(horizontalAlignment = androidx.compose.ui.Alignment.End) {
                            if (badge != null) {
                                Text(
                                    badge,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (badge == "Terlewat") MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
                                )
                            }
                            if (item.eligible) {
                                val sesiKeyParam = if (occ.pengganti) "&sesiKey=${occ.pengecualianId}" else ""
                                Button(
                                    onClick = {
                                        nav.navigate("presensi_form?jadwalId=${j.id}&tanggal=$todayKey$sesiKeyParam")
                                    },
                                    enabled = j.status == "Aktif" && item.ended && !item.hasPresensi && item.absenStatus == null
                                ) { Text(if (item.hasPresensi) "Sudah diisi" else if (item.absenStatus != null) "Sudah dicatat" else if (item.ended) "Catat Kehadiran" else if (item.started) "Sesi belum selesai" else "Belum mulai", maxLines = 1) }
                            }
                        }
                    }
                )
                val phone = t?.telepon?.let { Formats.normalizePhone(it) }
                OutlinedButton(
                    onClick = {
                        scope.launch {
                            val (link, msg) = vm.reminder30Message(
                                j,
                                jamMulaiOverride = if (occ.pengganti) occ.jamMulai else null,
                                tutorIdOverride = if (occ.pengganti) tutorEfektif else null
                            )
                            if (link != null) {
                                try {
                                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(link)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                                } catch (e: Exception) {
                                    vm.showSnack("WhatsApp tidak bisa dibuka. Salin pesan ini lalu kirim manual: $msg")
                                }
                            } else {
                                vm.showSnack("Nomor WhatsApp tutor belum ada atau tidak valid. Lengkapi di data tutor.")
                            }
                        }
                    },
                    enabled = tutorEfektif != null && phone != null,
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Kirim pengingat WA", maxLines = 1) }
                if (occ.pengganti && occ.pengecualianId != null) {
                    OutlinedButton(
                        onClick = { nav.navigate("pengecualian_form?jadwalId=${j.id}&id=${occ.pengecualianId}") },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("Ubah Pengganti / Batalkan Sesi", maxLines = 1) }
                } else {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                        TextButton(onClick = { nonaktifTarget = j.id }) { Text("Nonaktifkan") }
                    }
                }
            }
            if (todayItems.isNotEmpty()) {
                Spacer(Modifier.height(6.dp))
                InfoNote(
                    "Izin notifikasi belum aktif, jadi pengingat otomatis tidak muncul. Gunakan tombol Kirim pengingat WA untuk mengirim manual. Sesi yang diliburkan atau dibatalkan tidak ditampilkan di sini.",
                    tone = InfoTone.Neutral
                )
            }
        }

        // 3. Perlu ditindaklanjuti
        AccordionCard(
            title = "Perlu Dikerjakan",
            summary = tindakanSummary,
            expanded = openSection == 2,
            onToggle = { toggleSection(2) }
        ) {
            FollowUpRow("Presensi belum ditagih", stats.presensiBelumDitagih.toString(), "Kelola") {
                vm.keuanganTab.value = 0
                vm.buatTagihanFilterMurid.value = "Semua"
                vm.buatTagihanSejak.value = ""
                vm.buatTagihanSampai.value = ""
                vm.setFromDashboard("presensi")
                nav.navigate("keuangan")
            }
            FollowUpRow("Tagihan belum lunas", "${stats.tagihanBelumLunasCount} tagihan · ${Formats.rupiah(stats.tagihanBelumLunasTotal)}", "Kelola") {
                vm.keuanganTab.value = 1
                vm.tagihanFilterStatus.value = com.lespri.app.domain.Billing.FILTER_BELUM_LUNAS
                vm.tagihanFilterMurid.value = "Semua"
                vm.tagihanSearch.value = ""
                vm.setFromDashboard("tagihan")
                nav.navigate("keuangan")
            }
            FollowUpRow("Honor tutor belum dibayar", Formats.rupiah(stats.honorTerutang), "Kelola") {
                vm.keuanganTab.value = 2
                vm.honorFilterTutor.value = "Semua"
                vm.honorFilterAwal.value = ""
                vm.honorFilterAkhir.value = ""
                vm.setFromDashboard("honor")
                nav.navigate("keuangan")
            }
            FollowUpRow("Jadwal Aktif tanpa tutor", stats.jadwalTanpaTutor.toString(), "Kelola") {
                vm.jadwalFilterHari.value = "Semua"
                vm.jadwalFilterTutor.value = "Semua"
                vm.jadwalFilterMurid.value = "Semua"
                vm.jadwalFilterMapel.value = "Semua"
                vm.jadwalFilterStatus.value = "Aktif"
                vm.jadwalFilterTanpaTutor.value = true
                vm.setFromDashboard("jadwal")
                nav.navigate("jadwal")
            }
            FollowUpRow("Murid Aktif tanpa jadwal", stats.muridTanpaJadwal.toString(), "Kelola") {
                vm.muridSearch.value = ""
                vm.muridFilterStatus.value = "Aktif"
                vm.muridFilterJenjang.value = "Semua"
                vm.muridFilterKelas.value = "Semua"
                vm.muridFilterJadwal.value = "Belum punya"
                vm.setFromDashboard("murid")
                nav.navigate("murid")
            }
        }

        // 3b. Cuti berakhir: pengingat aktifkan kembali murid
        val cutiBerakhir = murid.filter {
            it.status == CutiLogic.CUTI && CutiLogic.cutiSudahBerakhir(it.cutiKembali, today)
        }
        if (cutiBerakhir.isNotEmpty()) {
            SectionCard("Cuti Sudah Berakhir") {
                for (k in cutiBerakhir) {
                    RowItem(
                        title = k.nama,
                        subtitle = "Kembali les ${Formats.tanggalIndonesia(k.cutiKembali.orEmpty())}",
                        trailing = {
                            Button(onClick = { cutiTarget = k.id }) { Text("Aktifkan Lagi", maxLines = 1) }
                        }
                    )
                }
            }
        }

        // 4. Peringatan dasar dengan CTA
        if (stats.backupWarning) {
            AccordionCard(
                title = "Peringatan",
                summary = "Perlu backup",
                expanded = openSection == 3,
                onToggle = { toggleSection(3) }
            ) {
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.4f))) {
                    Column(Modifier.padding(10.dp)) {
                        Text("Backup terakhir lebih dari 7 hari atau belum pernah dibuat.", fontWeight = FontWeight.SemiBold)
                        Spacer(Modifier.height(4.dp))
                        Button(onClick = { nav.navigate("csv") }) { Text("Backup sekarang") }
                    }
                }
            }
        }
        Spacer(Modifier.height(16.dp))
    }

    nonaktifTarget?.let { jId ->
        ConfirmDialog(
            title = "Nonaktifkan jadwal?",
            text = "Jadwal nonaktif tidak dapat diisi presensi baru dan pengingatnya dibatalkan. Riwayat tetap tersimpan.",
            confirmLabel = "Nonaktifkan",
            onConfirm = { vm.setJadwalStatus(jId, "Nonaktif") },
            onDismiss = { nonaktifTarget = null }
        )
    }
    cutiTarget?.let { mId ->
        ConfirmDialog(
            title = "Aktifkan lagi murid?",
            text = "Murid akan aktif lagi. Jadwal yang dinonaktifkan karena cuti ikut aktif lagi; jadwal yang sudah nonaktif sebelumnya tetap nonaktif. Riwayat kehadiran, tagihan, dan honor tidak berubah.",
            confirmLabel = "Aktifkan Lagi",
            onConfirm = { vm.aktifkanKembaliMurid(mId) { cutiTarget = null } },
            onDismiss = { cutiTarget = null }
        )
    }
}

@Composable
private fun FollowUpRow(label: String, value: String, action: String, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
        onClick = onClick,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(
            Modifier.fillMaxWidth().padding(10.dp).heightIn(min = 48.dp),
            verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f)) {
                Text(label, style = MaterialTheme.typography.bodyMedium)
                Text(value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            }
            Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                Text(action, color = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.width(6.dp))
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}
