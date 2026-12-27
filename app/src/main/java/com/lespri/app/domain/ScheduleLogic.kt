package com.lespri.app.domain

import java.time.DayOfWeek
import java.time.Duration
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime

data class SlotInfo(val tutorId: String, val hari: Int, val jamMulai: String, val jamSelesai: String)
data class JadwalInfo(
    val id: String,
    val tutorId: String?,
    val muridId: String,
    val hari: Int,
    val jamMulai: String,
    val jamSelesai: String,
    val status: String = "Aktif"
)

object ScheduleLogic {

    fun validTimeRange(start: String, end: String): Boolean {
        val s = Formats.parseTime(start) ?: return false
        val e = Formats.parseTime(end) ?: return false
        return e.isAfter(s)
    }

    fun overlaps(aStart: String, aEnd: String, bStart: String, bEnd: String): Boolean {
        val asT = Formats.parseTime(aStart) ?: return false
        val aeT = Formats.parseTime(aEnd) ?: return false
        val bsT = Formats.parseTime(bStart) ?: return false
        val beT = Formats.parseTime(bEnd) ?: return false
        return asT < beT && aeT > bsT
    }

    fun tutorAvailable(slots: List<SlotInfo>, tutorId: String, hari: Int, jamMulai: String, jamSelesai: String): Boolean {
        return slots.any { s ->
            s.tutorId == tutorId && s.hari == hari &&
                s.jamMulai <= jamMulai && s.jamSelesai >= jamSelesai &&
                validTimeRange(s.jamMulai, s.jamSelesai)
        }
    }

    /** Konflik tutor atau murid pada jadwal Aktif lain di hari yang sama. */
    fun findConflicts(
        newJadwal: JadwalInfo,
        others: List<JadwalInfo>
    ): List<JadwalInfo> {
        if (newJadwal.status != "Aktif") return emptyList()
        return others.filter { o ->
            o.id != newJadwal.id && o.status == "Aktif" && o.hari == newJadwal.hari &&
                overlaps(newJadwal.jamMulai, newJadwal.jamSelesai, o.jamMulai, o.jamSelesai) &&
                ((newJadwal.tutorId != null && o.tutorId == newJadwal.tutorId) || o.muridId == newJadwal.muridId)
        }
    }

    /** Hari unik yang valid (1..7), urut naik. */
    fun uniqueValidDays(days: List<Int>): List<Int> = days.filter { it in 1..7 }.distinct().sorted()

    /**
     * Konflik untuk tiap kandidat batch terhadap jadwal tersimpan dan kandidat sebelumnya.
     * Bentrok hanya bila hari sama dan jam tumpang tindih (aturan findConflicts).
     */
    fun findBatchConflicts(newItems: List<JadwalInfo>, others: List<JadwalInfo>): Map<String, List<JadwalInfo>> {
        val result = mutableMapOf<String, List<JadwalInfo>>()
        val seen = others.toMutableList()
        for (item in newItems) {
            result[item.id] = findConflicts(item, seen)
            seen.add(item)
        }
        return result
    }

    /** Hari (urut naik) yang tidak lolos ketersediaan tutor. */
    fun unavailableDaysForTutor(
        slots: List<SlotInfo>, tutorId: String, days: List<Int>, jamMulai: String, jamSelesai: String
    ): List<Int> = uniqueValidDays(days).filterNot { tutorAvailable(slots, tutorId, it, jamMulai, jamSelesai) }

    /** Kemunculan berikutnya: tanggal pada hari yang sama dengan waktu mulai belum lewat (atau termasuk hari ini). */
    fun nextOccurrence(hari: Int, now: LocalDateTime, inclusiveToday: Boolean = true): LocalDate {
        val target = DayOfWeek.of(hari.coerceIn(1, 7))
        var date = now.toLocalDate()
        if (inclusiveToday && now.dayOfWeek == target) return date
        val delta = (target.value - now.dayOfWeek.value + 7) % 7
        date = date.plusDays(if (delta == 0) 7L else delta.toLong())
        return date
    }

    /** Kemunculan terakhir yang sudah berakhir (jam selesai terlewati) pada atau sebelum now. */
    fun lastEndedOccurrence(hari: Int, jamSelesai: String, now: LocalDateTime): LocalDate? {
        val end = Formats.parseTime(jamSelesai) ?: return null
        var date = now.toLocalDate()
        var candidate = LocalDateTime.of(date, end)
        if (candidate.isAfter(now)) date = date.minusDays(1)
        val target = DayOfWeek.of(hari.coerceIn(1, 7))
        val back = (date.dayOfWeek.value - target.value + 7) % 7
        val result = date.minusDays(back.toLong())
        return result
    }

    /**
     * Kemunculan terakhir yang sudah berakhir dan tidak sebelum jadwal dibuat.
     * createdAt null = data lama tanpa timestamp → tidak ada batas bawah (semua masa lalu sah),
     * konsisten dengan validasi repository yang hanya menolak bila createdAt ada dan sesi sebelum itu.
     */
    fun lastEndedOccurrenceSince(
        hari: Int,
        jamSelesai: String,
        createdAt: LocalDateTime?,
        now: LocalDateTime
    ): LocalDate? =
        if (createdAt == null) lastEndedOccurrence(hari, jamSelesai, now)
        else endedOccurrences(hari, jamSelesai, createdAt, now, 1).firstOrNull()

    /** Kunjungan sesi yang sudah berakhir (dibatasi sejak createdAt). */
    fun endedOccurrences(hari: Int, jamSelesai: String, createdAt: LocalDateTime, now: LocalDateTime, maxCount: Int = 200): List<LocalDate> {
        val end = Formats.parseTime(jamSelesai) ?: return emptyList()
        val results = mutableListOf<LocalDate>()
        var date = lastEndedOccurrence(hari, jamSelesai, now) ?: return emptyList()
        while (results.size < maxCount) {
            val dt = LocalDateTime.of(date, end)
            if (!dt.isAfter(createdAt) || dt.isAfter(now)) {
                if (dt.isBefore(createdAt)) break
            }
            if (!dt.isAfter(now) && !dt.isBefore(createdAt)) results.add(date)
            date = date.minusWeeks(1)
            if (dt.isBefore(createdAt)) break
        }
        return results
    }

    /**
     * Rencana pengingat untuk jadwal Aktif bertutor. Mengembalikan daftar (nama, waktu, tipe).
     * Hanya kemunculan terdekat yang dijadwalkan; setelah remEnd dijalankan, worker menjadwalkan minggu berikutnya.
     */
    fun nextReminders(hari: Int, jamMulai: String, jamSelesai: String, now: LocalDateTime): List<ReminderPlan> {
        val start = Formats.parseTime(jamMulai) ?: return emptyList()
        val end = Formats.parseTime(jamSelesai) ?: return emptyList()
        val plans = mutableListOf<ReminderPlan>()
        var date = nextOccurrence(hari, now, inclusiveToday = true)
        for (i in 0..1) {
            val rem30 = LocalDateTime.of(date, start).minusMinutes(30)
            val remEnd = LocalDateTime.of(date, end)
            if (now.isBefore(rem30) && plans.none { it.type == "rem30" }) {
                plans.add(ReminderPlan("rem30", date, rem30))
            }
            if (now.isBefore(remEnd) && plans.none { it.type == "remEnd" }) {
                plans.add(ReminderPlan("remEnd", date, remEnd))
            }
            if (plans.any { it.type == "rem30" } && plans.any { it.type == "remEnd" }) break
            date = date.plusWeeks(1)
        }
        return plans
    }

    /** Apakah kemunculan hari ini untuk jadwal ini sudah berakhir? */
    fun occurrenceEnded(hari: Int, jamSelesai: String, today: LocalDate, now: LocalDateTime): Boolean {
        if (today.dayOfWeek.value != hari) return false
        val end = Formats.parseTime(jamSelesai) ?: return false
        return !LocalDateTime.of(today, end).isAfter(now)
    }

    /** Apakah kemunculan hari ini untuk jadwal ini sedang berlangsung (mulai <= sekarang < selesai)? */
    fun occurrenceOngoing(hari: Int, jamMulai: String, jamSelesai: String, today: LocalDate, now: LocalDateTime): Boolean {
        if (today.dayOfWeek.value != hari) return false
        val start = Formats.parseTime(jamMulai) ?: return false
        val end = Formats.parseTime(jamSelesai) ?: return false
        val startAt = LocalDateTime.of(today, start)
        val endAt = LocalDateTime.of(today, end)
        return !now.isBefore(startAt) && now.isBefore(endAt)
    }

    /** Apakah kemunculan hari ini sudah berakhir dan jam selesainya tidak sebelum jadwal dibuat? */
    fun occurrenceEndedSinceCreation(
        hari: Int,
        jamSelesai: String,
        createdAt: LocalDateTime?,
        today: LocalDate,
        now: LocalDateTime
    ): Boolean = occurrenceEnded(hari, jamSelesai, today, now) &&
        occurrenceTodayAfterCreation(hari, jamSelesai, createdAt, today)

    /**
     * Apakah kemunculan hari ini (jam selesainya) tidak sebelum jadwal dibuat?
     * Dipakai untuk tampilan sebelum sesi berakhir (label Belum dimulai/Belum selesai).
     * createdAt null = data lama tanpa timestamp → dianggap valid, konsisten dengan validasi
     * repository yang hanya menolak bila createdAt ada dan sesi sebelum itu.
     */
    fun occurrenceTodayAfterCreation(
        hari: Int,
        jamSelesai: String,
        createdAt: LocalDateTime?,
        today: LocalDate
    ): Boolean {
        if (today.dayOfWeek.value != hari) return false
        val end = Formats.parseTime(jamSelesai) ?: return false
        if (createdAt == null) return true
        return !LocalDateTime.of(today, end).isBefore(createdAt)
    }

    /** Apakah kemunculan hari ini untuk jadwal ini sudah mulai (sekarang >= jam mulai)? */
    fun occurrenceStarted(hari: Int, jamMulai: String, today: LocalDate, now: LocalDateTime): Boolean {
        if (today.dayOfWeek.value != hari) return false
        val start = Formats.parseTime(jamMulai) ?: return false
        return !now.isBefore(LocalDateTime.of(today, start))
    }

    /** Kemunculan terakhir yang sudah berakhir untuk tanggal acuan (bisa multi-hari ke belakang). */
    fun lastOccurrenceForInput(hari: Int, jamSelesai: String, now: LocalDateTime): LocalDate? =
        lastEndedOccurrence(hari, jamSelesai, now)

    fun hoursBetweenMinutes(start: String, end: String): Long {
        val s = Formats.parseTime(start) ?: return 0
        val e = Formats.parseTime(end) ?: return 0
        return Duration.between(s, e).toMinutes()
    }
}

data class ReminderPlan(
    val type: String,
    val tanggal: LocalDate,
    val waktu: LocalDateTime,
    val pengganti: Boolean = false,
    val jamMulai: String = "",
    val jamSelesai: String = "",
    val pengecualianId: String? = null,
    val tanggalAsal: String? = null,
    val tutorId: String? = null
)
