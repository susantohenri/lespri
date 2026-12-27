package com.lespri.app.data

import androidx.room.Dao
import androidx.room.Query
import com.lespri.app.help.HelpHonorPaymentRow
import com.lespri.app.help.HelpJadwalRow
import com.lespri.app.help.HelpMapelRow
import com.lespri.app.help.HelpMuridRow
import com.lespri.app.help.HelpNameRow
import com.lespri.app.help.HelpPresensiRow
import com.lespri.app.help.HelpTagihanRow

/**
 * DAO baca-baca untuk Asisten Lespri.
 *
 * Hanya query SELECT dengan parameter terikat. Tidak ada @Insert, @Update,
 * @Delete, @RawQuery, atau method tulis. DAO ini tidak mewarisi LespriDao.
 */
@Dao
interface HelpReadOnlyDao {
    @Query(
        """
        SELECT m.id AS id, m.nama AS nama, m.status AS status, 'murid' AS jenis,
               (SELECT j.nama FROM jenjang j WHERE j.id = m.jenjangId) AS jenjang,
               m.kelas AS kelas
        FROM murid m
        WHERE m.deletedAt IS NULL
        UNION ALL
        SELECT t.id AS id, t.nama AS nama, t.status AS status, 'tutor' AS jenis,
               NULL AS jenjang, NULL AS kelas
        FROM tutor t
        WHERE t.deletedAt IS NULL
        ORDER BY nama COLLATE NOCASE
        LIMIT :limit
        """
    )
    suspend fun nameCatalog(limit: Int): List<HelpNameRow>

    @Query(
        """
        SELECT m.id AS id, m.nama AS nama, m.status AS status, 'murid' AS jenis,
               (SELECT j.nama FROM jenjang j WHERE j.id = m.jenjangId) AS jenjang,
               m.kelas AS kelas
        FROM murid m
        WHERE m.deletedAt IS NULL AND m.nama LIKE '%' || :query || '%'
        UNION ALL
        SELECT t.id AS id, t.nama AS nama, t.status AS status, 'tutor' AS jenis,
               NULL AS jenjang, NULL AS kelas
        FROM tutor t
        WHERE t.deletedAt IS NULL AND t.nama LIKE '%' || :query || '%'
        ORDER BY nama COLLATE NOCASE
        LIMIT :limit
        """
    )
    suspend fun nameCandidates(query: String, limit: Int): List<HelpNameRow>

    @Query("SELECT COUNT(*) FROM murid WHERE deletedAt IS NULL AND status = 'Aktif'")
    suspend fun countActiveMurid(): Long

    @Query("SELECT COUNT(*) FROM tutor WHERE deletedAt IS NULL AND status = 'Aktif'")
    suspend fun countActiveTutor(): Long

    @Query("SELECT COUNT(*) FROM jadwal WHERE deletedAt IS NULL AND status = 'Aktif' AND hari = :hari")
    suspend fun countActiveJadwal(hari: Int): Long

    @Query(
        """
        SELECT COUNT(*) FROM jadwal j
        WHERE j.deletedAt IS NULL AND j.status = 'Aktif' AND j.hari = :hari
          AND NOT EXISTS (
              SELECT 1 FROM pengecualian_sesi p
              WHERE p.jadwalId = j.id AND p.tanggal = :tanggal
          )
        """
    )
    suspend fun countActiveJadwalEfektif(hari: Int, tanggal: String): Long

    @Query(
        """
        SELECT COUNT(*) FROM pengecualian_sesi p
        JOIN jadwal j ON j.id = p.jadwalId
        WHERE p.jenis = 'Pindah' AND p.penggantiTanggal = :tanggal
          AND j.deletedAt IS NULL AND j.status = 'Aktif'
        """
    )
    suspend fun countPenggantiOn(tanggal: String): Long

    @Query(
        """
        SELECT COUNT(*) FROM presensi p
        WHERE NOT EXISTS (SELECT 1 FROM detail_tagihan d WHERE d.presensiId = p.id)
        """
    )
    suspend fun countPresensiBelumDitagih(): Long

    @Query(
        """
        SELECT t.id AS id, t.nomor AS nomor, t.muridId AS muridId,
               t.periodeMulai AS periodeMulai, t.periodeAkhir AS periodeAkhir,
               t.total AS total,
               COALESCE((SELECT SUM(p.nominal) FROM pembayaran_tagihan p WHERE p.tagihanId = t.id), 0) AS dibayar
        FROM tagihan t
        WHERE t.createdAt >= :mulai AND t.createdAt < :akhir
          AND (:muridId IS NULL OR t.muridId = :muridId)
        ORDER BY t.createdAt DESC
        """
    )
    suspend fun tagihanInWindow(
        mulai: String,
        akhir: String,
        muridId: String?
    ): List<HelpTagihanRow>

    @Query(
        """
        SELECT t.id AS id, t.nomor AS nomor, t.muridId AS muridId,
               t.periodeMulai AS periodeMulai, t.periodeAkhir AS periodeAkhir,
               t.total AS total,
               COALESCE((SELECT SUM(p.nominal) FROM pembayaran_tagihan p WHERE p.tagihanId = t.id), 0) AS dibayar
        FROM tagihan t
        ORDER BY t.createdAt DESC
        """
    )
    suspend fun allTagihanWithPayments(): List<HelpTagihanRow>

    @Query(
        """
        SELECT p.id AS id, p.jadwalId AS jadwalId, p.tanggal AS tanggal,
               p.muridId AS muridId, p.mapelId AS mapelId, p.tutorId AS tutorId,
               p.tarifMurid AS tarifMurid, p.honorTutor AS honorTutor
        FROM presensi p
        WHERE NOT EXISTS (SELECT 1 FROM detail_tagihan d WHERE d.presensiId = p.id)
          AND p.tanggal >= :mulai AND p.tanggal < :akhir
        ORDER BY p.tanggal DESC
        """
    )
    suspend fun presensiBelumDitagihInWindow(mulai: String, akhir: String): List<HelpPresensiRow>

    @Query(
        """
        SELECT p.id AS id, p.jadwalId AS jadwalId, p.tanggal AS tanggal,
               p.muridId AS muridId, p.mapelId AS mapelId, p.tutorId AS tutorId,
               p.tarifMurid AS tarifMurid, p.honorTutor AS honorTutor
        FROM presensi p
        WHERE NOT EXISTS (SELECT 1 FROM detail_pembayaran_honor d WHERE d.presensiId = p.id)
          AND (:tutorId IS NULL OR p.tutorId = :tutorId)
          AND p.tanggal >= :mulai AND p.tanggal < :akhir
        ORDER BY p.tanggal DESC
        """
    )
    suspend fun presensiBelumDibayarHonorInWindow(
        mulai: String,
        akhir: String,
        tutorId: String?
    ): List<HelpPresensiRow>

    @Query(
        """
        SELECT p.id AS id, p.jadwalId AS jadwalId, p.tanggal AS tanggal,
               p.muridId AS muridId, p.mapelId AS mapelId, p.tutorId AS tutorId,
               p.tarifMurid AS tarifMurid, p.honorTutor AS honorTutor
        FROM presensi p
        WHERE NOT EXISTS (SELECT 1 FROM detail_pembayaran_honor d WHERE d.presensiId = p.id)
        ORDER BY p.tanggal DESC
        """
    )
    suspend fun allPresensiBelumDibayarHonor(): List<HelpPresensiRow>

    @Query("SELECT tutorId AS tutorId, tanggal AS tanggal, total AS total FROM pembayaran_honor ORDER BY tanggal DESC")
    suspend fun allHonorPayments(): List<HelpHonorPaymentRow>

    @Query(
        """
        SELECT m.id AS id, m.nama AS nama, m.status AS status,
               (SELECT j.nama FROM jenjang j WHERE j.id = m.jenjangId) AS jenjang,
               m.kelas AS kelas
        FROM murid m
        WHERE m.deletedAt IS NULL
        ORDER BY m.status, m.nama COLLATE NOCASE
        """
    )
    suspend fun muridWithDetails(): List<HelpMuridRow>

    @Query("SELECT DISTINCT muridId FROM jadwal WHERE deletedAt IS NULL")
    suspend fun activeJadwalMuridIds(): List<String>

    @Query("SELECT id AS id, nama AS nama FROM mata_pelajaran ORDER BY nama COLLATE NOCASE")
    suspend fun mapelNames(): List<HelpMapelRow>

    @Query(
        """
        SELECT p.id AS id, p.jadwalId AS jadwalId, p.tanggal AS tanggal,
               p.muridId AS muridId, p.mapelId AS mapelId, p.tutorId AS tutorId,
               p.tarifMurid AS tarifMurid, p.honorTutor AS honorTutor
        FROM presensi p
        WHERE NOT EXISTS (SELECT 1 FROM detail_tagihan d WHERE d.presensiId = p.id)
        ORDER BY p.tanggal DESC
        """
    )
    suspend fun allPresensiBelumDitagih(): List<HelpPresensiRow>

    @Query(
        """
        SELECT j.id AS id, j.muridId AS muridId, j.mapelId AS mapelId,
               j.tutorId AS tutorId, j.hari AS hari, j.jamMulai AS jamMulai,
               j.jamSelesai AS jamSelesai, j.status AS status
        FROM jadwal j
        WHERE j.deletedAt IS NULL
        ORDER BY j.hari, j.jamMulai
        """
    )
    suspend fun activeJadwal(): List<HelpJadwalRow>
}