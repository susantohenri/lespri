package com.lespri.app.help

import java.time.LocalDate
import java.time.LocalDateTime
import java.time.temporal.TemporalAdjusters

/**
 * Memetakan pertanyaan pengguna ke topik data whitelist tanpa SQL.
 * Pertanyaan aksi dan pertanyaan cara/FAQ tidak memicu data.
 */
class HelpQueryPlanner(
    private val clock: () -> LocalDateTime = { LocalDateTime.now() }
) {
    private val actionVerbs = listOf(
        "hapus", "ubah", "simpan", "catat", "buat", "tambah",
        "nonaktifkan", "aktifkan", "reset", "import", "export", "kirim"
    )

    fun plan(question: String, catalog: List<HelpNameRow>, today: LocalDate = clock().toLocalDate()): HelpIntent {
        val normalized = normalize(question)
        val action = isActionRequest(normalized)
        val topic = detectTopic(normalized)
        val period = detectPeriod(normalized, topic, today)
        val mentioned = findNames(normalized, catalog)

        val byName = mentioned.groupBy { normalize(it.nama) }
        val ambiguous = byName.filterValues { it.size > 1 }.values.flatten().take(MAX_NAME_CANDIDATES)
        val resolved = byName.filterValues { it.size == 1 }.values.flatten()

        val effectiveTopic = when {
            action -> null
            isHowTo(normalized) -> null
            ambiguous.isNotEmpty() -> HelpTopic.EntityCandidates
            else -> topic
        }
        return HelpIntent(
            topic = effectiveTopic,
            actionRequest = action,
            faqOnly = !action && effectiveTopic == null,
            mentionedNames = resolved,
            ambiguousCandidates = ambiguous,
            period = period
        )
    }

    private fun normalize(raw: String): String {
        val lowered = raw.lowercase()
        val cleaned = lowered.replace(Regex("[^a-z0-9\\s]"), " ")
        return cleaned.replace(Regex("\\s+"), " ").trim()
    }

    private fun isHowTo(q: String): Boolean {
        val asks = q.contains("cara") || q.contains("bagaimana") || q.contains("tutorial") || q.contains("panduan")
        if (!asks) return false
        val howVerbs = listOf(
            "membuat", "mengatur", "melakukan", "langkah", "backup", "impor", "ekspor",
            "mengubah", "mengisi", "mendaftar", "menyetel", "mengaktifkan", "melihat", "lihat",
            "cek", "menampilkan", "mengetahui"
        )
        return howVerbs.any { q.contains(it) }
    }

    private fun isActionRequest(q: String): Boolean {
        val asksHow = q.contains("cara") || q.contains("bagaimana") || q.contains("tutorial") || q.contains("panduan")
        if (asksHow) return false
        if (q.contains("kenapa") || q.contains("mengapa")) return false
        val first = q.split(" ").firstOrNull().orEmpty()
        val withObject = actionVerbs.any { verb ->
            q == verb || q.startsWith("$verb ") || q.contains(" tolong $verb ") ||
                q.contains(" mohon $verb ") || q.contains(" mau $verb ") ||
                q.contains(" ingin $verb ") || q.contains(" aku mau $verb ")
        }
        return withObject || first in actionVerbs
    }

    private fun detectTopic(q: String): HelpTopic? {
        if (q.contains("presensi") && (q.contains("belum ditagih") || q.contains("belum ditagih"))) {
            return HelpTopic.PresensiBelumDitagih
        }
        if (q.contains("belum ditagih") || q.contains("sesi belum ditagih")) {
            return HelpTopic.PresensiBelumDitagih
        }
        if (q.contains("honor") || q.contains("upah tutor") || q.contains("gaji tutor") ||
            q.contains("tutor belum dibayar")
        ) {
            return HelpTopic.Honor
        }
        if (q.contains("murid") && (q.contains("tanpa jadwal") || q.contains("belum punya jadwal") ||
                q.contains("nonaktif") || q.contains("cuti") || q.contains("perhatian"))
        ) {
            return HelpTopic.MuridAttention
        }
        if (q.contains("jadwal") || q.contains("jam belajar")) {
            return HelpTopic.Jadwal
        }
        if (q.contains("tagihan") || q.contains("invoice") || q.contains("belum lunas") ||
            q.contains("sisa tagihan") || q.contains("piutang")
        ) {
            return HelpTopic.Tagihan
        }
        if (q.contains("kondisi") || q.contains("ringkasan") || q.contains("status usaha") ||
            q.contains("dashboard") || q.contains("belum lunas") || q.contains("belum dibayar") ||
            q.contains("belum ditagih") || q.contains("nonaktif") || q.contains("tanpa jadwal")
        ) {
            return HelpTopic.DashboardSummary
        }
        return null
    }

    private fun detectPeriod(q: String, topic: HelpTopic?, today: LocalDate): HelpPeriod? {
        val thisMonday = today.with(TemporalAdjusters.previousOrSame(java.time.DayOfWeek.MONDAY))
        val thisSunday = thisMonday.plusDays(6)
        val monthStart = today.withDayOfMonth(1)
        val monthEnd = monthStart.with(TemporalAdjusters.lastDayOfMonth())
        val lastMonday = thisMonday.minusDays(7)
        val lastSunday = lastMonday.plusDays(6)
        val prevMonthStart = monthStart.minusMonths(1)
        val prevMonthEnd = prevMonthStart.with(TemporalAdjusters.lastDayOfMonth())

        return when {
            q.contains("hari ini") -> HelpPeriod(today, today, "hari ini")
            q.contains("minggu ini") || q.contains("week ini") -> HelpPeriod(thisMonday, thisSunday, "minggu ini")
            q.contains("bulan ini") || q.contains("this month") -> HelpPeriod(monthStart, monthEnd, "bulan ini")
            q.contains("minggu lalu") || q.contains("last week") -> HelpPeriod(lastMonday, lastSunday, "minggu lalu")
            q.contains("bulan lalu") || q.contains("last month") -> HelpPeriod(prevMonthStart, prevMonthEnd, "bulan lalu")
            topic == HelpTopic.Jadwal -> HelpPeriod(today, today, "hari ini")
            topic == HelpTopic.Tagihan || topic == HelpTopic.PresensiBelumDitagih || topic == HelpTopic.Honor ->
                HelpPeriod(monthStart, monthEnd, "bulan ini")
            else -> null
        }
    }

    private fun findNames(q: String, catalog: List<HelpNameRow>): List<HelpNameRow> {
        if (catalog.isEmpty()) return emptyList()
        val words = q.split(" ").filter { it.isNotBlank() }
        fun containsPhrase(phrase: String): Boolean {
            val parts = phrase.split(" ").filter { it.isNotBlank() }
            if (parts.isEmpty() || parts.size > words.size) return false
            return (0..words.size - parts.size).any { start ->
                words.subList(start, start + parts.size) == parts
            }
        }
        val matches = catalog.filter { row ->
            val name = normalize(row.nama)
            name.isNotBlank() && containsPhrase(name)
        }
        return matches.distinctBy { it.id }
    }
}