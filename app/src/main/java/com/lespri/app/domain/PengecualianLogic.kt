package com.lespri.app.domain

import com.lespri.app.data.Jadwal
import com.lespri.app.data.Ketidakhadiran
import com.lespri.app.data.PengecualianSesi
import com.lespri.app.data.Presensi
import java.time.LocalDate
import java.time.LocalDateTime

/** Satu kemunculan efektif sesi (rutin atau sesi pengganti) pada sebuah tanggal. */
data class SessionOccurrence(
    val jadwalId: String,
    val tanggal: LocalDate,
    val jamMulai: String,
    val jamSelesai: String,
    val pengganti: Boolean = false,
    val tanggalAsal: LocalDate? = null,
    val pengecualianId: String? = null
)

object PengecualianLogic {
    const val LIBUR = "Libur"
    const val BATAL = "Batal"
    const val PINDAH = "Pindah"
    val VALID_JENIS = listOf(LIBUR, BATAL, PINDAH)
    const val KEY_REGULER = "reguler"
    const val MAX_BATCH_DAYS = 90

    fun validJenis(jenis: String): Boolean = jenis in VALID_JENIS

    /** `sesiKey` Presensi: `"reguler"` untuk kemunculan rutin atau id pengecualian untuk sesi pengganti. */
    fun sesiKeyFor(pengganti: Boolean, pengecualianId: String?): String =
        if (pengganti && !pengecualianId.isNullOrBlank()) pengecualianId else KEY_REGULER

    fun parseDate(iso: String?): LocalDate? = try {
        if (iso.isNullOrBlank()) null else LocalDate.parse(iso.take(10))
    } catch (e: Exception) {
        null
    }

    /** Pengecualian pada tanggal asal `(jadwalId, tanggal)`, jika ada. */
    fun exceptionAt(jadwalId: String, tanggal: String, exceptions: List<PengecualianSesi>): PengecualianSesi? =
        exceptions.firstOrNull { it.jadwalId == jadwalId && it.tanggal == tanggal }

    /** Semua jenis pengecualian membatalkan kemunculan rutin pada tanggal asal. */
    fun isCanceled(jadwalId: String, tanggal: String, exceptions: List<PengecualianSesi>): Boolean =
        exceptions.any { it.jadwalId == jadwalId && it.tanggal == tanggal }

    fun effectivePenggantiTutor(jadwal: Jadwal, e: PengecualianSesi): String? = e.penggantiTutorId ?: jadwal.tutorId
    fun effectivePenggantiTarif(jadwal: Jadwal, e: PengecualianSesi): Int = e.penggantiTarif ?: jadwal.tarifMurid
    fun effectivePenggantiHonor(jadwal: Jadwal, e: PengecualianSesi): Int = e.penggantiHonor ?: jadwal.honorTutor
    fun effectivePenggantiLokasi(jadwal: Jadwal, e: PengecualianSesi): String = e.penggantiLokasi ?: jadwal.lokasi

    /** Jam pengganti default jam rutin bila kosong (data lama/tidak lengkap). */
    fun penggantiJamMulai(jadwal: Jadwal, e: PengecualianSesi): String = e.penggantiJamMulai ?: jadwal.jamMulai
    fun penggantiJamSelesai(jadwal: Jadwal, e: PengecualianSesi): String = e.penggantiJamSelesai ?: jadwal.jamSelesai

    /**
     * Kemunculan efektif pada [date]: jadwal Aktif yang hari-nya cocok dan tidak dikecualikan,
     * ditambah sesi pengganti `Pindah` yang `penggantiTanggal == date`.
     */
    fun effectiveOccurrencesForDate(
        jadwalList: List<Jadwal>,
        exceptions: List<PengecualianSesi>,
        date: LocalDate
    ): List<SessionOccurrence> {
        val active = jadwalList.filter { it.deletedAt == null && it.status == "Aktif" }
        val byId = active.associateBy { it.id }
        val dow = date.dayOfWeek.value
        val iso = date.toString()
        val regular = active.filter { j ->
            j.hari == dow && exceptions.none { it.jadwalId == j.id && it.tanggal == iso }
        }.map { SessionOccurrence(it.id, date, it.jamMulai, it.jamSelesai, false) }
        val pengganti = exceptions.filter { e ->
            e.jenis == PINDAH && e.penggantiTanggal == iso && byId.containsKey(e.jadwalId)
        }.map { e ->
            val j = byId.getValue(e.jadwalId)
            SessionOccurrence(
                jadwalId = e.jadwalId,
                tanggal = date,
                jamMulai = penggantiJamMulai(j, e),
                jamSelesai = penggantiJamSelesai(j, e),
                pengganti = true,
                tanggalAsal = parseDate(e.tanggal),
                pengecualianId = e.id
            )
        }
        return (regular + pengganti).sortedWith(compareBy({ it.jamMulai }, { it.pengganti }))
    }

    /**
     * Kemunculan efektif terakhir yang sudah berakhir (rutin atau sesi pengganti) untuk jadwal.
     * Tanggal asal yang dikecualikan dilewati; sesi pengganti dihitung memakai jam pengganti.
     */
    fun effectiveLastEndedOccurrence(
        jadwal: Jadwal,
        exceptions: List<PengecualianSesi>,
        createdAt: LocalDateTime?,
        now: LocalDateTime
    ): SessionOccurrence? {
        data class Candidate(val occ: SessionOccurrence, val end: LocalDateTime)
        val candidates = mutableListOf<Candidate>()

        val end = Formats.parseTime(jadwal.jamSelesai)
        if (end != null) {
            var date: LocalDate? = ScheduleLogic.lastEndedOccurrence(jadwal.hari, jadwal.jamSelesai, now)
            var guard = 0
            while (date != null && guard++ < 400) {
                val endDt = LocalDateTime.of(date, end)
                if (createdAt != null && endDt.isBefore(createdAt)) break
                val excluded = exceptions.any { it.jadwalId == jadwal.id && it.tanggal == date.toString() }
                if (!excluded) {
                    candidates.add(
                        Candidate(SessionOccurrence(jadwal.id, date, jadwal.jamMulai, jadwal.jamSelesai, false), endDt)
                    )
                    break
                }
                date = date.minusWeeks(1)
            }
        }

        for (e in exceptions) {
            if (e.jadwalId != jadwal.id || e.jenis != PINDAH) continue
            val pDate = parseDate(e.penggantiTanggal) ?: continue
            val pEnd = Formats.parseTime(penggantiJamSelesai(jadwal, e)) ?: continue
            val endDt = LocalDateTime.of(pDate, pEnd)
            if (endDt.isAfter(now)) continue
            if (createdAt != null && endDt.isBefore(createdAt)) continue
            candidates.add(
                Candidate(
                    SessionOccurrence(
                        jadwal.id, pDate, penggantiJamMulai(jadwal, e), penggantiJamSelesai(jadwal, e),
                        pengganti = true, tanggalAsal = parseDate(e.tanggal), pengecualianId = e.id
                    ),
                    endDt
                )
            )
        }
        return candidates.maxByOrNull { it.end }?.occ
    }

    /**
     * Rencana pengingat berikutnya dengan pengecualian: tanggal yang dikecualikan dilewati dan
     * sesi pengganti memakai jam pengganti. Hanya mengambil satu `rem30` terdekat dan satu `remEnd` terdekat.
     */
    fun nextRemindersWithExceptions(
        jadwal: Jadwal,
        exceptions: List<PengecualianSesi>,
        now: LocalDateTime
    ): List<ReminderPlan> {
        val start = Formats.parseTime(jadwal.jamMulai) ?: return emptyList()
        val end = Formats.parseTime(jadwal.jamSelesai) ?: return emptyList()
        val candidates = mutableListOf<ReminderPlan>()

        var date = ScheduleLogic.nextOccurrence(jadwal.hari, now, inclusiveToday = true)
        for (i in 0 until 12) {
            val excluded = exceptions.any { it.jadwalId == jadwal.id && it.tanggal == date.toString() }
            if (!excluded) {
                val rem30 = LocalDateTime.of(date, start).minusMinutes(30)
                val remEnd = LocalDateTime.of(date, end)
                if (now.isBefore(rem30)) {
                    candidates.add(ReminderPlan("rem30", date, rem30, jamMulai = jadwal.jamMulai, jamSelesai = jadwal.jamSelesai))
                }
                if (now.isBefore(remEnd)) {
                    candidates.add(ReminderPlan("remEnd", date, remEnd, jamMulai = jadwal.jamMulai, jamSelesai = jadwal.jamSelesai))
                }
            }
            date = date.plusWeeks(1)
        }

        for (e in exceptions) {
            if (e.jadwalId != jadwal.id || e.jenis != PINDAH) continue
            val pDate = parseDate(e.penggantiTanggal) ?: continue
            val pStart = Formats.parseTime(penggantiJamMulai(jadwal, e)) ?: continue
            val pEnd = Formats.parseTime(penggantiJamSelesai(jadwal, e)) ?: continue
            val rem30 = LocalDateTime.of(pDate, pStart).minusMinutes(30)
            val remEnd = LocalDateTime.of(pDate, pEnd)
            if (now.isBefore(rem30)) {
                candidates.add(
                    ReminderPlan(
                        "rem30", pDate, rem30, pengganti = true,
                        jamMulai = penggantiJamMulai(jadwal, e), jamSelesai = penggantiJamSelesai(jadwal, e),
                        pengecualianId = e.id, tanggalAsal = e.tanggal, tutorId = e.penggantiTutorId
                    )
                )
            }
            if (now.isBefore(remEnd)) {
                candidates.add(
                    ReminderPlan(
                        "remEnd", pDate, remEnd, pengganti = true,
                        jamMulai = penggantiJamMulai(jadwal, e), jamSelesai = penggantiJamSelesai(jadwal, e),
                        pengecualianId = e.id, tanggalAsal = e.tanggal, tutorId = e.penggantiTutorId
                    )
                )
            }
        }

        val earliest30 = candidates.filter { it.type == "rem30" }.minByOrNull { it.waktu }
        val earliestEnd = candidates.filter { it.type == "remEnd" }.minByOrNull { it.waktu }
        return listOfNotNull(earliest30, earliestEnd).sortedBy { it.waktu }
    }

    /** True bila jam pengganti beririsan dengan kemunculan rutin jadwal pada hari pola yang sama. */
    fun overlapsRutinSendiri(jadwal: Jadwal, penggantiTanggal: String, jamMulai: String, jamSelesai: String): Boolean {
        val date = parseDate(penggantiTanggal) ?: return false
        if (date.dayOfWeek.value != jadwal.hari) return false
        return ScheduleLogic.overlaps(jadwal.jamMulai, jadwal.jamSelesai, jamMulai, jamSelesai)
    }

    /** Validasi tanggal/jam pengganti (bentuk murni). Rapel di hari pola diperbolehkan selama jam tidak beririsan. */
    fun validatePengganti(
        jadwal: Jadwal,
        tanggalAsal: String,
        penggantiTanggal: String,
        penggantiJamMulai: String,
        penggantiJamSelesai: String,
        today: LocalDate
    ): List<String> {
        val errors = mutableListOf<String>()
        val asal = parseDate(tanggalAsal)
        val pDate = parseDate(penggantiTanggal)
        if (pDate == null) {
            errors.add("Tanggal pengganti tidak valid.")
        } else {
            if (asal != null && pDate == asal) errors.add("Tanggal pengganti harus berbeda dari tanggal asal.")
            if (pDate.isBefore(today)) errors.add("Tanggal pengganti tidak boleh tanggal lampau.")
            if (!ScheduleLogic.validTimeRange(penggantiJamMulai, penggantiJamSelesai)) {
                errors.add("Jam selesai pengganti harus setelah jam mulai pengganti.")
            } else if (overlapsRutinSendiri(jadwal, penggantiTanggal, penggantiJamMulai, penggantiJamSelesai)) {
                errors.add("Jam pengganti beririsan dengan jadwal rutin pada hari yang sama. Pilih jam lain.")
            }
        }
        return errors
    }

    /** Validasi field override opsional. Null berarti mengikuti Jadwal. */
    fun validateOverrideFields(
        penggantiTutorId: String?,
        penggantiTarif: Int?,
        penggantiHonor: Int?,
        penggantiLokasi: String?
    ): List<String> {
        val errors = mutableListOf<String>()
        if (penggantiTarif != null && penggantiTarif < 0) errors.add("Tarif pengganti tidak boleh negatif.")
        if (penggantiHonor != null && penggantiHonor < 0) errors.add("Honor pengganti tidak boleh negatif.")
        if (penggantiTutorId != null && penggantiTutorId.isBlank()) errors.add("Tutor pengganti tidak valid.")
        return errors
    }

    /** Tambah entri riwayat perubahan pengganti, dipisah `" | "`. */
    fun appendRiwayat(riwayat: String, entry: String): String {
        val clean = entry.trim()
        if (clean.isEmpty()) return riwayat
        return if (riwayat.isBlank()) clean else "$riwayat | $clean"
    }

    /** Deskripsi ringkas pengganti untuk riwayat, mis. `"pengganti 2027-01-07 15:00-16:30"`. */
    fun describePengganti(e: PengecualianSesi): String {
        val tgl = e.penggantiTanggal ?: "-"
        val jam = "${e.penggantiJamMulai ?: "-"}–${e.penggantiJamSelesai ?: "-"}"
        val tutor = e.penggantiTutorId?.let { " tutor $it" } ?: ""
        return "pengganti $tgl $jam$tutor".trim()
    }

    /** Tanggal kemunculan rutin jadwal di dalam rentang inklusif, dihitung sejak jadwal dibuat. */
    fun occurrenceDatesInRange(jadwal: Jadwal, mulai: LocalDate, selesai: LocalDate): List<LocalDate> {
        val createdAtDate = Formats.parseIsoDateTime(jadwal.createdAt)?.toLocalDate()
        val result = mutableListOf<LocalDate>()
        var d = mulai
        while (!d.isAfter(selesai)) {
            if (d.dayOfWeek.value == jadwal.hari && (createdAtDate == null || !d.isBefore(createdAtDate))) {
                result.add(d)
            }
            d = d.plusDays(1)
        }
        return result
    }

    /** True bila tanggal sesi reguler valid dan belum terpakai oleh pengaturan sesi, Presensi, atau Ketidakhadiran. */
    fun tanggalSesiBisaDiproses(
        jadwal: Jadwal,
        date: LocalDate,
        pengecualian: List<PengecualianSesi>,
        presensi: List<Presensi>,
        ketidakhadiran: List<Ketidakhadiran>
    ): Boolean {
        if (jadwal.deletedAt != null || jadwal.hari !in 1..7) return false
        if (date.dayOfWeek.value != jadwal.hari) return false
        val createdDate = Formats.parseIsoDateTime(jadwal.createdAt)?.toLocalDate()
        if (createdDate != null && date.isBefore(createdDate)) return false
        val iso = date.toString()
        if (pengecualian.any { it.jadwalId == jadwal.id && it.tanggal == iso }) return false
        if (presensi.any { it.jadwalId == jadwal.id && it.tanggal == iso }) return false
        if (ketidakhadiran.any { it.jadwalId == jadwal.id && it.tanggal == iso && it.sesiKey == KEY_REGULER }) return false
        return true
    }

    /**
     * Cari tanggal sesi terdekat (>= today) yang masih bisa diatur di Pengaturan Sesi.
     * Melewati tanggal yang sudah punya pengecualian, Presensi, atau Ketidakhadiran reguler.
     */
    fun tanggalSesiTerdekatYangBisaDiproses(
        jadwal: Jadwal,
        pengecualian: List<PengecualianSesi>,
        presensi: List<Presensi>,
        ketidakhadiran: List<Ketidakhadiran>,
        today: LocalDate,
        maxMinggu: Int = 104
    ): LocalDate? {
        if (jadwal.deletedAt != null || jadwal.hari !in 1..7) return null
        val daysAhead = ((jadwal.hari - today.dayOfWeek.value) + 7) % 7
        var candidate = today.plusDays(daysAhead.toLong())
        for (i in 0 until maxMinggu) {
            if (tanggalSesiBisaDiproses(jadwal, candidate, pengecualian, presensi, ketidakhadiran)) {
                return candidate
            }
            candidate = candidate.plusWeeks(1)
        }
        return null
    }
}

