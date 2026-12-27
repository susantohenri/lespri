package com.lespri.app.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface LespriDao {
    // ---------- Jenjang ----------
    @Query("SELECT * FROM jenjang ORDER BY id")
    fun observeJenjang(): Flow<List<Jenjang>>

    @Query("SELECT * FROM jenjang ORDER BY id")
    suspend fun getJenjang(): List<Jenjang>

    @Query("SELECT * FROM jenjang WHERE id = :id")
    suspend fun getJenjangById(id: Int): Jenjang?

    @Query("SELECT COALESCE(MAX(id), 0) FROM jenjang")
    suspend fun maxJenjangId(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertJenjang(items: List<Jenjang>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertJenjang(item: Jenjang)

    @Update
    suspend fun updateJenjang(item: Jenjang)

    @Query("DELETE FROM jenjang WHERE id = :id")
    suspend fun deleteJenjang(id: Int)

    @Query("DELETE FROM jenjang")
    suspend fun clearJenjang()

    @Query("SELECT COUNT(*) FROM murid WHERE jenjangId = :jenjangId")
    suspend fun countMuridByJenjangAny(jenjangId: Int): Int

    @Query("SELECT COUNT(*) FROM kompetensi_tutor WHERE jenjangId = :jenjangId")
    suspend fun countKompetensiByJenjangAny(jenjangId: Int): Int

    @Query("SELECT COUNT(*) FROM jenjang WHERE LOWER(TRIM(nama)) = LOWER(TRIM(:nama)) AND id <> :exceptId")
    suspend fun countJenjangByNama(nama: String, exceptId: Int): Int

    // ---------- Kelas ----------
    @Query("SELECT * FROM kelas ORDER BY id")
    fun observeKelas(): Flow<List<Kelas>>

    @Query("SELECT * FROM kelas ORDER BY id")
    suspend fun getKelas(): List<Kelas>

    @Query("SELECT * FROM kelas WHERE id = :id")
    suspend fun getKelasById(id: Int): Kelas?

    @Query("SELECT COALESCE(MAX(id), 0) FROM kelas")
    suspend fun maxKelasId(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertKelas(items: List<Kelas>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertKelas(item: Kelas)

    @Update
    suspend fun updateKelas(item: Kelas)

    @Query("DELETE FROM kelas WHERE id = :id")
    suspend fun deleteKelas(id: Int)

    @Query("DELETE FROM kelas")
    suspend fun clearKelas()

    @Query("SELECT COUNT(*) FROM kelas WHERE LOWER(TRIM(nama)) = LOWER(TRIM(:nama)) AND id <> :exceptId")
    suspend fun countKelasByNama(nama: String, exceptId: Int): Int

    @Query("SELECT COUNT(*) FROM murid WHERE LOWER(TRIM(kelas)) = LOWER(TRIM(:nama))")
    suspend fun countMuridByKelasAny(nama: String): Int

    @Query("UPDATE murid SET kelas = :namaBaru WHERE LOWER(TRIM(kelas)) = LOWER(TRIM(:namaLama))")
    suspend fun renameKelasInMurid(namaLama: String, namaBaru: String)

    @Query("SELECT DISTINCT TRIM(kelas) FROM murid WHERE kelas IS NOT NULL AND TRIM(kelas) <> ''")
    suspend fun getDistinctKelasFromMurid(): List<String>

    // ---------- Murid ----------
    @Query("SELECT * FROM murid WHERE deletedAt IS NULL ORDER BY nama COLLATE NOCASE")
    fun observeMurid(): Flow<List<Murid>>

    @Query("SELECT * FROM murid")
    fun observeMuridAny(): Flow<List<Murid>>

    @Query("SELECT * FROM murid WHERE id = :id AND deletedAt IS NULL")
    suspend fun getMurid(id: String): Murid?

    @Query("SELECT * FROM murid WHERE id = :id")
    suspend fun getMuridAny(id: String): Murid?

    @Query("SELECT * FROM murid")
    suspend fun getAllMuridAny(): List<Murid>

    @Query("SELECT COUNT(*) FROM murid WHERE deletedAt IS NULL")
    suspend fun countMurid(): Int

    @Insert
    suspend fun insertMurid(item: Murid)

    @Update
    suspend fun updateMurid(item: Murid)

    @Query("DELETE FROM murid WHERE id = :id")
    suspend fun hardDeleteMurid(id: String)

    @Query("UPDATE murid SET deletedAt = :at WHERE id = :id")
    suspend fun softDeleteMurid(id: String, at: String)

    @Query("UPDATE murid SET status = :status WHERE id = :id")
    suspend fun setMuridStatus(id: String, status: String)

    @Query("UPDATE murid SET status = 'Cuti', cutiMulai = :mulai, cutiKembali = :kembali WHERE id = :id")
    suspend fun setMuridCuti(id: String, mulai: String, kembali: String)

    @Query("UPDATE murid SET cutiKembali = :kembali WHERE id = :id")
    suspend fun setMuridCutiKembali(id: String, kembali: String)

    @Query("UPDATE murid SET cutiMulai = NULL, cutiKembali = NULL WHERE id = :id")
    suspend fun clearMuridCuti(id: String)

    // ---------- Tutor ----------
    @Query("SELECT * FROM tutor WHERE deletedAt IS NULL ORDER BY nama COLLATE NOCASE")
    fun observeTutor(): Flow<List<Tutor>>

    @Query("SELECT * FROM tutor WHERE id = :id AND deletedAt IS NULL")
    suspend fun getTutor(id: String): Tutor?

    @Query("SELECT * FROM tutor WHERE deletedAt IS NULL ORDER BY nama COLLATE NOCASE")
    suspend fun getTutorAll(): List<Tutor>

    @Query("SELECT * FROM tutor WHERE id = :id")
    suspend fun getTutorAny(id: String): Tutor?

    @Query("SELECT * FROM tutor")
    suspend fun getAllTutorAny(): List<Tutor>

    @Query("SELECT COUNT(*) FROM tutor WHERE deletedAt IS NULL")
    suspend fun countTutor(): Int

    @Insert
    suspend fun insertTutor(item: Tutor)

    @Update
    suspend fun updateTutor(item: Tutor)

    @Query("DELETE FROM tutor WHERE id = :id")
    suspend fun hardDeleteTutor(id: String)

    @Query("UPDATE tutor SET deletedAt = :at WHERE id = :id")
    suspend fun softDeleteTutor(id: String, at: String)

    // ---------- Kompetensi ----------
    @Query("SELECT * FROM kompetensi_tutor WHERE tutorId = :tutorId AND deletedAt IS NULL ORDER BY mapelId, jenjangId")
    fun observeKompetensi(tutorId: String): Flow<List<KompetensiTutor>>

    @Query("SELECT * FROM kompetensi_tutor WHERE deletedAt IS NULL")
    suspend fun getKompetensiAktif(): List<KompetensiTutor>

    @Query("SELECT * FROM kompetensi_tutor WHERE deletedAt IS NULL")
    fun observeKompetensiAktifAll(): Flow<List<KompetensiTutor>>

    @Query("SELECT * FROM kompetensi_tutor")
    fun observeKompetensiAny(): Flow<List<KompetensiTutor>>

    @Query("SELECT * FROM ketersediaan_tutor WHERE deletedAt IS NULL")
    fun observeKetersediaanAktifAll(): Flow<List<KetersediaanTutor>>

    @Query("SELECT * FROM kompetensi_tutor WHERE tutorId = :tutorId AND deletedAt IS NULL")
    suspend fun getKompetensiByTutor(tutorId: String): List<KompetensiTutor>

    @Query("SELECT * FROM kompetensi_tutor WHERE id = :id")
    suspend fun getKompetensi(id: String): KompetensiTutor?

    @Query("SELECT * FROM kompetensi_tutor")
    suspend fun getAllKompetensiAny(): List<KompetensiTutor>

    @Query("SELECT * FROM ketersediaan_tutor")
    suspend fun getAllKetersediaanAny(): List<KetersediaanTutor>

    @Query("SELECT * FROM jadwal")
    suspend fun getAllJadwalAny(): List<Jadwal>

    @Query("SELECT COUNT(*) FROM kompetensi_tutor WHERE tutorId = :tutorId AND deletedAt IS NULL")
    suspend fun countKompetensiByTutor(tutorId: String): Int

    @Query("SELECT COUNT(*) FROM kompetensi_tutor WHERE mapelId = :mapelId AND deletedAt IS NULL")
    suspend fun countKompetensiByMapel(mapelId: String): Int

    @Insert
    suspend fun insertKompetensi(item: KompetensiTutor)

    @Update
    suspend fun updateKompetensi(item: KompetensiTutor)

    @Query("DELETE FROM kompetensi_tutor WHERE id = :id")
    suspend fun hardDeleteKompetensi(id: String)

    @Query("UPDATE kompetensi_tutor SET deletedAt = :at WHERE id = :id")
    suspend fun softDeleteKompetensi(id: String, at: String)

    // ---------- Ketersediaan ----------
    @Query("SELECT * FROM ketersediaan_tutor WHERE tutorId = :tutorId AND deletedAt IS NULL ORDER BY hari, jamMulai")
    fun observeKetersediaan(tutorId: String): Flow<List<KetersediaanTutor>>

    @Query("SELECT * FROM ketersediaan_tutor WHERE deletedAt IS NULL")
    suspend fun getKetersediaanAktif(): List<KetersediaanTutor>

    @Query("SELECT * FROM ketersediaan_tutor WHERE tutorId = :tutorId AND deletedAt IS NULL")
    suspend fun getKetersediaanByTutor(tutorId: String): List<KetersediaanTutor>

    @Query("SELECT * FROM ketersediaan_tutor WHERE id = :id")
    suspend fun getKetersediaan(id: String): KetersediaanTutor?

    @Query("SELECT COUNT(*) FROM ketersediaan_tutor WHERE tutorId = :tutorId AND deletedAt IS NULL")
    suspend fun countKetersediaanByTutor(tutorId: String): Int

    @Insert
    suspend fun insertKetersediaan(item: KetersediaanTutor)

    @Update
    suspend fun updateKetersediaan(item: KetersediaanTutor)

    @Query("DELETE FROM ketersediaan_tutor WHERE id = :id")
    suspend fun hardDeleteKetersediaan(id: String)

    @Query("UPDATE ketersediaan_tutor SET deletedAt = :at WHERE id = :id")
    suspend fun softDeleteKetersediaan(id: String, at: String)

    // ---------- Mata Pelajaran ----------
    @Query("SELECT * FROM mata_pelajaran ORDER BY nama COLLATE NOCASE")
    fun observeMapel(): Flow<List<MataPelajaran>>

    @Query("SELECT * FROM mata_pelajaran ORDER BY nama COLLATE NOCASE")
    suspend fun getMapel(): List<MataPelajaran>

    @Query("SELECT * FROM mata_pelajaran WHERE id = :id")
    suspend fun getMapelById(id: String): MataPelajaran?

    @Query("SELECT * FROM mata_pelajaran WHERE LOWER(TRIM(nama)) = LOWER(TRIM(:nama)) LIMIT 1")
    suspend fun findMapelByNama(nama: String): MataPelajaran?

    @Query("SELECT COUNT(*) FROM mata_pelajaran WHERE LOWER(TRIM(nama)) = LOWER(TRIM(:nama)) AND id <> :exceptId")
    suspend fun countMapelByNama(nama: String, exceptId: String): Int

    @Insert
    suspend fun insertMapel(item: MataPelajaran)

    @Update
    suspend fun updateMapel(item: MataPelajaran)

    @Query("DELETE FROM mata_pelajaran WHERE id = :id")
    suspend fun hardDeleteMapel(id: String)

    // ---------- Jadwal ----------
    @Query("SELECT * FROM jadwal WHERE deletedAt IS NULL ORDER BY hari, jamMulai")
    fun observeJadwal(): Flow<List<Jadwal>>

    @Query("SELECT * FROM jadwal")
    fun observeJadwalAny(): Flow<List<Jadwal>>

    @Query("SELECT * FROM jadwal WHERE deletedAt IS NULL")
    suspend fun getJadwal(): List<Jadwal>

    @Query("SELECT * FROM jadwal WHERE id = :id")
    suspend fun getJadwalById(id: String): Jadwal?

    @Query("SELECT * FROM jadwal WHERE muridId = :muridId AND deletedAt IS NULL ORDER BY hari, jamMulai")
    fun observeJadwalByMurid(muridId: String): Flow<List<Jadwal>>

    @Query("SELECT * FROM jadwal WHERE tutorId = :tutorId AND deletedAt IS NULL ORDER BY hari, jamMulai")
    fun observeJadwalByTutor(tutorId: String): Flow<List<Jadwal>>

    @Query("SELECT * FROM jadwal WHERE deletedAt IS NULL")
    suspend fun getJadwalAktif(): List<Jadwal>

    @Query("SELECT COUNT(*) FROM jadwal WHERE muridId = :muridId AND deletedAt IS NULL")
    suspend fun countJadwalByMurid(muridId: String): Int

    @Query("SELECT COUNT(*) FROM jadwal WHERE tutorId = :tutorId AND deletedAt IS NULL")
    suspend fun countJadwalByTutor(tutorId: String): Int

    @Query("SELECT COUNT(*) FROM jadwal WHERE mapelId = :mapelId AND deletedAt IS NULL")
    suspend fun countJadwalByMapel(mapelId: String): Int

    @Query("SELECT COUNT(*) FROM jadwal WHERE muridId = :muridId")
    suspend fun countJadwalAnyByMurid(muridId: String): Int

    @Query("SELECT COUNT(*) FROM jadwal WHERE tutorId = :tutorId")
    suspend fun countJadwalAnyByTutor(tutorId: String): Int

    @Query("SELECT COUNT(*) FROM jadwal WHERE mapelId = :mapelId")
    suspend fun countJadwalAnyByMapel(mapelId: String): Int

    @Query("SELECT COUNT(*) FROM kompetensi_tutor WHERE mapelId = :mapelId")
    suspend fun countKompetensiAnyByMapel(mapelId: String): Int

    @Query("SELECT COUNT(*) FROM kompetensi_tutor WHERE tutorId = :tutorId")
    suspend fun countKompetensiAnyByTutor(tutorId: String): Int

    @Query("SELECT COUNT(*) FROM ketersediaan_tutor WHERE tutorId = :tutorId")
    suspend fun countKetersediaanAnyByTutor(tutorId: String): Int

    @Query("SELECT COUNT(*) FROM presensi WHERE tutorId = :tutorId")
    suspend fun countPresensiByTutorId(tutorId: String): Int

    @Query("SELECT COUNT(*) FROM presensi WHERE muridId = :muridId")
    suspend fun countPresensiByMuridId(muridId: String): Int

    @Query("SELECT COUNT(*) FROM presensi WHERE mapelId = :mapelId")
    suspend fun countPresensiByMapelId(mapelId: String): Int

    @Query("SELECT COUNT(*) FROM presensi WHERE jadwalId = :jadwalId")
    suspend fun countPresensiAnyByJadwal(jadwalId: String): Int

    @Query("SELECT COUNT(*) FROM tagihan WHERE muridId = :muridId")
    suspend fun countTagihanByMurid(muridId: String): Int

    @Query("SELECT COUNT(*) FROM tagihan WHERE muridId = :muridId")
    suspend fun countTagihanAnyByMurid(muridId: String): Int

    @Query("SELECT COUNT(*) FROM pembayaran_honor WHERE tutorId = :tutorId")
    suspend fun countHonorByTutor(tutorId: String): Int

    @Query("SELECT COUNT(*) FROM jadwal")
    suspend fun countJadwalAny(): Int

    @Query("SELECT COUNT(*) FROM presensi WHERE jadwalId = :jadwalId")
    suspend fun countPresensiAny(jadwalId: String): Int

    @Query("SELECT COUNT(*) FROM presensi WHERE jadwalId = :jadwalId")
    suspend fun countPresensiByJadwal(jadwalId: String): Int

    @Insert
    suspend fun insertJadwal(item: Jadwal)

    @Update
    suspend fun updateJadwal(item: Jadwal)

    @Query("DELETE FROM jadwal WHERE id = :id")
    suspend fun hardDeleteJadwal(id: String)

    @Query("UPDATE jadwal SET deletedAt = :at WHERE id = :id")
    suspend fun softDeleteJadwal(id: String, at: String)

    @Query("UPDATE jadwal SET tutorId = NULL WHERE tutorId = :tutorId")
    suspend fun deassignTutor(tutorId: String)

    @Query("UPDATE jadwal SET status = 'Nonaktif' WHERE muridId = :muridId AND deletedAt IS NULL")
    suspend fun deactivateJadwalByMurid(muridId: String)

    @Query("UPDATE jadwal SET status = 'Nonaktif', nonaktifKarenaCuti = 1 WHERE muridId = :muridId AND deletedAt IS NULL AND status = 'Aktif'")
    suspend fun deactivateJadwalByMuridForCuti(muridId: String)

    @Query("UPDATE jadwal SET status = 'Aktif', nonaktifKarenaCuti = 0 WHERE muridId = :muridId AND deletedAt IS NULL AND status = 'Nonaktif' AND nonaktifKarenaCuti = 1")
    suspend fun reactivateJadwalFromCuti(muridId: String)

    @Query("UPDATE jadwal SET nonaktifKarenaCuti = 0 WHERE muridId = :muridId")
    suspend fun clearCutiFlagByMurid(muridId: String)

    // ---------- Presensi ----------
    @Query("SELECT * FROM presensi ORDER BY tanggal DESC, createdAt DESC")
    fun observePresensi(): Flow<List<Presensi>>

    @Query("SELECT * FROM presensi ORDER BY tanggal DESC, createdAt DESC")
    suspend fun getPresensi(): List<Presensi>

    @Query("SELECT * FROM presensi WHERE id = :id")
    suspend fun getPresensiById(id: String): Presensi?

    @Query("SELECT * FROM presensi WHERE jadwalId = :jadwalId ORDER BY tanggal DESC")
    suspend fun getPresensiByJadwal(jadwalId: String): List<Presensi>

    @Query("SELECT * FROM presensi WHERE jadwalId = :jadwalId ORDER BY tanggal DESC")
    fun observePresensiByJadwal(jadwalId: String): Flow<List<Presensi>>

    @Query("SELECT * FROM presensi WHERE muridId = :muridId ORDER BY tanggal DESC")
    fun observePresensiByMurid(muridId: String): Flow<List<Presensi>>

    @Query("SELECT * FROM presensi WHERE tutorId = :tutorId ORDER BY tanggal DESC")
    fun observePresensiByTutor(tutorId: String): Flow<List<Presensi>>

    @Query("SELECT COUNT(*) FROM presensi WHERE jadwalId = :jadwalId AND tanggal = :tanggal")
    suspend fun countPresensiByJadwalTanggal(jadwalId: String, tanggal: String): Int

    @Query("SELECT COUNT(*) FROM presensi WHERE jadwalId = :jadwalId AND tanggal = :tanggal AND sesiKey = :sesiKey")
    suspend fun countPresensiByJadwalTanggalSesi(jadwalId: String, tanggal: String, sesiKey: String): Int

    @Query("SELECT * FROM presensi WHERE jadwalId = :jadwalId AND tanggal = :tanggal AND sesiKey = :sesiKey LIMIT 1")
    suspend fun getPresensiSesi(jadwalId: String, tanggal: String, sesiKey: String): Presensi?

    @Query("SELECT * FROM presensi WHERE sesiKey = :pengecualianId LIMIT 1")
    suspend fun getPresensiByPengecualian(pengecualianId: String): Presensi?

    @Query("SELECT COUNT(*) FROM presensi WHERE jadwalId = :jadwalId")
    suspend fun countPresensiByJadwalId(jadwalId: String): Int

    @Query("SELECT COUNT(*) FROM presensi")
    suspend fun countPresensi(): Int

    @Insert
    suspend fun insertPresensi(item: Presensi)

    @Update
    suspend fun updatePresensi(item: Presensi)

    @Query("DELETE FROM presensi WHERE id = :id")
    suspend fun deletePresensi(id: String)

    @Query("SELECT p.* FROM presensi p WHERE NOT EXISTS (SELECT 1 FROM detail_tagihan d WHERE d.presensiId = p.id) ORDER BY p.tanggal DESC")
    fun observePresensiBelumDitagih(): Flow<List<Presensi>>

    @Query("SELECT p.* FROM presensi p WHERE NOT EXISTS (SELECT 1 FROM detail_pembayaran_honor d WHERE d.presensiId = p.id) ORDER BY p.tanggal DESC")
    fun observePresensiBelumDibayarHonor(): Flow<List<Presensi>>

    @Query("SELECT COUNT(*) FROM detail_tagihan WHERE presensiId = :presensiId")
    suspend fun countPresensiInTagihan(presensiId: String): Int

    @Query("SELECT COUNT(*) FROM detail_pembayaran_honor WHERE presensiId = :presensiId")
    suspend fun countPresensiInHonor(presensiId: String): Int

    // ---------- Ketidakhadiran (GAP-06) ----------
    @Query("SELECT * FROM ketidakhadiran ORDER BY tanggal DESC, createdAt DESC")
    fun observeKetidakhadiran(): Flow<List<Ketidakhadiran>>

    @Query("SELECT * FROM ketidakhadiran ORDER BY tanggal DESC, createdAt DESC")
    suspend fun getKetidakhadiran(): List<Ketidakhadiran>

    @Query("SELECT * FROM ketidakhadiran WHERE id = :id")
    suspend fun getKetidakhadiranById(id: String): Ketidakhadiran?

    @Query("SELECT * FROM ketidakhadiran WHERE jadwalId = :jadwalId ORDER BY tanggal DESC")
    suspend fun getKetidakhadiranByJadwal(jadwalId: String): List<Ketidakhadiran>

    @Query("SELECT * FROM ketidakhadiran WHERE jadwalId = :jadwalId ORDER BY tanggal DESC")
    fun observeKetidakhadiranByJadwal(jadwalId: String): Flow<List<Ketidakhadiran>>

    @Query("SELECT * FROM ketidakhadiran WHERE muridId = :muridId ORDER BY tanggal DESC")
    suspend fun getKetidakhadiranByMurid(muridId: String): List<Ketidakhadiran>

    @Query("SELECT * FROM ketidakhadiran WHERE muridId = :muridId ORDER BY tanggal DESC")
    fun observeKetidakhadiranByMurid(muridId: String): Flow<List<Ketidakhadiran>>

    @Query("SELECT * FROM ketidakhadiran WHERE jadwalId = :jadwalId AND tanggal = :tanggal AND sesiKey = :sesiKey LIMIT 1")
    suspend fun getKetidakhadiranSesi(jadwalId: String, tanggal: String, sesiKey: String): Ketidakhadiran?

    @Query("SELECT COUNT(*) FROM ketidakhadiran WHERE jadwalId = :jadwalId AND tanggal = :tanggal AND sesiKey = :sesiKey")
    suspend fun countKetidakhadiranByJadwalTanggalSesi(jadwalId: String, tanggal: String, sesiKey: String): Int

    @Query("SELECT COUNT(*) FROM ketidakhadiran WHERE jadwalId = :jadwalId")
    suspend fun countKetidakhadiranAnyByJadwal(jadwalId: String): Int

    @Query("SELECT COUNT(*) FROM ketidakhadiran WHERE muridId = :muridId")
    suspend fun countKetidakhadiranByMuridId(muridId: String): Int

    @Insert
    suspend fun insertKetidakhadiran(item: Ketidakhadiran)

    @Update
    suspend fun updateKetidakhadiran(item: Ketidakhadiran)

    @Query("DELETE FROM ketidakhadiran WHERE id = :id")
    suspend fun deleteKetidakhadiran(id: String)

    @Query("DELETE FROM ketidakhadiran")
    suspend fun deleteAllKetidakhadiran()

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertKetidakhadiran(items: List<Ketidakhadiran>)

    // ---------- Tagihan ----------
    @Query("SELECT * FROM tagihan ORDER BY createdAt DESC")
    fun observeTagihan(): Flow<List<Tagihan>>

    @Query("SELECT * FROM tagihan ORDER BY createdAt DESC")
    suspend fun getTagihan(): List<Tagihan>

    @Query("SELECT * FROM tagihan WHERE id = :id")
    suspend fun getTagihanById(id: String): Tagihan?

    @Query("SELECT COUNT(*) FROM tagihan")
    suspend fun countTagihan(): Int

    @Query("SELECT t.muridId AS muridId, SUM(t.total - COALESCE((SELECT SUM(p.nominal) FROM pembayaran_tagihan p WHERE p.tagihanId = t.id), 0)) AS sisa FROM tagihan t GROUP BY t.muridId")
    fun observeSisaTagihanMurid(): Flow<List<SisaTagihanMurid>>

    @Query("SELECT * FROM tagihan WHERE nomor = :nomor")
    suspend fun getTagihanByNomor(nomor: String): Tagihan?

    @Insert
    suspend fun insertTagihan(item: Tagihan)

    @Update
    suspend fun updateTagihan(item: Tagihan)

    @Query("SELECT * FROM detail_tagihan")
    fun observeDetailTagihan(): Flow<List<DetailTagihan>>

    @Query("SELECT * FROM detail_tagihan")
    suspend fun getDetailTagihan(): List<DetailTagihan>

    @Query("SELECT * FROM detail_tagihan WHERE tagihanId = :tagihanId")
    suspend fun getDetailTagihanByTagihan(tagihanId: String): List<DetailTagihan>

    @Query("SELECT * FROM detail_tagihan WHERE presensiId = :presensiId LIMIT 1")
    suspend fun getDetailTagihanByPresensi(presensiId: String): DetailTagihan?

    @Insert
    suspend fun insertDetailTagihan(item: DetailTagihan)

    @Query("DELETE FROM detail_tagihan WHERE tagihanId = :tagihanId")
    suspend fun deleteDetailTagihanByTagihan(tagihanId: String)

    @Query("SELECT * FROM pembayaran_tagihan ORDER BY tanggal")
    fun observePembayaranTagihan(): Flow<List<PembayaranTagihan>>

    @Query("SELECT * FROM pembayaran_tagihan ORDER BY tanggal")
    suspend fun getPembayaranTagihan(): List<PembayaranTagihan>

    @Query("SELECT * FROM pembayaran_tagihan WHERE tagihanId = :tagihanId ORDER BY tanggal, id")
    suspend fun getPembayaranByTagihan(tagihanId: String): List<PembayaranTagihan>

    @Query("SELECT * FROM pembayaran_tagihan WHERE id = :id")
    suspend fun getPembayaranTagihanById(id: String): PembayaranTagihan?

    @Insert
    suspend fun insertPembayaranTagihan(item: PembayaranTagihan)

    @Query("DELETE FROM pembayaran_tagihan WHERE tagihanId = :tagihanId")
    suspend fun deletePembayaranByTagihan(tagihanId: String)

    // ---------- Honor ----------
    @Query("SELECT * FROM pembayaran_honor ORDER BY tanggal DESC")
    fun observePembayaranHonor(): Flow<List<PembayaranHonor>>

    @Query("SELECT * FROM pembayaran_honor ORDER BY tanggal DESC")
    suspend fun getPembayaranHonor(): List<PembayaranHonor>

    @Query("SELECT * FROM pembayaran_honor WHERE id = :id")
    suspend fun getPembayaranHonorById(id: String): PembayaranHonor?

    @Query("SELECT * FROM pembayaran_honor WHERE tutorId = :tutorId ORDER BY tanggal DESC")
    suspend fun getPembayaranHonorByTutor(tutorId: String): List<PembayaranHonor>

    @Insert
    suspend fun insertPembayaranHonor(item: PembayaranHonor)

    @Query("SELECT * FROM detail_pembayaran_honor")
    fun observeDetailPembayaranHonor(): Flow<List<DetailPembayaranHonor>>

    @Query("SELECT * FROM detail_pembayaran_honor")
    suspend fun getDetailPembayaranHonor(): List<DetailPembayaranHonor>

    @Query("SELECT * FROM detail_pembayaran_honor WHERE pembayaranHonorId = :pembayaranHonorId")
    suspend fun getDetailHonorByPembayaran(pembayaranHonorId: String): List<DetailPembayaranHonor>

    @Insert
    suspend fun insertDetailPembayaranHonor(item: DetailPembayaranHonor)

    @Query("DELETE FROM detail_pembayaran_honor WHERE pembayaranHonorId = :phId")
    suspend fun deleteDetailHonorByPembayaran(phId: String)

    @Query("SELECT * FROM pembayaran_honor_koreksi ORDER BY tanggal")
    fun observeKoreksiHonor(): Flow<List<PembayaranHonorKoreksi>>

    @Query("SELECT * FROM pembayaran_honor_koreksi ORDER BY tanggal")
    suspend fun getKoreksiHonor(): List<PembayaranHonorKoreksi>

    @Query("SELECT * FROM pembayaran_honor_koreksi WHERE pembayaranHonorId = :phId ORDER BY tanggal, id")
    suspend fun getKoreksiByHonor(phId: String): List<PembayaranHonorKoreksi>

    @Insert
    suspend fun insertKoreksiHonor(item: PembayaranHonorKoreksi)

    @Query("DELETE FROM pembayaran_honor_koreksi WHERE pembayaranHonorId = :phId")
    suspend fun deleteKoreksiByHonor(phId: String)

    @Query("DELETE FROM pembayaran_honor WHERE tutorId = :tutorId")
    suspend fun deleteHonorByTutor(tutorId: String)

    // ---------- Pengecualian Sesi (GAP-05) ----------
    @Query("SELECT * FROM pengecualian_sesi ORDER BY tanggal DESC, createdAt DESC")
    fun observePengecualian(): Flow<List<PengecualianSesi>>

    @Query("SELECT * FROM pengecualian_sesi ORDER BY tanggal DESC, createdAt DESC")
    suspend fun getPengecualian(): List<PengecualianSesi>

    @Query("SELECT * FROM pengecualian_sesi WHERE id = :id")
    suspend fun getPengecualianById(id: String): PengecualianSesi?

    @Query("SELECT * FROM pengecualian_sesi WHERE jadwalId = :jadwalId ORDER BY tanggal DESC")
    suspend fun getPengecualianByJadwal(jadwalId: String): List<PengecualianSesi>

    @Query("SELECT * FROM pengecualian_sesi WHERE jadwalId = :jadwalId AND tanggal = :tanggal LIMIT 1")
    suspend fun getPengecualianByJadwalTanggal(jadwalId: String, tanggal: String): PengecualianSesi?

    @Query("SELECT * FROM pengecualian_sesi WHERE penggantiTanggal = :tanggal")
    suspend fun getPengecualianByPenggantiTanggal(tanggal: String): List<PengecualianSesi>

    @Query("SELECT * FROM pengecualian_sesi WHERE jadwalId = :jadwalId AND jenis = 'Pindah' ORDER BY penggantiTanggal")
    suspend fun getPenggantiByJadwal(jadwalId: String): List<PengecualianSesi>

    @Query("SELECT COUNT(*) FROM pengecualian_sesi WHERE jadwalId = :jadwalId AND tanggal = :tanggal")
    suspend fun countPengecualianByJadwalTanggal(jadwalId: String, tanggal: String): Int

    @Query("SELECT COUNT(*) FROM pengecualian_sesi WHERE jadwalId = :jadwalId")
    suspend fun countPengecualianAnyByJadwal(jadwalId: String): Int

    @Insert
    suspend fun insertPengecualian(item: PengecualianSesi)

    @Update
    suspend fun updatePengecualian(item: PengecualianSesi)

    @Query("DELETE FROM pengecualian_sesi WHERE id = :id")
    suspend fun deletePengecualian(id: String)

    @Query("DELETE FROM pengecualian_sesi")
    suspend fun deleteAllPengecualian()

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPengecualian(items: List<PengecualianSesi>)

    // ---------- Pengaturan ----------
    @Query("SELECT value FROM pengaturan WHERE `key` = :key")
    suspend fun getSetting(key: String): String?

    @Query("SELECT * FROM pengaturan")
    suspend fun getSettings(): List<Pengaturan>

    @Query("SELECT * FROM pengaturan")
    fun observeSettings(): Flow<List<Pengaturan>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun putSetting(item: Pengaturan)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun putSettings(items: List<Pengaturan>)

    @Query("DELETE FROM pengaturan")
    suspend fun clearSettings()

    // ---------- Import (upsert) ----------
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertMurid(items: List<Murid>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertTutor(items: List<Tutor>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertKompetensi(items: List<KompetensiTutor>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertKetersediaan(items: List<KetersediaanTutor>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertMapel(items: List<MataPelajaran>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertJadwal(items: List<Jadwal>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPresensi(items: List<Presensi>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertTagihan(items: List<Tagihan>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDetailTagihan(items: List<DetailTagihan>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPembayaranTagihan(items: List<PembayaranTagihan>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPembayaranHonor(items: List<PembayaranHonor>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDetailPembayaranHonor(items: List<DetailPembayaranHonor>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertKoreksiHonor(items: List<PembayaranHonorKoreksi>)

    // ---------- Reset helpers ----------
    @Query("DELETE FROM detail_tagihan")
    suspend fun deleteAllDetailTagihan()

    @Query("DELETE FROM pembayaran_tagihan")
    suspend fun deleteAllPembayaranTagihan()

    @Query("DELETE FROM tagihan")
    suspend fun deleteAllTagihan()

    @Query("DELETE FROM detail_pembayaran_honor")
    suspend fun deleteAllDetailHonor()

    @Query("DELETE FROM pembayaran_honor_koreksi")
    suspend fun deleteAllKoreksiHonor()

    @Query("DELETE FROM pembayaran_honor")
    suspend fun deleteAllPembayaranHonor()

    @Query("DELETE FROM presensi")
    suspend fun deleteAllPresensi()

    @Query("DELETE FROM jadwal")
    suspend fun deleteAllJadwal()

    @Query("DELETE FROM kompetensi_tutor")
    suspend fun deleteAllKompetensi()

    @Query("DELETE FROM ketersediaan_tutor")
    suspend fun deleteAllKetersediaan()

    @Query("DELETE FROM mata_pelajaran")
    suspend fun deleteAllMapel()

    @Query("DELETE FROM murid")
    suspend fun deleteAllMurid()

    @Query("DELETE FROM tutor")
    suspend fun deleteAllTutor()

    @Query("DELETE FROM pembayaran_tagihan")
    suspend fun deletePembayaranByTagihanAll()
}

