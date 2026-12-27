package com.lespri.app.ui.screens

import android.content.Intent
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import com.lespri.app.BuildConfig
import com.lespri.app.data.AppDatabase
import com.lespri.app.data.ImportPreview
import com.lespri.app.data.ImportReport
import com.lespri.app.domain.FaqLogic
import com.lespri.app.domain.Formats
import com.lespri.app.domain.WaTemplates
import com.lespri.app.ui.AppTextField
import com.lespri.app.ui.AppViewModel
import com.lespri.app.ui.ConfirmDialog
import com.lespri.app.ui.DangerButton
import com.lespri.app.ui.DangerOutlinedButton
import com.lespri.app.ui.EmptyNotice
import com.lespri.app.ui.InfoNote
import com.lespri.app.ui.InfoTone
import com.lespri.app.ui.parseMarkdownToAnnotatedString
import com.lespri.app.ui.LabelValue
import com.lespri.app.ui.RowItem
import com.lespri.app.ui.ScreenColumn
import com.lespri.app.ui.SectionCard
import com.lespri.app.ui.SectionLabel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

// ---------------- Mata Pelajaran ----------------
@Composable
fun MapelScreen(vm: AppViewModel, nav: NavHostController) {
    val mapel by vm.mapel.collectAsStateWithLifecycle()
    val jadwalAny by vm.jadwalAny.collectAsStateWithLifecycle()
    val kompetensiAny by vm.kompetensiAny.collectAsStateWithLifecycle()
    var search by remember { mutableStateOf("") }
    var newNama by remember { mutableStateOf("") }
    var editTarget by remember { mutableStateOf<com.lespri.app.data.MataPelajaran?>(null) }
    var deleteTarget by remember { mutableStateOf<com.lespri.app.data.MataPelajaran?>(null) }
    val filtered = mapel.filter { it.nama.lowercase().contains(search.trim().lowercase()) }

    ScreenColumn {
        AppTextField("Cari mata pelajaran", search, { search = it }, clearable = true)
        Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            AppTextField("Nama mata pelajaran baru", newNama, { newNama = it }, modifier = Modifier.fillMaxWidth())
            Button(
                onClick = {
                    vm.saveMapel(null, newNama) { if (it != null) newNama = "" }
                },
                enabled = newNama.trim().isNotEmpty(),
                modifier = Modifier.fillMaxWidth()
            ) { Text("Tambah") }
        }
        if (filtered.isEmpty()) EmptyNotice("Belum ada mata pelajaran.")
        for (m in filtered) {
            val refJadwal = jadwalAny.count { it.mapelId == m.id }
            val refKomp = kompetensiAny.count { it.mapelId == m.id }
            RowItem(
                title = m.nama,
                subtitle = "Dipakai di $refJadwal jadwal · $refKomp kompetensi",
                trailing = {
                    Row {
                        TextButton(onClick = { editTarget = m }) { Text("Ubah") }
                        DangerOutlinedButton(
                            text = "Hapus",
                            onClick = { deleteTarget = m },
                            enabled = refJadwal == 0 && refKomp == 0
                        )
                    }
                }
            )
        }
        Spacer(Modifier.height(16.dp))
    }

    editTarget?.let { m ->
        var nama by remember(m.id) { mutableStateOf(m.nama) }
        AlertDialog(
            onDismissRequest = { editTarget = null },
            title = { Text("Ubah Mata Pelajaran") },
            text = { AppTextField("Nama", nama, { nama = it }, required = true) },
            confirmButton = { Button(onClick = { vm.saveMapel(m.id, nama) { editTarget = null } }, enabled = nama.trim().isNotEmpty()) { Text("Simpan") } },
            dismissButton = { TextButton(onClick = { editTarget = null }) { Text("Batal") } }
        )
    }
    deleteTarget?.let { m ->
        AlertDialog(
            onDismissRequest = { deleteTarget = null },
            title = { Text("Hapus mata pelajaran?") },
            text = { Text("Mapel yang belum dipakai di jadwal atau kompetensi tutor akan dihapus permanen. Mapel yang masih dipakai belum bisa dihapus.") },
            confirmButton = { DangerButton("Hapus", onClick = { vm.deleteMapel(m.id) { deleteTarget = null } }) },
            dismissButton = { TextButton(onClick = { deleteTarget = null }) { Text("Batal") } }
        )
    }
}

// ---------------- Jenjang ----------------
@Composable
fun JenjangScreen(vm: AppViewModel, nav: NavHostController) {
    val jenjang by vm.jenjang.collectAsStateWithLifecycle()
    val muridAny by vm.muridAny.collectAsStateWithLifecycle()
    val kompetensiAny by vm.kompetensiAny.collectAsStateWithLifecycle()
    var search by remember { mutableStateOf("") }
    var newNama by remember { mutableStateOf("") }
    var editTarget by remember { mutableStateOf<com.lespri.app.data.Jenjang?>(null) }
    var deleteTarget by remember { mutableStateOf<com.lespri.app.data.Jenjang?>(null) }
    val filtered = jenjang.filter { it.nama.lowercase().contains(search.trim().lowercase()) }

    ScreenColumn {
        AppTextField("Cari jenjang", search, { search = it }, clearable = true)
        Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            AppTextField("Nama jenjang baru", newNama, { newNama = it }, modifier = Modifier.fillMaxWidth())
            Button(
                onClick = {
                    vm.saveJenjang(null, newNama) { if (it != null) newNama = "" }
                },
                enabled = newNama.trim().isNotEmpty(),
                modifier = Modifier.fillMaxWidth()
            ) { Text("Tambah") }
        }
        if (filtered.isEmpty()) EmptyNotice("Belum ada jenjang.")
        for (j in filtered) {
            val refMurid = muridAny.count { it.jenjangId == j.id }
            val refKomp = kompetensiAny.count { it.jenjangId == j.id }
            RowItem(
                title = j.nama,
                subtitle = "Dipakai $refMurid murid · $refKomp kompetensi",
                trailing = {
                    Row {
                        TextButton(onClick = { editTarget = j }) { Text("Ubah") }
                        DangerOutlinedButton(
                            text = "Hapus",
                            onClick = { deleteTarget = j },
                            enabled = refMurid == 0 && refKomp == 0
                        )
                    }
                }
            )
        }
        Spacer(Modifier.height(16.dp))
    }

    editTarget?.let { j ->
        var nama by remember(j.id) { mutableStateOf(j.nama) }
        AlertDialog(
            onDismissRequest = { editTarget = null },
            title = { Text("Ubah Jenjang") },
            text = { AppTextField("Nama", nama, { nama = it }, required = true) },
            confirmButton = { Button(onClick = { vm.saveJenjang(j.id, nama) { editTarget = null } }, enabled = nama.trim().isNotEmpty()) { Text("Simpan") } },
            dismissButton = { TextButton(onClick = { editTarget = null }) { Text("Batal") } }
        )
    }
    deleteTarget?.let { j ->
        AlertDialog(
            onDismissRequest = { deleteTarget = null },
            title = { Text("Hapus jenjang?") },
            text = { Text("Jenjang yang belum dipakai murid atau kompetensi tutor akan dihapus permanen. Jenjang yang masih dipakai belum bisa dihapus.") },
            confirmButton = { DangerButton("Hapus", onClick = { vm.deleteJenjang(j.id) { deleteTarget = null } }) },
            dismissButton = { TextButton(onClick = { deleteTarget = null }) { Text("Batal") } }
        )
    }
}

// ---------------- Kelas ----------------
@Composable
fun KelasScreen(vm: AppViewModel, nav: NavHostController) {
    val kelas by vm.kelas.collectAsStateWithLifecycle()
    val muridAny by vm.muridAny.collectAsStateWithLifecycle()
    var search by remember { mutableStateOf("") }
    var newNama by remember { mutableStateOf("") }
    var editTarget by remember { mutableStateOf<com.lespri.app.data.Kelas?>(null) }
    var deleteTarget by remember { mutableStateOf<com.lespri.app.data.Kelas?>(null) }
    val filtered = kelas.filter { it.nama.lowercase().contains(search.trim().lowercase()) }

    ScreenColumn {
        AppTextField("Cari kelas", search, { search = it }, clearable = true)
        Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            AppTextField("Nama kelas baru", newNama, { newNama = it }, modifier = Modifier.fillMaxWidth())
            Button(
                onClick = {
                    vm.saveKelas(null, newNama) { if (it != null) newNama = "" }
                },
                enabled = newNama.trim().isNotEmpty(),
                modifier = Modifier.fillMaxWidth()
            ) { Text("Tambah") }
        }
        InfoNote("Nama bebas, mis. 4A, Mahasiswa, IELTS, CPNS", tone = InfoTone.Neutral)
        if (filtered.isEmpty()) EmptyNotice("Belum ada kelas.")
        for (k in filtered) {
            val refMurid = muridAny.count { it.kelas.trim().equals(k.nama.trim(), ignoreCase = true) }
            RowItem(
                title = k.nama,
                subtitle = "Dipakai $refMurid murid",
                trailing = {
                    Row {
                        TextButton(onClick = { editTarget = k }) { Text("Ubah") }
                        DangerOutlinedButton(
                            text = "Hapus",
                            onClick = { deleteTarget = k },
                            enabled = refMurid == 0
                        )
                    }
                }
            )
        }
        Spacer(Modifier.height(16.dp))
    }

    editTarget?.let { k ->
        var nama by remember(k.id) { mutableStateOf(k.nama) }
        AlertDialog(
            onDismissRequest = { editTarget = null },
            title = { Text("Ubah Kelas") },
            text = { AppTextField("Nama", nama, { nama = it }, required = true) },
            confirmButton = { Button(onClick = { vm.saveKelas(k.id, nama) { editTarget = null } }, enabled = nama.trim().isNotEmpty()) { Text("Simpan") } },
            dismissButton = { TextButton(onClick = { editTarget = null }) { Text("Batal") } }
        )
    }
    deleteTarget?.let { k ->
        AlertDialog(
            onDismissRequest = { deleteTarget = null },
            title = { Text("Hapus kelas?") },
            text = { Text("Kelas yang belum dipakai murid akan dihapus permanen. Kelas yang masih dipakai murid (termasuk murid nonaktif) belum bisa dihapus.") },
            confirmButton = { DangerButton("Hapus", onClick = { vm.deleteKelas(k.id) { deleteTarget = null } }) },
            dismissButton = { TextButton(onClick = { deleteTarget = null }) { Text("Batal") } }
        )
    }
}

// ---------------- Pesan WhatsApp ----------------
@Composable
fun WaTemplatesScreen(vm: AppViewModel) {
    val settings by vm.settings.collectAsStateWithLifecycle()
    val drafts = remember { mutableStateMapOf<String, String>() }
    val savedByKey = WaTemplates.all.associate { it.key to (settings[it.key] ?: it.default) }
    val changedKeys = WaTemplates.all.map { it.key }.filter { key ->
        val draft = drafts[key]
        draft != null && draft != savedByKey[key]
    }
    val hasBlankChangedDraft = changedKeys.any { drafts[it].orEmpty().isBlank() }
    ScreenColumn {
        Text("Pesan WhatsApp", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        if (changedKeys.isNotEmpty()) {
            Text("Ada ${changedKeys.size} pesan yang belum disimpan.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
        }
        OutlinedButton(
            onClick = {
                val blankKey = changedKeys.firstOrNull { drafts[it].orEmpty().isBlank() }
                if (blankKey != null) {
                    vm.showSnack("Pesan tidak boleh kosong.")
                } else {
                    for (key in changedKeys) {
                        val text = drafts[key].orEmpty()
                        vm.setTemplate(key, text)
                        drafts.remove(key)
                    }
                }
            },
            enabled = changedKeys.isNotEmpty() && !hasBlankChangedDraft,
            modifier = Modifier.fillMaxWidth()
        ) { Text("Simpan semua") }
        for (def in WaTemplates.all) {
            val saved = savedByKey[def.key] ?: def.default
            val text = drafts[def.key] ?: saved
            val changed = text != saved
            val sample = sampleValues(def.key)
            SectionCard(def.judul) {
                var confirmRestore by remember { mutableStateOf(false) }
                AppTextField(
                    "Pesan", text, { drafts[def.key] = it }, required = true, singleLine = false,
                    supportingText = when {
                        text.isBlank() -> "Pesan tidak boleh kosong"
                        changed -> "Belum disimpan"
                        else -> null
                    }
                )
                Text("Pratinjau:", style = MaterialTheme.typography.labelMedium)
                Text(WaTemplates.render(text.ifBlank { def.default }, sample), style = MaterialTheme.typography.bodyMedium)
                Spacer(Modifier.height(4.dp))
                Text("Kode yang bisa dipakai:", style = MaterialTheme.typography.labelMedium)
                for ((ph, desc) in def.placeholder) {
                    Text("$ph — $desc", style = MaterialTheme.typography.bodySmall)
                }
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Button(onClick = {
                        if (text.isBlank()) { vm.showSnack("Pesan tidak boleh kosong."); return@Button }
                        vm.setTemplate(def.key, text)
                        drafts.remove(def.key)
                    }, enabled = text.isNotBlank() && changed) { Text("Simpan") }
                    OutlinedButton(onClick = { confirmRestore = true }) { Text("Kembalikan ke bawaan") }
                }
                if (confirmRestore) {
                    ConfirmDialog(
                        title = "Kembalikan pesan ke bawaan?",
                        text = "Perubahan Anda akan diganti dengan pesan bawaan.",
                        confirmLabel = "Kembalikan",
                        onConfirm = { drafts.remove(def.key); vm.restoreTemplate(def.key) },
                        onDismiss = { confirmRestore = false }
                    )
                }
            }
        }
        Spacer(Modifier.height(16.dp))
    }
}

private fun sampleValues(key: String): Map<String, String> = when (key) {
    WaTemplates.KEY_PENGINGAT_30, WaTemplates.KEY_PENGINGAT_AKHIR -> mapOf(
        "{nama_tutor}" to "Budi", "{nama_murid}" to "Ani", "{lokasi}" to "Jl. Melati No. 1", "{jam:menit}" to "15:30"
    )
    WaTemplates.KEY_TAGIHAN -> mapOf(
        "{nama_murid}" to "Ani", "{nomor_invoice}" to "INV-2026-0001",
        "{tanggal_awal}" to "15 Jun 2026", "{tanggal_akhir}" to "30 Jun 2026", "{total}" to "Rp450.000"
    )
    WaTemplates.KEY_KONFIRMASI_BAYAR -> mapOf(
        "{nama_murid}" to "Ani", "{nomor_invoice}" to "INV-2026-0001", "{nominal}" to "Rp500.000",
        "{tanggal_bayar}" to "20 Jun 2026", "{sisa_tagihan}" to "Rp0"
    )
    else -> mapOf(
        "{nama_tutor}" to "Budi", "{jumlah_sesi}" to "4", "{tanggal_awal}" to "15 Jun 2026",
        "{tanggal_akhir}" to "30 Jun 2026", "{total}" to "Rp600.000", "{tanggal_bayar}" to "1 Jul 2026"
    )
}

// ---------------- Export-Import Data ----------------
@Composable
fun ExportImportScreen(vm: AppViewModel) {
    val context = LocalContext.current
    val settings by vm.settings.collectAsStateWithLifecycle()
    var preview by remember { mutableStateOf<ImportPreview?>(null) }
    var pendingBytes by remember { mutableStateOf<ByteArray?>(null) }
    var previewIssues by remember { mutableStateOf<List<String>>(emptyList()) }
    var report by remember { mutableStateOf<ImportReport?>(null) }
    var showRestoreConfirm by remember { mutableStateOf(false) }
    var showFormatDetail by remember { mutableStateOf(false) }
    val lastBackup = settings[com.lespri.app.data.LespriRepository.KEY_LAST_BACKUP].orEmpty()

    val createLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/zip")) { uri ->
        if (uri != null) vm.exportBackupTo(uri)
    }
    val openLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) vm.readImportFile(uri) { bytes ->
            if (bytes != null) {
                vm.previewImport(bytes) { p ->
                    if (p != null) {
                        preview = p
                        pendingBytes = bytes
                        previewIssues = p.issues
                    }
                }
            }
        }
    }

    ScreenColumn {
        Text("Backup & Pulihkan Data", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        SectionCard("Backup Data") {
            LabelValue("Backup terakhir", if (lastBackup.isBlank()) "Belum pernah" else Formats.tanggalIndonesiaPanjang(lastBackup))
            Spacer(Modifier.height(6.dp))
            InfoNote(
                "Backup menyimpan semua data aplikasi, termasuk riwayat, ke satu file. File backup berisi data pribadi; simpan di lokasi aman.",
                tone = InfoTone.Warning
            )
            Spacer(Modifier.height(6.dp))
            TextButton(onClick = { showFormatDetail = !showFormatDetail }, modifier = Modifier.fillMaxWidth()) {
                Text(if (showFormatDetail) "Sembunyikan info file" else "Info file backup")
            }
            if (showFormatDetail) {
                InfoNote("Info teknis: file backup memakai format CSV yang aman dibuka di spreadsheet. Tanggal memakai format standar (ISO 8601) dan nominal rupiah berupa angka bulat.", tone = InfoTone.Info)
                Spacer(Modifier.height(6.dp))
            }
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Button(onClick = { createLauncher.launch("lespri_backup_${vm.repo.todayIso()}.zip") }, modifier = Modifier.fillMaxWidth()) { Text("Backup Data") }
                OutlinedButton(onClick = {
                    vm.shareBackup { uri ->
                        if (uri != null) {
                            val send = Intent(Intent.ACTION_SEND).apply {
                                type = "application/zip"
                                putExtra(Intent.EXTRA_STREAM, uri)
                                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                            }
                            try {
                                context.startActivity(Intent.createChooser(send, "Bagikan backup"))
                            } catch (e: Exception) {
                                vm.showSnack("Tidak ada aplikasi untuk membagikan file.")
                            }
                        }
                    }
                }, modifier = Modifier.fillMaxWidth()) { Text("Bagikan Backup") }
            }
        }
        SectionCard("Pulihkan dari Backup") {
            InfoNote("Pilih file backup (.zip). Aplikasi akan menampilkan isi file sebelum dipulihkan. Jika gagal, data lama tidak berubah.", tone = InfoTone.Info)
            Spacer(Modifier.height(6.dp))
            Button(onClick = { openLauncher.launch(arrayOf("application/zip", "application/octet-stream", "*/*")) }) { Text("Pilih File Backup") }
        }
        Spacer(Modifier.height(16.dp))
    }

    preview?.let { p ->
        AlertDialog(
            onDismissRequest = { preview = null; pendingBytes = null },
            title = { Text("Pratinjau Pemulihan") },
            text = {
                Column(Modifier.verticalScroll(rememberScrollState())) {
                    SectionLabel("Ringkasan data")
                    LabelValue("Versi file", p.schemaVersion.toString())
                    LabelValue("Versi aplikasi", p.appVersion)
                    LabelValue("Waktu backup", Formats.tanggalIndonesiaPanjang(p.exportedAt))
                    LabelValue("Data di riwayat", p.softDeleted.toString())
                    for ((k, v) in p.counts) Text("$k: $v baris", style = MaterialTheme.typography.bodySmall)
                    if (previewIssues.isNotEmpty()) {
                        SectionLabel("Potensi masalah")
                        InfoNote(
                            text = previewIssues.joinToString("\n") { "- $it" },
                            tone = InfoTone.Error
                        )
                    }
                    SectionLabel("Penjelasan mode")
                    InfoNote("Gabungkan: data baru ditambahkan, data dengan nomor sama diperbarui. Ganti semua: seluruh data diganti dengan isi backup setelah konfirmasi, dan aplikasi membuat backup dulu.", tone = InfoTone.Neutral)
                }
            },
            confirmButton = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Button(onClick = {
                        val bytes = pendingBytes
                        preview = null
                        if (bytes != null) vm.runImport(bytes, restore = false) { r -> report = r }
                    }, enabled = previewIssues.isEmpty(), modifier = Modifier.fillMaxWidth()) { Text("Gabungkan data") }
                    DangerOutlinedButton(
                        text = "Ganti semua data dengan isi backup",
                        onClick = { showRestoreConfirm = true },
                        enabled = previewIssues.isEmpty(),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            dismissButton = { TextButton(onClick = { preview = null; pendingBytes = null }) { Text("Batal") } }
        )
    }

    if (showRestoreConfirm) {
        AlertDialog(
            onDismissRequest = { showRestoreConfirm = false },
            title = { Text("Ganti semua data dengan isi backup?") },
            text = { Text("Semua data saat ini akan diganti dengan isi backup. Backup otomatis dibuat terlebih dahulu. Lanjutkan?") },
            confirmButton = {
                DangerButton(
                    text = "Ganti semua data",
                    onClick = {
                        showRestoreConfirm = false
                        preview = null
                        val bytes = pendingBytes
                        pendingBytes = null
                        if (bytes != null) vm.runImport(bytes, restore = true) { r -> report = r }
                    }
                )
            },
            dismissButton = { TextButton(onClick = { showRestoreConfirm = false }) { Text("Batal") } }
        )
    }

    report?.let { r ->
        AlertDialog(
            onDismissRequest = { report = null },
            title = { Text(if (r.success) "Pemulihan Berhasil" else "Pemulihan Gagal") },
            text = {
                Column {
                    Text(r.message)
                    for ((k, v) in r.counts) Text("$k: $v baris", style = MaterialTheme.typography.bodySmall)
                    if (r.errors.isNotEmpty()) {
                        Spacer(Modifier.height(4.dp))
                        Text("Rincian masalah:", fontWeight = FontWeight.Bold)
                        for (e in r.errors.take(3)) Text("- $e", style = MaterialTheme.typography.bodySmall)
                        if (r.errors.size > 3) Text("…dan ${r.errors.size - 3} masalah lain.", style = MaterialTheme.typography.bodySmall)
                    }
                }
            },
            confirmButton = { Button(onClick = { report = null }) { Text("Tutup") } }
        )
    }
}

// ---------------- FAQ ----------------
@Composable
fun FaqScreen(vm: AppViewModel) {
    val faqText by androidx.compose.runtime.produceState(initialValue = "") {
        value = withContext(Dispatchers.IO) { vm.faqRepository.loadFaq() }
    }
    var search by remember { mutableStateOf("") }
    var expandedIndex by remember { mutableStateOf<Int?>(null) }
    val sections = remember(faqText) { FaqLogic.parseSections(faqText) }

    ScreenColumn {
        AppTextField("Cari di FAQ", search, { search = it; expandedIndex = null }, clearable = true)

        val hits = remember(search, faqText) { if (search.isBlank()) emptyList() else FaqLogic.search(search, faqText, 5) }

        if (search.isNotBlank()) {
            if (hits.isEmpty()) {
                EmptyNotice("Tidak ada hasil di Pusat Bantuan.")
            } else {
                for (hit in hits) {
                    val isExpanded = expandedIndex == hit.sectionIndex
                    val section = sections.getOrNull(hit.sectionIndex)
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 3.dp)
                            .clickable {
                                expandedIndex = if (isExpanded) null else hit.sectionIndex
                            },
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        Column(Modifier.padding(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    hit.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.weight(1f)
                                )
                                Text(
                                    if (isExpanded) "▲" else "▼",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            if (!isExpanded && hit.snippet.isNotBlank()) {
                                Spacer(Modifier.height(2.dp))
                                Text(hit.snippet, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            if (isExpanded && section != null) {
                                Spacer(Modifier.height(8.dp))
                                Text(
                                    parseMarkdownToAnnotatedString(section.content),
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                        }
                    }
                }
            }
        } else {
            for ((idx, s) in sections.withIndex()) {
                val isExpanded = expandedIndex == idx
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 3.dp)
                        .clickable {
                            expandedIndex = if (isExpanded) null else idx
                        },
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Column(Modifier.padding(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                s.title,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                if (isExpanded) "▲" else "▼",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        if (isExpanded) {
                            Spacer(Modifier.height(8.dp))
                            Text(
                                parseMarkdownToAnnotatedString(s.content),
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(16.dp))
    }
}

// ---------------- Bantuan (Asisten Lespri) ----------------
private enum class ChatRole { User, Bot }

private data class ChatMessage(
    val role: ChatRole,
    val text: String,
    val loading: Boolean = false,
    val failed: Boolean = false,
    val footer: Boolean = false,
    val usedDataContext: Boolean = false,
    val showFaqButton: Boolean = false,
    val retryQuestion: String? = null
)

private const val HELP_GREETING_ONLINE =
    "Halo! Saya Asisten Lespri. Tanyakan kendala atau cara penggunaan aplikasi, atau buka FAQ."

private const val HELP_GREETING_OFFLINE =
    "Halo! Sedang offline. Fitur ini butuh internet. Buka FAQ untuk mencari jawaban di Pusat Bantuan lokal."

@Composable
fun HelpScreen(vm: AppViewModel, nav: NavHostController) {
    val context = LocalContext.current
    val softwareKeyboardController = LocalSoftwareKeyboardController.current
    var question by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(false) }
    var askPersonalConfirm by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()
    var job by remember { mutableStateOf<Job?>(null) }
    var online by remember { mutableStateOf(isOnline(context)) }
    val scrollState = rememberScrollState()
    val messages = remember { mutableStateListOf<ChatMessage>() }

    val hasAnswered = messages.any { msg ->
        msg.role == ChatRole.Bot && !msg.loading && !msg.failed &&
            msg.text != HELP_GREETING_ONLINE && msg.text != HELP_GREETING_OFFLINE
    }

    fun resetChat() {
        val currentOnline = isOnline(context)
        online = currentOnline
        messages.clear()
        question = ""
        askPersonalConfirm = null
        val greeting = if (currentOnline) HELP_GREETING_ONLINE else HELP_GREETING_OFFLINE
        messages.add(ChatMessage(ChatRole.Bot, greeting, showFaqButton = true))
    }

    LaunchedEffect(Unit) {
        resetChat()
    }

    LaunchedEffect(messages.size, messages.lastOrNull()?.loading) {
        scrollState.animateScrollTo(Int.MAX_VALUE)
    }

    fun doAsk(q: String) {
        val trimmed = q.trim()
        if (trimmed.isEmpty() || loading) return
        softwareKeyboardController?.hide()
        messages.add(ChatMessage(ChatRole.User, trimmed))
        val botIndex = messages.size
        messages.add(ChatMessage(ChatRole.Bot, "", loading = true))
        loading = true
        job = scope.launch {
            val result = vm.helpService.ask(trimmed)
            loading = false
            val stillOnline = isOnline(context)
            messages[botIndex] = if (result.text != null) {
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

    fun onSend() {
        val q = question.trim()
        if (q.isEmpty() || loading || !online || vm.helpService.isRateLimited()) return
        question = ""
        if (FaqLogic.containsPersonalData(q)) {
            askPersonalConfirm = q
            return
        }
        doAsk(q)
    }

    Column(Modifier.fillMaxSize()) {
        Column(
            Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(scrollState)
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            for (msg in messages) {
                ChatBubble(
                    msg = msg,
                    onFaq = { nav.navigate("faq") },
                    onRetry = {
                        val q = msg.retryQuestion
                        if (q != null) {
                            val idx = messages.indexOf(msg)
                            if (idx >= 0) messages.removeAt(idx)
                            if (idx - 1 >= 0 && messages[idx - 1].role == ChatRole.User && messages[idx - 1].text == q) {
                                messages.removeAt(idx - 1)
                            }
                            doAsk(q)
                        }
                    }
                )
            }
            if (vm.helpService.isRateLimited()) {
                Text(
                    "Batas pemakaian tercapai. Tunggu 10 menit atau buka Pusat Bantuan lokal.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error
                )
            }
        }
        Column(
            Modifier
                .fillMaxWidth()
                .padding(12.dp)
                .imePadding()
        ) {
            if (!hasAnswered) {
                if (loading) {
                    OutlinedButton(
                        onClick = {
                            job?.cancel()
                            loading = false
                            messages.removeAll { it.loading }
                            val last = messages.lastOrNull()
                            if (last?.role == ChatRole.User) {
                                question = last.text
                                messages.removeAt(messages.lastIndex)
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("Batalkan") }
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AppTextField(
                            "Tulis pertanyaan atau kendala…",
                            question,
                            { if (it.length <= FaqLogic.CHAT_MAX_QUESTION_CHARS) question = it },
                            singleLine = false,
                            maxLines = 4,
                            enabled = online && !vm.helpService.isRateLimited(),
                            modifier = Modifier.weight(1f),
                            supportingText = "${question.length}/${FaqLogic.CHAT_MAX_QUESTION_CHARS}",
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                            keyboardActions = KeyboardActions(onSend = { onSend() })
                        )
                        Button(
                            enabled = question.isNotBlank() && online && !vm.helpService.isRateLimited(),
                            onClick = { onSend() }
                        ) { Text("Kirim") }
                    }
                }
            } else {
                Button(
                    onClick = { resetChat() },
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Ajukan pertanyaan lain") }
            }
        }
    }

    askPersonalConfirm?.let { q ->
        AlertDialog(
            onDismissRequest = { askPersonalConfirm = null },
            title = { Text("Data pribadi terdeteksi") },
            text = { Text("Pertanyaan tampaknya memuat data pribadi. Kirim tanpa data pribadi?") },
            confirmButton = {
                Button(onClick = { askPersonalConfirm = null; doAsk(q) }) { Text("Kirim") }
            },
            dismissButton = { TextButton(onClick = { askPersonalConfirm = null }) { Text("Batal") } }
        )
    }
}

@Composable
private fun ChatBubble(msg: ChatMessage, onFaq: () -> Unit, onRetry: () -> Unit) {
    val isUser = msg.role == ChatRole.User
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start
    ) {
        Card(
            modifier = Modifier.widthIn(max = 320.dp),
            colors = CardDefaults.cardColors(
                containerColor = if (isUser) MaterialTheme.colorScheme.primaryContainer
                else MaterialTheme.colorScheme.surfaceVariant
            )
        ) {
            Column(Modifier.padding(10.dp)) {
                if (msg.loading) {
                    Text("Mencari jawaban…", style = MaterialTheme.typography.bodyMedium)
                    Spacer(Modifier.height(6.dp))
                    androidx.compose.material3.LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                } else {
                    Text(parseMarkdownToAnnotatedString(msg.text), style = MaterialTheme.typography.bodyMedium)
                    if (msg.failed) {
                        Spacer(Modifier.height(4.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            FilledTonalButton(onClick = onRetry) { Text("Coba lagi") }
                            OutlinedButton(onClick = onFaq) { Text("Buka FAQ") }
                        }
                    } else if (msg.showFaqButton) {
                        Spacer(Modifier.height(4.dp))
                        OutlinedButton(onClick = onFaq) { Text("Buka FAQ") }
                    }
                }
            }
        }
    }
}

private fun isOnline(context: android.content.Context): Boolean {
    return try {
        val cm = context.getSystemService(android.content.Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val capabilities = cm.getNetworkCapabilities(cm.activeNetwork) ?: return false
        capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    } catch (e: Exception) {
        false
    }
}

// ---------------- Pengaturan & Reset ----------------
@Composable
fun SettingsScreen(vm: AppViewModel, nav: NavHostController) {
    val context = LocalContext.current
    ScreenColumn {
        Text("Pengaturan", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        SectionCard("Versi aplikasi") {
            LabelValue("Versi aplikasi", BuildConfig.VERSION_NAME)
            LabelValue("Versi data", AppDatabase.VERSION.toString())
        }
        SectionCard("Kebijakan Privasi") {
            OutlinedButton(onClick = {
                try {
                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://susantohenri.github.io/privacy-policy")).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                } catch (e: Exception) {
                    vm.showSnack("Tidak ada aplikasi browser untuk membuka tautan.")
                }
            }) { Text("Buka Kebijakan Privasi") }
        }
        SectionCard("Reset data") {
            Text("Hapus semua data dan mulai dari awal. Buat backup dulu agar data aman.")
            Spacer(Modifier.height(6.dp))
            Button(onClick = { nav.navigate("reset") }) { Text("Reset data") }
        }
        Spacer(Modifier.height(16.dp))
    }
}

@Composable
fun ResetScreen(vm: AppViewModel, nav: NavHostController) {
    var step by remember { mutableStateOf(1) }
    var backupBytes by remember { mutableStateOf<ByteArray?>(null) }
    var backupSaved by remember { mutableStateOf(false) }
    var confirmText by remember { mutableStateOf("") }
    var checking by remember { mutableStateOf(true) }
    var done by remember { mutableStateOf(false) }
    val createLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/zip")) { uri ->
        val bytes = backupBytes
        if (uri != null && bytes != null) {
            vm.saveBackupBytesToUri(bytes, uri) { ok -> if (ok) backupSaved = true }
        }
    }

    LaunchedEffect(Unit) {
        if (vm.repo.isDatabaseEmpty()) {
            vm.resetData { done = true }
            step = 4
        }
        checking = false
    }

    ScreenColumn {
        Text("Reset Data", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        if (checking) { Text("Memeriksa data…"); return@ScreenColumn }
        if (done || step == 4) {
            SectionCard("Selesai") {
                Text("Reset data selesai. Aplikasi kembali kosong siap digunakan untuk data baru.")
                Spacer(Modifier.height(6.dp))
                Button(onClick = { vm.clearFromDashboard(); nav.navigate("dashboard") { popUpTo("dashboard") { inclusive = true } } }) { Text("Kembali ke Dashboard") }
            }
            return@ScreenColumn
        }
        when (step) {
            1 -> SectionCard("1. Buat Backup") {
                Text("Aplikasi menyimpan semua data (termasuk riwayat) ke satu file backup.")
                Spacer(Modifier.height(6.dp))
                if (backupBytes == null) {
                    Button(onClick = { vm.createBackupBytes { bytes -> if (bytes != null) backupBytes = bytes } }) { Text("Buat Backup") }
                } else {
                    Text("File backup siap (${backupBytes!!.size / 1024} KB).")
                    Button(onClick = { createLauncher.launch("lespri_backup_sebelum_reset_${vm.repo.todayIso()}.zip") }) { Text("Simpan file cadangan") }
                    if (backupSaved) {
                        Text("File backup sudah tersimpan di lokasi yang dipilih.", color = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.height(6.dp))
                        Button(onClick = { step = 2 }) { Text("Lanjut") }
                    }
                }
            }
            2 -> SectionCard("2. Konfirmasi") {
                Text("Semua data akan dihapus permanen dan tidak bisa dikembalikan tanpa file backup. Data yang dihapus: murid, tutor, mata pelajaran, jadwal, presensi, tagihan, pembayaran, honor, koreksi, dan pengaturan. Nomor urut mulai dari awal lagi.")
                Spacer(Modifier.height(6.dp))
                Text("Ketik RESET untuk melanjutkan:", fontWeight = FontWeight.Bold)
                AppTextField("Konfirmasi", confirmText, { confirmText = it })
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedButton(onClick = { step = 1 }) { Text("Kembali") }
                    DangerButton(
                        text = "Reset Sekarang",
                        enabled = confirmText.trim() == "RESET",
                        onClick = {
                            vm.resetData {
                                done = true
                                step = 4
                            }
                        }
                    )
                }
            }
        }
        Spacer(Modifier.height(16.dp))
    }
}
