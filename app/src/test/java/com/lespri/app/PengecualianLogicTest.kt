package com.lespri.app

import com.lespri.app.data.Jadwal
import com.lespri.app.data.Ketidakhadiran
import com.lespri.app.data.PengecualianSesi
import com.lespri.app.data.Presensi
import com.lespri.app.domain.PengecualianLogic
import com.lespri.app.domain.ScheduleLogic
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.LocalDateTime

class PengecualianLogicTest {

    private fun jadwal(
        id: String = "JDW-0001",
        hari: Int = 1,
        jamMulai: String = "16:00",
        jamSelesai: String = "17:30",
        createdAt: String = "2026-12-01T08:00:00",
        tutorId: String? = "TUT-0001",
        tarif: Int = 150000,
        honor: Int = 100000
    ) = Jadwal(
        id = id, tutorId = tutorId, muridId = "SIS-0001", mapelId = "MAP-0001", hari = hari,
        jamMulai = jamMulai, jamSelesai = jamSelesai, tarifMurid = tarif, honorTutor = honor,
        createdAt = createdAt
    )

    private fun libur(id: String = "PNC-0001", jadwalId: String = "JDW-0001", tanggal: String = "2027-01-11") =
        PengecualianSesi(id = id, jadwalId = jadwalId, tanggal = tanggal, jenis = PengecualianLogic.LIBUR, createdAt = "2026-12-20T08:00:00")

    private fun pindah(
        id: String = "PNC-0002",
        jadwalId: String = "JDW-0001",
        tanggal: String = "2027-01-04",
        penggantiTanggal: String = "2027-01-06",
        jamMulai: String = "15:00",
        jamSelesai: String = "16:30",
        tutorId: String? = null,
        tarif: Int? = null,
        honor: Int? = null,
        lokasi: String? = null
    ) = PengecualianSesi(
        id = id, jadwalId = jadwalId, tanggal = tanggal, jenis = PengecualianLogic.PINDAH,
        penggantiTanggal = penggantiTanggal, penggantiJamMulai = jamMulai, penggantiJamSelesai = jamSelesai,
        penggantiTutorId = tutorId, penggantiTarif = tarif, penggantiHonor = honor, penggantiLokasi = lokasi,
        createdAt = "2026-12-20T08:00:00"
    )

    @Test
    fun validJenisDanSesiKey() {
        assertTrue(PengecualianLogic.validJenis("Libur"))
        assertTrue(PengecualianLogic.validJenis("Batal"))
        assertTrue(PengecualianLogic.validJenis("Pindah"))
        assertFalse(PengecualianLogic.validJenis("Cuti"))
        assertEquals("reguler", PengecualianLogic.sesiKeyFor(false, "PNC-0001"))
        assertEquals("reguler", PengecualianLogic.sesiKeyFor(true, null))
        assertEquals("PNC-0001", PengecualianLogic.sesiKeyFor(true, "PNC-0001"))
    }

    @Test
    fun tanggalDikecualikanTidakMenghasilkanSesiRutin() {
        val j = jadwal()
        val ex = libur(tanggal = "2027-01-11")
        val occ = PengecualianLogic.effectiveOccurrencesForDate(listOf(j), listOf(ex), LocalDate.of(2027, 1, 11))
        assertTrue(occ.isEmpty())

        val occLain = PengecualianLogic.effectiveOccurrencesForDate(listOf(j), listOf(ex), LocalDate.of(2027, 1, 18))
        assertEquals(1, occLain.size)
        assertEquals("16:00", occLain[0].jamMulai)
        assertFalse(occLain[0].pengganti)
    }

    @Test
    fun pindahMenghasilkanSesiPenggantiDiTanggalPengganti() {
        val j = jadwal()
        val ex = pindah(tanggal = "2027-01-04", penggantiTanggal = "2027-01-06")
        val asal = PengecualianLogic.effectiveOccurrencesForDate(listOf(j), listOf(ex), LocalDate.of(2027, 1, 4))
        assertTrue(asal.isEmpty())

        val pengganti = PengecualianLogic.effectiveOccurrencesForDate(listOf(j), listOf(ex), LocalDate.of(2027, 1, 6))
        assertEquals(1, pengganti.size)
        assertTrue(pengganti[0].pengganti)
        assertEquals("15:00", pengganti[0].jamMulai)
        assertEquals("16:30", pengganti[0].jamSelesai)
        assertEquals("PNC-0002", pengganti[0].pengecualianId)
        assertEquals(LocalDate.of(2027, 1, 4), pengganti[0].tanggalAsal)
    }

    @Test
    fun rapelDuaSesiPadaTanggalSama() {
        val j = jadwal()
        // Pindah dari Senin 4 Jan ke Senin 11 Jan 14:00-15:00 (tidak beririsan dengan rutin 16:00-17:30).
        val ex = pindah(tanggal = "2027-01-04", penggantiTanggal = "2027-01-11", jamMulai = "14:00", jamSelesai = "15:00")
        val occ = PengecualianLogic.effectiveOccurrencesForDate(listOf(j), listOf(ex), LocalDate.of(2027, 1, 11))
        assertEquals(2, occ.size)
        val pengganti = occ.first { it.pengganti }
        val reguler = occ.first { !it.pengganti }
        assertEquals("PNC-0002", PengecualianLogic.sesiKeyFor(pengganti.pengganti, pengganti.pengecualianId))
        assertEquals("reguler", PengecualianLogic.sesiKeyFor(reguler.pengganti, reguler.pengecualianId))
        assertEquals("14:00", pengganti.jamMulai)
        assertEquals("16:00", reguler.jamMulai)
    }

    @Test
    fun jadwalNonaktifDanTerhapusTidakDihasilkan() {
        val j = jadwal().copy(status = "Nonaktif")
        val ex = pindah()
        assertTrue(PengecualianLogic.effectiveOccurrencesForDate(listOf(j, jadwal(id = "JDW-0002", hari = 3).copy(deletedAt = "2026-12-02T00:00:00")), listOf(ex), LocalDate.of(2027, 1, 6)).isEmpty())
    }

    @Test
    fun effectiveLastEndedMelewatiTanggalDikecualikan() {
        val j = jadwal()
        val ex = libur(tanggal = "2027-01-11")
        val now = LocalDateTime.of(2027, 1, 12, 10, 0)
        val occ = PengecualianLogic.effectiveLastEndedOccurrence(j, listOf(ex), LocalDateTime.of(2026, 12, 1, 8, 0), now)
        assertNotNull(occ)
        assertEquals(LocalDate.of(2027, 1, 4), occ!!.tanggal)
        assertFalse(occ.pengganti)
    }

    @Test
    fun effectiveLastEndedMemilihSesiPenggantiBilaLebihBaru() {
        val j = jadwal()
        val ex = pindah(tanggal = "2027-01-04", penggantiTanggal = "2027-01-07", jamMulai = "15:00", jamSelesai = "16:30")
        val now = LocalDateTime.of(2027, 1, 8, 10, 0)
        val occ = PengecualianLogic.effectiveLastEndedOccurrence(j, listOf(ex), LocalDateTime.of(2026, 12, 1, 8, 0), now)
        assertNotNull(occ)
        assertEquals(LocalDate.of(2027, 1, 7), occ!!.tanggal)
        assertTrue(occ.pengganti)
        assertEquals("PNC-0002", occ.pengecualianId)
        // Sesi pengganti belum berakhir dan tanggal asal 4 Jan dikecualikan → kemunculan terakhir adalah rutin 28 Des 2026.
        val before = PengecualianLogic.effectiveLastEndedOccurrence(j, listOf(ex), LocalDateTime.of(2026, 12, 1, 8, 0), LocalDateTime.of(2027, 1, 4, 10, 0))
        assertNotNull(before)
        assertEquals(LocalDate.of(2026, 12, 28), before!!.tanggal)
        assertFalse(before.pengganti)
    }

    @Test
    fun nextRemindersMelewatiTanggalLibur() {
        val j = jadwal()
        val ex = libur(tanggal = "2027-01-04")
        val now = LocalDateTime.of(2027, 1, 3, 10, 0)
        val plans = PengecualianLogic.nextRemindersWithExceptions(j, listOf(ex), now)
        assertEquals(2, plans.size)
        assertTrue(plans.all { it.tanggal == LocalDate.of(2027, 1, 11) })
        assertEquals("rem30", plans[0].type)
        assertEquals(LocalDateTime.of(2027, 1, 11, 15, 30), plans[0].waktu)
        assertEquals("remEnd", plans[1].type)
        assertEquals(LocalDateTime.of(2027, 1, 11, 17, 30), plans[1].waktu)
        assertTrue(plans.none { it.pengganti })
    }

    @Test
    fun nextRemindersMemakaiJamPenggantiDanIdPengecualian() {
        val j = jadwal()
        val ex = pindah(tanggal = "2027-01-04", penggantiTanggal = "2027-01-06", jamMulai = "15:00", jamSelesai = "16:30")
        val now = LocalDateTime.of(2027, 1, 3, 10, 0)
        val plans = PengecualianLogic.nextRemindersWithExceptions(j, listOf(ex), now)
        assertEquals(2, plans.size)
        assertTrue(plans.all { it.pengganti && it.pengecualianId == "PNC-0002" })
        assertEquals(LocalDateTime.of(2027, 1, 6, 14, 30), plans[0].waktu)
        assertEquals("15:00", plans[0].jamMulai)
        assertEquals(LocalDateTime.of(2027, 1, 6, 16, 30), plans[1].waktu)
        assertEquals("16:30", plans[1].jamSelesai)
        assertEquals("2027-01-04", plans[0].tanggalAsal)
    }

    @Test
    fun nextRemindersTanpaPengecualianSamaDenganRencanaReguler() {
        val j = jadwal()
        val now = LocalDateTime.of(2027, 1, 3, 10, 0)
        val lama = ScheduleLogic.nextReminders(j.hari, j.jamMulai, j.jamSelesai, now)
        val baru = PengecualianLogic.nextRemindersWithExceptions(j, emptyList(), now)
        assertEquals(lama.map { it.type to it.waktu }, baru.map { it.type to it.waktu })
        assertEquals(lama.map { it.tanggal }, baru.map { it.tanggal })
    }

    @Test
    fun validasiPenggantiMenolakTanggalSamaLampauDanBentrok() {
        val j = jadwal()
        val today = LocalDate.of(2027, 1, 3)
        assertTrue(
            PengecualianLogic.validatePengganti(j, "2027-01-04", "2027-01-04", "15:00", "16:00", today)
                .any { it.contains("berbeda") }
        )
        assertTrue(
            PengecualianLogic.validatePengganti(j, "2027-01-04", "2027-01-02", "15:00", "16:00", today)
                .any { it.contains("lampau") }
        )
        assertTrue(
            PengecualianLogic.validatePengganti(j, "2027-01-04", "2027-01-06", "17:00", "16:00", today)
                .any { it.contains("Jam selesai") }
        )
        // Hari pola yang sama dan jam beririsan dengan rutin 16:00-17:30 → ditolak.
        assertTrue(
            PengecualianLogic.validatePengganti(j, "2027-01-04", "2027-01-11", "17:00", "18:00", today)
                .any { it.contains("beririsan") }
        )
        // Hari pola yang sama tetapi jam tidak beririsan → diterima (rapel).
        assertTrue(
            PengecualianLogic.validatePengganti(j, "2027-01-04", "2027-01-11", "14:00", "15:00", today).isEmpty()
        )
        // Bukan hari pola → diterima.
        assertTrue(
            PengecualianLogic.validatePengganti(j, "2027-01-04", "2027-01-06", "15:00", "16:30", today).isEmpty()
        )
    }

    @Test
    fun validasiOverrideDanFallbackNilaiJadwal() {
        assertTrue(PengecualianLogic.validateOverrideFields(null, null, null, null).isEmpty())
        assertTrue(PengecualianLogic.validateOverrideFields("TUT-0002", 0, 0, "Rumah").isEmpty())
        assertTrue(PengecualianLogic.validateOverrideFields(null, -1, null, null).isNotEmpty())
        assertTrue(PengecualianLogic.validateOverrideFields(null, null, -1, null).isNotEmpty())

        val j = jadwal(tarif = 150000, honor = 100000)
        val kosong = pindah()
        assertEquals("TUT-0001", PengecualianLogic.effectivePenggantiTutor(j, kosong))
        assertEquals(150000, PengecualianLogic.effectivePenggantiTarif(j, kosong))
        assertEquals(100000, PengecualianLogic.effectivePenggantiHonor(j, kosong))
        assertEquals("", PengecualianLogic.effectivePenggantiLokasi(j, kosong))

        val override = pindah(tutorId = "TUT-0002", tarif = 175000, honor = 120000, lokasi = "Rumah Murid")
        assertEquals("TUT-0002", PengecualianLogic.effectivePenggantiTutor(j, override))
        assertEquals(175000, PengecualianLogic.effectivePenggantiTarif(j, override))
        assertEquals(120000, PengecualianLogic.effectivePenggantiHonor(j, override))
        assertEquals("Rumah Murid", PengecualianLogic.effectivePenggantiLokasi(j, override))
    }

    @Test
    fun riwayatPerubahanBertambahBerurutan() {
        val awal = PengecualianLogic.appendRiwayat("", "2026-12-21 09:00: pengganti 2027-01-06 15:00–16:30 -> 2027-01-07 15:00–16:30")
        val akhir = PengecualianLogic.appendRiwayat(awal, "entri kedua")
        assertTrue(akhir.startsWith("2026-12-21 09:00"))
        assertTrue(akhir.contains(" | entri kedua"))
        assertEquals("", PengecualianLogic.appendRiwayat("", "  "))
        val desc = PengecualianLogic.describePengganti(pindah(tanggal = "2027-01-04", penggantiTanggal = "2027-01-06", tutorId = "TUT-0002"))
        assertTrue(desc.contains("2027-01-06"))
        assertTrue(desc.contains("15:00"))
        assertTrue(desc.contains("TUT-0002"))
    }

    @Test
    fun occurrenceDatesInRangeMenghormatiHariDanCreatedAt() {
        val j = jadwal()
        val dates = PengecualianLogic.occurrenceDatesInRange(
            j, LocalDate.of(2027, 1, 1), LocalDate.of(2027, 1, 31)
        )
        assertEquals(
            listOf(LocalDate.of(2027, 1, 4), LocalDate.of(2027, 1, 11), LocalDate.of(2027, 1, 18), LocalDate.of(2027, 1, 25)),
            dates
        )
        val baru = jadwal(createdAt = "2027-01-10T08:00:00")
        val dates2 = PengecualianLogic.occurrenceDatesInRange(
            baru, LocalDate.of(2027, 1, 1), LocalDate.of(2027, 1, 25)
        )
        assertEquals(listOf(LocalDate.of(2027, 1, 11), LocalDate.of(2027, 1, 18), LocalDate.of(2027, 1, 25)), dates2)
    }

    @Test
    fun tanggalSesiTerdekatMelewatiYangSudahDiprosesDanMenghormatiCreatedAt() {
        val j = jadwal(hari = 1, createdAt = "2027-01-04T08:00:00") // Senin
        val today = LocalDate.of(2027, 1, 4) // Senin

        // Hari ini cocok dan kosong -> pilih hari ini
        assertEquals(
            LocalDate.of(2027, 1, 4),
            PengecualianLogic.tanggalSesiTerdekatYangBisaDiproses(j, emptyList(), emptyList(), emptyList(), today)
        )

        // 4 Jan ada pengecualian, 11 Jan ada Presensi, 18 Jan ada Ketidakhadiran reguler -> pilih 25 Jan
        val ex = listOf(libur(tanggal = "2027-01-04"))
        val pre = listOf(
            Presensi(
                id = "PRE-1", jadwalId = j.id, tanggal = "2027-01-11", muridId = j.muridId,
                mapelId = j.mapelId, tutorId = j.tutorId, tarifMurid = j.tarifMurid, honorTutor = j.honorTutor,
                createdAt = "2027-01-11T18:00:00", sesiKey = PengecualianLogic.KEY_REGULER
            )
        )
        val khd = listOf(
            Ketidakhadiran(
                id = "KHD-1", jadwalId = j.id, tanggal = "2027-01-18", muridId = j.muridId,
                status = "Izin", catatan = "", createdAt = "2027-01-18T18:00:00", sesiKey = PengecualianLogic.KEY_REGULER
            )
        )
        assertEquals(
            LocalDate.of(2027, 1, 25),
            PengecualianLogic.tanggalSesiTerdekatYangBisaDiproses(j, ex, pre, khd, today)
        )

        // Semua kandidat dalam batas 2 minggu terblokir -> null
        assertNull(
            PengecualianLogic.tanggalSesiTerdekatYangBisaDiproses(j, ex, pre, khd, today, maxMinggu = 2)
        )
    }
}
