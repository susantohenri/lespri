package com.lespri.app.ui.screens

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import com.lespri.app.domain.Formats
import com.lespri.app.ui.AppTextField
import com.lespri.app.ui.AppViewModel
import com.lespri.app.ui.EmptyNotice
import com.lespri.app.ui.RowItem
import com.lespri.app.ui.ScreenColumn
import com.lespri.app.ui.SectionCard

private const val SEARCH_LIMIT = 10

@Composable
fun SearchScreen(vm: AppViewModel, nav: NavHostController) {
    val murid by vm.murid.collectAsStateWithLifecycle()
    val tutor by vm.tutor.collectAsStateWithLifecycle()
    val tagihan by vm.tagihan.collectAsStateWithLifecycle()
    val jadwal by vm.jadwal.collectAsStateWithLifecycle()
    val mapel by vm.mapel.collectAsStateWithLifecycle()
    var query by remember { mutableStateOf("") }
    var showAllMurid by remember { mutableStateOf(false) }
    var showAllTutor by remember { mutableStateOf(false) }
    var showAllTagihan by remember { mutableStateOf(false) }
    var showAllMapel by remember { mutableStateOf(false) }

    val q = query.trim().lowercase()

    val muridResults = if (q.isEmpty()) emptyList() else murid.filter { m ->
        m.nama.lowercase().contains(q) || m.telepon.lowercase().contains(q) ||
            m.namaWali.lowercase().contains(q)
    }
    val tutorResults = if (q.isEmpty()) emptyList() else tutor.filter { t ->
        t.nama.lowercase().contains(q)
    }
    val tagihanResults = if (q.isEmpty()) emptyList() else tagihan.filter { t ->
        t.nomor.lowercase().contains(q)
    }
    val mapelResults = if (q.isEmpty()) emptyList() else mapel.filter { mp ->
        mp.nama.lowercase().contains(q)
    }
    val mapelIds = mapelResults.map { it.id }.toSet()
    val jadwalByMapel = if (q.isEmpty()) emptyList() else jadwal.filter { it.mapelId in mapelIds }

    ScreenColumn {
        AppTextField("Cari murid, tutor, invoice, mapel", query, { query = it }, clearable = true)

        if (q.isEmpty()) {
            EmptyNotice("Ketik nama murid, nama wali, telepon, nama tutor, nomor invoice, atau nama mata pelajaran.")
        } else if (muridResults.isEmpty() && tutorResults.isEmpty() && tagihanResults.isEmpty() && mapelResults.isEmpty()) {
            EmptyNotice("Tidak ada hasil untuk \"${query.trim()}\".")
        } else {
            SectionCard("Murid (${muridResults.size})") {
                if (muridResults.isEmpty()) EmptyNotice("Tidak ada murid yang cocok.")
                val shown = if (showAllMurid) muridResults else muridResults.take(SEARCH_LIMIT)
                for (m in shown) {
                    RowItem(
                        title = m.nama,
                        subtitle = listOf(m.telepon.ifBlank { "-" }, m.namaWali)
                            .filter { it.isNotBlank() }.joinToString(" · "),
                        onClick = { nav.navigate("murid_detail/${m.id}") }
                    )
                }
                if (muridResults.size > SEARCH_LIMIT) {
                    OutlinedButton(onClick = { showAllMurid = !showAllMurid }, modifier = Modifier.fillMaxWidth()) {
                        Text(if (showAllMurid) "Tampilkan lebih sedikit" else "Lihat semua (${muridResults.size})")
                    }
                }
            }
            SectionCard("Tutor (${tutorResults.size})") {
                if (tutorResults.isEmpty()) EmptyNotice("Tidak ada tutor yang cocok.")
                val shown = if (showAllTutor) tutorResults else tutorResults.take(SEARCH_LIMIT)
                for (t in shown) {
                    RowItem(
                        title = t.nama,
                        subtitle = t.telepon.ifBlank { "-" },
                        onClick = { nav.navigate("tutor_detail/${t.id}") }
                    )
                }
                if (tutorResults.size > SEARCH_LIMIT) {
                    OutlinedButton(onClick = { showAllTutor = !showAllTutor }, modifier = Modifier.fillMaxWidth()) {
                        Text(if (showAllTutor) "Tampilkan lebih sedikit" else "Lihat semua (${tutorResults.size})")
                    }
                }
            }
            SectionCard("Tagihan (${tagihanResults.size})") {
                if (tagihanResults.isEmpty()) EmptyNotice("Tidak ada tagihan yang cocok.")
                val shown = if (showAllTagihan) tagihanResults else tagihanResults.take(SEARCH_LIMIT)
                for (t in shown) {
                    RowItem(
                        title = "${t.nomor} · ${vm.muridName(t.muridId)}",
                        subtitle = "Total ${Formats.rupiah(t.total)} · ${Formats.tanggalIndonesia(t.createdAt)}",
                        onClick = { nav.navigate("tagihan_detail/${t.id}") }
                    )
                }
                if (tagihanResults.size > SEARCH_LIMIT) {
                    OutlinedButton(onClick = { showAllTagihan = !showAllTagihan }, modifier = Modifier.fillMaxWidth()) {
                        Text(if (showAllTagihan) "Tampilkan lebih sedikit" else "Lihat semua (${tagihanResults.size})")
                    }
                }
            }
            SectionCard("Mata Pelajaran (${mapelResults.size})") {
                if (mapelResults.isEmpty()) EmptyNotice("Tidak ada mata pelajaran yang cocok.")
                val shown = if (showAllMapel) mapelResults else mapelResults.take(SEARCH_LIMIT)
                for (mp in shown) {
                    val jumlahJadwal = jadwal.count { it.mapelId == mp.id }
                    RowItem(
                        title = mp.nama,
                        subtitle = "$jumlahJadwal jadwal",
                        onClick = {
                            vm.jadwalFilterMapel.value = mp.id
                            vm.jadwalFilterHari.value = "Semua"
                            vm.jadwalFilterTutor.value = "Semua"
                            vm.jadwalFilterMurid.value = "Semua"
                            vm.jadwalFilterStatus.value = "Semua"
                            vm.jadwalFilterTanpaTutor.value = false
                            vm.setFromDashboard(null)
                            nav.navigate("jadwal")
                        }
                    )
                }
                if (mapelResults.size > SEARCH_LIMIT) {
                    OutlinedButton(onClick = { showAllMapel = !showAllMapel }, modifier = Modifier.fillMaxWidth()) {
                        Text(if (showAllMapel) "Tampilkan lebih sedikit" else "Lihat semua (${mapelResults.size})")
                    }
                }
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}
