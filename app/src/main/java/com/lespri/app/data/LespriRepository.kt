package com.lespri.app.data

import android.content.Context
import androidx.room.withTransaction
import com.lespri.app.domain.Billing
import com.lespri.app.domain.Formats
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
        return try {
            db.withTransaction {
                val murid = dao.getMurid(id) ?: return@withTransaction RepoResult.Err("Murid tidak ditemukan.")
                dao.setMuridStatus(id, status)
                if (status == "Nonaktif") {
                    val jadwalList = dao.getJadwal().filter { it.muridId == id }
                    dao.deactivateJadwalByMurid(id)
                    jadwalList.forEach { reminderGateway?.cancelForJadwal(it.id) }
                }
                RepoResult.Ok(Unit)
            }
        } catch (e: Exception) {
            RepoResult.Err("Status murid belum tersimpan. Coba lagi. Jika masih gagal, tutup lalu buka ulang aplikasi.")
        }
    }

    suspend fun deleteMurid(id: String): RepoResult<String> {
        val hasRelation = dao.countJadwalAnyByMurid(id) > 0 || dao.countPresensiByMuridId(id) > 0 ||
            dao.countTagihanAnyByMurid(id) > 0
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
            }
        } catch (e: Exception) {
            RepoResult.Err("Data murid belum dihapus. Coba lagi. Jika masih gagal, tutup lalu buka ulang aplikasi.")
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
            errors.add("Murid Nonaktif tidak dapat dibuatkan jadwal. Aktifkan murid lebih dulu.")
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
                        val saved = dao.getJadwalById(jadwalId)
                        if (saved != null && saved.status == "Aktif" && saved.tutorId != null) {
                            reminderGateway?.rescheduleForJadwal(saved)
                        }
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

    suspend fun getTutorOptionsFor(
        hari: Int, jamMulai: String, jamSelesai: String,
        mapelId: String = "", jenjangId: Int? = null, jadwalId: String? = null
    ): List<TutorOption> {
        val tutors = dao.getTutorAll()
        val slots = dao.getKetersediaanAktif().map { SlotInfo(it.tutorId, it.hari, it.jamMulai, it.jamSelesai) }
        val kompetensi = dao.getKompetensiAktif()
        val jadwalLain = dao.getJadwal().map { toJadwalInfo(it) }.filter { it.id != jadwalId && it.status == "Aktif" }
        fun rank(alasan: String): Int = when {
            alasan.isEmpty() -> 0
            alasan == "Tutor nonaktif" -> 1
            alasan.startsWith("Pilih mata pelajaran") || alasan.startsWith("Jenjang murid") || alasan.startsWith("Tidak berkompetensi") -> 2
            alasan.startsWith("Tidak tersedia") -> 3
            else -> 4
        }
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
        }.sortedWith(compareBy({ rank(it.alasan) }, { it.nama }))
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
        val jadwalLain = dao.getJadwal().map { toJadwalInfo(it) }.filter { it.id != jadwalId && it.status == "Aktif" }
        fun rank(alasan: String): Int = when {
            alasan.isEmpty() -> 0
            alasan == "Tutor nonaktif" -> 1
            alasan.startsWith("Pilih mata pelajaran") || alasan.startsWith("Jenjang murid") || alasan.startsWith("Tidak berkompetensi") -> 2
            alasan.startsWith("Tidak tersedia") -> 3
            else -> 4
        }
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
        }.sortedWith(compareBy({ rank(it.alasan) }, { it.nama }))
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
            val saved = dao.getJadwalById(id)
            if (saved != null) {
                reminderGateway?.cancelForJadwal(id)
                if (saved.status == "Aktif" && saved.tutorId != null) reminderGateway?.rescheduleForJadwal(saved)
            }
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
                        return@withTransaction RepoResult.Err("Jadwal tidak dapat diaktifkan karena murid Nonaktif. Aktifkan murid lebih dulu.")
                    }
                    dao.updateJadwal(jadwal.copy(status = "Aktif"))
                } else {
                    dao.updateJadwal(jadwal.copy(status = "Nonaktif"))
                }
                RepoResult.Ok(Unit)
            }.also {
                if (it is RepoResult.Ok) {
                    val jadwal = dao.getJadwalById(jadwalId)
                    reminderGateway?.cancelForJadwal(jadwalId)
                    if (jadwal != null && jadwal.status == "Aktif" && jadwal.tutorId != null) {
                        reminderGateway?.rescheduleForJadwal(jadwal)
                    }
                }
            }
        } catch (e: Exception) {
            RepoResult.Err("Status jadwal belum tersimpan. Coba lagi. Jika masih gagal, tutup lalu buka ulang aplikasi.")
        }
    }

    suspend fun deleteJadwal(jadwalId: String): RepoResult<String> {
        val hasPresensi = dao.countPresensiAnyByJadwal(jadwalId) > 0
        return try {
            db.withTransaction {
                if (hasPresensi) {
                    dao.softDeleteJadwal(jadwalId, nowIso())
                    RepoResult.Ok("Jadwal disimpan di riwayat karena sudah punya presensi.")
                } else {
                    dao.hardDeleteJadwal(jadwalId)
                    RepoResult.Ok("Jadwal dihapus permanen.")
                }
            }.also { reminderGateway?.cancelForJadwal(jadwalId) }
        } catch (e: Exception) {
            RepoResult.Err("Data jadwal belum dihapus. Coba lagi. Jika masih gagal, tutup lalu buka ulang aplikasi.")
        }
    }

    // ---------- Presensi ----------
    suspend fun savePresensi(
        presensiId: String?, jadwalId: String, tanggal: String,
        jamMulaiAktual: String, jamSelesaiAktual: String, catatan: String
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
                        return@withTransaction RepoResult.Err("Jadwal Nonaktif tidak dapat diisi presensi baru.")
                    }
                    // Validasi tanggal sesi: harus hari yang sama dengan pola dan sesi sudah berakhir
                    val date = try { LocalDate.parse(tanggal) } catch (e: Exception) {
                        return@withTransaction RepoResult.Err("Tanggal sesi tidak valid.")
                    }
                    if (date.dayOfWeek.value != jadwal.hari) {
                        return@withTransaction RepoResult.Err("Tanggal sesi harus sesuai hari jadwal.")
                    }
                    val end = Formats.parseTime(jadwal.jamSelesai)
                        ?: return@withTransaction RepoResult.Err("Jam selesai harus setelah jam mulai.")
                    val endDateTime = LocalDateTime.of(date, end)
                    if (endDateTime.isAfter(now)) {
                        return@withTransaction RepoResult.Err("Presensi hanya dapat diisi setelah sesi berakhir.")
                    }
                    val createdAt = Formats.parseIsoDateTime(jadwal.createdAt)
                    if (createdAt != null && endDateTime.isBefore(createdAt)) {
                        return@withTransaction RepoResult.Err("Presensi tidak dapat diisi untuk sesi sebelum jadwal dibuat.")
                    }
                    if (dao.countPresensiByJadwalTanggal(jadwalId, tanggal) > 0) {
                        return@withTransaction RepoResult.Err("Presensi untuk jadwal dan tanggal tersebut sudah ada.")
                    }
                    val id = nextId("PRE")
                    dao.insertPresensi(
                        Presensi(
                            id = id, jadwalId = jadwalId, tanggal = tanggal,
                            muridId = jadwal.muridId, mapelId = jadwal.mapelId, tutorId = jadwal.tutorId,
                            tarifMurid = jadwal.tarifMurid, honorTutor = jadwal.honorTutor,
                            jamMulaiAktual = jamMulaiAktual, jamSelesaiAktual = jamSelesaiAktual,
                            catatan = catatan.trim(), createdAt = nowIso()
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
