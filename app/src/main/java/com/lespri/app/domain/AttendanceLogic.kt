package com.lespri.app.domain

import com.lespri.app.data.Ketidakhadiran
import com.lespri.app.data.Presensi

/**
 * Aturan kehadiran (GAP-06): Hadir dicatat lewat Presensi, Izin/Sakit/Alpa lewat Ketidakhadiran.
 * Satu kemunculan `(jadwalId, tanggal, sesiKey)` hanya boleh punya satu status.
 * `sesiKey` mengikuti GAP-05: `"reguler"` untuk kemunculan rutin atau id pengecualian untuk sesi pengganti.
 */
object AttendanceLogic {
    const val HADIR = "Hadir"
    const val IZIN = "Izin"
    const val SAKIT = "Sakit"
    const val ALPA = "Alpa"
    val VALID_STATUS = listOf(IZIN, SAKIT, ALPA)
    val PILIHAN_STATUS = listOf(HADIR, IZIN, SAKIT, ALPA)

    fun validStatus(status: String): Boolean = status in VALID_STATUS

    fun validPilihanStatus(status: String): Boolean = status in PILIHAN_STATUS

    fun isHadir(status: String): Boolean = status == HADIR

    fun isTidakHadir(status: String): Boolean = validStatus(status)

    fun labelStatus(status: String): String = status

    data class RingkasanKehadiran(
        val hadir: Int,
        val izin: Int,
        val sakit: Int,
        val alpa: Int
    )

    /** Ringkasan seluruh riwayat murid: Hadir dari Presensi, sisanya dari Ketidakhadiran. */
    fun ringkasanKehadiran(presensiCount: Int, ketidakhadiran: List<Ketidakhadiran>): RingkasanKehadiran =
        RingkasanKehadiran(
            hadir = presensiCount,
            izin = ketidakhadiran.count { it.status == IZIN },
            sakit = ketidakhadiran.count { it.status == SAKIT },
            alpa = ketidakhadiran.count { it.status == ALPA }
        )

    fun presensiFor(
        presensi: List<Presensi>,
        jadwalId: String,
        tanggal: String,
        sesiKey: String = PengecualianLogic.KEY_REGULER
    ): Presensi? = presensi.firstOrNull { it.jadwalId == jadwalId && it.tanggal == tanggal && it.sesiKey == sesiKey }

    fun ketidakhadiranFor(
        ketidakhadiran: List<Ketidakhadiran>,
        jadwalId: String,
        tanggal: String,
        sesiKey: String = PengecualianLogic.KEY_REGULER
    ): Ketidakhadiran? = ketidakhadiran.firstOrNull { it.jadwalId == jadwalId && it.tanggal == tanggal && it.sesiKey == sesiKey }

    /** True bila kemunculan sudah punya status kehadiran apa pun (Hadir atau tidak hadir). */
    fun sudahDicatat(
        presensi: List<Presensi>,
        ketidakhadiran: List<Ketidakhadiran>,
        jadwalId: String,
        tanggal: String,
        sesiKey: String = PengecualianLogic.KEY_REGULER
    ): Boolean = presensiFor(presensi, jadwalId, tanggal, sesiKey) != null ||
        ketidakhadiranFor(ketidakhadiran, jadwalId, tanggal, sesiKey) != null
}
