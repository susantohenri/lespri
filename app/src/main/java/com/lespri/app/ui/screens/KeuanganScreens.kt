package com.lespri.app.ui.screens

import android.content.Intent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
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
import com.lespri.app.data.Presensi
import com.lespri.app.data.Tagihan
import com.lespri.app.domain.Billing
import com.lespri.app.domain.DetailRingkasan
import com.lespri.app.domain.Formats
import com.lespri.app.domain.WaTemplates
import com.lespri.app.ui.AccordionCard
import com.lespri.app.ui.AlertBanner
import com.lespri.app.ui.AppTextField
import com.lespri.app.ui.AppViewModel
import com.lespri.app.ui.ChipRow
import com.lespri.app.ui.DateField
import com.lespri.app.ui.DropdownField
import com.lespri.app.ui.EmptyNotice
import com.lespri.app.ui.InfoNote
import com.lespri.app.ui.InfoTone
import com.lespri.app.ui.LabelValue
import com.lespri.app.ui.RowItem
import com.lespri.app.ui.ScreenColumn
import com.lespri.app.ui.SearchableDropdownField
import com.lespri.app.ui.SectionCard
import com.lespri.app.ui.SectionLabel
import com.lespri.app.ui.SummaryBlock
import com.lespri.app.ui.WaSender
import com.lespri.app.ui.rememberAccordionState
import com.lespri.app.ui.rememberFormDraft
import com.lespri.app.ui.segmentedErrorText
import java.time.LocalDate

@Composable
fun KeuanganScreen(vm: AppViewModel, nav: NavHostController) {
    val tab by vm.keuanganTab.collectAsState()
    val fromDash by vm.fromDashboard.collectAsStateWithLifecycle()
    Box(Modifier.fillMaxSize()) {
        ScreenColumn {
            ChipRow(
                listOf("0" to "Buat Tagihan", "1" to "Lihat Tagihan", "2" to "Bayar Tutor"),
                tab.toString(),
                { vm.keuanganTab.value = it.toInt() }
            )
            when (tab) {
                0 -> BuatTagihanTab(vm, nav)
                1 -> TagihanMuridTab(vm, nav)
                else -> HonorTutorTab(vm, nav)
            }
            if (tab == 1) Spacer(Modifier.height(64.dp))
        }
        // Tombol tambah bulat di kanan bawah: buka tab Buat Tagihan dari daftar Tagihan Murid.
        if (tab == 1) {
            FloatingActionButton(
                onClick = { vm.keuanganTab.value = 0 },
                modifier = Modifier.align(Alignment.BottomEnd).padding(16.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = "Buat tagihan")
            }
        }
    }
}

@Composable
private fun BuatTagihanTab(vm: AppViewModel, nav: NavHostController) {
    val belum by vm.presensiBelumDitagih.collectAsStateWithLifecycle()
    val murid by vm.murid.collectAsStateWithLifecycle()
    val fromDash by vm.fromDashboard.collectAsStateWithLifecycle()
    val fMurid by vm.buatTagihanFilterMurid.collectAsState()
    val sejak by vm.buatTagihanSejak.collectAsState()
    val sampai by vm.buatTagihanSampai.collectAsState()
    val draftPrefix = "keuangan_buat_tagihan"
    var selected by rememberFormDraft(vm.formDrafts, "$draftPrefix:selected") { setOf<String>() }
    var selectedMurid by rememberFormDraft(vm.formDrafts, "$draftPrefix:selectedMurid") { null as String? }
    var catatan by rememberFormDraft(vm.formDrafts, "$draftPrefix:catatan") { "" }
    var issued by remember { mutableStateOf<Pair<String, String?>?>(null) }
    var showFilter by remember { mutableStateOf(false) }

    val filtered = belum.filter { p ->
        (fMurid == "Semua" || p.muridId == fMurid) &&
            (sejak.isBlank() || p.tanggal >= sejak) &&
            (sampai.isBlank() || p.tanggal <= sampai)
    }.sortedWith(compareBy({ it.muridId }, { it.tanggal }))

    // buang pilihan yang sudah tidak tampil
    val visibleIds = filtered.map { it.id }.toSet()
    selected = selected.filter { it in visibleIds }.toSet()
    if (selected.isEmpty()) selectedMurid = null
    val selectedList = filtered.filter { it.id in selected }
    val total = selectedList.sumOf { it.tarifMurid }
    val periode = Billing.periodeTagihan(selectedList.map { it.tanggal })

    if (fromDash == "presensi") {
        SectionCard("Dari Dashboard: Keuangan → Buat Tagihan") {
            Text("Filter awal dari Dashboard: Murid Semua murid · Status sesi Belum ditagih · Sejak–Hingga kosong.")
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                OutlinedButton(onClick = {
                    vm.buatTagihanFilterMurid.value = "Semua"
                    vm.buatTagihanSejak.value = ""
                    vm.buatTagihanSampai.value = ""
                }) { Text("Hapus filter") }
                OutlinedButton(onClick = { vm.clearFromDashboard() }) { Text("Tutup") }
            }
        }
    }
    val activeFilterCount = listOf(fMurid != "Semua", sejak.isNotBlank(), sampai.isNotBlank()).count { it }
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        OutlinedButton(onClick = { showFilter = !showFilter }) { Text(if (showFilter) "Tutup" else "Filter ($activeFilterCount)") }
        if (!showFilter && activeFilterCount > 0) {
            Text(
                "Aktif: Murid ${if (fMurid == "Semua") "Semua" else vm.muridName(fMurid)} · Sejak ${sejak.ifBlank { "-" }} · Hingga ${sampai.ifBlank { "-" }}",
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(start = 8.dp)
            )
        }
    }
    if (showFilter) {
        SectionLabel("Filter status sesi: Belum ditagih (tetap)")
        val muridOptions = listOf("Semua" to "Semua murid") + murid.map { it.id to it.nama }
        SearchableDropdownField("Murid", muridOptions, fMurid, { vm.buatTagihanFilterMurid.value = it; selected = emptySet() })
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            DateField("Sejak", sejak, { vm.buatTagihanSejak.value = it }, modifier = Modifier.weight(1f))
            DateField("Hingga", sampai, { vm.buatTagihanSampai.value = it }, modifier = Modifier.weight(1f))
        }
    }
    if (fMurid != "Semua" || sejak.isNotBlank() || sampai.isNotBlank()) {
        OutlinedButton(onClick = {
            vm.buatTagihanFilterMurid.value = "Semua"
            vm.buatTagihanSejak.value = ""
            vm.buatTagihanSampai.value = ""
        }, modifier = Modifier.fillMaxWidth()) { Text("Hapus filter") }
    }
    if (filtered.isEmpty()) {
        EmptyNotice("Belum ada sesi terlaksana yang bisa ditagih untuk murid dan tanggal ini. Isi presensi dulu setelah sesi selesai.")
    }
    val grouped = filtered.groupBy { it.muridId }
    for ((mId, items) in grouped) {
        val groupIds = items.map { it.id }.toSet()
        val allGroupSelected = groupIds.isNotEmpty() && selected.containsAll(groupIds)
        SectionCard(vm.muridName(mId)) {
            if (selectedMurid == null || selectedMurid == mId) {
                FilledTonalButton(onClick = {
                    if (allGroupSelected) {
                        selected = selected - groupIds
                        if (selected.isEmpty()) selectedMurid = null
                    } else {
                        selected = selected + groupIds
                        selectedMurid = mId
                    }
                }, modifier = Modifier.fillMaxWidth()) {
                    Text(if (allGroupSelected) "Kosongkan pilihan" else "Pilih semua")
                }
            }
            for (p in items) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = p.id in selected, onCheckedChange = { checked ->
                        if (checked) {
                            if (selectedMurid != null && selectedMurid != mId) {
                                vm.showSnack("Satu tagihan hanya untuk satu murid. Pilihan sesi murid sebelumnya dikosongkan.")
                                selected = setOf(p.id)
                            } else selected = selected + p.id
                            selectedMurid = mId
                        } else {
                            selected = selected - p.id
                            if (selected.isEmpty()) selectedMurid = null
                        }
                    })
                    Column(Modifier.weight(1f)) {
                        Text("${Formats.tanggalIndonesia(p.tanggal)} · ${vm.mapelName(p.mapelId)}", style = MaterialTheme.typography.bodyMedium)
                        Text(
                            segmentedErrorText(
                                "Tutor: " to false,
                                vm.tutorName(p.tutorId) to (p.tutorId == null),
                                " · ${Formats.rupiah(p.tarifMurid)}" to false
                            ),
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }
        }
    }
    if (selected.isNotEmpty()) {
        SectionCard("Ringkasan Tagihan") {
            LabelValue("Murid", vm.muridName(selectedMurid))
            LabelValue("Jumlah sesi", selectedList.size.toString())
            if (periode != null) LabelValue("Periode", "${Formats.tanggalIndonesia(periode.first)} – ${Formats.tanggalIndonesia(periode.second)}")
            LabelValue("Total", Formats.rupiah(total))
            AppTextField("Catatan", catatan, { catatan = it })
            Button(onClick = {
                val mId = selectedMurid ?: return@Button
                val selectedNow = selected
                val remainingMuridIds = filtered.filter { it.id !in selectedNow }.map { it.muridId }.distinct()
                val nextMuridId = remainingMuridIds.firstOrNull { it != mId }
                vm.createTagihan(mId, selectedNow.toList(), catatan) { tagihanId ->
                    selected = emptySet(); selectedMurid = null; catatan = ""
                    if (tagihanId != null) {
                        vm.formDrafts.clearPrefix("$draftPrefix:")
                        issued = tagihanId to nextMuridId
                    }
                }
            }, modifier = Modifier.fillMaxWidth()) { Text("Terbitkan Tagihan") }
        }
    }
    Spacer(Modifier.height(16.dp))

    issued?.let { (tagihanId, nextMuridId) ->
        AlertDialog(
            onDismissRequest = {
                issued = null
                vm.keuanganTab.value = 1
                nav.navigate("tagihan_detail/$tagihanId")
            },
            title = { Text("Tagihan diterbitkan") },
            text = {
                Text(
                    if (nextMuridId != null) "Tagihan berhasil diterbitkan. Lanjutkan ke murid berikutnya yang masih punya sesi belum ditagih?"
                    else "Tagihan berhasil diterbitkan. Tidak ada murid lain dengan sesi belum ditagih."
                )
            },
            confirmButton = {
                if (nextMuridId != null) {
                    Button(onClick = {
                        vm.buatTagihanFilterMurid.value = nextMuridId
                        selected = emptySet(); selectedMurid = null; catatan = ""
                        issued = null
                    }) { Text("Lanjut ke murid berikutnya") }
                } else {
                    Button(onClick = {
                        issued = null
                        vm.keuanganTab.value = 1
                        nav.navigate("tagihan_detail/$tagihanId")
                    }) { Text("Selesai") }
                }
            },
            dismissButton = {
                if (nextMuridId != null) {
                    TextButton(onClick = {
                        issued = null
                        vm.keuanganTab.value = 1
                        nav.navigate("tagihan_detail/$tagihanId")
                    }) { Text("Selesai") }
                }
            }
        )
    }
}

@Composable
private fun TagihanMuridTab(vm: AppViewModel, nav: NavHostController) {
    val tagihan by vm.tagihan.collectAsStateWithLifecycle()
    val pembayaran by vm.pembayaranTagihan.collectAsStateWithLifecycle()
    val murid by vm.murid.collectAsStateWithLifecycle()
    val fromDash by vm.fromDashboard.collectAsStateWithLifecycle()
    val fStatus by vm.tagihanFilterStatus.collectAsState()
    val fMurid by vm.tagihanFilterMurid.collectAsState()
    val search by vm.tagihanSearch.collectAsState()
    val settings by vm.settings.collectAsStateWithLifecycle()
    val context = LocalContext.current

    if (fromDash == "tagihan") {
        SectionCard("Dari Dashboard: Keuangan → Tagihan Murid") {
            Text("Filter awal dari Dashboard: Status bayar Belum Lunas · Murid Semua murid · Cari kosong.")
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                OutlinedButton(onClick = {
                    vm.tagihanFilterStatus.value = Billing.FILTER_BELUM_LUNAS
                    vm.tagihanFilterMurid.value = "Semua"
                    vm.tagihanSearch.value = ""
                }) { Text("Hapus filter") }
                OutlinedButton(onClick = { vm.clearFromDashboard() }) { Text("Tutup") }
            }
        }
    }
    var showFilter by remember { mutableStateOf(false) }
    val activeFilterCount = listOf(fStatus != Billing.FILTER_SEMUA, fMurid != "Semua", search.isNotBlank()).count { it }
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        OutlinedButton(onClick = { showFilter = !showFilter }) { Text(if (showFilter) "Tutup" else "Filter ($activeFilterCount)") }
        if (!showFilter && activeFilterCount > 0) {
            Text(
                "Aktif: Status $fStatus · Murid ${if (fMurid == "Semua") "Semua" else vm.muridName(fMurid)} · Cari ${search.ifBlank { "-" }}",
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(start = 8.dp)
            )
        }
    }
    if (showFilter) {
        Text("Filter status bayar", style = MaterialTheme.typography.labelMedium)
        ChipRow(
            listOf(
                Billing.FILTER_BELUM_LUNAS to "Belum Lunas",
                Billing.STATUS_BELUM_BAYAR to "Belum Bayar",
                Billing.STATUS_SEBAGIAN to "Sebagian",
                Billing.STATUS_LUNAS to "Lunas",
                Billing.FILTER_SEMUA to "Semua"
            ),
            fStatus, { vm.tagihanFilterStatus.value = it }
        )
        val muridOptions = listOf("Semua" to "Semua murid") + murid.map { it.id to it.nama }
        SearchableDropdownField("Murid", muridOptions, fMurid, { vm.tagihanFilterMurid.value = it })
        AppTextField("Cari nomor invoice/nama murid", search, { vm.tagihanSearch.value = it }, clearable = true)
    }
    if (fStatus != Billing.FILTER_SEMUA || fMurid != "Semua" || search.isNotBlank()) {
        OutlinedButton(onClick = {
            vm.tagihanFilterStatus.value = Billing.FILTER_SEMUA
            vm.tagihanFilterMurid.value = "Semua"
            vm.tagihanSearch.value = ""
        }, modifier = Modifier.fillMaxWidth()) { Text("Hapus filter") }
    }

    val paidMap = pembayaran.groupBy { it.tagihanId }.mapValues { e -> e.value.sumOf { it.nominal } }
    val filtered = tagihan.filter { t ->
        val paid = paidMap[t.id] ?: 0
        val status = Billing.statusBayar(t.total, paid)
        Billing.cocokFilterStatus(status, fStatus) &&
            (fMurid == "Semua" || t.muridId == fMurid) &&
            (search.isBlank() || t.nomor.lowercase().contains(search.trim().lowercase()) || vm.muridName(t.muridId).lowercase().contains(search.trim().lowercase()))
    }.sortedByDescending { it.createdAt }

    InfoNote(
        "Filter aktif: Status $fStatus · Murid ${if (fMurid == "Semua") "Semua" else vm.muridName(fMurid)}",
        tone = InfoTone.Neutral
    )
    if (filtered.isNotEmpty()) {
        val totalSisa = filtered.sumOf { Billing.sisaTagihan(it.total, paidMap[it.id] ?: 0) }
        SummaryBlock(title = "Ringkasan Tagihan Belum Dibayar") {
            LabelValue("Total sisa tagihan", Formats.rupiah(totalSisa))
            LabelValue("Jumlah tagihan", "${filtered.size} tagihan")
        }
    }
    if (filtered.isEmpty()) EmptyNotice("Tidak ada tagihan yang cocok.")
    for (t in filtered) {
        val paid = paidMap[t.id] ?: 0
        val status = Billing.statusBayar(t.total, paid)
        val m = murid.find { it.id == t.muridId }
        val phone = m?.telepon.orEmpty()
        val sisa = Billing.sisaTagihan(t.total, paid)
        RowItem(
            title = "${t.nomor} · ${vm.muridName(t.muridId)} · $status",
            subtitle = "",
            subtitleAnnotated = segmentedErrorText(
                "Periode ${Formats.tanggalIndonesia(t.periodeMulai)}–${Formats.tanggalIndonesia(t.periodeAkhir)} · Total ${Formats.rupiah(t.total)}" to false,
                (if (sisa > 0) " · Kurang ${Formats.rupiah(sisa)}" else "") to (sisa > 0)
            ),
            onClick = { nav.navigate("tagihan_detail/${t.id}") },
            trailing = if (status != Billing.STATUS_LUNAS) {
                {
                    OutlinedButton(
                        onClick = {
                            val template = settings[WaTemplates.KEY_TAGIHAN] ?: WaTemplates.DEFAULT_TAGIHAN
                            val msg = WaTemplates.render(
                                template,
                                mapOf(
                                    "{nama_murid}" to (m?.nama ?: ""), "{nomor_invoice}" to t.nomor,
                                    "{tanggal_awal}" to Formats.tanggalIndonesia(t.periodeMulai),
                                    "{tanggal_akhir}" to Formats.tanggalIndonesia(t.periodeAkhir),
                                    "{total}" to Formats.rupiah(t.total)
                                )
                            )
                            WaSender.open(context, phone, msg) { vm.showSnack(it) }
                        },
                        enabled = Formats.normalizePhone(phone) != null
                    ) { Text("Kirim WA", maxLines = 1) }
                }
            } else null
        )
    }
    Spacer(Modifier.height(16.dp))
}

@Composable
private fun HonorTutorTab(vm: AppViewModel, nav: NavHostController) {
    val belum by vm.presensiBelumDibayarHonor.collectAsStateWithLifecycle()
    val tutor by vm.tutor.collectAsStateWithLifecycle()
    val fromDash by vm.fromDashboard.collectAsStateWithLifecycle()
    val fTutor by vm.honorFilterTutor.collectAsState()
    val awal by vm.honorFilterAwal.collectAsState()
    val akhir by vm.honorFilterAkhir.collectAsState()
    val draftPrefix = "keuangan_honor"
    var selected by rememberFormDraft(vm.formDrafts, "$draftPrefix:selected") { setOf<String>() }
    var selectedTutor by rememberFormDraft(vm.formDrafts, "$draftPrefix:selectedTutor") { null as String? }
    var showPay by remember { mutableStateOf(false) }

    val filtered = belum.filter { p ->
        (fTutor == "Semua" || p.tutorId == fTutor) &&
            (awal.isBlank() || p.tanggal >= awal) &&
            (akhir.isBlank() || p.tanggal <= akhir)
    }.sortedWith(compareBy({ it.tutorId ?: "" }, { it.tanggal }))
    val visibleIds = filtered.map { it.id }.toSet()
    selected = selected.filter { it in visibleIds }.toSet()
    if (selected.isEmpty()) selectedTutor = null
    val selectedList = filtered.filter { it.id in selected }
    val totalSelected = selectedList.sumOf { it.honorTutor }

    if (fromDash == "honor") {
        SectionCard("Dari Dashboard: Keuangan → Honor Tutor") {
            Text("Filter awal dari Dashboard: Status honor Belum dibayar · Tutor Semua tutor · Tanggal sesi kosong (semua tanggal).")
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                OutlinedButton(onClick = {
                    vm.honorFilterTutor.value = "Semua"
                    vm.honorFilterAwal.value = ""
                    vm.honorFilterAkhir.value = ""
                }) { Text("Hapus filter") }
                OutlinedButton(onClick = { vm.clearFromDashboard() }) { Text("Tutup") }
            }
        }
    }
    var showFilter by remember { mutableStateOf(false) }
    val activeFilterCount = listOf(fTutor != "Semua", awal.isNotBlank(), akhir.isNotBlank()).count { it }
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        OutlinedButton(onClick = { showFilter = !showFilter }) { Text(if (showFilter) "Tutup" else "Filter ($activeFilterCount)") }
        if (!showFilter && activeFilterCount > 0) {
            Text(
                "Aktif: Tutor ${if (fTutor == "Semua") "Semua" else vm.tutorName(fTutor)} · Awal ${awal.ifBlank { "-" }} · Akhir ${akhir.ifBlank { "-" }}",
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(start = 8.dp)
            )
        }
    }
    if (showFilter) {
        SectionLabel("Filter status honor: Belum dibayar (tetap)")
        val tutorOptions = listOf("Semua" to "Semua tutor") + tutor.map { it.id to it.nama }
        SearchableDropdownField("Tutor", tutorOptions, fTutor, { vm.honorFilterTutor.value = it; selected = emptySet() })
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            DateField("Tanggal sesi awal", awal, { vm.honorFilterAwal.value = it }, modifier = Modifier.weight(1f))
            DateField("Tanggal sesi akhir", akhir, { vm.honorFilterAkhir.value = it }, modifier = Modifier.weight(1f))
        }
    }
    if (fTutor != "Semua" || awal.isNotBlank() || akhir.isNotBlank()) {
        OutlinedButton(onClick = {
            vm.honorFilterTutor.value = "Semua"
            vm.honorFilterAwal.value = ""
            vm.honorFilterAkhir.value = ""
        }, modifier = Modifier.fillMaxWidth()) { Text("Hapus filter") }
    }
    if (filtered.isEmpty()) EmptyNotice("Tidak ada sesi terlaksana yang belum dibayar honornya untuk filter ini.")
    val grouped = filtered.groupBy { it.tutorId }
    for ((tId, items) in grouped) {
        val groupIds = items.map { it.id }.toSet()
        val allGroupSelected = groupIds.isNotEmpty() && selected.containsAll(groupIds)
        SectionCard(vm.tutorName(tId), titleColor = if (tId == null) MaterialTheme.colorScheme.error else Color.Unspecified) {
            if (tId != null && (selectedTutor == null || selectedTutor == tId)) {
                FilledTonalButton(onClick = {
                    if (allGroupSelected) {
                        selected = selected - groupIds
                        if (selected.isEmpty()) selectedTutor = null
                    } else {
                        selected = selected + groupIds
                        selectedTutor = tId
                    }
                }, modifier = Modifier.fillMaxWidth()) {
                    Text(if (allGroupSelected) "Kosongkan pilihan" else "Pilih semua")
                }
            }
            for (p in items) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = p.id in selected, onCheckedChange = { checked ->
                        if (tId == null) { vm.showSnack("Sesi tanpa tutor tidak dapat dibayar honor."); return@Checkbox }
                        if (checked) {
                            if (selectedTutor != null && selectedTutor != tId) {
                                vm.showSnack("Satu pembayaran honor hanya untuk satu tutor. Pilihan sesi tutor sebelumnya dikosongkan.")
                                selected = setOf(p.id)
                            } else selected = selected + p.id
                            selectedTutor = tId
                        } else {
                            selected = selected - p.id
                            if (selected.isEmpty()) selectedTutor = null
                        }
                    })
                    Column(Modifier.weight(1f)) {
                        Text("${Formats.tanggalIndonesia(p.tanggal)} · ${vm.muridName(p.muridId)} · ${vm.mapelName(p.mapelId)}", style = MaterialTheme.typography.bodyMedium)
                        Text("${Formats.jam(p.jamMulaiAktual)}–${Formats.jam(p.jamSelesaiAktual)} · Honor ${Formats.rupiah(p.honorTutor)}", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
    }
    if (selected.isNotEmpty()) {
        SectionCard("Ringkasan Pembayaran Honor") {
            LabelValue("Tutor", vm.tutorName(selectedTutor), valueColor = if (selectedTutor == null) MaterialTheme.colorScheme.error else Color.Unspecified)
            LabelValue("Jumlah sesi", selectedList.size.toString())
            LabelValue("Total honor sesi terpilih", Formats.rupiah(totalSelected))
            Button(onClick = { showPay = true }, modifier = Modifier.fillMaxWidth()) { Text("Bayar honor") }
        }
    }
    Spacer(Modifier.height(16.dp))

    if (showPay && selectedTutor != null) {
        val t = tutor.find { it.id == selectedTutor }
        val bayarPrefix = "$draftPrefix:bayar"
        var nominalText by rememberFormDraft(vm.formDrafts, "$bayarPrefix:nominal") { totalSelected.toString() }
        var tanggal by rememberFormDraft(vm.formDrafts, "$bayarPrefix:tanggal") { LocalDate.now().toString() }
        var confirmOver by rememberFormDraft(vm.formDrafts, "$bayarPrefix:confirmOver") { false }
        val nominal = Formats.parseRupiah(nominalText)
        val isOver = nominal != null && nominal > totalSelected
        AlertDialog(
            onDismissRequest = { showPay = false },
            title = { Text("Bayar Honor") },
            text = {
                Column {
                    Text("Tutor: ${t?.nama ?: "-"}")
                    if (!t?.rekening.isNullOrBlank()) Text("Rekening: ${t?.rekening}")
                    Text("Total honor sesi terpilih: ${Formats.rupiah(totalSelected)} (${selectedList.size} sesi)", style = MaterialTheme.typography.bodySmall)
                    AppTextField("Nominal", nominalText, { nominalText = it.filter { c -> c.isDigit() } }, required = true, numeric = true)
                    DateField("Tanggal bayar", tanggal, { tanggal = it })
                    if (isOver) {
                        Text("Nominal lebih besar dari total honor sesi. Kelebihannya hanya dicatat sebagai kelebihan bayar dan tidak bisa dikembalikan lewat aplikasi.", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(checked = confirmOver, onCheckedChange = { confirmOver = it })
                            Text("Saya mengerti kelebihan bayar tidak bisa dikembalikan.", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                    if (nominal == null) Text("Nominal belum benar. Periksa lagi.", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }
            },
            confirmButton = {
                Button(enabled = nominal != null && (!isOver || confirmOver), onClick = {
                    val tutId = selectedTutor ?: return@Button
                    vm.addPembayaranHonor(tutId, selected.toList(), nominal ?: 0, tanggal) {
                        vm.formDrafts.clearPrefix("$draftPrefix:")
                        selected = emptySet(); selectedTutor = null; showPay = false
                    }
                }) { Text("Simpan") }
            },
            dismissButton = { TextButton(onClick = { showPay = false }) { Text("Batal") } }
        )
    }
}

@Composable
fun TagihanDetailScreen(vm: AppViewModel, nav: NavHostController, id: String) {
    val context = LocalContext.current
    val tagihan by vm.tagihan.collectAsStateWithLifecycle()
    val murid by vm.murid.collectAsStateWithLifecycle()
    val detailTagihan by vm.detailTagihan.collectAsStateWithLifecycle()
    val presensi by vm.presensi.collectAsStateWithLifecycle()
    val pembayaran by vm.pembayaranTagihan.collectAsStateWithLifecycle()
    val settings by vm.settings.collectAsStateWithLifecycle()

    var showPay by remember { mutableStateOf(false) }

    val t = tagihan.find { it.id == id }
    if (t == null) {
        EmptyNotice("Tagihan tidak ditemukan.")
        return
    }
    val m = murid.find { it.id == t.muridId }
    val details = detailTagihan.filter { it.tagihanId == t.id }
    val presensiList = details.mapNotNull { d -> presensi.find { it.id == d.presensiId } }
    val payments = pembayaran.filter { it.tagihanId == t.id }.sortedWith(compareBy({ it.tanggal }, { it.id }))
    val paid = payments.sumOf { it.nominal }
    val status = Billing.statusBayar(t.total, paid)
    val sisa = Billing.sisaTagihan(t.total, paid)
    val selisih = Billing.selisihBayar(t.total, paid)
    val phone = m?.telepon.orEmpty()
    // Tagihan Lunas: aksi pembayaran baru tidak diperlukan, tetapi koreksi dan share tetap tersedia.
    val canPay = status != Billing.STATUS_LUNAS
    val phoneValid = Formats.normalizePhone(phone) != null
    val acc = rememberAccordionState(id)

    ScreenColumn {
        // Aksi utama di luar accordion agar tetap terlihat saat semua bagian tertutup.
        if (canPay) {
            Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Button(onClick = { showPay = true }, modifier = Modifier.fillMaxWidth()) { Text("Catat Pembayaran") }
                OutlinedButton(
                    onClick = {
                        val template = settings[WaTemplates.KEY_TAGIHAN] ?: WaTemplates.DEFAULT_TAGIHAN
                        val msg = WaTemplates.render(
                            template,
                            mapOf(
                                "{nama_murid}" to (m?.nama ?: ""), "{nomor_invoice}" to t.nomor,
                                "{tanggal_awal}" to Formats.tanggalIndonesia(t.periodeMulai),
                                "{tanggal_akhir}" to Formats.tanggalIndonesia(t.periodeAkhir),
                                "{total}" to Formats.rupiah(t.total)
                            )
                        )
                        WaSender.open(context, phone, msg) { vm.showSnack(it) }
                    },
                    enabled = phoneValid,
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Kirim tagihan WA") }
            }
            if (!phoneValid) {
                Spacer(Modifier.height(6.dp))
                AlertBanner(
                    text = "Nomor WhatsApp murid belum ada atau tidak valid. Perbaiki nomor di data murid untuk mengirim WA.",
                    tone = InfoTone.Error
                )
            }
        }
        OutlinedButton(
            onClick = {
                val shareText = buildString {
                    appendLine("Tagihan ${t.nomor}")
                    appendLine("Murid: ${m?.nama ?: "-"}")
                    appendLine("Periode: ${Formats.tanggalIndonesia(t.periodeMulai)} – ${Formats.tanggalIndonesia(t.periodeAkhir)}")
                    appendLine("Total: ${Formats.rupiah(t.total)}")
                    appendLine("Dibayar: ${Formats.rupiah(paid)}")
                    appendLine("Sisa tagihan: ${Formats.rupiah(sisa)}")
                    append("Status bayar: $status")
                }
                val send = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_TEXT, shareText)
                }
                try {
                    context.startActivity(Intent.createChooser(send, "Bagikan teks tagihan"))
                } catch (e: Exception) {
                    vm.showSnack("Tidak ada aplikasi untuk membagikan teks.")
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) { Text("Bagikan teks tagihan") }

        AccordionCard(
            title = "Tagihan ${t.nomor}",
            summary = DetailRingkasan.tagihanDetail(status, Formats.rupiah(sisa)),
            expanded = acc.isOpen(0),
            onToggle = { acc.toggle(0) }
        ) {
            LabelValue("Murid", m?.nama ?: "-")
            LabelValue("Periode", "${Formats.tanggalIndonesia(t.periodeMulai)} – ${Formats.tanggalIndonesia(t.periodeAkhir)}")
            LabelValue("Tanggal tagihan", Formats.tanggalIndonesia(t.createdAt))
            LabelValue("Total", Formats.rupiah(t.total))
            LabelValue("Dibayar", Formats.rupiah(paid))
            LabelValue("Sisa tagihan", Formats.rupiah(sisa))
            LabelValue("Status bayar", status)
            LabelValue("Catatan", t.catatan)
        }

        AccordionCard(
            title = "Rincian per Pertemuan",
            summary = DetailRingkasan.rincianPertemuan(details.size),
            expanded = acc.isOpen(1),
            onToggle = { acc.toggle(1) }
        ) {
            if (details.isEmpty()) EmptyNotice("Tidak ada rincian.")
            for (d in details) {
                val p = presensi.find { it.id == d.presensiId }
                RowItem(
                    title = "${p?.let { Formats.tanggalIndonesia(it.tanggal) } ?: "-"} · ${vm.mapelName(p?.mapelId)}",
                    subtitle = "Tutor: ${vm.tutorName(p?.tutorId)} · Tarif ${Formats.rupiah(d.nilaiPertemuan)}",
                    subtitleAnnotated = segmentedErrorText(
                        "Tutor: " to false,
                        vm.tutorName(p?.tutorId) to (p != null && p.tutorId == null),
                        " · Tarif ${Formats.rupiah(d.nilaiPertemuan)}" to false
                    ),
                    trailing = { Text(Formats.rupiah(d.subtotal), fontWeight = FontWeight.SemiBold) }
                )
            }
        }

        AccordionCard(
            title = "Riwayat Pembayaran",
            summary = DetailRingkasan.riwayatPembayaran(payments.size, Formats.rupiah(paid)),
            expanded = acc.isOpen(2),
            onToggle = { acc.toggle(2) }
        ) {
            if (payments.isEmpty()) EmptyNotice("Belum ada pembayaran.")
            var cumulative = 0
            for (pay in payments) {
                cumulative += pay.nominal
                val sisaSetelah = Billing.sisaTagihan(t.total, cumulative)
                Column(Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                    RowItem(
                        title = "${Formats.tanggalIndonesia(pay.tanggal)} · ${Formats.rupiah(pay.nominal)}",
                        subtitle = "Catatan: ${pay.catatan.ifBlank { "-" }} · Sisa setelah pembayaran: ${Formats.rupiah(sisaSetelah)}"
                    )
                    Spacer(Modifier.height(6.dp))
                    OutlinedButton(
                        onClick = {
                            val template = settings[WaTemplates.KEY_KONFIRMASI_BAYAR] ?: WaTemplates.DEFAULT_KONFIRMASI_BAYAR
                            val msg = WaTemplates.render(
                                template,
                                mapOf(
                                    "{nama_murid}" to (m?.nama ?: ""), "{nomor_invoice}" to t.nomor,
                                    "{nominal}" to Formats.rupiah(pay.nominal),
                                    "{tanggal_bayar}" to Formats.tanggalIndonesia(pay.tanggal),
                                    "{sisa_tagihan}" to Formats.rupiah(sisaSetelah)
                                )
                            )
                            WaSender.open(context, phone, msg) { vm.showSnack(it) }
                        },
                        enabled = Formats.normalizePhone(phone) != null,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Send, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("Kirim konfirmasi pembayaran WA")
                    }
                }
            }
            if (payments.isNotEmpty()) {
                SummaryBlock(title = "Ringkasan Pembayaran") {
                    LabelValue("Total pembayaran", Formats.rupiah(paid))
                    LabelValue("Total tagihan", Formats.rupiah(t.total))
                    LabelValue("Selisih bayar", Formats.rupiah(selisih))
                }
                Spacer(Modifier.height(8.dp))
                InfoNote(
                    text = "Pembayaran yang sudah tercatat tidak bisa dihapus agar riwayat uang tetap jelas. Untuk mengoreksi, catat pembayaran baru dengan nominal minus lewat Catat Pembayaran. Catatan lama tetap tersimpan, dan catatan alasan boleh dikosongkan.",
                    tone = InfoTone.Warning,
                    icon = Icons.Default.Lock
                )
            }
        }
        Spacer(Modifier.height(16.dp))
    }

    if (showPay) {
        val bayarPrefix = "keuangan_bayar:$id"
        var nominalText by rememberFormDraft(vm.formDrafts, "$bayarPrefix:nominal") { sisa.toString() }
        var tanggal by rememberFormDraft(vm.formDrafts, "$bayarPrefix:tanggal") { LocalDate.now().toString() }
        var catatan by rememberFormDraft(vm.formDrafts, "$bayarPrefix:catatan") { "" }
        var confirmOver by rememberFormDraft(vm.formDrafts, "$bayarPrefix:confirmOver") { false }
        val nominal = Formats.parseSignedRupiah(nominalText)
        val isOver = nominal != null && nominal > sisa
        AlertDialog(
            onDismissRequest = { showPay = false },
            title = { Text("Catat Pembayaran") },
            text = {
                Column {
                    Text("Sisa tagihan: ${Formats.rupiah(sisa)}")
                    AppTextField("Nominal (pakai tanda minus, mis. -50000)", nominalText, { nominalText = it }, required = true)
                    DateField("Tanggal pembayaran", tanggal, { tanggal = it })
                    AppTextField("Catatan (opsional)", catatan, { catatan = it })
                    Text("Nominal minus dicatat sebagai koreksi. Catatan alasan boleh dikosongkan.", style = MaterialTheme.typography.bodySmall)
                    if (isOver) {
                        Text("Nominal lebih besar dari sisa tagihan. Kelebihannya hanya dicatat sebagai kelebihan bayar dan tidak bisa dikembalikan atau dikoreksi lewat aplikasi.", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(checked = confirmOver, onCheckedChange = { confirmOver = it })
                            Text("Saya mengerti kelebihan bayar tidak bisa dikembalikan.", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                    if (nominal == null || nominal == 0) Text("Nominal tidak boleh kosong atau 0.", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }
            },
            confirmButton = {
                Button(enabled = nominal != null && nominal != 0 && (!isOver || confirmOver), onClick = {
                    vm.addPembayaranTagihan(t.id, nominal ?: 0, tanggal, catatan) {
                        vm.formDrafts.clearPrefix("$bayarPrefix:")
                        showPay = false
                    }
                }) { Text("Simpan") }
            },
            dismissButton = { TextButton(onClick = { showPay = false }) { Text("Batal") } }
        )
    }
}
