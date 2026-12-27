package com.lespri.app

import com.lespri.app.domain.Billing
import com.lespri.app.domain.CsvUtil
import com.lespri.app.domain.DetailRingkasan
import com.lespri.app.domain.FaqLogic
import com.lespri.app.domain.Formats
import com.lespri.app.domain.JadwalInfo
import com.lespri.app.domain.ReminderPlan
import com.lespri.app.domain.ScheduleLogic
import com.lespri.app.domain.SlotInfo
import com.lespri.app.domain.TutorMatchInput
import com.lespri.app.domain.TutorMatcher
import com.lespri.app.domain.WaTemplates
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.LocalDateTime

class CoreLogicTest {

    // ---------- FND-06 / FND-13 ----------
    @Test fun rupiahIntegerFormat() {
        assertEquals("Rp200.000", Formats.rupiah(200000))
        assertEquals("Rp1.200.000", Formats.rupiah(1200000))
        assertEquals("Rp0", Formats.rupiah(0))
        assertEquals("-Rp50.000", Formats.rupiah(-50000))
        assertEquals(200000, Formats.parseRupiah("200.000"))
        assertEquals(150000, Formats.parseRupiah("Rp150.000"))
        assertNull(Formats.parseRupiah(""))
        assertEquals(-5000, Formats.parseSignedRupiah("-5.000"))
        assertEquals(5000, Formats.parseSignedRupiah("5.000"))
    }

    @Test fun tanggalIndonesiaLocale() {
        assertEquals("15 Jun 2026", Formats.tanggalIndonesia("2026-06-15"))
        assertEquals("Senin, 15 Jun 2026", Formats.tanggalIndonesiaPanjang("2026-06-15"))
        assertEquals("Minggu", Formats.namaHari(7))
        assertEquals("Senin", Formats.namaHari(1))
    }

    @Test fun phoneNormalizationAndWaLink() {
        assertEquals("6281234567890", Formats.normalizePhone("0812-3456-7890"))
        assertEquals("6281234567890", Formats.normalizePhone("+62 812 3456 7890"))
        assertEquals("6281234567890", Formats.normalizePhone("81234567890"))
        assertNull(Formats.normalizePhone(""))
        assertNull(Formats.normalizePhone("12345"))
        val link = Formats.waLink("0812-3456-7890", "halo kak jam 15:30")
        assertNotNull(link)
        assertTrue(link!!.startsWith("https://wa.me/6281234567890?text="))
        assertFalse(link.contains(" "))
    }

    // ---------- FND-05 / INV-17 ----------
    @Test fun idFormats() {
        assertEquals("SIS-0001", Formats.genId("SIS", 1))
        assertEquals("TUT-0012", Formats.genId("TUT", 12))
        assertEquals("INV-2026-0001", Formats.genInvoiceNumber(2026, 1))
    }

    // ---------- EP-30 Jadwal ----------
    @Test fun timeRangeAndOverlap() {
        assertTrue(ScheduleLogic.validTimeRange("15:00", "16:30"))
        assertFalse(ScheduleLogic.validTimeRange("16:00", "16:00"))
        assertFalse(ScheduleLogic.validTimeRange("17:00", "16:00"))
        assertTrue(ScheduleLogic.overlaps("15:00", "16:30", "16:00", "17:00"))
        assertFalse(ScheduleLogic.overlaps("15:00", "16:00", "16:00", "17:00"))
    }

    @Test fun tutorAvailabilityRequiresCoveringSlot() {
        val slots = listOf(SlotInfo("TUT-0001", 1, "14:00", "18:00"))
        assertTrue(ScheduleLogic.tutorAvailable(slots, "TUT-0001", 1, "15:00", "16:00"))
        assertFalse(ScheduleLogic.tutorAvailable(slots, "TUT-0001", 1, "15:00", "19:00"))
        assertFalse(ScheduleLogic.tutorAvailable(slots, "TUT-0001", 2, "15:00", "16:00"))
        assertFalse(ScheduleLogic.tutorAvailable(slots, "TUT-0002", 1, "15:00", "16:00"))
    }

    @Test fun conflictTutorAndMurid() {
        val existing = listOf(JadwalInfo("J1", "TUT-0001", "SIS-0001", 1, "15:00", "16:30"))
        val sameTutor = JadwalInfo("NEW", "TUT-0001", "SIS-0002", 1, "16:00", "17:00")
        assertEquals(1, ScheduleLogic.findConflicts(sameTutor, existing).size)
        val sameMurid = JadwalInfo("NEW", "TUT-0002", "SIS-0001", 1, "16:00", "17:00")
        assertEquals(1, ScheduleLogic.findConflicts(sameMurid, existing).size)
        val noConflict = JadwalInfo("NEW", "TUT-0002", "SIS-0002", 1, "16:30", "17:30")
        assertTrue(ScheduleLogic.findConflicts(noConflict, existing).isEmpty())
        val otherDay = JadwalInfo("NEW", "TUT-0001", "SIS-0001", 2, "15:00", "16:30")
        assertTrue(ScheduleLogic.findConflicts(otherDay, existing).isEmpty())
        val selfEdit = JadwalInfo("J1", "TUT-0001", "SIS-0001", 1, "15:00", "16:30")
        assertTrue(ScheduleLogic.findConflicts(selfEdit, existing).isEmpty())
    }

    @Test fun scheduleStatusNonaktifNoConflict() {
        val existing = listOf(JadwalInfo("J1", "TUT-0001", "SIS-0001", 1, "15:00", "16:30"))
        val nonaktif = JadwalInfo("NEW", "TUT-0001", "SIS-0001", 1, "15:00", "16:30", "Nonaktif")
        assertTrue(ScheduleLogic.findConflicts(nonaktif, existing).isEmpty())
    }

    @Test fun nextOccurrenceAndReminders() {
        val monday = LocalDate.of(2026, 6, 15) // Senin
        assertTrue(monday.dayOfWeek.value == 1)
        // Senin 10:00, jadwal Senin 15:00-16:30 → pengingat hari ini
        val morning = LocalDateTime.of(monday, java.time.LocalTime.of(10, 0))
        val plans = ScheduleLogic.nextReminders(1, "15:00", "16:30", morning)
        assertEquals(listOf("rem30", "remEnd"), plans.map { it.type })
        assertEquals(monday, plans.first().tanggal)
        assertEquals(java.time.LocalTime.of(14, 30), plans.first().waktu.toLocalTime())
        // Senin 14:45 (kurang dari 30 menit sebelum mulai) → rem30 dilewati, remEnd tetap
        val near = LocalDateTime.of(monday, java.time.LocalTime.of(14, 45))
        val plansNear = ScheduleLogic.nextReminders(1, "15:00", "16:30", near)
        assertEquals(listOf("remEnd", "rem30"), plansNear.map { it.type })
        assertEquals(monday, plansNear.first().tanggal)
        assertEquals(monday.plusWeeks(1), plansNear[1].tanggal)
        // Senin 17:00 (sesi selesai) → minggu depan
        val after = LocalDateTime.of(monday, java.time.LocalTime.of(17, 0))
        val plansNext = ScheduleLogic.nextReminders(1, "15:00", "16:30", after)
        assertEquals(listOf("rem30", "remEnd"), plansNext.map { it.type })
        assertEquals(monday.plusWeeks(1), plansNext.first().tanggal)
        val nextDate = ScheduleLogic.nextOccurrence(1, after, inclusiveToday = false)
        assertEquals(monday.plusWeeks(1), nextDate)
        assertEquals(monday, ScheduleLogic.nextOccurrence(1, after, inclusiveToday = true))
    }

    @Test fun occurrenceStarted() {
        val monday = LocalDate.of(2026, 6, 15)
        assertFalse(ScheduleLogic.occurrenceStarted(1, "15:00", monday, LocalDateTime.of(monday, java.time.LocalTime.of(14, 59))))
        assertTrue(ScheduleLogic.occurrenceStarted(1, "15:00", monday, LocalDateTime.of(monday, java.time.LocalTime.of(15, 0))))
        assertFalse(ScheduleLogic.occurrenceStarted(2, "15:00", monday, LocalDateTime.of(monday, java.time.LocalTime.of(16, 0))))
    }

    @Test fun occurrenceEndedAndLastEnded() {
        val monday = LocalDate.of(2026, 6, 15)
        assertFalse(ScheduleLogic.occurrenceEnded(1, "16:30", monday, LocalDateTime.of(monday, java.time.LocalTime.of(16, 0))))
        assertTrue(ScheduleLogic.occurrenceEnded(1, "16:30", monday, LocalDateTime.of(monday, java.time.LocalTime.of(16, 30))))
        assertFalse(ScheduleLogic.occurrenceEnded(2, "16:30", monday, LocalDateTime.of(monday, java.time.LocalTime.of(18, 0))))
        // Selasa 10:00 → kemunculan terakhir Senin kemarin
        val tuesday = LocalDateTime.of(monday.plusDays(1), java.time.LocalTime.of(10, 0))
        assertEquals(monday, ScheduleLogic.lastEndedOccurrence(1, "16:30", tuesday))
        // Senin 10:00 → kemunculan terakhir Senin minggu lalu
        assertEquals(monday.minusWeeks(1), ScheduleLogic.lastEndedOccurrence(1, "16:30", LocalDateTime.of(monday, java.time.LocalTime.of(10, 0))))
    }

    @Test fun lastEndedOccurrenceSinceCreation() {
        // Jadwal Jumat dibuat Kamis 24 Des 2026 → Jumat 18 Des belum ada, belum ada sesi berakhir.
        val now = LocalDateTime.of(2026, 12, 24, 10, 0)
        assertNull(ScheduleLogic.lastEndedOccurrenceSince(5, "17:00", now, now))
        // Jadwal dibuat sebelum Jumat 18 Des → Jumat 18 Des valid.
        val created = LocalDateTime.of(2026, 12, 1, 10, 0)
        assertEquals(LocalDate.of(2026, 12, 18), ScheduleLogic.lastEndedOccurrenceSince(5, "17:00", created, now))
    }

    // ---------- P1: presensi hanya untuk sesi setelah jadwal dibuat ----------
    @Test fun occurrenceEndedSinceCreation() {
        val monday = LocalDate.of(2026, 6, 15) // Senin
        val before = LocalDateTime.of(2026, 6, 14, 10, 0)
        // Sesi setelah createdAt dan sudah lewat → eligible.
        assertTrue(ScheduleLogic.occurrenceEndedSinceCreation(1, "16:30", before, monday, LocalDateTime.of(monday, java.time.LocalTime.of(17, 0))))
        // Sesi setelah createdAt tetapi belum berakhir → false untuk ended.
        assertFalse(ScheduleLogic.occurrenceEndedSinceCreation(1, "16:30", before, monday, LocalDateTime.of(monday, java.time.LocalTime.of(16, 0))))
        // Sesi sebelum createdAt meskipun sudah lewat → tidak eligible.
        assertFalse(ScheduleLogic.occurrenceEndedSinceCreation(1, "16:30", LocalDateTime.of(2026, 6, 15, 18, 0), monday, LocalDateTime.of(monday, java.time.LocalTime.of(19, 0))))
        // createdAt null = data lama → valid.
        assertTrue(ScheduleLogic.occurrenceEndedSinceCreation(1, "16:30", null, monday, LocalDateTime.of(monday, java.time.LocalTime.of(17, 0))))
        // Bukan hari jadwal → false.
        assertFalse(ScheduleLogic.occurrenceEndedSinceCreation(2, "16:30", before, monday, LocalDateTime.of(monday, java.time.LocalTime.of(19, 0))))
        // Jam selesai tidak valid → false.
        assertFalse(ScheduleLogic.occurrenceEndedSinceCreation(1, "25:00", before, monday, LocalDateTime.of(monday, java.time.LocalTime.of(19, 0))))
        // Batas: jam selesai sama dengan createdAt → tetap eligible (>=).
        assertTrue(ScheduleLogic.occurrenceEndedSinceCreation(1, "16:30", LocalDateTime.of(2026, 6, 15, 16, 30), monday, LocalDateTime.of(monday, java.time.LocalTime.of(17, 0))))
    }

    @Test fun occurrenceTodayAfterCreationForDisplay() {
        val monday = LocalDate.of(2026, 6, 15) // Senin
        val before = LocalDateTime.of(2026, 6, 14, 10, 0)
        // Sesi belum berakhir tapi jadwal dibuat sebelum sesi → tampil label nonaktif.
        assertTrue(ScheduleLogic.occurrenceTodayAfterCreation(1, "16:30", before, monday))
        // Sesi sudah berakhir sebelum jadwal dibuat → sembunyikan CTA.
        assertFalse(ScheduleLogic.occurrenceTodayAfterCreation(1, "16:30", LocalDateTime.of(2026, 6, 15, 17, 0), monday))
        // createdAt null = data lama → valid.
        assertTrue(ScheduleLogic.occurrenceTodayAfterCreation(1, "16:30", null, monday))
        // Bukan hari jadwal → false.
        assertFalse(ScheduleLogic.occurrenceTodayAfterCreation(2, "16:30", before, monday))
    }

    @Test fun lastEndedOccurrenceSinceLegacyNullCreatedAt() {
        val monday = LocalDate.of(2026, 6, 15)
        // createdAt null = data lama → kemunculan terakhir tetap dihitung.
        assertEquals(monday, ScheduleLogic.lastEndedOccurrenceSince(1, "16:30", null, LocalDateTime.of(monday, java.time.LocalTime.of(17, 0))))
        // createdAt setelah sesi terakhir → tidak ada kemunculan sah.
        assertNull(ScheduleLogic.lastEndedOccurrenceSince(1, "16:30", LocalDateTime.of(2026, 6, 16, 9, 0), LocalDateTime.of(2026, 6, 16, 10, 0)))
    }

    // ---------- EP-33 Pencocokan Tutor ----------
    private fun tutorInput(
        aktif: Boolean = true,
        domisili: String = "Bandung",
        jadwal: List<JadwalInfo> = emptyList()
    ) = TutorMatchInput(
        tutorId = "TUT-0001", tutorAktif = aktif,
        kompetensiMapelIds = setOf("MAP-0001"),
        kompetensiJenjang = setOf("MAP-0001" to 2),
        slotHari = listOf(1 to ("15:00" to "18:00")),
        jadwalAktif = jadwal, domisili = domisili
    )

    @Test fun matcherRequiresAllMandatoryConditions() {
        val jadwal = JadwalInfo("J1", null, "SIS-0001", 1, "15:30", "16:30")
        val ok = TutorMatcher.match(tutorInput(), jadwal, "MAP-0001", 2, "Jl. Melati Bandung", "Jl. Melati Bandung")
        assertNotNull(ok)
        assertEquals(120, ok!!.skor)
        assertTrue(ok.domisiliCocok)
        // jenjang salah
        assertNull(TutorMatcher.match(tutorInput(), jadwal, "MAP-0001", 1, "Bandung", "Bandung"))
        // mapel salah
        assertNull(TutorMatcher.match(tutorInput(), jadwal, "MAP-0002", 2, "Bandung", "Bandung"))
        // tutor nonaktif
        assertNull(TutorMatcher.match(tutorInput(aktif = false), jadwal, "MAP-0001", 2, "Bandung", "Bandung"))
        // jadwal sudah punya tutor
        assertNull(TutorMatcher.match(tutorInput(), jadwal.copy(tutorId = "TUT-0002"), "MAP-0001", 2, "Bandung", "Bandung"))
        // jadwal nonaktif
        assertNull(TutorMatcher.match(tutorInput(), jadwal.copy(status = "Nonaktif"), "MAP-0001", 2, "Bandung", "Bandung"))
        // slot tidak mencakup
        assertNull(TutorMatcher.match(tutorInput(), jadwal.copy(jamSelesai = "19:00"), "MAP-0001", 2, "Bandung", "Bandung"))
        // bentrok dengan jadwal aktif tutor lain
        val bentrok = listOf(JadwalInfo("J2", "TUT-0001", "SIS-0009", 1, "16:00", "17:00"))
        assertNull(TutorMatcher.match(tutorInput(jadwal = bentrok), jadwal, "MAP-0001", 2, "Bandung", "Bandung"))
    }

    @Test fun matcherDomicileTextMatchCaseInsensitive() {
        val jadwal = JadwalInfo("J1", null, "SIS-0001", 1, "15:30", "16:30")
        val res = TutorMatcher.match(tutorInput(domisili = "bandung"), jadwal, "MAP-0001", 2, "Jl. Melati, BANDUNG", "Jl. Melati")
        assertNotNull(res)
        assertEquals(120, res!!.skor)
        val noMatch = TutorMatcher.match(tutorInput(domisili = "Jakarta"), jadwal, "MAP-0001", 2, "Bandung", "Bandung")
        assertNotNull(noMatch)
        assertEquals(100, noMatch!!.skor)
        assertFalse(noMatch.domisiliCocok)
    }

    // ---------- EP-40/41/42 Keuangan ----------
    @Test fun billingDerivedStatusAndDifferences() {
        assertEquals(Billing.STATUS_BELUM_BAYAR, Billing.statusBayar(450000, 0))
        assertEquals(Billing.STATUS_SEBAGIAN, Billing.statusBayar(450000, 200000))
        assertEquals(Billing.STATUS_LUNAS, Billing.statusBayar(450000, 450000))
        assertEquals(Billing.STATUS_LUNAS, Billing.statusBayar(450000, 500000))
        assertEquals(250000, Billing.sisaTagihan(450000, 200000))
        assertEquals(0, Billing.sisaTagihan(450000, 500000))
        assertEquals(-250000, Billing.selisihBayar(450000, 200000))
        assertEquals(50000, Billing.selisihBayar(450000, 500000))
        assertTrue(Billing.cocokFilterStatus(Billing.STATUS_BELUM_BAYAR, Billing.FILTER_BELUM_LUNAS))
        assertTrue(Billing.cocokFilterStatus(Billing.STATUS_SEBAGIAN, Billing.FILTER_BELUM_LUNAS))
        assertFalse(Billing.cocokFilterStatus(Billing.STATUS_LUNAS, Billing.FILTER_BELUM_LUNAS))
    }

    @Test fun billingWithNegativePayment() {
        assertEquals(Billing.STATUS_BELUM_BAYAR, Billing.statusBayar(450000, -100000))
        assertEquals(550000, Billing.sisaTagihan(450000, -100000))
        assertEquals(-550000, Billing.selisihBayar(450000, -100000))
        assertEquals(Billing.STATUS_BELUM_BAYAR, Billing.statusBayar(450000, -450000))
        assertEquals(Billing.STATUS_SEBAGIAN, Billing.statusBayar(450000, 150000))
        assertEquals(300000, Billing.sisaTagihan(450000, 150000))
    }

    @Test fun signedRupiahParsing() {
        assertEquals(50000, Formats.parseSignedRupiah("50000"))
        assertEquals(-50000, Formats.parseSignedRupiah("-50000"))
        assertEquals(-50000, Formats.parseSignedRupiah("-50.000"))
        assertEquals(0, Formats.parseSignedRupiah("-0"))
        assertNull(Formats.parseSignedRupiah(""))
        assertNull(Formats.parseSignedRupiah("-"))
    }

    @Test fun billTotalAndPeriodFromPresensi() {
        assertEquals(450000, Billing.totalTagihanDariPresensi(listOf(200000, 250000)))
        val periode = Billing.periodeTagihan(listOf("2026-06-17", "2026-06-15"))
        assertEquals("2026-06-15" to "2026-06-17", periode)
        assertNull(Billing.periodeTagihan(emptyList()))
    }

    @Test fun honorTotalsWithCorrection() {
        assertEquals(600000, Billing.totalHonorSetelahKoreksi(500000, listOf(100000)))
        assertEquals(400000, Billing.totalHonorSetelahKoreksi(500000, listOf(-100000)))
        assertEquals(100000, Billing.selisihHonor(500000, 400000))
        assertEquals(-100000, Billing.selisihHonor(300000, 400000))
    }

    // ---------- Jadwal batch (beberapa hari) ----------
    @Test fun namaHariListUniqueSorted() {
        assertEquals("Senin, Rabu, Jumat", Formats.namaHariList(listOf(3, 1, 3, 5)))
        assertEquals("", Formats.namaHariList(emptyList()))
        assertEquals("Senin, Minggu", Formats.namaHariList(listOf(0, 1, 8, 7)))
    }

    @Test fun uniqueValidDaysSorted() {
        assertEquals(listOf(1, 3, 5), ScheduleLogic.uniqueValidDays(listOf(5, 3, 1, 3, 9, 0)))
        assertEquals(emptyList<Int>(), ScheduleLogic.uniqueValidDays(emptyList()))
    }

    @Test fun batchConflictsOnlyOnSameDay() {
        val stored = listOf(JadwalInfo("JDW-1", "TUT-1", "MUR-1", 1, "16:00", "17:00"))
        val monday = JadwalInfo("NEW-1", "TUT-1", "MUR-2", 1, "16:30", "17:30")
        val wednesday = JadwalInfo("NEW-3", "TUT-1", "MUR-2", 3, "16:30", "17:30")
        val map = ScheduleLogic.findBatchConflicts(listOf(monday, wednesday), stored)
        assertEquals(1, map["NEW-1"]?.size)
        assertTrue(map["NEW-3"]!!.isEmpty())

        val nonaktif = JadwalInfo("JDW-2", "TUT-1", "MUR-1", 1, "16:00", "17:00", status = "Nonaktif")
        assertTrue(ScheduleLogic.findBatchConflicts(listOf(monday), listOf(nonaktif))["NEW-1"]!!.isEmpty())

        val a = JadwalInfo("A", null, "MUR-9", 2, "08:00", "09:00")
        val b = JadwalInfo("B", null, "MUR-9", 2, "08:30", "09:30")
        val dup = ScheduleLogic.findBatchConflicts(listOf(a, b), emptyList())
        assertTrue(dup["A"]!!.isEmpty())
        assertEquals(1, dup["B"]!!.size)
    }

    @Test fun unavailableDaysForTutorBatch() {
        val slots = listOf(
            SlotInfo("TUT-1", 1, "08:00", "12:00"),
            SlotInfo("TUT-1", 3, "08:00", "12:00")
        )
        assertEquals(listOf(5), ScheduleLogic.unavailableDaysForTutor(slots, "TUT-1", listOf(1, 3, 5), "09:00", "10:00"))
        assertEquals(listOf(1, 3, 5), ScheduleLogic.unavailableDaysForTutor(emptyList(), "TUT-1", listOf(1, 3, 5), "09:00", "10:00"))
        assertEquals(emptyList<Int>(), ScheduleLogic.unavailableDaysForTutor(slots, "TUT-1", listOf(1, 3), "08:00", "12:00"))
    }

    // ---------- EP-43 Template WhatsApp ----------
    @Test fun whatsAppTemplatesRender() {
        val msg = WaTemplates.render(
            WaTemplates.DEFAULT_PENGINGAT_30,
            mapOf("{nama_tutor}" to "Budi", "{nama_murid}" to "Ani", "{lokasi}" to "Jl. Melati", "{jam:menit}" to "15:30")
        )
        assertEquals("halo kak Budi, jangan lupa hari ini jam 15:30 ada jadwal mengajar Ani di Jl. Melati", msg)
        val tagihan = WaTemplates.render(
            WaTemplates.DEFAULT_TAGIHAN,
            mapOf("{nama_murid}" to "Ani", "{nomor_invoice}" to "INV-2026-0001", "{tanggal_awal}" to "15 Jun 2026", "{tanggal_akhir}" to "30 Jun 2026", "{total}" to "Rp450.000")
        )
        assertTrue(tagihan.contains("INV-2026-0001"))
        assertTrue(tagihan.contains("Rp450.000"))
        assertEquals(5, WaTemplates.all.size)
        assertTrue(WaTemplates.all.all { it.default.isNotBlank() })
    }

    // ---------- EP-51/52 CSV ----------
    @Test fun csvEscapeParseAndSanitize() {
        val safe = CsvUtil.escape("nama, dengan \"kutip\"\nbaris")
        assertEquals("\"nama, dengan \"\"kutip\"\"\nbaris\"", safe)
        assertEquals("'=SUM(A1:A2)", CsvUtil.sanitize("=SUM(A1:A2)"))
        assertEquals("'+628123", CsvUtil.sanitize("+628123"))
        assertEquals("-5000", CsvUtil.sanitize("-5000"))
        assertEquals("teks biasa", CsvUtil.sanitize("teks biasa"))
        val text = CsvUtil.line(listOf("id", "nama")) + "\n" + CsvUtil.line(listOf("SIS-0001", "Ani, \"A\"")) + "\n"
        val rows = CsvUtil.parse(text)
        assertEquals(2, rows.size)
        assertEquals("Ani, \"A\"", rows[1][1])
        assertEquals(64, CsvUtil.sha256("abc".toByteArray()).length)
    }

    @Test fun csvNoteWithHtmlAndEmoji() {
        val row = CsvUtil.line(listOf("PRE-0001", "<script>alert(1)</script> 😀\nbaris2"))
        val parsed = CsvUtil.parse("a,b\n" + row + "\n")
        assertEquals("<script>alert(1)</script> 😀\nbaris2", parsed[1][1])
    }

    // ---------- EP-54/55 FAQ ----------
    private val sampleFaq = """
# Pusat Bantuan

## 1. Tentang Aplikasi
### 1.1 Apa itu lespri?
Lespri adalah aplikasi offline.

## 8. Presensi
### 8.1 Cara mengisi presensi
Buka Jadwal lalu tekan Isi Presensi setelah sesi berakhir.
""".trimIndent()

    @Test fun faqParseAndSearchSynonym() {
        val sections = FaqLogic.parseSections(sampleFaq)
        assertEquals(2, sections.size)
        assertEquals("1. Tentang Aplikasi", sections[0].title)
        val hits = FaqLogic.search("cara absen", sampleFaq)
        assertTrue(hits.isNotEmpty())
        assertEquals("8. Presensi", hits.first().title)
        assertTrue(FaqLogic.search("zzzz", sampleFaq).isEmpty())
    }

    @Test fun faqValidateAnswerSafety() {
        val safe = FaqLogic.validateAnswer("<b>Buka</b> menu Jadwal.\nSumber: FAQ lespri\nLihat https://contoh.com/x dan https://raw.githubusercontent.com/susantohenri/lespri/main/FAQ.md")
        assertFalse(safe.contains("<b>"))
        assertFalse(safe.contains("contoh.com"))
        assertTrue(safe.contains(FaqLogic.FAQ_RAW_URL))
        assertFalse(safe.contains("Sumber: FAQ lespri"))
        assertEquals(FaqLogic.SAFE_REFUSAL, FaqLogic.validateAnswer("Silakan kirim password Anda"))
        assertEquals(FaqLogic.SAFE_REFUSAL, FaqLogic.validateAnswer(""))
        val long = FaqLogic.validateAnswer("a".repeat(3000))
        assertEquals(FaqLogic.CHAT_MAX_ANSWER_CHARS, long.length)
        assertTrue(long.endsWith("..."))
    }

    @Test fun faqPersonalDataDetection() {
        assertTrue(FaqLogic.containsPersonalData("nomor saya 081234567890 bagaimana?"))
        assertTrue(FaqLogic.containsPersonalData("email ani@contoh.com"))
        assertFalse(FaqLogic.containsPersonalData("Cara membuat tagihan?"))
    }

    @Test fun faqOfflineFallbackSearch() {
        val hits = FaqLogic.search("cara absen", sampleFaq)
        assertTrue(hits.isNotEmpty())
        assertEquals("8. Presensi", hits.first().title)
    }

    @Test fun emptyDatabaseDetection() {
        assertTrue(com.lespri.app.domain.EmptyState.isDatabaseEmpty(0, 0, 0, 0, 0, 0))
        assertFalse(com.lespri.app.domain.EmptyState.isDatabaseEmpty(0, 0, 0, 0, 0, 1))
        assertFalse(com.lespri.app.domain.EmptyState.isDatabaseEmpty(1, 0, 0, 0, 0, 0))
    }

    @Test fun reminderPlanTypes() {
        val p = ReminderPlan("rem30", LocalDate.of(2026, 6, 15), LocalDateTime.now())
        assertEquals("rem30", p.type)
    }

    @Test fun ringkasanAccordionDetail() {
        assertEquals("Belum ada jadwal", DetailRingkasan.jadwal(0, 0))
        assertEquals("3 jadwal · 2 aktif", DetailRingkasan.jadwal(3, 2))
        assertEquals("Hadir 5 · Izin 1 · Sakit 0 · Alpa 2", DetailRingkasan.kehadiran(5, 1, 0, 2))
        assertEquals("Belum ada riwayat", DetailRingkasan.riwayat(0))
        assertEquals("4 catatan", DetailRingkasan.riwayat(4))
        assertEquals("Belum ada tagihan", DetailRingkasan.tagihan(0, 0))
        assertEquals("2 tagihan · 1 belum lunas", DetailRingkasan.tagihan(2, 1))
        assertEquals("Tidak ada yang cocok", DetailRingkasan.jadwalCocok(0))
        assertEquals("2 jadwal cocok", DetailRingkasan.jadwalCocok(2))
        assertEquals("Belum ada pembayaran", DetailRingkasan.pembayaranHonor(0))
        assertEquals("Belum ada", DetailRingkasan.pengecualian(0))
        assertEquals("2 pengecualian", DetailRingkasan.pengecualian(2))
        assertEquals("Lunas", DetailRingkasan.tagihanDetail("Lunas", "Rp0"))
        assertEquals("Sebagian · Sisa Rp50.000", DetailRingkasan.tagihanDetail("Sebagian", "Rp50.000"))
        assertEquals("Belum ada pembayaran", DetailRingkasan.riwayatPembayaran(0, "Rp0"))
        assertEquals("2 pembayaran · Dibayar Rp100.000", DetailRingkasan.riwayatPembayaran(2, "Rp100.000"))
    }

    @Test fun isTidakHadirStatus() {
        assertTrue(com.lespri.app.domain.AttendanceLogic.isTidakHadir("Izin"))
        assertTrue(com.lespri.app.domain.AttendanceLogic.isTidakHadir("Sakit"))
        assertTrue(com.lespri.app.domain.AttendanceLogic.isTidakHadir("Alpa"))
        assertFalse(com.lespri.app.domain.AttendanceLogic.isTidakHadir("Hadir"))
        assertFalse(com.lespri.app.domain.AttendanceLogic.isTidakHadir(""))
        assertFalse(com.lespri.app.domain.AttendanceLogic.isTidakHadir("Terlewat"))
    }
}
