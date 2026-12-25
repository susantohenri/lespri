package com.lespri.app.help

import java.time.LocalDate
import java.time.LocalDateTime

const val MAX_ROWS_PER_TOPIC = 10
const val MAX_CONTEXT_BYTES = 4_096
const val CONTEXT_BUILD_TIMEOUT_MS = 500L
const val MAX_NAME_CANDIDATES = 3
const val MAX_FREE_TEXT_CHARS = 120
const val MAX_NAME_CATALOG = 1_000

enum class HelpTopic {
    DashboardSummary,
    MuridAttention,
    Tagihan,
    PresensiBelumDitagih,
    Honor,
    Jadwal,
    EntityCandidates
}

data class HelpNameRow(
    val id: String,
    val nama: String,
    val status: String,
    val jenis: String,
    val jenjang: String? = null,
    val kelas: String? = null
)

data class HelpTagihanRow(
    val id: String,
    val nomor: String,
    val muridId: String,
    val periodeMulai: String,
    val periodeAkhir: String,
    val total: Long,
    val dibayar: Long
)

data class HelpPresensiRow(
    val id: String,
    val jadwalId: String,
    val tanggal: String,
    val muridId: String,
    val mapelId: String,
    val tutorId: String?,
    val tarifMurid: Long,
    val honorTutor: Long
)

data class HelpJadwalRow(
    val id: String,
    val muridId: String,
    val mapelId: String,
    val tutorId: String?,
    val hari: Int,
    val jamMulai: String,
    val jamSelesai: String,
    val status: String
)

data class HelpHonorPaymentRow(
    val tutorId: String,
    val tanggal: String,
    val total: Long
)

data class HelpMuridRow(
    val id: String,
    val nama: String,
    val status: String,
    val jenjang: String? = null,
    val kelas: String? = null
)

data class HelpMapelRow(
    val id: String,
    val nama: String
)

data class HelpCountsRow(
    val muridAktif: Long,
    val tutorAktif: Long,
    val jadwalHariIni: Long,
    val presensiBelumDitagih: Long
)

data class HelpPeriod(
    val start: LocalDate,
    val end: LocalDate,
    val label: String
)

data class HelpIntent(
    val topic: HelpTopic? = null,
    val actionRequest: Boolean = false,
    val faqOnly: Boolean = false,
    val mentionedNames: List<HelpNameRow> = emptyList(),
    val ambiguousCandidates: List<HelpNameRow> = emptyList(),
    val period: HelpPeriod? = null
) {
    val isData: Boolean get() = topic != null && !actionRequest && !faqOnly
}

data class HelpFact(val label: String, val value: String)

data class HelpSnapshot(
    val topic: HelpTopic,
    val generatedAt: LocalDateTime,
    val referenceDate: LocalDate,
    val period: HelpPeriod?,
    val emptyDatabase: Boolean,
    val facts: List<HelpFact>,
    val lines: List<String> = emptyList(),
    val totalCount: Int? = null,
    val truncated: Boolean = false
)

data class HelpAnswer(
    val text: String?,
    val usedDataContext: Boolean
)