package com.lespri.app

import com.lespri.app.domain.CutiLogic
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class CutiLogicTest {
    private val today = LocalDate.of(2026, 12, 27)

    @Test fun validStatusMurid() {
        assertTrue(CutiLogic.validStatusMurid("Aktif"))
        assertTrue(CutiLogic.validStatusMurid("Cuti"))
        assertTrue(CutiLogic.validStatusMurid("Nonaktif"))
        assertFalse(CutiLogic.validStatusMurid("Libur"))
        assertFalse(CutiLogic.validStatusMurid(""))
    }

    @Test fun validasiMulaiCutiMenolakKosongInvalidHariIniDanLampau() {
        assertNotNull(CutiLogic.validasiMulaiCuti("", today))
        assertNotNull(CutiLogic.validasiMulaiCuti("2026-13-40", today))
        assertNotNull(CutiLogic.validasiMulaiCuti("2026-12-27", today))
        assertNotNull(CutiLogic.validasiMulaiCuti("2026-12-26", today))
        assertNull(CutiLogic.validasiMulaiCuti("2026-12-28", today))
        assertNull(CutiLogic.validasiMulaiCuti("2027-01-03", today))
    }

    @Test fun validasiUbahTanggalKembali() {
        assertNotNull(CutiLogic.validasiUbahTanggalKembali("", "2026-12-20", today))
        assertNotNull(CutiLogic.validasiUbahTanggalKembali("invalid", "2026-12-20", today))
        assertNotNull(CutiLogic.validasiUbahTanggalKembali("2026-12-26", "2026-12-20", today))
        assertNotNull(CutiLogic.validasiUbahTanggalKembali("2026-12-20", "2026-12-20", today))
        assertNull(CutiLogic.validasiUbahTanggalKembali("2026-12-27", "2026-12-20", today))
        assertNull(CutiLogic.validasiUbahTanggalKembali("2027-01-10", "2026-12-20", today))
        assertNotNull(CutiLogic.validasiUbahTanggalKembali("2026-12-27", "2026-12-27", today))
    }

    @Test fun cutiSudahBerakhir() {
        assertTrue(CutiLogic.cutiSudahBerakhir("2026-12-26", today))
        assertTrue(CutiLogic.cutiSudahBerakhir("2026-12-27", today))
        assertFalse(CutiLogic.cutiSudahBerakhir("2026-12-28", today))
        assertFalse(CutiLogic.cutiSudahBerakhir(null, today))
        assertFalse(CutiLogic.cutiSudahBerakhir("invalid", today))
    }

    @Test fun labelCuti() {
        assertTrue(CutiLogic.labelCuti("2027-01-31").startsWith("Cuti sampai"))
        assertEquals("Cuti", CutiLogic.labelCuti(null))
    }
}
