package com.lespri.app.data

import android.content.Context
import androidx.room.withTransaction
import com.lespri.app.domain.AttendanceLogic
import com.lespri.app.domain.BatchLiburResult
import com.lespri.app.domain.Billing
import com.lespri.app.domain.CutiLogic
import com.lespri.app.domain.Formats
import com.lespri.app.domain.PengecualianLogic
import com.lespri.app.domain.JadwalBatchResult
import com.lespri.app.domain.JadwalBatchSaveOutcome
import com.lespri.app.domain.JadwalBatchValidation
import com.lespri.app.domain.JadwalDayValidation
import com.lespri.app.domain.JadwalInfo
import com.lespri.app.domain.JadwalInput
import com.lespri.app.domain.JadwalValidation
import com.lespri.app.domain.RepoResult
import com.lespri.app.domain.ScheduleLogic
import com.lespri.app.domain.SlotInfo
import com.lespri.app.domain.TutorOption
import com.lespri.app.domain.WaTemplates
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.io.File
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime

class LespriRepository(
    private val context: Context,
    private val db: AppDatabase,
    private val prefs: UserPrefs
) {
    val dao: LespriDao get() = db.dao()
    var reminderGateway: ReminderGateway? = null
    private val seedMutex = Mutex()

    val now: LocalDateTime get() = LocalDateTime.now()

    fun nowIso(): String = Formats.isoDateTime(LocalDateTime.now())
    fun todayIso(): String = LocalDate.now().toString()

    // ---------- Seeder ----------
    suspend fun ensureSeeded() {
        seedMutex.withLock {
            if (dao.getJenjang().isEmpty()) {
                dao.insertJenjang(listOf(Jenjang(1, "SD"), Jenjang(2, "SMP"), Jenjang(3, "SMA")))
            }
            if (dao.getKelas().isEmpty()) {
                dao.insertKelas(DEFAULT_KELAS.mapIndexed { index, nama -> Kelas(index + 1, nama) })
            }
            backfillKelasFromMurid()
            for (t in WaTemplates.all) {
                if (dao.getSetting(t.key) == null) dao.putSetting(Pengaturan(t.key, t.default))
            }
            if (dao.getSetting(KEY_LAST_BACKUP) == null) dao.putSetting(Pengaturan(KEY_LAST_BACKUP, ""))
        }
    }

    // ---------- Pengaturan ----------
    suspend fun getSetting(key: String): String? = dao.getSetting(key)
    suspend fun getSettingOrDefault(key: String, default: String): String = dao.getSetting(key)?.takeIf { it.isNotEmpty() } ?: default
    suspend fun setSetting(key: String, value: String) = dao.putSetting(Pengaturan(key, value))
    suspend fun template(key: String): String = getSettingOrDefault(key, WaTemplates.def(key).default)
    suspend fun restoreDefaultTemplate(key: String) = setSetting(key, WaTemplates.def(key).default)
    suspend fun setTemplate(key: String, value: String): RepoResult<Unit> {
        if (value.isBlank()) return RepoResult.Err("Pesan tidak boleh kosong.")
        setSetting(key, value)
        return RepoResult.Ok(Unit)
    }

    fun disclosureAccepted(): Flow<Boolean> = prefs.disclosureAccepted
    suspend fun setDisclosureAccepted(value: Boolean) = prefs.setDisclosureAccepted(value)

    // ---------- ID generator transaksional ----------
    private suspend fun nextCounter(counterKey: String): Int {
        val current = dao.getSetting(counterKey)?.toIntOrNull() ?: 0
        val next = current + 1
        dao.putSetting(Pengaturan(counterKey, next.toString()))
        return next
    }

    private suspend fun nextId(prefix: String): String {
        val n = nextCounter("counter:$prefix")
        return Formats.genId(prefix, n)
    }

    private suspend fun nextInvoiceNumber(year: Int): String {
        val n = nextCounter("counter:INV:$year")
        return Formats.genInvoiceNumber(year, n)
    }

    // ---------- Jenjang ----------
    suspend fun saveJenjang(id: Int?, nama: String): RepoResult<Jenjang> {
        val clean = nama.trim()
        if (clean.isEmpty()) return RepoResult.Err("Nama jenjang wajib diisi.")
        if (dao.countJenjangByNama(clean, id ?: -1) > 0)
            return RepoResult.Err("Jenjang dengan nama tersebut sudah ada.")
        return try {
            db.withTransaction {
                if (id == null) {
                    val newId = dao.maxJenjangId() + 1
                    val item = Jenjang(newId, clean)
                    dao.upsertJenjang(item)
                    RepoResult.Ok(item)
                } else {
                    val existing = dao.getJenjangById(id) ?: return@withTransaction RepoResult.Err("Jenjang tidak ditemukan.")
                    val updated = existing.copy(nama = clean)
                    dao.updateJenjang(updated)
                    RepoResult.Ok(updated)
                }
            }
        } catch (e: Exception) {
            RepoResult.Err("Data jenjang belum tersimpan. Coba lagi. Jika masih gagal, tutup lalu buka ulang aplikasi.")
        }
    }

    suspend fun deleteJenjang(id: Int): RepoResult<Unit> {
        val refs = dao.countMuridByJenjangAny(id) + dao.countKompetensiByJenjangAny(id)
        if (refs > 0)
            return RepoResult.Err("Jenjang ini masih dipakai murid atau kompetensi tutor, jadi belum bisa dihapus.")
        return try {
            dao.deleteJenjang(id)
            RepoResult.Ok(Unit)
        } catch (e: Exception) {
            RepoResult.Err("Jenjang masih dipakai, jadi belum bisa dihapus.")
        }
    }

    // ---------- Kelas ----------
    /** Tambahkan nilai kelas lama pada murid yang belum ada di master kelas. */
    private suspend fun backfillKelasFromMurid() {
        val existing = dao.getKelas()
        val known = existing.map { it.nama.trim().lowercase() }.toMutableSet()
        var nextId = (existing.maxOfOrNull { it.id } ?: 0) + 1
        val extra = mutableListOf<Kelas>()
        for (raw in dao.getDistinctKelasFromMurid()) {
            val clean = raw.trim()
            if (clean.isEmpty() || !known.add(clean.lowercase())) continue
            extra.add(Kelas(nextId++, clean))
        }
        if (extra.isNotEmpty()) dao.insertKelas(extra)
    }

    suspend fun saveKelas(id: Int?, nama: String): RepoResult<Kelas> {
        val clean = nama.trim()
        if (clean.isEmpty()) return RepoResult.Err("Nama kelas wajib diisi.")
        if (dao.countKelasByNama(clean, id ?: -1) > 0)
            return RepoResult.Err("Kelas dengan nama tersebut sudah ada.")
        return try {
            db.withTransaction {
                if (id == null) {
                    val newId = dao.maxKelasId() + 1
                    val item = Kelas(newId, clean)
                    dao.upsertKelas(item)
                    RepoResult.Ok(item)
                } else {
                    val existing = dao.getKelasById(id) ?: return@withTransaction RepoResult.Err("Kelas tidak ditemukan.")
                    val updated = existing.copy(nama = clean)
                    dao.updateKelas(updated)
                    if (existing.nama.trim() != clean) dao.renameKelasInMurid(existing.nama, clean)
                    RepoResult.Ok(updated)
                }
            }
        } catch (e: Exception) {
            RepoResult.Err("Data kelas belum tersimpan. Coba lagi. Jika masih gagal, tutup lalu buka ulang aplikasi.")
        }
    }

    suspend fun deleteKelas(id: Int): RepoResult<Unit> {
        val existing = dao.getKelasById(id) ?: return RepoResult.Err("Kelas tidak ditemukan.")
        if (dao.countMuridByKelasAny(existing.nama) > 0)
            return RepoResult.Err("Kelas masih dipakai murid sehingga tidak dapat dihapus.")
        return try {
            dao.deleteKelas(id)
            RepoResult.Ok(Unit)
        } catch (e: Exception) {
            RepoResult.Err("Kelas masih dipakai, jadi belum bisa dihapus.")
        }
    }

    // ---------- Mata Pelajaran ----------
    suspend fun saveMapel(id: String?, nama: String): RepoResult<MataPelajaran> {
        val clean = nama.trim()
        if (clean.isEmpty()) return RepoResult.Err("Nama mata pelajaran wajib diisi.")
        if (dao.countMapelByNama(clean, id ?: "") > 0) return RepoResult.Err("Mata pelajaran dengan nama tersebut sudah ada.")
        return try {
            db.withTransaction {
                if (id == null) {
                    val newId = nextId("MAP")
                    val item = MataPelajaran(newId, clean)
                    dao.insertMapel(item)
                    RepoResult.Ok(item)
                } else {
                    val existing = dao.getMapelById(id) ?: return@withTransaction RepoResult.Err("Mata pelajaran tidak ditemukan.")
                    val updated = existing.copy(nama = clean)
                    dao.updateMapel(updated)
                    RepoResult.Ok(updated)
                }
            }
        } catch (e: Exception) {
            RepoResult.Err("Data mata pelajaran belum tersimpan. Coba lagi. Jika masih gagal, tutup lalu buka ulang aplikasi.")
        }
    }

    /** Cari mapel dengan nama sama persis (case-insensitive, trim) atau buat baru. Dipakai tambah cepat. */
    suspend fun findOrCreateMapel(nama: String): RepoResult<MataPelajaran> {
        val clean = nama.trim()
        if (clean.isEmpty()) return RepoResult.Err("Nama mata pelajaran wajib diisi.")
        val existing = dao.findMapelByNama(clean)
        if (existing != null) return RepoResult.Ok(existing)
        return saveMapel(null, clean)
    }

    suspend fun deleteMapel(id: String): RepoResult<Unit> {
        val refs = dao.countJadwalAnyByMapel(id) + dao.countKompetensiAnyByMapel(id)
        if (refs > 0) return RepoResult.Err("Mapel ini masih dipakai di jadwal atau kompetensi tutor, jadi belum bisa dihapus.")
        return try {
            dao.hardDeleteMapel(id)
            RepoResult.Ok(Unit)
        } catch (e: Exception) {
            RepoResult.Err("Mapel masih dipakai, jadi belum bisa dihapus.")
        }
    }

    // ---------- Murid ----------
    suspend fun saveMurid(
        id: String?, nama: String, jenjangId: Int?, kelas: String,
        alamat: String, telepon: String, catatan: String,
        namaWali: String = ""
    ): RepoResult<Murid> {
        val clean = nama.trim()
        if (clean.isEmpty()) return RepoResult.Err("Nama murid wajib diisi.")
        return try {
            db.withTransaction {
                if (id == null) {
                    val newId = nextId("SIS")
                    val item = Murid(
                        id = newId, nama = clean, jenjangId = jenjangId, kelas = kelas.trim(),
                        alamat = alamat.trim(), telepon = telepon.trim(), catatan = catatan.trim(),
                        status = "Aktif", createdAt = nowIso(),
                        namaWali = namaWali.trim()
                    )
                    dao.insertMurid(item)
                    RepoResult.Ok(item)
                } else {
                    val existing = dao.getMurid(id) ?: return@withTransaction RepoResult.Err("Murid tidak ditemukan.")
                    val updated = existing.copy(
                        nama = clean, jenjangId = jenjangId, kelas = kelas.trim(),
                        alamat = alamat.trim(), telepon = telepon.trim(), catatan = catatan.trim(),
                        namaWali = namaWali.trim()
                    )
                    dao.updateMurid(updated)
                    RepoResult.Ok(updated)
                }
            }
        } catch (e: Exception) {
            RepoResult.Err("Data murid belum tersimpan. Coba lagi. Jika masih gagal, tutup lalu buka ulang aplikasi.")
        }
    }

    suspend fun setMuridStatus(id: String, status: String): RepoResult<Unit> {
        if (status == CutiLogic.CUTI) {
            return RepoResult.Err("Status Cuti hanya bisa dimulai lewat tombol Mulai Cuti di detail murid.")
        }
        if (status != CutiLogic.AKTIF && status != CutiLogic.NONAKTIF) {
            return RepoResult.Err("Status murid tidak dikenal.")
        }
        return try {
            db.withTransaction {
                val murid = dao.getMurid(id) ?: return@withTransaction RepoResult.Err("Murid tidak ditemukan.")
                if (status == CutiLogic.AKTIF && murid.status == CutiLogic.CUTI) {
                    return@withTransaction RepoResult.Err("Untuk mengakhiri cuti, gunakan tombol Aktifkan Lagi di detail murid.")
                }
                val jadwalList = dao.getJadwal().filter { it.muridId == id }
                dao.setMuridStatus(id, status)
                if (status == CutiLogic.NONAKTIF) {
                    dao.deactivateJadwalByMurid(id)
                    dao.clearMuridCuti(id)
                    dao.clearCutiFlagByMurid(id)
                    jadwalList.forEach { reminderGateway?.cancelForJadwal(it.id) }
                }
                RepoResult.Ok(Unit)
            }.also {
                reminderGateway?.cancelCutiReturn(id)
            }
        } catch (e: Exception) {
            RepoResult.Err("Status murid belum tersimpan. Coba lagi. Jika masih gagal, tutup lalu buka ulang aplikasi.")
        }
    }

    suspend fun deleteMurid(id: String): RepoResult<String> {
        val hasRelation = dao.countJadwalAnyByMurid(id) > 0 || dao.countPresensiByMuridId(id) > 0 ||
            dao.countTagihanAnyByMurid(id) > 0 || dao.countKetidakhadiranByMuridId(id) > 0
        return try {
            db.withTransaction {
                if (hasRelation) {
                    val jadwalList = dao.getJadwal().filter { it.muridId == id }
                    dao.softDeleteMurid(id, nowIso())
                    jadwalList.forEach { reminderGateway?.cancelForJadwal(it.id) }
                    RepoResult.Ok("Murid disimpan di riwayat karena masih punya jadwal atau tagihan.")
                } else {
                    dao.hardDeleteMurid(id)
                    RepoResult.Ok("Murid dihapus permanen.")
                }
            }.also { reminderGateway?.cancelCutiReturn(id) }
        } catch (e: Exception) {
            RepoResult.Err("Data murid belum dihapus. Coba lagi. Jika masih gagal, tutup lalu buka ulang aplikasi.")
        }
    }

    // ---------- Cuti Sementara Murid (GAP-10) ----------
    suspend fun mulaiCutiMurid(id: String, tanggalKembali: String): RepoResult<Int> {
        val murid = dao.getMurid(id) ?: return RepoResult.Err("Murid tidak ditemukan.")
        if (murid.status != CutiLogic.AKTIF) {
            return RepoResult.Err("Cuti hanya bisa dimulai untuk murid yang berstatus Aktif.")
        }
        CutiLogic.validasiMulaiCuti(tanggalKembali, LocalDate.now())?.let { return RepoResult.Err(it) }
        val kembali = tanggalKembali.trim()
        return try {
            val affected = mutableListOf<Jadwal>()
            db.withTransaction {
                dao.setMuridCuti(id, todayIso(), kembali)
                affected.addAll(dao.getJadwal().filter { it.muridId == id && it.status == "Aktif" })
                dao.deactivateJadwalByMuridForCuti(id)
            }
            affected.forEach { reminderGateway?.cancelForJadwal(it.id) }
            reminderGateway?.scheduleCutiReturn(id, kembali, murid.nama)
            RepoResult.Ok(affected.size)
        } catch (e: Exception) {
            RepoResult.Err("Cuti belum tersimpan. Coba lagi. Jika masih gagal, tutup lalu buka ulang aplikasi.")
        }
    }

    suspend fun ubahTanggalKembaliCuti(id: String, tanggalBaru: String): RepoResult<Unit> {
        val murid = dao.getMurid(id) ?: return RepoResult.Err("Murid tidak ditemukan.")
        if (murid.status != CutiLogic.CUTI) return RepoResult.Err("Murid ini tidak sedang cuti.")
        CutiLogic.validasiUbahTanggalKembali(tanggalBaru, murid.cutiMulai, LocalDate.now())?.let { return RepoResult.Err(it) }
        val kembali = tanggalBaru.trim()
        return try {
            dao.setMuridCutiKembali(id, kembali)
            if (CutiLogic.cutiSudahBerakhir(kembali, LocalDate.now())) {
                reminderGateway?.cancelCutiReturn(id)
            } else {
                reminderGateway?.scheduleCutiReturn(id, kembali, murid.nama)
            }
            RepoResult.Ok(Unit)
        } catch (e: Exception) {
            RepoResult.Err("Tanggal kembali belum tersimpan. Coba lagi. Jika masih gagal, tutup lalu buka ulang aplikasi.")
        }
    }

    suspend fun aktifkanKembaliMurid(id: String): RepoResult<Int> {
        val murid = dao.getMurid(id) ?: return RepoResult.Err("Murid tidak ditemukan.")
        if (murid.status != CutiLogic.CUTI) return RepoResult.Err("Murid ini tidak sedang cuti.")
        return try {
            val reactivated = mutableListOf<Jadwal>()
            db.withTransaction {
                reactivated.addAll(
                    dao.getJadwal().filter { it.muridId == id && it.status == "Nonaktif" && it.nonaktifKarenaCuti }
                )
                dao.updateMurid(murid.copy(status = CutiLogic.AKTIF, cutiMulai = null, cutiKembali = null))
                dao.reactivateJadwalFromCuti(id)
            }
            reminderGateway?.cancelCutiReturn(id)
            reactivated.forEach { reconcileJadwal(it.id) }
            RepoResult.Ok(reactivated.size)
        } catch (e: Exception) {
            RepoResult.Err("Murid belum bisa diaktifkan kembali. Coba lagi. Jika masih gagal, tutup lalu buka ulang aplikasi.")
        }
    }

    // ---------- Tutor ----------
    suspend fun saveTutor(
        id: String?, nama: String, telepon: String, domisili: String, rekening: String, catatan: String
    ): RepoResult<Tutor> {
        val clean = nama.trim()
        if (clean.isEmpty()) return RepoResult.Err("Nama tutor wajib diisi.")
        return try {
            db.withTransaction {
                if (id == null) {
                    val newId = nextId("TUT")
                    val item = Tutor(
                        id = newId, nama = clean, telepon = telepon.trim(), domisili = domisili.trim(),
                        rekening = rekening.trim(), catatan = catatan.trim(), status = "Aktif", createdAt = nowIso()
                    )
                    dao.insertTutor(item)
                    RepoResult.Ok(item)
                } else {
                    val existing = dao.getTutor(id) ?: return@withTransaction RepoResult.Err("Tutor tidak ditemukan.")
                    val updated = existing.copy(
                        nama = clean, telepon = telepon.trim(), domisili = domisili.trim(),
                        rekening = rekening.trim(), catatan = catatan.trim()
                    )
                    dao.updateTutor(updated)
                    RepoResult.Ok(updated)
                }
            }
        } catch (e: Exception) {
            RepoResult.Err("Data tutor belum tersimpan. Coba lagi. Jika masih gagal, tutup lalu buka ulang aplikasi.")
        }
    }

    suspend fun setTutorStatus(id: String, status: String): RepoResult<Unit> {
        return try {
            db.withTransaction {
                val tutor = dao.getTutor(id) ?: return@withTransaction RepoResult.Err("Tutor tidak ditemukan.")
                dao.updateTutor(tutor.copy(status = status))
                if (status == "Nonaktif") {
                    val affected = dao.getJadwal().filter { it.tutorId == id }
                    dao.deassignTutor(id)
                    affected.forEach { reminderGateway?.cancelForJadwal(it.id) }
                }
                RepoResult.Ok(Unit)
            }
        } catch (e: Exception) {
            RepoResult.Err("Status tutor belum tersimpan. Coba lagi. Jika masih gagal, tutup lalu buka ulang aplikasi.")
        }
    }

    suspend fun deleteTutor(id: String): RepoResult<String> {
        val hasRelation = dao.countJadwalAnyByTutor(id) > 0 || dao.countPresensiByTutorId(id) > 0 ||
            dao.countHonorByTutor(id) > 0
        return try {
            db.withTransaction {
                if (hasRelation) {
                    val jadwalList = dao.getJadwal().filter { it.tutorId == id }
                    dao.softDeleteTutor(id, nowIso())
                    dao.deassignTutor(id)
                    jadwalList.forEach { reminderGateway?.cancelForJadwal(it.id) }
                    RepoResult.Ok("Tutor disimpan di riwayat karena masih punya jadwal atau tagihan.")
                } else {
                    dao.hardDeleteTutor(id)
                    RepoResult.Ok("Tutor dihapus permanen.")
                }
            }
        } catch (e: Exception) {
            RepoResult.Err("Data tutor belum dihapus. Coba lagi. Jika masih gagal, tutup lalu buka ulang aplikasi.")
        }
    }

    // ---------- Kompetensi & Ketersediaan ----------
    suspend fun addKompetensi(tutorId: String, mapelId: String, jenjangId: Int): RepoResult<Unit> {
        val duplicate = dao.getKompetensiByTutor(tutorId).any { it.mapelId == mapelId && it.jenjangId == jenjangId }
        if (duplicate) return RepoResult.Err("Kompetensi tersebut sudah ada.")
        return try {
            db.withTransaction {
                dao.insertKompetensi(KompetensiTutor(nextId("KOM"), tutorId, mapelId, jenjangId))
                RepoResult.Ok(Unit)
            }
        } catch (e: Exception) {
            RepoResult.Err("Data kompetensi belum tersimpan. Coba lagi. Jika masih gagal, tutup lalu buka ulang aplikasi.")
        }
    }

    suspend fun deleteKompetensi(id: String): RepoResult<Unit> = try {
        dao.hardDeleteKompetensi(id)
        RepoResult.Ok(Unit)
    } catch (e: Exception) {
        RepoResult.Err("Kompetensi belum terhapus. Coba lagi.")
    }

    suspend fun addKetersediaan(tutorId: String, hari: Int, jamMulai: String, jamSelesai: String): RepoResult<Unit> {
        if (!ScheduleLogic.validTimeRange(jamMulai, jamSelesai)) {
            return RepoResult.Err("Jam selesai harus setelah jam mulai.")
        }
        return try {
            db.withTransaction {
                dao.insertKetersediaan(KetersediaanTutor(nextId("KET"), tutorId, hari, jamMulai, jamSelesai))
                RepoResult.Ok(Unit)
            }
        } catch (e: Exception) {
            RepoResult.Err("Data ketersediaan belum tersimpan. Coba lagi. Jika masih gagal, tutup lalu buka ulang aplikasi.")
        }
    }

    suspend fun deleteKetersediaan(id: String): RepoResult<Unit> = try {
        dao.hardDeleteKetersediaan(id)
        RepoResult.Ok(Unit)
    } catch (e: Exception) {
        RepoResult.Err("Ketersediaan belum terhapus. Coba lagi.")
    }

    // ---------- Jadwal ----------
    private fun toJadwalInfo(j: Jadwal): JadwalInfo =
        JadwalInfo(j.id, j.tutorId, j.muridId, j.hari, j.jamMulai, j.jamSelesai, j.status)

    suspend fun checkJadwal(input: JadwalInput): JadwalValidation {
        val others = dao.getJadwal().map { toJadwalInfo(it) }
        return validateJadwalInput(input, others)
    }

    /** Validasi satu input terhadap daftar jadwal lain; aturan dan pesan sama dengan checkJadwal lama. */
    private suspend fun validateJadwalInput(input: JadwalInput, others: List<JadwalInfo>): JadwalValidation {
        val errors = mutableListOf<String>()
        if (input.muridId.isBlank()) errors.add("Murid wajib dipilih.")
        if (input.mapelId.isBlank()) errors.add("Mata pelajaran wajib dipilih.")
        if (input.hari !in 1..7) errors.add("Hari wajib dipilih.")
        if (!ScheduleLogic.validTimeRange(input.jamMulai, input.jamSelesai)) {
            errors.add("Jam selesai harus setelah jam mulai.")
        }
        if (input.tarifMurid < 0) errors.add("Tarif murid tidak boleh negatif.")
        if (input.honorTutor < 0) errors.add("Honor tutor tidak boleh negatif.")
        val murid = dao.getMurid(input.muridId)
        if (murid == null) errors.add("Murid tidak ditemukan.")
        if (input.id == null && murid != null && murid.status != "Aktif") {
            if (murid.status == CutiLogic.CUTI) {
                errors.add("Murid sedang cuti belum bisa dibuatkan jadwal. Akhiri cuti lebih dulu lewat Aktifkan Lagi di detail murid.")
            } else {
                errors.add("Murid nonaktif belum bisa dibuatkan jadwal. Aktifkan murid lebih dulu.")
            }
        }
        val mapel = dao.getMapelById(input.mapelId)
        if (mapel == null) errors.add("Mata pelajaran tidak ditemukan.")
        var tutorUnavailable = false
        if (input.tutorId != null) {
            val tutor = dao.getTutor(input.tutorId)
            if (tutor == null || tutor.status != "Aktif") {
                errors.add("Tutor tidak tersedia atau nonaktif.")
                tutorUnavailable = true
            } else {
                val slots = dao.getKetersediaanByTutor(input.tutorId).map {
                    SlotInfo(it.tutorId, it.hari, it.jamMulai, it.jamSelesai)
                }
                val available = ScheduleLogic.tutorAvailable(slots, input.tutorId, input.hari, input.jamMulai, input.jamSelesai)
                if (!available) {
                    errors.add("Tutor tidak tersedia pada waktu jadwal. Ubah waktu jadwal atau pilih tutor lain.")
                    tutorUnavailable = true
                }
                if (mapel != null && murid != null) {
                    val jenjangId = murid.jenjangId
                    val kompeten = jenjangId != null && dao.getKompetensiByTutor(input.tutorId).any {
                        it.mapelId == input.mapelId && it.jenjangId == jenjangId
                    }
                    if (!kompeten) {
                        errors.add("Tutor ini belum punya kompetensi untuk mapel dan jenjang murid ini.")
                    }
                }
            }
        }
        val conflicts = if (errors.isEmpty()) {
            ScheduleLogic.findConflicts(
                JadwalInfo(input.id ?: "NEW", input.tutorId, input.muridId, input.hari, input.jamMulai, input.jamSelesai, "Aktif"),
                others
            )
        } else emptyList()
        return JadwalValidation(errors, conflicts, tutorUnavailable, conflicts.isNotEmpty())
    }

    /** Cek bentuk input batch: tidak kosong, tanpa id, tanpa hari duplikat. */
    private fun batchShapeErrors(inputs: List<JadwalInput>): JadwalBatchValidation? {
        if (inputs.isEmpty()) {
            return JadwalBatchValidation(listOf(JadwalDayValidation(0, listOf("Hari wajib dipilih."))))
        }
        if (inputs.any { it.id != null }) {
            return JadwalBatchValidation(inputs.map { JadwalDayValidation(it.hari, listOf("Simpan beberapa hari sekaligus hanya untuk jadwal baru.")) })
        }
        val dup = inputs.groupBy { it.hari }.filterValues { it.size > 1 }.keys
        if (dup.isNotEmpty()) {
            return JadwalBatchValidation(inputs.map {
                JadwalDayValidation(it.hari, if (it.hari in dup) listOf("Hari yang dipilih tidak boleh sama.") else emptyList())
            })
        }
        return null
    }

    /** Validasi per hari untuk batch Tambah Jadwal. Semua masalah dikumpulkan, tidak berhenti di hari pertama. */
    suspend fun checkJadwalBatch(inputs: List<JadwalInput>): JadwalBatchValidation {
        batchShapeErrors(inputs)?.let { return it }
        val stored = dao.getJadwal().map { toJadwalInfo(it) }
        val candidates = mutableListOf<JadwalInfo>()
        val days = mutableListOf<JadwalDayValidation>()
        for (input in inputs.sortedBy { it.hari }) {
            val v = validateJadwalInput(input, stored + candidates)
            days.add(JadwalDayValidation(input.hari, v.errors, v.conflicts, v.tutorUnavailable, v.hasConflict))
            candidates.add(JadwalInfo("NEW-${input.hari}", input.tutorId, input.muridId, input.hari, input.jamMulai, input.jamSelesai, "Aktif"))
        }
        return JadwalBatchValidation(days)
    }

    /** Simpan satu record per hari terpilih secara all-or-nothing dalam satu transaksi. */
    suspend fun saveJadwalBatch(inputs: List<JadwalInput>): JadwalBatchSaveOutcome {
        batchShapeErrors(inputs)?.let { return JadwalBatchSaveOutcome.Invalid(it) }
        return try {
            val outcome = db.withTransaction {
                val sorted = inputs.sortedBy { it.hari }
                val stored = dao.getJadwal().map { toJadwalInfo(it) }
                val candidates = mutableListOf<JadwalInfo>()
                val days = mutableListOf<JadwalDayValidation>()
                for (input in sorted) {
                    val v = validateJadwalInput(input, stored + candidates)
                    days.add(JadwalDayValidation(input.hari, v.errors, v.conflicts, v.tutorUnavailable, v.hasConflict))
                    candidates.add(JadwalInfo("NEW-${input.hari}", input.tutorId, input.muridId, input.hari, input.jamMulai, input.jamSelesai, "Aktif"))
                }
                val validation = JadwalBatchValidation(days)
                if (!validation.isValid) {
                    JadwalBatchSaveOutcome.Invalid(validation)
                } else {
                    val createdAt = nowIso()
                    val ids = mutableListOf<String>()
                    val hari = mutableListOf<Int>()
                    for (input in sorted) {
                        val jadwalId = nextId("JDW")
                        dao.insertJadwal(
                            Jadwal(
                                id = jadwalId, tutorId = input.tutorId, muridId = input.muridId, mapelId = input.mapelId,
                                hari = input.hari, jamMulai = input.jamMulai, jamSelesai = input.jamSelesai,
                                tarifMurid = input.tarifMurid, honorTutor = input.honorTutor, lokasi = input.lokasi.trim(),
                                status = "Aktif", catatan = input.catatan.trim(), createdAt = createdAt
                            )
                        )
                        ids.add(jadwalId)
                        hari.add(input.hari)
                    }
                    JadwalBatchSaveOutcome.Ok(JadwalBatchResult(ids, hari))
                }
            }
            if (outcome is JadwalBatchSaveOutcome.Ok) {
                for (jadwalId in outcome.result.ids) {
                    try {
                        reconcileJadwal(jadwalId)
                    } catch (e: Exception) {
                        // Pengingat satu jadwal gagal tidak membatalkan data yang sudah tersimpan.
                    }
                }
            }
            outcome
        } catch (e: Exception) {
            JadwalBatchSaveOutcome.Err("Data jadwal belum tersimpan. Coba lagi. Jika masih gagal, tutup lalu buka ulang aplikasi.")
        }
    }

    private fun tutorOptionRank(alasan: String): Int = when {
        alasan.isEmpty() -> 0
        alasan == "Tutor nonaktif" -> 1
        alasan.startsWith("Pilih mata pelajaran") || alasan.startsWith("Jenjang murid") || alasan.startsWith("Tidak berkompetensi") -> 2
        alasan.startsWith("Tidak tersedia") -> 3
        alasan.startsWith("Bentrok jadwal lain") -> 4
        else -> 5
    }

    suspend fun getTutorOptionsFor(
        hari: Int, jamMulai: String, jamSelesai: String,
        mapelId: String = "", jenjangId: Int? = null, jadwalId: String? = null
    ): List<TutorOption> {
        val tutors = dao.getTutorAll()
        val slots = dao.getKetersediaanAktif().map { SlotInfo(it.tutorId, it.hari, it.jamMulai, it.jamSelesai) }
        val kompetensi = dao.getKompetensiAktif()
        val jadwalLain = dao.getJadwal().filter { it.deletedAt == null && it.id != jadwalId && it.status == "Aktif" }
        return tutors.map { t ->
            val aktif = t.status == "Aktif"
            val available = ScheduleLogic.tutorAvailable(slots, t.id, hari, jamMulai, jamSelesai)
            val punyaKompetensi = when {
                mapelId.isBlank() -> null
                jenjangId == null -> null
                else -> kompetensi.any { it.tutorId == t.id && it.mapelId == mapelId && it.jenjangId == jenjangId }
            }
            val bentrok = jadwalLain.any { other ->
                other.tutorId == t.id && other.hari == hari &&
                    ScheduleLogic.overlaps(jamMulai, jamSelesai, other.jamMulai, other.jamSelesai)
            }
            val alasan = when {
                !aktif -> "Tutor nonaktif"
                mapelId.isBlank() -> "Pilih mata pelajaran terlebih dahulu"
                jenjangId == null -> "Jenjang murid belum diisi"
                punyaKompetensi == false -> "Tidak berkompetensi pada mapel/jenjang ini"
                !available -> "Tidak tersedia pada waktu ini"
                bentrok -> "Bentrok jadwal lain pada waktu ini"
                else -> ""
            }
            TutorOption(tutorId = t.id, nama = t.nama, tersedia = alasan.isEmpty(), alasan = alasan)
        }.sortedWith(compareBy({ tutorOptionRank(it.alasan) }, { it.nama }))
    }

    /** Opsi tutor untuk semua hari terpilih; tutor lolos hanya bila tersedia dan tidak bentrok di semua hari. */
    suspend fun getTutorOptionsForDays(
        days: List<Int>, jamMulai: String, jamSelesai: String,
        mapelId: String = "", jenjangId: Int? = null, jadwalId: String? = null
    ): List<TutorOption> {
        val dayList = ScheduleLogic.uniqueValidDays(days)
        if (dayList.isEmpty() || !ScheduleLogic.validTimeRange(jamMulai, jamSelesai)) return emptyList()
        val tutors = dao.getTutorAll()
        val slots = dao.getKetersediaanAktif().map { SlotInfo(it.tutorId, it.hari, it.jamMulai, it.jamSelesai) }
        val kompetensi = dao.getKompetensiAktif()
        val jadwalLain = dao.getJadwal().filter { it.deletedAt == null && it.id != jadwalId && it.status == "Aktif" }
        return tutors.map { t ->
            val aktif = t.status == "Aktif"
            val unavailable = ScheduleLogic.unavailableDaysForTutor(slots, t.id, dayList, jamMulai, jamSelesai)
            val punyaKompetensi = when {
                mapelId.isBlank() -> null
                jenjangId == null -> null
                else -> kompetensi.any { it.tutorId == t.id && it.mapelId == mapelId && it.jenjangId == jenjangId }
            }
            val bentrokDays = dayList.filter { d ->
                jadwalLain.any { other ->
                    other.tutorId == t.id && other.hari == d &&
                        ScheduleLogic.overlaps(jamMulai, jamSelesai, other.jamMulai, other.jamSelesai)
                }
            }
            val alasan = when {
                !aktif -> "Tutor nonaktif"
                mapelId.isBlank() -> "Pilih mata pelajaran terlebih dahulu"
                jenjangId == null -> "Jenjang murid belum diisi"
                punyaKompetensi == false -> "Tidak berkompetensi pada mapel/jenjang ini"
                unavailable.isNotEmpty() -> if (dayList.size == 1) "Tidak tersedia pada waktu ini"
                    else "Tidak tersedia pada ${Formats.namaHari(unavailable.first())}"
                bentrokDays.isNotEmpty() -> if (dayList.size == 1) "Bentrok jadwal lain pada waktu ini"
                    else "Bentrok jadwal lain pada ${Formats.namaHari(bentrokDays.first())}"
                else -> ""
            }
            TutorOption(tutorId = t.id, nama = t.nama, tersedia = alasan.isEmpty(), alasan = alasan)
        }.sortedWith(compareBy({ tutorOptionRank(it.alasan) }, { it.nama }))
    }

    /** Opsi tutor untuk sesi pengganti: menyamakan kelayakan dengan validasi simpan pengecualian Pindah. */
    suspend fun getTutorOptionsForPengganti(
        jadwalId: String,
        tanggalPengganti: String,
        jamMulai: String,
        jamSelesai: String,
        pengecualianId: String? = null
    ): List<TutorOption> {
        val pDate = PengecualianLogic.parseDate(tanggalPengganti) ?: return emptyList()
        if (!ScheduleLogic.validTimeRange(jamMulai, jamSelesai)) return emptyList()
        val jadwal = dao.getJadwalById(jadwalId) ?: return emptyList()
        val murid = dao.getMurid(jadwal.muridId)
        val pDow = pDate.dayOfWeek.value
        val tutors = dao.getTutorAll()
        val slots = dao.getKetersediaanAktif().map { SlotInfo(it.tutorId, it.hari, it.jamMulai, it.jamSelesai) }
        val kompetensi = dao.getKompetensiAktif()
        val allJadwal = dao.getJadwal()
        val jadwalById = allJadwal.associateBy { it.id }
        val jadwalLain = allJadwal.filter { it.deletedAt == null && it.id != jadwalId && it.status == "Aktif" }
        val penggantiLain = dao.getPengecualianByPenggantiTanggal(tanggalPengganti)
            .filter { it.id != pengecualianId && it.jenis == PengecualianLogic.PINDAH }
        return tutors.map { t ->
            val aktif = t.status == "Aktif"
            val jenjangId = murid?.jenjangId
            val punyaKompetensi = if (jenjangId == null) true else {
                kompetensi.any { it.tutorId == t.id && it.mapelId == jadwal.mapelId && it.jenjangId == jenjangId }
            }
            val available = ScheduleLogic.tutorAvailable(slots, t.id, pDow, jamMulai, jamSelesai)
            val bentrokJadwal = jadwalLain.any { other ->
                other.tutorId == t.id && other.hari == pDow &&
                    ScheduleLogic.overlaps(jamMulai, jamSelesai, other.jamMulai, other.jamSelesai)
            }
            val bentrokPengganti = penggantiLain.any { e ->
                val ej = jadwalById[e.jadwalId] ?: return@any false
                val eTutor = e.penggantiTutorId ?: ej.tutorId
                eTutor == t.id && ScheduleLogic.overlaps(
                    jamMulai, jamSelesai, e.penggantiJamMulai.orEmpty(), e.penggantiJamSelesai.orEmpty()
                )
            }
            val alasan = when {
                !aktif -> "Tutor nonaktif"
                !punyaKompetensi -> "Tidak berkompetensi pada mapel/jenjang ini"
                !available -> "Tidak tersedia pada waktu ini"
                bentrokJadwal -> "Bentrok jadwal lain pada waktu ini"
                bentrokPengganti -> "Bentrok dengan sesi pengganti lain pada waktu ini"
                else -> ""
            }
            TutorOption(tutorId = t.id, nama = t.nama, tersedia = alasan.isEmpty(), alasan = alasan)
        }.sortedWith(compareBy({ tutorOptionRank(it.alasan) }, { it.nama }))
    }

    suspend fun saveJadwal(input: JadwalInput): RepoResult<String> {
        val validation = checkJadwal(input)
        val blocking = validation.errors.filterNot {
            it.startsWith("Tutor tidak tersedia pada waktu jadwal")
        }
        if (blocking.isNotEmpty()) return RepoResult.Err(blocking.first())
        if (validation.tutorUnavailable) {
            return RepoResult.Err("Tutor tidak tersedia pada waktu jadwal. Ubah waktu jadwal atau pilih tutor lain.")
        }
        if (validation.hasConflict) {
            return RepoResult.Err("Jadwal bentrok dengan jadwal lain pada hari dan jam yang sama. Ubah hari atau jam jadwal.")
        }
        return try {
            val id = db.withTransaction {
                val jadwalId: String
                if (input.id == null) {
                    jadwalId = nextId("JDW")
                    dao.insertJadwal(
                        Jadwal(
                            id = jadwalId, tutorId = input.tutorId, muridId = input.muridId, mapelId = input.mapelId,
                            hari = input.hari, jamMulai = input.jamMulai, jamSelesai = input.jamSelesai,
                            tarifMurid = input.tarifMurid, honorTutor = input.honorTutor, lokasi = input.lokasi.trim(),
                            status = "Aktif", catatan = input.catatan.trim(), createdAt = nowIso()
                        )
                    )
                } else {
                    val existing = dao.getJadwalById(input.id) ?: return@withTransaction ""
                    jadwalId = existing.id
                    val reason = input.alasanPerubahan.trim()
                    var catatan = input.catatan.trim()
                    if (reason.isNotEmpty()) {
                        catatan = listOf(catatan, "Alasan perubahan: $reason").filter { it.isNotBlank() }.joinToString("\n")
                    }
                    dao.updateJadwal(
                        existing.copy(
                            tutorId = input.tutorId, muridId = input.muridId, mapelId = input.mapelId,
                            hari = input.hari, jamMulai = input.jamMulai, jamSelesai = input.jamSelesai,
                            tarifMurid = input.tarifMurid, honorTutor = input.honorTutor, lokasi = input.lokasi.trim(),
                            catatan = catatan
                        )
                    )
                }
                jadwalId
            }
            if (id.isEmpty()) return RepoResult.Err("Jadwal tidak ditemukan.")
            reconcileJadwal(id)
            RepoResult.Ok(id)
        } catch (e: Exception) {
            RepoResult.Err("Data jadwal belum tersimpan. Coba lagi. Jika masih gagal, tutup lalu buka ulang aplikasi.")
        }
    }

    suspend fun setJadwalStatus(jadwalId: String, status: String): RepoResult<Unit> {
        return try {
            db.withTransaction {
                val jadwal = dao.getJadwalById(jadwalId) ?: return@withTransaction RepoResult.Err("Jadwal tidak ditemukan.")
                if (status == "Aktif") {
                    val murid = dao.getMurid(jadwal.muridId)
                    if (murid == null || murid.status != "Aktif") {
                        val msg = if (murid?.status == CutiLogic.CUTI) {
                            "Jadwal belum bisa diaktifkan karena murid sedang cuti. Akhiri cuti lewat tombol Aktifkan Lagi di detail murid."
                        } else {
                            "Jadwal belum bisa diaktifkan karena murid nonaktif. Aktifkan murid lebih dulu."
                        }
                        return@withTransaction RepoResult.Err(msg)
                    }
                    dao.updateJadwal(jadwal.copy(status = "Aktif", nonaktifKarenaCuti = false))
                } else {
                    dao.updateJadwal(jadwal.copy(status = "Nonaktif", nonaktifKarenaCuti = false))
                }
                RepoResult.Ok(Unit)
            }.also {
                if (it is RepoResult.Ok) reconcileJadwal(jadwalId)
            }
        } catch (e: Exception) {
            RepoResult.Err("Status jadwal belum tersimpan. Coba lagi. Jika masih gagal, tutup lalu buka ulang aplikasi.")
        }
    }

    suspend fun deleteJadwal(jadwalId: String): RepoResult<String> {
        val hasPresensi = dao.countPresensiAnyByJadwal(jadwalId) > 0
        val hasPengecualian = dao.countPengecualianAnyByJadwal(jadwalId) > 0
        val hasKetidakhadiran = dao.countKetidakhadiranAnyByJadwal(jadwalId) > 0
        return try {
            db.withTransaction {
                if (hasPresensi || hasPengecualian || hasKetidakhadiran) {
                    dao.softDeleteJadwal(jadwalId, nowIso())
                    RepoResult.Ok("Jadwal disimpan di riwayat karena sudah punya catatan kehadiran atau pengaturan sesi.")
                } else {
                    dao.hardDeleteJadwal(jadwalId)
                    RepoResult.Ok("Jadwal dihapus permanen.")
                }
            }.also { reminderGateway?.cancelForJadwal(jadwalId) }
        } catch (e: Exception) {
            RepoResult.Err("Data jadwal belum dihapus. Coba lagi. Jika masih gagal, tutup lalu buka ulang aplikasi.")
        }
    }

    // ---------- Pengecualian Sesi (GAP-05) ----------
    private suspend fun reconcileJadwal(jadwalId: String) {
        try {
            val j = dao.getJadwalById(jadwalId) ?: return
            reminderGateway?.cancelForJadwal(jadwalId)
            if (j.deletedAt == null && j.status == "Aktif") {
                val ex = dao.getPengecualianByJadwal(jadwalId)
                reminderGateway?.rescheduleForJadwal(j, ex)
            }
        } catch (e: Exception) {
            // Gagal menjadwalkan pengingat tidak membatalkan data yang sudah tersimpan.
        }
    }

    /** Kunci edit/hapus pengecualian karena sudah ada Presensi. Null = tidak terkunci. */
    private suspend fun pengecualianLockMessage(jadwalId: String, pengecualianId: String, tanggalAsal: String): String? {
        val originPresensi = dao.countPresensiByJadwalTanggal(jadwalId, tanggalAsal) > 0
        val originAbsen = dao.countKetidakhadiranByJadwalTanggalSesi(jadwalId, tanggalAsal, PengecualianLogic.KEY_REGULER) > 0
        val penggantiPresensi = dao.getPresensiByPengecualian(pengecualianId)
        val penggantiAbsen = dao.getKetidakhadiranSesi(jadwalId, dao.getPengecualianById(pengecualianId)?.penggantiTanggal.orEmpty(), pengecualianId)
        if (!originPresensi && !originAbsen && penggantiPresensi == null && penggantiAbsen == null) return null
        if (originAbsen || penggantiAbsen != null) {
            return "Pengaturan sesi ini tidak bisa diubah atau dihapus karena sesi sudah punya catatan kehadiran (Izin/Sakit/Alpa). Hapus catatan kehadiran dulu bila ingin mengubahnya."
        }
        val locked = penggantiPresensi != null &&
            (dao.countPresensiInTagihan(penggantiPresensi.id) > 0 || dao.countPresensiInHonor(penggantiPresensi.id) > 0)
        return if (locked) {
            "Pengaturan sesi ini tidak bisa diubah atau dihapus karena sesi pengganti sudah ditagihkan atau sudah dibayar honor-nya."
        } else {
            "Pengaturan sesi ini tidak bisa diubah atau dihapus karena sesi sudah dicatat Hadir. Hapus catatan kehadiran dulu bila ingin mengubahnya."
        }
    }

    /** Validasi pengecualian bagian 5.2. Mengembalikan daftar pesan error (kosong = valid). */
    private suspend fun validatePengecualian(
        id: String?,
        jadwal: Jadwal,
        tanggal: String,
        jenis: String,
        penggantiTanggal: String?,
        penggantiJamMulai: String?,
        penggantiJamSelesai: String?,
        penggantiTutorId: String?,
        penggantiTarif: Int?,
        penggantiHonor: Int?,
        penggantiLokasi: String?
    ): List<String> {
        val errors = mutableListOf<String>()
        if (!PengecualianLogic.validJenis(jenis)) {
            errors.add("Jenis pengaturan sesi tidak valid. Pilih Libur, Batal, atau Pindah.")
            return errors
        }
        val asal = PengecualianLogic.parseDate(tanggal)
        if (asal == null) {
            errors.add("Tanggal sesi tidak valid.")
            return errors
        }
        if (asal.dayOfWeek.value != jadwal.hari) {
            errors.add("Tanggal yang dipilih bukan hari jadwal ini.")
        }
        val createdDate = Formats.parseIsoDateTime(jadwal.createdAt)?.toLocalDate()
        if (createdDate != null && asal.isBefore(createdDate)) {
            errors.add("Tanggal sesi tidak boleh sebelum jadwal dibuat.")
        }
        if (dao.countPresensiByJadwalTanggal(jadwal.id, tanggal) > 0) {
            errors.add("Tanggal ini sudah ada catatan kehadiran, jadi tidak bisa diliburkan, dibatalkan, atau dipindahkan.")
        }
        if (dao.countKetidakhadiranByJadwalTanggalSesi(jadwal.id, tanggal, PengecualianLogic.KEY_REGULER) > 0) {
            errors.add("Tanggal ini sudah ada catatan kehadiran (Izin/Sakit/Alpa), jadi tidak bisa diliburkan, dibatalkan, atau dipindahkan.")
        }
        val duplicate = dao.getPengecualianByJadwalTanggal(jadwal.id, tanggal)
        if (duplicate != null && duplicate.id != id) {
            errors.add("Tanggal ini sudah punya pengaturan sesi. Ubah pengaturan yang ada.")
        }
        if (jenis != PengecualianLogic.PINDAH) {
            if (!penggantiTanggal.isNullOrBlank() || !penggantiJamMulai.isNullOrBlank() || !penggantiJamSelesai.isNullOrBlank() ||
                !penggantiTutorId.isNullOrBlank() || penggantiTarif != null || penggantiHonor != null || !penggantiLokasi.isNullOrBlank()
            ) {
                errors.add("Isian pengganti hanya untuk Pindah. Kosongkan bila memilih Libur atau Batal.")
            }
            return errors
        }
        errors.addAll(
            PengecualianLogic.validatePengganti(
                jadwal, tanggal, penggantiTanggal.orEmpty(), penggantiJamMulai.orEmpty(), penggantiJamSelesai.orEmpty(), LocalDate.now()
            )
        )
        errors.addAll(PengecualianLogic.validateOverrideFields(penggantiTutorId, penggantiTarif, penggantiHonor, penggantiLokasi))
        val pDate = PengecualianLogic.parseDate(penggantiTanggal)
        val pMulai = penggantiJamMulai.orEmpty()
        val pSelesai = penggantiJamSelesai.orEmpty()
        if (pDate == null || !ScheduleLogic.validTimeRange(pMulai, pSelesai)) return errors

        // Bentrok dengan sesi pengganti lain untuk jadwal yang sama pada tanggal pengganti.
        val otherPenggantiSameJadwal = dao.getPenggantiByJadwal(jadwal.id).filter { it.id != id && it.penggantiTanggal == penggantiTanggal }
        if (otherPenggantiSameJadwal.any { ScheduleLogic.overlaps(pMulai, pSelesai, it.penggantiJamMulai.orEmpty(), it.penggantiJamSelesai.orEmpty()) }) {
            errors.add("Jam pengganti bentrok dengan sesi pengganti lain pada tanggal yang sama.")
        }

        val pDow = pDate.dayOfWeek.value
        val effectiveTutorId = penggantiTutorId?.takeIf { it.isNotBlank() } ?: jadwal.tutorId
        val allJadwal = dao.getJadwal()
        val allExceptions = dao.getPengecualian().filter { it.id != id && it.jenis == PengecualianLogic.PINDAH }
        val jadwalById = allJadwal.associateBy { it.id }
        val murid = dao.getMurid(jadwal.muridId)

        if (effectiveTutorId != null) {
            val tutor = dao.getTutor(effectiveTutorId)
            if (tutor == null || tutor.status != "Aktif") {
                errors.add(if (penggantiTutorId.isNullOrBlank()) "Tutor tidak aktif atau tidak tersedia di jam pengganti." else "Tutor pengganti tidak aktif atau tidak tersedia di jam pengganti.")
            } else {
                val slots = dao.getKetersediaanByTutor(effectiveTutorId).map { SlotInfo(it.tutorId, it.hari, it.jamMulai, it.jamSelesai) }
                if (!ScheduleLogic.tutorAvailable(slots, effectiveTutorId, pDow, pMulai, pSelesai)) {
                    errors.add("Tutor tidak tersedia di jam pengganti. Ubah jam atau pilih tutor lain.")
                }
                if (murid != null && murid.jenjangId != null) {
                    val kompeten = dao.getKompetensiByTutor(effectiveTutorId).any {
                        it.mapelId == jadwal.mapelId && it.jenjangId == murid.jenjangId
                    }
                    if (!kompeten) errors.add("Tutor belum mengajar mapel dan jenjang murid ini.")
                }
            }
            val bentrokTutor = allJadwal.any { other ->
                other.id != jadwal.id && other.deletedAt == null && other.status == "Aktif" && other.hari == pDow &&
                    other.tutorId == effectiveTutorId && ScheduleLogic.overlaps(pMulai, pSelesai, other.jamMulai, other.jamSelesai)
            }
            if (bentrokTutor) errors.add("Tutor sudah punya jadwal aktif lain di jam ini.")
            val bentrokPenggantiTutor = allExceptions.any { e ->
                if (e.penggantiTanggal != penggantiTanggal) return@any false
                val ej = jadwalById[e.jadwalId] ?: return@any false
                val eTutor = e.penggantiTutorId ?: ej.tutorId
                eTutor == effectiveTutorId && ScheduleLogic.overlaps(pMulai, pSelesai, e.penggantiJamMulai.orEmpty(), e.penggantiJamSelesai.orEmpty())
            }
            if (bentrokPenggantiTutor) errors.add("Tutor sudah punya sesi pengganti lain di jam ini.")
        }
        val bentrokMurid = allJadwal.any { other ->
            other.id != jadwal.id && other.deletedAt == null && other.status == "Aktif" && other.hari == pDow &&
                other.muridId == jadwal.muridId && ScheduleLogic.overlaps(pMulai, pSelesai, other.jamMulai, other.jamSelesai)
        }
        if (bentrokMurid) errors.add("Murid sudah punya jadwal aktif lain di jam ini.")
        val bentrokPenggantiMurid = allExceptions.any { e ->
            if (e.penggantiTanggal != penggantiTanggal) return@any false
            val ej = jadwalById[e.jadwalId] ?: return@any false
            ej.muridId == jadwal.muridId && ScheduleLogic.overlaps(pMulai, pSelesai, e.penggantiJamMulai.orEmpty(), e.penggantiJamSelesai.orEmpty())
        }
        if (bentrokPenggantiMurid) errors.add("Murid sudah punya sesi pengganti lain di jam ini.")
        return errors
    }

    suspend fun savePengecualian(
        id: String?, jadwalId: String, tanggal: String, jenis: String,
        penggantiTanggal: String? = null, penggantiJamMulai: String? = null, penggantiJamSelesai: String? = null,
        penggantiTutorId: String? = null, penggantiTarif: Int? = null, penggantiHonor: Int? = null,
        penggantiLokasi: String? = null, catatan: String = ""
    ): RepoResult<String> {
        return try {
            val outcome = db.withTransaction {
                val jadwal = dao.getJadwalById(jadwalId)
                    ?: return@withTransaction RepoResult.Err("Jadwal tidak ditemukan.")
                if (jadwal.deletedAt != null) return@withTransaction RepoResult.Err("Jadwal sudah dihapus.")
                val existing = if (id != null) {
                    dao.getPengecualianById(id) ?: return@withTransaction RepoResult.Err("Pengaturan sesi tidak ditemukan.")
                } else null
                if (existing == null && jadwal.status != "Aktif") {
                    return@withTransaction RepoResult.Err("Jadwal ini nonaktif. Aktifkan jadwal dulu untuk mengatur libur, batal, atau pindah.")
                }
                if (existing != null) {
                    if (existing.jadwalId != jadwalId) return@withTransaction RepoResult.Err("Pengaturan sesi ini bukan milik jadwal yang dibuka.")
                    val lock = pengecualianLockMessage(jadwalId, existing.id, existing.tanggal)
                    if (lock != null) return@withTransaction RepoResult.Err(lock)
                }
                val pTgl = if (jenis == PengecualianLogic.PINDAH) penggantiTanggal?.trim()?.ifBlank { null } else null
                val pMulai = if (jenis == PengecualianLogic.PINDAH) penggantiJamMulai?.trim()?.ifBlank { null } else null
                val pSelesai = if (jenis == PengecualianLogic.PINDAH) penggantiJamSelesai?.trim()?.ifBlank { null } else null
                val pTutor = if (jenis == PengecualianLogic.PINDAH) penggantiTutorId?.trim()?.ifBlank { null } else null
                val pTarif = if (jenis == PengecualianLogic.PINDAH) penggantiTarif else null
                val pHonor = if (jenis == PengecualianLogic.PINDAH) penggantiHonor else null
                val pLokasi = if (jenis == PengecualianLogic.PINDAH) penggantiLokasi?.trim()?.ifBlank { null } else null
                val errors = validatePengecualian(
                    id, jadwal, tanggal, jenis, pTgl, pMulai, pSelesai, pTutor, pTarif, pHonor, pLokasi
                )
                if (errors.isNotEmpty()) return@withTransaction RepoResult.Err(errors.first())
                if (existing == null) {
                    val newId = nextId("PNC")
                    dao.insertPengecualian(
                        PengecualianSesi(
                            id = newId, jadwalId = jadwalId, tanggal = tanggal, jenis = jenis,
                            penggantiTanggal = pTgl, penggantiJamMulai = pMulai, penggantiJamSelesai = pSelesai,
                            penggantiTutorId = pTutor, penggantiTarif = pTarif, penggantiHonor = pHonor,
                            penggantiLokasi = pLokasi, catatan = catatan.trim(), riwayatPerubahan = "", createdAt = nowIso()
                        )
                    )
                    RepoResult.Ok(newId)
                } else {
                    val updated = existing.copy(
                        tanggal = tanggal, jenis = jenis,
                        penggantiTanggal = pTgl, penggantiJamMulai = pMulai, penggantiJamSelesai = pSelesai,
                        penggantiTutorId = pTutor, penggantiTarif = pTarif, penggantiHonor = pHonor,
                        penggantiLokasi = pLokasi, catatan = catatan.trim()
                    )
                    val changed = existing.jenis == PengecualianLogic.PINDAH && jenis == PengecualianLogic.PINDAH &&
                        (existing.penggantiTanggal != pTgl || existing.penggantiJamMulai != pMulai ||
                            existing.penggantiJamSelesai != pSelesai || existing.penggantiTutorId != pTutor)
                    val riwayat = if (changed) {
                        val stamp = java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm").format(now)
                        PengecualianLogic.appendRiwayat(
                            existing.riwayatPerubahan,
                            "$stamp: ${PengecualianLogic.describePengganti(existing)} -> ${PengecualianLogic.describePengganti(updated)}"
                        )
                    } else existing.riwayatPerubahan
                    dao.updatePengecualian(updated.copy(riwayatPerubahan = riwayat))
                    RepoResult.Ok(existing.id)
                }
            }
            if (outcome is RepoResult.Ok) reconcileJadwal(jadwalId)
            outcome
        } catch (e: Exception) {
            RepoResult.Err("Pengaturan sesi belum tersimpan. Coba lagi. Jika masih gagal, tutup lalu buka ulang aplikasi.")
        }
    }

    suspend fun savePengecualianBatch(
        jadwalIds: List<String>, tanggalMulai: String, tanggalSelesai: String, catatan: String
    ): RepoResult<BatchLiburResult> {
        val mulai = PengecualianLogic.parseDate(tanggalMulai) ?: return RepoResult.Err("Tanggal mulai tidak valid.")
        val selesai = PengecualianLogic.parseDate(tanggalSelesai) ?: return RepoResult.Err("Tanggal selesai tidak valid.")
        if (selesai.isBefore(mulai)) return RepoResult.Err("Tanggal selesai harus sama atau setelah tanggal mulai.")
        if (java.time.temporal.ChronoUnit.DAYS.between(mulai, selesai) + 1 > PengecualianLogic.MAX_BATCH_DAYS) {
            return RepoResult.Err("Rentang tanggal maksimal 90 hari.")
        }
        val targets = jadwalIds.distinct()
        if (targets.isEmpty()) return RepoResult.Err("Pilih minimal satu jadwal.")
        return try {
            val outcome = db.withTransaction {
                var dibuat = 0
                var dilewati = 0
                val affected = mutableSetOf<String>()
                val cleanCatatan = catatan.trim()
                val createdAt = nowIso()
                for (jid in targets) {
                    val j = dao.getJadwalById(jid) ?: continue
                    if (j.deletedAt != null || j.status != "Aktif") continue
                    for (d in PengecualianLogic.occurrenceDatesInRange(j, mulai, selesai)) {
                        val iso = d.toString()
                        val hasPresensi = dao.countPresensiByJadwalTanggal(jid, iso) > 0
                        val hasAbsen = dao.countKetidakhadiranByJadwalTanggalSesi(jid, iso, PengecualianLogic.KEY_REGULER) > 0
                        val hasException = dao.countPengecualianByJadwalTanggal(jid, iso) > 0
                        if (hasPresensi || hasAbsen || hasException) {
                            dilewati++
                            continue
                        }
                        val newId = nextId("PNC")
                        dao.insertPengecualian(
                            PengecualianSesi(
                                id = newId, jadwalId = jid, tanggal = iso, jenis = PengecualianLogic.LIBUR,
                                catatan = cleanCatatan, riwayatPerubahan = "", createdAt = createdAt
                            )
                        )
                        dibuat++
                        affected.add(jid)
                    }
                }
                if (dibuat == 0) {
                    RepoResult.Err("Tidak ada pertemuan yang bisa diliburkan di rentang dan jadwal yang dipilih. Semua tanggal mungkin sudah punya catatan kehadiran atau pengaturan sesi.")
                } else {
                    RepoResult.Ok(BatchLiburResult(dibuat, dilewati, affected.size))
                }
            }
            if (outcome is RepoResult.Ok) {
                for (jid in targets) reconcileJadwal(jid)
            }
            outcome
        } catch (e: Exception) {
            RepoResult.Err("Libur beberapa tanggal belum tersimpan. Coba lagi. Jika masih gagal, tutup lalu buka ulang aplikasi.")
        }
    }

    suspend fun deletePengecualian(id: String): RepoResult<Unit> {
        val existing = dao.getPengecualianById(id) ?: return RepoResult.Err("Pengaturan sesi tidak ditemukan.")
        return try {
            val outcome = db.withTransaction {
                val lock = pengecualianLockMessage(existing.jadwalId, existing.id, existing.tanggal)
                if (lock != null) return@withTransaction RepoResult.Err(lock)
                dao.deletePengecualian(id)
                RepoResult.Ok(Unit)
            }
            if (outcome is RepoResult.Ok) reconcileJadwal(existing.jadwalId)
            outcome
        } catch (e: Exception) {
            RepoResult.Err("Pengaturan sesi belum terhapus. Coba lagi. Jika masih gagal, tutup lalu buka ulang aplikasi.")
        }
    }

    // ---------- Kehadiran Terpadu (GAP-06) ----------
    suspend fun saveKehadiran(
        jadwalId: String,
        tanggal: String,
        sesiKey: String = PengecualianLogic.KEY_REGULER,
        status: String,
        jamMulaiAktual: String = "",
        jamSelesaiAktual: String = "",
        catatan: String = "",
        presensiId: String? = null,
        ketidakhadiranId: String? = null
    ): RepoResult<String> {
        if (!AttendanceLogic.validPilihanStatus(status)) {
            return RepoResult.Err("Pilih status kehadiran: Hadir, Izin, Sakit, atau Alpa.")
        }
        val targetHadir = AttendanceLogic.isHadir(status)
        if (targetHadir && (jamMulaiAktual.isBlank() || jamSelesaiAktual.isBlank() || !ScheduleLogic.validTimeRange(jamMulaiAktual, jamSelesaiAktual))) {
            return RepoResult.Err("Jam selesai harus setelah jam mulai.")
        }
        return try {
            db.withTransaction {
                val jadwal = dao.getJadwalById(jadwalId)
                    ?: return@withTransaction RepoResult.Err("Jadwal tidak ditemukan.")
                if (jadwal.deletedAt != null) return@withTransaction RepoResult.Err("Jadwal sudah dihapus.")

                val existingPresensi = dao.getPresensiSesi(jadwalId, tanggal, sesiKey)
                val existingAbsen = dao.getKetidakhadiranSesi(jadwalId, tanggal, sesiKey)
                if (presensiId != null && existingPresensi?.id != presensiId) {
                    return@withTransaction RepoResult.Err("Presensi tidak ditemukan.")
                }
                if (ketidakhadiranId != null && existingAbsen?.id != ketidakhadiranId) {
                    return@withTransaction RepoResult.Err("Catatan kehadiran tidak ditemukan.")
                }
                if (existingPresensi != null && existingAbsen != null) {
                    return@withTransaction RepoResult.Err("Data kehadiran untuk sesi ini ganda. Hapus salah satu catatan dulu.")
                }

                val isNew = existingPresensi == null && existingAbsen == null
                val pengganti: PengecualianSesi? = if (sesiKey != PengecualianLogic.KEY_REGULER) {
                    val e = dao.getPengecualianById(sesiKey)
                    if (e == null || e.jadwalId != jadwalId || e.jenis != PengecualianLogic.PINDAH || e.penggantiTanggal != tanggal) {
                        return@withTransaction RepoResult.Err("Sesi pengganti tidak ditemukan untuk tanggal tersebut.")
                    }
                    e
                } else null

                if (isNew) {
                    if (jadwal.status != "Aktif") {
                        return@withTransaction RepoResult.Err("Jadwal nonaktif tidak bisa diisi kehadiran baru.")
                    }
                    val date = PengecualianLogic.parseDate(tanggal)
                        ?: return@withTransaction RepoResult.Err("Tanggal sesi tidak valid.")
                    val exceptionAt = dao.getPengecualianByJadwalTanggal(jadwalId, tanggal)
                    if (pengganti == null && exceptionAt != null) {
                        return@withTransaction RepoResult.Err("Tanggal ini sudah ditandai ${exceptionAt.jenis}. Hapus pengaturan sesi dulu bila ingin mengisi kehadiran.")
                    }
                    val endTime = if (pengganti != null) {
                        Formats.parseTime(PengecualianLogic.penggantiJamSelesai(jadwal, pengganti))
                            ?: return@withTransaction RepoResult.Err("Jam selesai pengganti tidak valid.")
                    } else {
                        if (date.dayOfWeek.value != jadwal.hari) {
                            return@withTransaction RepoResult.Err("Tanggal sesi harus sesuai hari jadwal.")
                        }
                        Formats.parseTime(jadwal.jamSelesai)
                            ?: return@withTransaction RepoResult.Err("Jam selesai jadwal tidak valid.")
                    }
                    val endDateTime = LocalDateTime.of(date, endTime)
                    if (endDateTime.isAfter(now)) {
                        return@withTransaction RepoResult.Err("Kehadiran hanya dapat diisi setelah sesi berakhir.")
                    }
                    val createdAt = Formats.parseIsoDateTime(jadwal.createdAt)
                    if (createdAt != null && endDateTime.isBefore(createdAt)) {
                        return@withTransaction RepoResult.Err("Kehadiran tidak dapat diisi untuk sesi sebelum jadwal dibuat.")
                    }
                }

                if (existingPresensi != null) {
                    if (dao.countPresensiInTagihan(existingPresensi.id) > 0 || dao.countPresensiInHonor(existingPresensi.id) > 0) {
                        return@withTransaction RepoResult.Err("Presensi ini sudah dipakai di tagihan atau pembayaran honor, jadi tidak bisa diubah atau dihapus.")
                    }
                }

                if (targetHadir) {
                    if (existingPresensi != null) {
                        dao.updatePresensi(
                            existingPresensi.copy(
                                jamMulaiAktual = jamMulaiAktual.trim(),
                                jamSelesaiAktual = jamSelesaiAktual.trim(),
                                catatan = catatan.trim()
                            )
                        )
                        RepoResult.Ok(existingPresensi.id)
                    } else {
                        val tutorId = if (pengganti != null) PengecualianLogic.effectivePenggantiTutor(jadwal, pengganti) else jadwal.tutorId
                        val tarif = if (pengganti != null) PengecualianLogic.effectivePenggantiTarif(jadwal, pengganti) else jadwal.tarifMurid
                        val honor = if (pengganti != null) PengecualianLogic.effectivePenggantiHonor(jadwal, pengganti) else jadwal.honorTutor
                        if (existingAbsen != null) {
                            dao.deleteKetidakhadiran(existingAbsen.id)
                        }
                        val newId = nextId("PRE")
                        dao.insertPresensi(
                            Presensi(
                                id = newId, jadwalId = jadwalId, tanggal = tanggal,
                                muridId = jadwal.muridId, mapelId = jadwal.mapelId, tutorId = tutorId,
                                tarifMurid = tarif, honorTutor = honor,
                                jamMulaiAktual = jamMulaiAktual.trim(), jamSelesaiAktual = jamSelesaiAktual.trim(),
                                catatan = catatan.trim(), createdAt = nowIso(), sesiKey = sesiKey
                            )
                        )
                        RepoResult.Ok(newId)
                    }
                } else {
                    if (existingAbsen != null) {
                        dao.updateKetidakhadiran(existingAbsen.copy(status = status, catatan = catatan.trim()))
                        RepoResult.Ok(existingAbsen.id)
                    } else {
                        if (existingPresensi != null) {
                            dao.deletePresensi(existingPresensi.id)
                        }
                        val newId = nextId("KHD")
                        dao.insertKetidakhadiran(
                            Ketidakhadiran(
                                id = newId, jadwalId = jadwalId, tanggal = tanggal, muridId = jadwal.muridId,
                                status = status, catatan = catatan.trim(), createdAt = nowIso(), sesiKey = sesiKey
                            )
                        )
                        RepoResult.Ok(newId)
                    }
                }
            }
        } catch (e: Exception) {
            RepoResult.Err("Kehadiran belum tersimpan. Coba lagi. Jika masih gagal, tutup lalu buka ulang aplikasi.")
        }
    }

    // ---------- Presensi ----------
    suspend fun savePresensi(
        presensiId: String?, jadwalId: String, tanggal: String,
        jamMulaiAktual: String, jamSelesaiAktual: String, catatan: String,
        sesiKey: String = PengecualianLogic.KEY_REGULER
    ): RepoResult<String> {
        if (jamMulaiAktual.isNotBlank() && jamSelesaiAktual.isNotBlank() &&
            !ScheduleLogic.validTimeRange(jamMulaiAktual, jamSelesaiAktual)
        ) return RepoResult.Err("Jam selesai harus setelah jam mulai.")
        return try {
            db.withTransaction {
                val jadwal = dao.getJadwalById(jadwalId)
                    ?: return@withTransaction RepoResult.Err("Jadwal tidak ditemukan.")
                if (jadwal.deletedAt != null) return@withTransaction RepoResult.Err("Jadwal sudah dihapus.")
                if (presensiId == null) {
                    if (jadwal.status != "Aktif") {
                        return@withTransaction RepoResult.Err("Jadwal nonaktif tidak bisa diisi kehadiran baru.")
                    }
                    val date = PengecualianLogic.parseDate(tanggal)
                        ?: return@withTransaction RepoResult.Err("Tanggal sesi tidak valid.")
                    val exceptionAt = dao.getPengecualianByJadwalTanggal(jadwalId, tanggal)
                    val pengganti: PengecualianSesi? = if (sesiKey != PengecualianLogic.KEY_REGULER) {
                        val e = dao.getPengecualianById(sesiKey)
                        if (e == null || e.jadwalId != jadwalId || e.jenis != PengecualianLogic.PINDAH || e.penggantiTanggal != tanggal) {
                            return@withTransaction RepoResult.Err("Sesi pengganti tidak ditemukan untuk tanggal tersebut.")
                        }
                        e
                    } else null
                    if (pengganti == null && exceptionAt != null) {
                        return@withTransaction RepoResult.Err("Tanggal ini sudah ditandai ${exceptionAt.jenis}. Hapus pengaturan sesi dulu bila ingin mengisi kehadiran.")
                    }
                    val end: LocalTime
                    val tutorId: String?
                    val tarif: Int
                    val honor: Int
                    if (pengganti != null) {
                        end = Formats.parseTime(PengecualianLogic.penggantiJamSelesai(jadwal, pengganti))
                            ?: return@withTransaction RepoResult.Err("Jam selesai pengganti tidak valid.")
                        tutorId = PengecualianLogic.effectivePenggantiTutor(jadwal, pengganti)
                        tarif = PengecualianLogic.effectivePenggantiTarif(jadwal, pengganti)
                        honor = PengecualianLogic.effectivePenggantiHonor(jadwal, pengganti)
                    } else {
                        if (date.dayOfWeek.value != jadwal.hari) {
                            return@withTransaction RepoResult.Err("Tanggal sesi harus sesuai hari jadwal.")
                        }
                        end = Formats.parseTime(jadwal.jamSelesai)
                            ?: return@withTransaction RepoResult.Err("Jam selesai harus setelah jam mulai.")
                        tutorId = jadwal.tutorId
                        tarif = jadwal.tarifMurid
                        honor = jadwal.honorTutor
                    }
                    val endDateTime = LocalDateTime.of(date, end)
                    if (endDateTime.isAfter(now)) {
                        return@withTransaction RepoResult.Err("Presensi hanya dapat diisi setelah sesi berakhir.")
                    }
                    val createdAt = Formats.parseIsoDateTime(jadwal.createdAt)
                    if (createdAt != null && endDateTime.isBefore(createdAt)) {
                        return@withTransaction RepoResult.Err("Presensi tidak dapat diisi untuk sesi sebelum jadwal dibuat.")
                    }
                    if (dao.countPresensiByJadwalTanggalSesi(jadwalId, tanggal, sesiKey) > 0) {
                        return@withTransaction RepoResult.Err("Presensi untuk jadwal dan tanggal tersebut sudah ada.")
                    }
                    val absenSesi = dao.getKetidakhadiranSesi(jadwalId, tanggal, sesiKey)
                    if (absenSesi != null) {
                        return@withTransaction RepoResult.Err("Sesi ini sudah dicatat ${absenSesi.status}. Hapus catatan kehadiran dulu bila ingin mengisi kehadiran Hadir.")
                    }
                    val id = nextId("PRE")
                    dao.insertPresensi(
                        Presensi(
                            id = id, jadwalId = jadwalId, tanggal = tanggal,
                            muridId = jadwal.muridId, mapelId = jadwal.mapelId, tutorId = tutorId,
                            tarifMurid = tarif, honorTutor = honor,
                            jamMulaiAktual = jamMulaiAktual, jamSelesaiAktual = jamSelesaiAktual,
                            catatan = catatan.trim(), createdAt = nowIso(), sesiKey = sesiKey
                        )
                    )
                    RepoResult.Ok(id)
                } else {
                    val existing = dao.getPresensiById(presensiId)
                        ?: return@withTransaction RepoResult.Err("Presensi tidak ditemukan.")
                    if (dao.countPresensiInTagihan(presensiId) > 0 || dao.countPresensiInHonor(presensiId) > 0) {
                        return@withTransaction RepoResult.Err("Presensi ini sudah dipakai di tagihan atau pembayaran honor, jadi tidak bisa diubah atau dihapus.")
                    }
                    dao.updatePresensi(
                        existing.copy(
                            jamMulaiAktual = jamMulaiAktual, jamSelesaiAktual = jamSelesaiAktual, catatan = catatan.trim()
                        )
                    )
                    RepoResult.Ok(presensiId)
                }
            }
        } catch (e: Exception) {
            RepoResult.Err("Data presensi belum tersimpan. Coba lagi. Jika masih gagal, tutup lalu buka ulang aplikasi.")
        }
    }

    suspend fun deletePresensi(presensiId: String): RepoResult<Unit> {
        return try {
            db.withTransaction {
                val existing = dao.getPresensiById(presensiId)
                    ?: return@withTransaction RepoResult.Err("Presensi tidak ditemukan.")
                if (dao.countPresensiInTagihan(presensiId) > 0 || dao.countPresensiInHonor(presensiId) > 0) {
                    return@withTransaction RepoResult.Err("Presensi ini sudah dipakai di tagihan atau pembayaran honor, jadi tidak bisa diubah atau dihapus.")
                }
                dao.deletePresensi(presensiId)
                RepoResult.Ok(Unit)
            }
        } catch (e: Exception) {
            RepoResult.Err("Data presensi belum dihapus. Coba lagi. Jika masih gagal, tutup lalu buka ulang aplikasi.")
        }
    }

    suspend fun isPresensiLocked(presensiId: String): Boolean =
        dao.countPresensiInTagihan(presensiId) > 0 || dao.countPresensiInHonor(presensiId) > 0

    // ---------- Ketidakhadiran (GAP-06) ----------
    suspend fun saveKetidakhadiran(
        id: String?, jadwalId: String, tanggal: String, status: String, catatan: String,
        sesiKey: String = PengecualianLogic.KEY_REGULER
    ): RepoResult<String> {
        if (!AttendanceLogic.validStatus(status)) return RepoResult.Err("Pilih status kehadiran: Hadir, Izin, Sakit, atau Alpa.")
        return try {
            db.withTransaction {
                val jadwal = dao.getJadwalById(jadwalId)
                    ?: return@withTransaction RepoResult.Err("Jadwal tidak ditemukan.")
                if (jadwal.deletedAt != null) return@withTransaction RepoResult.Err("Jadwal sudah dihapus.")
                if (id != null) {
                    val existing = dao.getKetidakhadiranById(id)
                        ?: return@withTransaction RepoResult.Err("Catatan kehadiran tidak ditemukan.")
                    if (existing.jadwalId != jadwalId) return@withTransaction RepoResult.Err("Catatan kehadiran ini bukan milik jadwal yang dibuka.")
                    dao.updateKetidakhadiran(existing.copy(status = status, catatan = catatan.trim()))
                    return@withTransaction RepoResult.Ok(existing.id)
                }
                if (jadwal.status != "Aktif") {
                    return@withTransaction RepoResult.Err("Jadwal nonaktif tidak bisa diisi kehadiran baru.")
                }
                val date = PengecualianLogic.parseDate(tanggal)
                    ?: return@withTransaction RepoResult.Err("Tanggal sesi tidak valid.")
                val exceptionAt = dao.getPengecualianByJadwalTanggal(jadwalId, tanggal)
                val pengganti: PengecualianSesi? = if (sesiKey != PengecualianLogic.KEY_REGULER) {
                    val e = dao.getPengecualianById(sesiKey)
                    if (e == null || e.jadwalId != jadwalId || e.jenis != PengecualianLogic.PINDAH || e.penggantiTanggal != tanggal) {
                        return@withTransaction RepoResult.Err("Sesi pengganti tidak ditemukan untuk tanggal tersebut.")
                    }
                    e
                } else null
                if (pengganti == null && exceptionAt != null) {
                    return@withTransaction RepoResult.Err("Tanggal ini sudah ditandai ${exceptionAt.jenis}. Hapus pengaturan sesi dulu bila ingin mengisi kehadiran.")
                }
                val endTime: LocalTime
                if (pengganti != null) {
                    endTime = Formats.parseTime(PengecualianLogic.penggantiJamSelesai(jadwal, pengganti))
                        ?: return@withTransaction RepoResult.Err("Jam selesai pengganti tidak valid.")
                } else {
                    if (date.dayOfWeek.value != jadwal.hari) {
                        return@withTransaction RepoResult.Err("Tanggal sesi harus jatuh pada hari jadwal.")
                    }
                    endTime = Formats.parseTime(jadwal.jamSelesai)
                        ?: return@withTransaction RepoResult.Err("Jam selesai jadwal tidak valid.")
                }
                val endDateTime = LocalDateTime.of(date, endTime)
                if (endDateTime.isAfter(now)) {
                    return@withTransaction RepoResult.Err("Kehadiran hanya dapat diisi setelah sesi berakhir.")
                }
                val createdAt = Formats.parseIsoDateTime(jadwal.createdAt)
                if (createdAt != null && endDateTime.isBefore(createdAt)) {
                    return@withTransaction RepoResult.Err("Kehadiran tidak dapat diisi untuk sesi sebelum jadwal dibuat.")
                }
                if (dao.countPresensiByJadwalTanggalSesi(jadwalId, tanggal, sesiKey) > 0) {
                    return@withTransaction RepoResult.Err("Sesi ini sudah dicatat Hadir. Hapus catatan Hadir dulu bila ingin mengubah status kehadiran.")
                }
                val duplicate = dao.getKetidakhadiranSesi(jadwalId, tanggal, sesiKey)
                if (duplicate != null) {
                    return@withTransaction RepoResult.Err("Sesi ini sudah dicatat ${duplicate.status}.")
                }
                val newId = nextId("KHD")
                dao.insertKetidakhadiran(
                    Ketidakhadiran(
                        id = newId, jadwalId = jadwalId, tanggal = tanggal, muridId = jadwal.muridId,
                        status = status, catatan = catatan.trim(), createdAt = nowIso(), sesiKey = sesiKey
                    )
                )
                RepoResult.Ok(newId)
            }
        } catch (e: Exception) {
            RepoResult.Err("Kehadiran belum tersimpan. Coba lagi. Jika masih gagal, tutup lalu buka ulang aplikasi.")
        }
    }

    suspend fun deleteKetidakhadiran(id: String): RepoResult<Unit> {
        return try {
            db.withTransaction {
                dao.getKetidakhadiranById(id)
                    ?: return@withTransaction RepoResult.Err("Catatan kehadiran tidak ditemukan.")
                dao.deleteKetidakhadiran(id)
                RepoResult.Ok(Unit)
            }
        } catch (e: Exception) {
            RepoResult.Err("Catatan kehadiran belum terhapus. Coba lagi. Jika masih gagal, tutup lalu buka ulang aplikasi.")
        }
    }

    // ---------- Tagihan ----------
    suspend fun createTagihan(muridId: String, presensiIds: List<String>, catatan: String): RepoResult<Tagihan> {
        if (muridId.isBlank()) return RepoResult.Err("Pilih murid terlebih dahulu.")
        if (presensiIds.isEmpty()) return RepoResult.Err("Pilih minimal satu sesi.")
        return try {
            db.withTransaction {
                val murid = dao.getMurid(muridId)
                    ?: return@withTransaction RepoResult.Err("Murid tidak ditemukan.")
                val uniqueIds = presensiIds.distinct()
                val presensiList = uniqueIds.map { id ->
                    dao.getPresensiById(id) ?: return@withTransaction RepoResult.Err("Presensi tidak ditemukan.")
                }
                if (presensiList.any { it.muridId != muridId }) {
                    return@withTransaction RepoResult.Err("Tagihan hanya boleh berisi sesi milik satu murid.")
                }
                if (presensiList.any { dao.countPresensiInTagihan(it.id) > 0 }) {
                    return@withTransaction RepoResult.Err("Satu sesi hanya boleh masuk ke satu tagihan.")
                }
                val periode = Billing.periodeTagihan(presensiList.map { it.tanggal })
                    ?: return@withTransaction RepoResult.Err("Tanggal sesi tidak valid.")
                val subtotal = Billing.totalTagihanDariPresensi(presensiList.map { it.tarifMurid })
                val year = LocalDate.now().year
                val nomor = nextInvoiceNumber(year)
                val tagihan = Tagihan(
                    id = nomor, nomor = nomor, muridId = muridId,
                    periodeMulai = periode.first, periodeAkhir = periode.second,
                    subtotal = subtotal, total = subtotal, catatan = catatan.trim(), createdAt = nowIso()
                )
                dao.insertTagihan(tagihan)
                for (p in presensiList) {
                    dao.insertDetailTagihan(
                        DetailTagihan(
                            id = nextId("DTG"), tagihanId = tagihan.id, presensiId = p.id,
                            nilaiPertemuan = p.tarifMurid, subtotal = p.tarifMurid
                        )
                    )
                }
                RepoResult.Ok(tagihan)
            }
        } catch (e: Exception) {
            RepoResult.Err("Tagihan belum tersimpan. Coba lagi. Jika masih gagal, tutup lalu buka ulang aplikasi.")
        }
    }

    suspend fun addPembayaranTagihan(
        tagihanId: String, nominal: Int, tanggal: String, catatan: String
    ): RepoResult<PembayaranTagihan> {
        if (nominal == 0) return RepoResult.Err("Nominal pembayaran tidak boleh 0.")
        if (tanggal.isBlank()) return RepoResult.Err("Tanggal pembayaran wajib diisi.")
        return try {
            db.withTransaction {
                val tagihan = dao.getTagihanById(tagihanId)
                    ?: return@withTransaction RepoResult.Err("Tagihan tidak ditemukan.")
                val id = nextId("PAY")
                val item = PembayaranTagihan(id = id, tagihanId = tagihan.id, tanggal = tanggal, nominal = nominal, catatan = catatan.trim())
                dao.insertPembayaranTagihan(item)
                RepoResult.Ok(item)
            }
        } catch (e: Exception) {
            RepoResult.Err("Pembayaran belum tersimpan. Coba lagi. Jika masih gagal, tutup lalu buka ulang aplikasi.")
        }
    }

    // ---------- Honor ----------
    suspend fun addPembayaranHonor(
        tutorId: String, presensiIds: List<String>, nominal: Int, tanggal: String
    ): RepoResult<PembayaranHonor> {
        if (tutorId.isBlank()) return RepoResult.Err("Pilih tutor terlebih dahulu.")
        if (presensiIds.isEmpty()) return RepoResult.Err("Pilih minimal satu sesi.")
        if (nominal < 0) return RepoResult.Err("Nominal pembayaran honor tidak boleh negatif.")
        if (tanggal.isBlank()) return RepoResult.Err("Tanggal bayar wajib diisi.")
        return try {
            db.withTransaction {
                val tutor = dao.getTutor(tutorId)
                    ?: return@withTransaction RepoResult.Err("Tutor tidak ditemukan.")
                val uniqueIds = presensiIds.distinct()
                val presensiList = uniqueIds.map { id ->
                    dao.getPresensiById(id) ?: return@withTransaction RepoResult.Err("Presensi tidak ditemukan.")
                }
                if (presensiList.any { it.tutorId != tutorId }) {
                    return@withTransaction RepoResult.Err("Sesi dari tutor berbeda tidak bisa dibayar sekaligus. Pilih sesi satu tutor saja.")
                }
                if (presensiList.any { dao.countPresensiInHonor(it.id) > 0 }) {
                    return@withTransaction RepoResult.Err("Satu sesi hanya boleh dibayar satu kali.")
                }
                val id = nextId("HON")
                val ph = PembayaranHonor(id = id, tutorId = tutorId, tanggal = tanggal, total = nominal)
                dao.insertPembayaranHonor(ph)
                for (p in presensiList) {
                    dao.insertDetailPembayaranHonor(
                        DetailPembayaranHonor(id = nextId("DHO"), pembayaranHonorId = id, presensiId = p.id, honor = p.honorTutor)
                    )
                }
                RepoResult.Ok(ph)
            }
        } catch (e: Exception) {
            RepoResult.Err("Pembayaran honor belum tersimpan. Coba lagi. Jika masih gagal, tutup lalu buka ulang aplikasi.")
        }
    }

    suspend fun addKoreksiHonor(
        pembayaranHonorId: String, nominal: Int, tanggal: String, catatan: String
    ): RepoResult<PembayaranHonorKoreksi> {
        if (nominal == 0) return RepoResult.Err("Nominal koreksi tidak boleh 0.")
        if (tanggal.isBlank()) return RepoResult.Err("Tanggal koreksi wajib diisi.")
        return try {
            db.withTransaction {
                val ph = dao.getPembayaranHonorById(pembayaranHonorId)
                    ?: return@withTransaction RepoResult.Err("Pembayaran honor tidak ditemukan.")
                val item = PembayaranHonorKoreksi(
                    id = nextId("KOR"), pembayaranHonorId = ph.id, tanggal = tanggal,
                    nominal = nominal, catatan = catatan.trim(), createdAt = nowIso()
                )
                dao.insertKoreksiHonor(item)
                RepoResult.Ok(item)
            }
        } catch (e: Exception) {
            RepoResult.Err("Koreksi honor belum tersimpan. Coba lagi. Jika masih gagal, tutup lalu buka ulang aplikasi.")
        }
    }

    // ---------- Reset Data ----------
    suspend fun isDatabaseEmpty(): Boolean {
        return dao.countMurid() == 0 && dao.countTutor() == 0 && dao.getMapel().isEmpty() &&
            dao.countJadwalAny() == 0 && dao.countPresensi() == 0 && dao.countTagihan() == 0
    }

    suspend fun hasAnyData(): Boolean = !isDatabaseEmpty()

    suspend fun resetAll() {
        db.withTransaction {
            dao.deletePembayaranByTagihanAll()
            dao.deleteAllDetailTagihan()
            dao.deleteAllPembayaranTagihan()
            dao.deleteAllDetailHonor()
            dao.deleteAllKoreksiHonor()
            dao.deleteAllPembayaranHonor()
            dao.deleteAllTagihan()
            dao.deleteAllPresensi()
            dao.deleteAllKetidakhadiran()
            dao.deleteAllPengecualian()
            dao.deleteAllJadwal()
            dao.deleteAllKompetensi()
            dao.deleteAllKetersediaan()
            dao.deleteAllMapel()
            dao.deleteAllMurid()
            dao.deleteAllTutor()
            dao.clearJenjang()
            dao.clearKelas()
            dao.clearSettings()
        }
        reminderGateway?.cancelAll()
        seedMutex.withLock {
            dao.insertJenjang(listOf(Jenjang(1, "SD"), Jenjang(2, "SMP"), Jenjang(3, "SMA")))
            dao.insertKelas(DEFAULT_KELAS.mapIndexed { index, nama -> Kelas(index + 1, nama) })
            for (t in WaTemplates.all) dao.putSetting(Pengaturan(t.key, t.default))
            dao.putSetting(Pengaturan(KEY_LAST_BACKUP, ""))
        }
    }

    // ---------- Storage preflight ----------
    fun hasEnoughStorage(requiredBytes: Long): Boolean {
        val required = maxOf(requiredBytes, MIN_FREE_BYTES)
        return try {
            val dir = context.filesDir ?: context.cacheDir
            dir.usableSpace >= required
        } catch (e: Exception) {
            true
        }
    }

    fun dataDir(): File = context.filesDir

    companion object {
        const val KEY_LAST_BACKUP = "last_backup_at"
        val DEFAULT_KELAS: List<String> = (1..12).map { it.toString() }
        const val MIN_FREE_BYTES = 5L * 1024 * 1024
    }
}
