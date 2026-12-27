package com.lespri.app.help

import com.lespri.app.data.HelpReadOnlyDao
import com.lespri.app.domain.Billing
import com.lespri.app.domain.Formats
import java.time.LocalDateTime

/**
 * Membaca snapshot kondisi data lewat [HelpReadOnlyDao] (hanya SELECT) dan
 * menghitung fakta turunan dengan logika domain yang sama dengan UI.
 * Tidak menyimpan dan tidak menulis data.
 */
class HelpDataReader(
    private val dao: HelpReadOnlyDao,
    private val clock: () -> LocalDateTime = { LocalDateTime.now() }
) {
    suspend fun nameCatalog(limit: Int = MAX_NAME_CATALOG): List<HelpNameRow> = dao.nameCatalog(limit)

    private fun rupiah(value: Long): String =
        Formats.rupiah(value.coerceIn(Int.MIN_VALUE.toLong(), Int.MAX_VALUE.toLong()).toInt())

    private fun tanggal(iso: String): String = Formats.tanggalIndonesia(iso.take(10))

    private class NameMasker(
        private val catalog: List<HelpNameRow>,
        private val mentionedIds: Set<String>
    ) {
        private val muridAlias = mutableMapOf<String, String>()
        private val tutorAlias = mutableMapOf<String, String>()

        fun name(id: String?, jenis: String): String {
            if (id == null) return "Tidak diisi"
            val row = catalog.firstOrNull { it.id == id } ?: return "Tidak ditemukan"
            if (id in mentionedIds) return row.nama
            val alias = if (jenis == "tutor") tutorAlias else muridAlias
            return alias.getOrPut(id) {
                if (jenis == "tutor") "Tutor ${alias.size + 1}" else "Murid ${alias.size + 1}"
            }
        }
    }

    private fun mentionedMuridIds(intent: HelpIntent): Set<String> =
        intent.mentionedNames.filter { it.jenis == "murid" }.map { it.id }.toSet()

    private fun mentionedTutorIds(intent: HelpIntent): Set<String> =
        intent.mentionedNames.filter { it.jenis == "tutor" }.map { it.id }.toSet()

    private fun muridLine(murid: HelpMuridRow, mask: NameMasker, reason: String): String {
        val detail = listOfNotNull(murid.jenjang, murid.kelas).joinToString(" / ")
        val extra = if (detail.isBlank()) "" else " ($detail)"
        return "${mask.name(murid.id, "murid")}$extra - $reason"
    }

    private fun weekdays(period: HelpPeriod): Set<Int> =
        if (period.start == period.end) setOf(period.start.dayOfWeek.value) else (1..7).toSet()

    private suspend fun tagihanRows(
        intent: HelpIntent,
        muridId: String?
    ): List<HelpTagihanRow> =
        if (intent.period != null) {
            dao.tagihanInWindow(
                intent.period.start.toString(),
                intent.period.end.toString(),
                muridId
            )
        } else {
            dao.allTagihanWithPayments()
        }

    suspend fun buildSnapshot(
        intent: HelpIntent,
        catalog: List<HelpNameRow>,
        now: LocalDateTime = clock()
    ): HelpSnapshot {
        val mentionedMurid = mentionedMuridIds(intent)
        val mentionedTutor = mentionedTutorIds(intent)
        val mask = NameMasker(catalog, intent.mentionedNames.map { it.id }.toSet())
        val period = intent.period
        val periodLabel = period?.label ?: "semua data"
        val emptyDatabase = when (intent.topic) {
            HelpTopic.DashboardSummary -> {
                val counts = HelpCountsRow(
                    dao.countActiveMurid(),
                    dao.countActiveTutor(),
                    dao.countActiveJadwal(now.dayOfWeek.value),
                    dao.countPresensiBelumDitagih()
                )
                counts.muridAktif == 0L && counts.tutorAktif == 0L &&
                    dao.allTagihanWithPayments().isEmpty() &&
                    dao.allPresensiBelumDibayarHonor().isEmpty()
            }
            HelpTopic.MuridAttention -> dao.muridWithDetails().isEmpty()
            HelpTopic.Tagihan -> dao.allTagihanWithPayments().isEmpty()
            HelpTopic.PresensiBelumDitagih -> dao.allPresensiBelumDitagih().isEmpty()
            HelpTopic.Honor -> dao.allPresensiBelumDibayarHonor().isEmpty()
            HelpTopic.Jadwal -> dao.activeJadwal().isEmpty()
            HelpTopic.EntityCandidates -> false
            null -> false
        }

        return when (intent.topic) {
            HelpTopic.DashboardSummary -> dashboardSnapshot(now, emptyDatabase, periodLabel)
            HelpTopic.MuridAttention -> muridAttentionSnapshot(now, intent, mask, mentionedMurid, emptyDatabase, periodLabel)
            HelpTopic.Tagihan -> tagihanSnapshot(now, intent, mask, mentionedMurid, periodLabel, emptyDatabase)
            HelpTopic.PresensiBelumDitagih -> presensiSnapshot(now, intent, mask, mentionedMurid, periodLabel, emptyDatabase)
            HelpTopic.Honor -> honorSnapshot(now, intent, mask, mentionedTutor, periodLabel, emptyDatabase)
            HelpTopic.Jadwal -> jadwalSnapshot(now, intent, mask, mentionedMurid, mentionedTutor, periodLabel, emptyDatabase)
            HelpTopic.EntityCandidates -> entityCandidatesSnapshot(now, intent, emptyDatabase)
            null -> HelpSnapshot(
                topic = HelpTopic.EntityCandidates,
                generatedAt = now,
                referenceDate = now.toLocalDate(),
                period = period,
                emptyDatabase = true,
                facts = listOf(HelpFact("Kondisi data", "Tidak ada topik data")),
                lines = emptyList()
            )
        }
    }

    private suspend fun dashboardSnapshot(
        now: LocalDateTime,
        emptyDatabase: Boolean,
        periodLabel: String
    ): HelpSnapshot {
        val tanggalIso = now.toLocalDate().toString()
        val jadwalHariIniEfektif = dao.countActiveJadwalEfektif(now.dayOfWeek.value, tanggalIso) + dao.countPenggantiOn(tanggalIso)
        val counts = HelpCountsRow(
            dao.countActiveMurid(),
            dao.countActiveTutor(),
            jadwalHariIniEfektif,
            dao.countPresensiBelumDitagih()
        )
        val tagihan = dao.allTagihanWithPayments()
        val belumLunas = tagihan.filter {
            Billing.statusBayar(it.total.toInt(), it.dibayar.toInt()) != Billing.STATUS_LUNAS
        }
        val piutang = belumLunas.sumOf { Billing.sisaTagihan(it.total.toInt(), it.dibayar.toInt()).toLong() }
        val honorRows = dao.allPresensiBelumDibayarHonor()
        val honorTotal = honorRows.sumOf { it.honorTutor.toInt().toLong() }
        val jadwal = dao.activeJadwal()
        val jadwalTanpaTutor = jadwal.count { it.status == "Aktif" && it.tutorId == null }
        val murid = dao.muridWithDetails()
        val jadwalIds = dao.activeJadwalMuridIds().toSet()
        val muridTanpaJadwal = murid.count { it.status == "Aktif" && it.id !in jadwalIds }

        val facts = listOf(
            HelpFact("Murid aktif", counts.muridAktif.toString()),
            HelpFact("Tutor aktif", counts.tutorAktif.toString()),
            HelpFact("Jadwal aktif hari ini", counts.jadwalHariIni.toString()),
            HelpFact("Presensi belum ditagih", counts.presensiBelumDitagih.toString()),
            HelpFact("Tagihan belum lunas", belumLunas.size.toString()),
            HelpFact("Sisa tagihan belum lunas", rupiah(piutang)),
            HelpFact("Honor belum dibayar", rupiah(honorTotal)),
            HelpFact("Murid tanpa jadwal", muridTanpaJadwal.toString()),
            HelpFact("Jadwal tanpa tutor", jadwalTanpaTutor.toString())
        )
        return HelpSnapshot(
            topic = HelpTopic.DashboardSummary,
            generatedAt = now,
            referenceDate = now.toLocalDate(),
            period = null,
            emptyDatabase = emptyDatabase,
            facts = facts,
            lines = if (emptyDatabase) listOf("Belum ada data.") else emptyList(),
            totalCount = belumLunas.size,
            truncated = false
        )
    }

    private suspend fun muridAttentionSnapshot(
        now: LocalDateTime,
        intent: HelpIntent,
        mask: NameMasker,
        mentionedMurid: Set<String>,
        emptyDatabase: Boolean,
        periodLabel: String
    ): HelpSnapshot {
        val murid = dao.muridWithDetails()
        val jadwalIds = dao.activeJadwalMuridIds().toSet()
        val activeNoJadwal = murid.filter { it.status == "Aktif" && it.id !in jadwalIds }
        val nonaktif = murid.filter { it.status == "Nonaktif" }
        val cuti = murid.filter { it.status == "Cuti" }
        val active = if (mentionedMurid.isEmpty()) activeNoJadwal else activeNoJadwal.filter { it.id in mentionedMurid }
        val inactiveRows = if (mentionedMurid.isEmpty()) nonaktif else nonaktif.filter { it.id in mentionedMurid }
        val cutiRows = if (mentionedMurid.isEmpty()) cuti else cuti.filter { it.id in mentionedMurid }
        val all = buildList {
            addAll(active)
            addAll(cutiRows)
            addAll(inactiveRows)
        }
        val shown = all.take(MAX_ROWS_PER_TOPIC)
        val lines = shown.map { murid ->
            val reason = if (murid.status == "Aktif") "belum punya jadwal" else "status ${murid.status}"
            muridLine(murid, mask, reason)
        }
        val facts = listOf(
            HelpFact("Murid aktif tanpa jadwal", active.size.toString()),
            HelpFact("Murid cuti", cutiRows.size.toString()),
            HelpFact("Murid nonaktif", inactiveRows.size.toString()),
            HelpFact("Periode", periodLabel)
        )
        return HelpSnapshot(
            topic = HelpTopic.MuridAttention,
            generatedAt = now,
            referenceDate = now.toLocalDate(),
            period = intent.period,
            emptyDatabase = emptyDatabase,
            facts = facts,
            lines = if (all.isEmpty()) listOf("Belum ada murid atau perhatian.") else lines,
            totalCount = all.size,
            truncated = all.size > shown.size
        )
    }

    private suspend fun tagihanSnapshot(
        now: LocalDateTime,
        intent: HelpIntent,
        mask: NameMasker,
        mentionedMurid: Set<String>,
        periodLabel: String,
        emptyDatabase: Boolean
    ): HelpSnapshot {
        val muridId = mentionedMurid.firstOrNull()
        val rows = tagihanRows(intent, muridId)
        val unpaid = rows.filter {
            Billing.statusBayar(it.total.toInt(), it.dibayar.toInt()) != Billing.STATUS_LUNAS
        }
        val sisa = unpaid.sumOf { Billing.sisaTagihan(it.total.toInt(), it.dibayar.toInt()).toLong() }
        val shown = unpaid.take(MAX_ROWS_PER_TOPIC)
        val lines = shown.map { row ->
            val status = Billing.statusBayar(row.total.toInt(), row.dibayar.toInt())
            val sisaRow = Billing.sisaTagihan(row.total.toInt(), row.dibayar.toInt())
            val mulai = tanggal(row.periodeMulai)
            val akhir = if (row.periodeMulai.take(10) == row.periodeAkhir.take(10)) mulai else "${tanggal(row.periodeMulai)} s/d ${tanggal(row.periodeAkhir)}"
            "${row.nomor} - ${mask.name(row.muridId, "murid")} - $mulai - total ${rupiah(row.total)}, bayar ${rupiah(row.dibayar)}, sisa ${rupiah(sisaRow.toLong())} ($status)"
        }
        val facts = listOf(
            HelpFact("Tagihan belum lunas", unpaid.size.toString()),
            HelpFact("Total sisa", rupiah(sisa)),
            HelpFact("Periode", periodLabel)
        )
        return HelpSnapshot(
            topic = HelpTopic.Tagihan,
            generatedAt = now,
            referenceDate = now.toLocalDate(),
            period = intent.period,
            emptyDatabase = emptyDatabase,
            facts = facts,
            lines = if (unpaid.isEmpty()) listOf("Belum ada tagihan belum lunas untuk periode ini.") else lines,
            totalCount = unpaid.size,
            truncated = unpaid.size > shown.size
        )
    }

    private suspend fun presensiSnapshot(
        now: LocalDateTime,
        intent: HelpIntent,
        mask: NameMasker,
        mentionedMurid: Set<String>,
        periodLabel: String,
        emptyDatabase: Boolean
    ): HelpSnapshot {
        val muridId = mentionedMurid.firstOrNull()
        val rows = if (intent.period != null) {
            dao.presensiBelumDitagihInWindow(intent.period.start.toString(), intent.period.end.toString())
        } else {
            dao.allPresensiBelumDitagih()
        }
        val filtered = if (muridId == null) rows else rows.filter { it.muridId == muridId }
        val shown = filtered.take(MAX_ROWS_PER_TOPIC)
        val mapel = dao.mapelNames().associate { it.id to it.nama }
        val lines = shown.map { p ->
            "${tanggal(p.tanggal)} - ${mask.name(p.muridId, "murid")} - ${mapel[p.mapelId] ?: "Mapel"} - tarif ${rupiah(p.tarifMurid)}, honor ${rupiah(p.honorTutor)}"
        }
        val facts = listOf(
            HelpFact("Presensi belum ditagih", filtered.size.toString()),
            HelpFact("Total tarif", rupiah(filtered.sumOf { it.tarifMurid.toInt().toLong() })),
            HelpFact("Total honor", rupiah(filtered.sumOf { it.honorTutor.toInt().toLong() })),
            HelpFact("Periode", periodLabel)
        )
        return HelpSnapshot(
            topic = HelpTopic.PresensiBelumDitagih,
            generatedAt = now,
            referenceDate = now.toLocalDate(),
            period = intent.period,
            emptyDatabase = emptyDatabase,
            facts = facts,
            lines = if (filtered.isEmpty()) listOf("Belum ada presensi belum ditagih untuk periode ini.") else lines,
            totalCount = filtered.size,
            truncated = filtered.size > shown.size
        )
    }

    private data class HonorGroup(
        val tutorId: String?,
        val sessions: Int,
        val total: Long,
        val lastPayment: HelpHonorPaymentRow?
    )

    private suspend fun honorSnapshot(
        now: LocalDateTime,
        intent: HelpIntent,
        mask: NameMasker,
        mentionedTutor: Set<String>,
        periodLabel: String,
        emptyDatabase: Boolean
    ): HelpSnapshot {
        val tutorId = mentionedTutor.firstOrNull()
        val rows = if (intent.period != null) {
            dao.presensiBelumDibayarHonorInWindow(
                intent.period.start.toString(),
                intent.period.end.toString(),
                tutorId
            )
        } else {
            dao.allPresensiBelumDibayarHonor()
        }
        val filtered = if (tutorId == null) rows else rows.filter { it.tutorId == tutorId }
        val payments = dao.allHonorPayments()
        val lastByTutor = mutableMapOf<String, HelpHonorPaymentRow>()
        payments.forEach { lastByTutor[it.tutorId] = it }
        val groups = filtered.groupBy { it.tutorId }.map { (id, list) ->
            HonorGroup(
                tutorId = id,
                sessions = list.size,
                total = list.sumOf { it.honorTutor },
                lastPayment = id?.let { lastByTutor[it] }
            )
        }.sortedByDescending { it.total }
        val shown = groups.take(MAX_ROWS_PER_TOPIC)
        val lines = shown.map { g ->
            val last = g.lastPayment?.let { "${tanggal(it.tanggal)} (${rupiah(it.total)})" } ?: "belum dibayar"
            "${mask.name(g.tutorId, "tutor")} - ${g.sessions} sesi - total ${rupiah(g.total)} - pembayaran terakhir: $last"
        }
        val facts = listOf(
            HelpFact("Honor belum dibayar", rupiah(filtered.sumOf { it.honorTutor.toInt().toLong() })),
            HelpFact("Jumlah sesi", filtered.size.toString()),
            HelpFact("Jumlah tutor", groups.size.toString()),
            HelpFact("Periode", periodLabel)
        )
        return HelpSnapshot(
            topic = HelpTopic.Honor,
            generatedAt = now,
            referenceDate = now.toLocalDate(),
            period = intent.period,
            emptyDatabase = emptyDatabase,
            facts = facts,
            lines = if (filtered.isEmpty()) listOf("Belum ada honor belum dibayar untuk periode ini.") else lines,
            totalCount = groups.size,
            truncated = groups.size > shown.size
        )
    }

    private suspend fun jadwalSnapshot(
        now: LocalDateTime,
        intent: HelpIntent,
        mask: NameMasker,
        mentionedMurid: Set<String>,
        mentionedTutor: Set<String>,
        periodLabel: String,
        emptyDatabase: Boolean
    ): HelpSnapshot {
        val hariSet = intent.period?.let { weekdays(it) } ?: setOf(now.dayOfWeek.value)
        val rows = dao.activeJadwal().filter { row ->
            row.hari in hariSet &&
                (mentionedMurid.isEmpty() || row.muridId in mentionedMurid) &&
                (mentionedTutor.isEmpty() || row.tutorId == null || row.tutorId in mentionedTutor)
        }
        val mapel = dao.mapelNames().associate { it.id to it.nama }
        val shown = rows.take(MAX_ROWS_PER_TOPIC)
        val lines = shown.map { j ->
            val tutor = j.tutorId?.let { mask.name(it, "tutor") } ?: "Belum ada tutor"
            "${Formats.namaHari(j.hari)} ${Formats.jam(j.jamMulai)}-${Formats.jam(j.jamSelesai)} - ${mask.name(j.muridId, "murid")} - ${mapel[j.mapelId] ?: "Mapel"} - $tutor - ${j.status}"
        }
        val facts = listOf(
            HelpFact("Jadwal", rows.size.toString()),
            HelpFact("Jadwal tanpa tutor", rows.count { it.tutorId == null }.toString()),
            HelpFact("Periode", periodLabel)
        )
        return HelpSnapshot(
            topic = HelpTopic.Jadwal,
            generatedAt = now,
            referenceDate = now.toLocalDate(),
            period = intent.period,
            emptyDatabase = emptyDatabase,
            facts = facts,
            lines = if (rows.isEmpty()) listOf("Belum ada jadwal untuk periode ini.") else lines,
            totalCount = rows.size,
            truncated = rows.size > shown.size
        )
    }

    private suspend fun entityCandidatesSnapshot(
        now: LocalDateTime,
        intent: HelpIntent,
        emptyDatabase: Boolean
    ): HelpSnapshot {
        val candidates = intent.ambiguousCandidates.take(MAX_NAME_CANDIDATES)
        val lines = candidates.map { c ->
            val detail = listOfNotNull(c.jenjang, c.kelas).joinToString(" / ")
            "${c.nama} (${if (c.jenis == "tutor") "tutor" else "murid"}, ${c.status}${if (detail.isBlank()) "" else " - $detail"})"
        }
        return HelpSnapshot(
            topic = HelpTopic.EntityCandidates,
            generatedAt = now,
            referenceDate = now.toLocalDate(),
            period = intent.period,
            emptyDatabase = emptyDatabase,
            facts = listOf(HelpFact("Kandidat nama", candidates.size.toString())),
            lines = if (candidates.isEmpty()) listOf("Tidak ada kandidat nama.") else lines,
            totalCount = candidates.size,
            truncated = false
        )
    }
}