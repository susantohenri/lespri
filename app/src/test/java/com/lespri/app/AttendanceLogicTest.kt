package com.lespri.app

import com.lespri.app.data.Ketidakhadiran
import com.lespri.app.data.Presensi
import com.lespri.app.domain.AttendanceLogic
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AttendanceLogicTest {

    private fun presensi(id: String = "PRE-0001", jadwalId: String = "JDW-0001", tanggal: String = "2026-12-01", sesiKey: String = "reguler") =
        Presensi(
            id = id, jadwalId = jadwalId, tanggal = tanggal, muridId = "SIS-0001", mapelId = "MAP-0001",
            tutorId = "TUT-0001", tarifMurid = 150000, honorTutor = 100000, createdAt = "2026-12-01T18:00:00", sesiKey = sesiKey
        )

    private fun absen(id: String, status: String, tanggal: String = "2026-12-02", jadwalId: String = "JDW-0001", sesiKey: String = "reguler") =
        Ketidakhadiran(
            id = id, jadwalId = jadwalId, tanggal = tanggal, muridId = "SIS-0001",
            status = status, catatan = "", createdAt = "2026-12-02T18:00:00", sesiKey = sesiKey
        )

    @Test fun validStatusHanyaIzinSakitAlpa() {
        assertTrue(AttendanceLogic.validStatus("Izin"))
        assertTrue(AttendanceLogic.validStatus("Sakit"))
        assertTrue(AttendanceLogic.validStatus("Alpa"))
        assertFalse(AttendanceLogic.validStatus("Hadir"))
        assertFalse(AttendanceLogic.validStatus(""))
        assertFalse(AttendanceLogic.validStatus("Batal"))
    }

    @Test fun validPilihanStatusMenerimaSemuaStatusKehadiran() {
        assertTrue(AttendanceLogic.validPilihanStatus("Hadir"))
        assertTrue(AttendanceLogic.validPilihanStatus("Izin"))
        assertTrue(AttendanceLogic.validPilihanStatus("Sakit"))
        assertTrue(AttendanceLogic.validPilihanStatus("Alpa"))
        assertFalse(AttendanceLogic.validPilihanStatus(""))
        assertFalse(AttendanceLogic.validPilihanStatus("Libur"))
        assertTrue(AttendanceLogic.isHadir("Hadir"))
        assertFalse(AttendanceLogic.isHadir("Izin"))
    }

    @Test fun ringkasanKehadiranMenghitungHadirDariPresensi() {
        val list = listOf(absen("KHD-1", "Izin"), absen("KHD-2", "Sakit"), absen("KHD-3", "Sakit"), absen("KHD-4", "Alpa"))
        val r = AttendanceLogic.ringkasanKehadiran(3, list)
        assertEquals(3, r.hadir)
        assertEquals(1, r.izin)
        assertEquals(2, r.sakit)
        assertEquals(1, r.alpa)
    }

    @Test fun ringkasanKehadiranKosong() {
        val r = AttendanceLogic.ringkasanKehadiran(0, emptyList())
        assertEquals(0, r.hadir)
        assertEquals(0, r.izin)
        assertEquals(0, r.sakit)
        assertEquals(0, r.alpa)
    }

    @Test fun lookupKehadiranPerKemunculan() {
        val p = presensi(tanggal = "2026-12-01")
        val a = absen("KHD-1", "Izin", tanggal = "2026-12-08")
        assertNotNull(AttendanceLogic.presensiFor(listOf(p), "JDW-0001", "2026-12-01"))
        assertNull(AttendanceLogic.presensiFor(listOf(p), "JDW-0001", "2026-12-08"))
        assertNotNull(AttendanceLogic.ketidakhadiranFor(listOf(a), "JDW-0001", "2026-12-08"))
        assertNull(AttendanceLogic.ketidakhadiranFor(listOf(a), "JDW-0001", "2026-12-01"))
        assertTrue(AttendanceLogic.sudahDicatat(listOf(p), listOf(a), "JDW-0001", "2026-12-01"))
        assertTrue(AttendanceLogic.sudahDicatat(listOf(p), listOf(a), "JDW-0001", "2026-12-08"))
        assertFalse(AttendanceLogic.sudahDicatat(listOf(p), listOf(a), "JDW-0001", "2026-12-15"))
    }

    @Test fun lookupMemisahkanSesiRegulerDanPengganti() {
        val reg = absen("KHD-1", "Izin", tanggal = "2026-12-08", sesiKey = "reguler")
        val pengganti = absen("KHD-2", "Sakit", tanggal = "2026-12-08", sesiKey = "PNC-0001")
        assertEquals("Izin", AttendanceLogic.ketidakhadiranFor(listOf(reg, pengganti), "JDW-0001", "2026-12-08", "reguler")?.status)
        assertEquals("Sakit", AttendanceLogic.ketidakhadiranFor(listOf(reg, pengganti), "JDW-0001", "2026-12-08", "PNC-0001")?.status)
    }
}
