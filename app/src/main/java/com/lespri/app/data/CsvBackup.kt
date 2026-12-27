package com.lespri.app.data

import androidx.room.withTransaction
import com.lespri.app.BuildConfig
import com.lespri.app.domain.AttendanceLogic
import com.lespri.app.domain.CsvUtil
import com.lespri.app.domain.CutiLogic
import com.lespri.app.domain.Formats
import com.lespri.app.domain.PengecualianLogic
import com.lespri.app.domain.RepoResult
import java.io.ByteArrayOutputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream
import java.util.zip.ZipOutputStream

data class ImportPreview(
    val schemaVersion: Int,
    val appVersion: String,
    val exportedAt: String,
    val counts: Map<String, Int>,
    val softDeleted: Int,
    val issues: List<String>
)

data class ImportReport(
    val success: Boolean,
    val message: String,
    val errors: List<String> = emptyList(),
    val counts: Map<String, Int> = emptyMap()
)

class CsvBackup(db: AppDatabase) {
    private val dao: LespriDao = db.dao()
    private val database: AppDatabase = db

    companion object {
        const val FILE_MURID = "murid.csv"
        const val FILE_TUTOR = "tutor.csv"
        const val FILE_JENJANG = "jenjang.csv"
        const val FILE_KELAS = "kelas.csv"
        const val FILE_KOMPETENSI = "kompetensi_tutor.csv"
        const val FILE_KETERSEDIAAN = "ketersediaan_tutor.csv"
        const val FILE_MAPEL = "mata_pelajaran.csv"
        const val FILE_JADWAL = "jadwal.csv"
        const val FILE_PRESENSI = "presensi.csv"
        const val FILE_TAGIHAN = "tagihan.csv"
        const val FILE_DETAIL_TAGIHAN = "detail_tagihan.csv"
        const val FILE_PEMBAYARAN_TAGIHAN = "pembayaran_tagihan.csv"
        const val FILE_PEMBAYARAN_HONOR = "pembayaran_honor.csv"
        const val FILE_DETAIL_HONOR = "detail_pembayaran_honor.csv"
        const val FILE_KOREKSI_HONOR = "pembayaran_honor_koreksi.csv"
        const val FILE_PENGATURAN = "pengaturan.csv"
        const val FILE_PENGECUALIAN = "pengecualian_sesi.csv"
        const val FILE_KETIDAKHIRAN = "ketidakhadiran.csv"
        const val FILE_METADATA = "metadata.csv"

        val TABLES = listOf(
            FILE_MURID, FILE_TUTOR, FILE_JENJANG, FILE_KELAS, FILE_KOMPETENSI, FILE_KETERSEDIAAN, FILE_MAPEL, FILE_JADWAL,
            FILE_PRESENSI, FILE_TAGIHAN, FILE_DETAIL_TAGIHAN, FILE_PEMBAYARAN_TAGIHAN,
            FILE_PEMBAYARAN_HONOR, FILE_DETAIL_HONOR, FILE_KOREKSI_HONOR, FILE_PENGATURAN, FILE_PENGECUALIAN,
            FILE_KETIDAKHIRAN
        )
    }

    // ---------- Export ----------
    suspend fun exportZip(): RepoResult<ByteArray> {
        return try {
            val csvBytes = LinkedHashMap<String, String>()
            csvBytes[FILE_MURID] = buildCsv(
                listOf("id", "nama", "jenjang_id", "kelas", "alamat", "telepon", "catatan", "status", "created_at", "deleted_at", "nama_wali", "cuti_mulai", "cuti_kembali"),
                dao.getAllMuridAny().map { listOf(it.id, it.nama, it.jenjangId?.toString() ?: "", it.kelas, it.alamat, it.telepon, it.catatan, it.status, it.createdAt, it.deletedAt ?: "", it.namaWali, it.cutiMulai ?: "", it.cutiKembali ?: "") }
            )
            csvBytes[FILE_TUTOR] = buildCsv(
                listOf("id", "nama", "telepon", "catatan", "domisili", "rekening", "status", "created_at", "deleted_at"),
                dao.getAllTutorAny().map { listOf(it.id, it.nama, it.telepon, it.catatan, it.domisili, it.rekening, it.status, it.createdAt, it.deletedAt ?: "") }
            )
            csvBytes[FILE_JENJANG] = buildCsv(
                listOf("id", "nama"),
                dao.getJenjang().map { listOf(it.id.toString(), it.nama) }
            )
            csvBytes[FILE_KELAS] = buildCsv(
                listOf("id", "nama"),
                dao.getKelas().map { listOf(it.id.toString(), it.nama) }
            )
            csvBytes[FILE_KOMPETENSI] = buildCsv(
                listOf("id", "tutor_id", "mapel_id", "jenjang_id", "deleted_at"),
                dao.getAllKompetensiAny().map { listOf(it.id, it.tutorId, it.mapelId, it.jenjangId.toString(), it.deletedAt ?: "") }
            )
            csvBytes[FILE_KETERSEDIAAN] = buildCsv(
                listOf("id", "tutor_id", "hari", "jam_mulai", "jam_selesai", "deleted_at"),
                dao.getAllKetersediaanAny().map { listOf(it.id, it.tutorId, it.hari.toString(), it.jamMulai, it.jamSelesai, it.deletedAt ?: "") }
            )
            csvBytes[FILE_MAPEL] = buildCsv(
                listOf("id", "nama"),
                dao.getMapel().map { listOf(it.id, it.nama) }
            )
            csvBytes[FILE_JADWAL] = buildCsv(
                listOf("id", "tutor_id", "murid_id", "mapel_id", "hari", "jam_mulai", "jam_selesai", "tarif_murid", "honor_tutor", "lokasi", "status", "catatan", "created_at", "deleted_at", "nonaktif_karena_cuti"),
                dao.getAllJadwalAny().map { listOf(it.id, it.tutorId ?: "", it.muridId, it.mapelId, it.hari.toString(), it.jamMulai, it.jamSelesai, it.tarifMurid.toString(), it.honorTutor.toString(), it.lokasi, it.status, it.catatan, it.createdAt, it.deletedAt ?: "", if (it.nonaktifKarenaCuti) "1" else "0") }
            )
            csvBytes[FILE_PRESENSI] = buildCsv(
                listOf("id", "jadwal_id", "tanggal", "murid_id", "mapel_id", "tutor_id", "tarif_murid", "honor_tutor", "jam_mulai_aktual", "jam_selesai_aktual", "catatan", "created_at", "sesi_key"),
                dao.getPresensi().map { listOf(it.id, it.jadwalId, it.tanggal, it.muridId, it.mapelId, it.tutorId ?: "", it.tarifMurid.toString(), it.honorTutor.toString(), it.jamMulaiAktual, it.jamSelesaiAktual, it.catatan, it.createdAt, it.sesiKey) }
            )
            csvBytes[FILE_TAGIHAN] = buildCsv(
                listOf("id", "nomor", "murid_id", "periode_mulai", "periode_akhir", "subtotal", "total", "catatan", "created_at"),
                dao.getTagihan().map { listOf(it.id, it.nomor, it.muridId, it.periodeMulai, it.periodeAkhir, it.subtotal.toString(), it.total.toString(), it.catatan, it.createdAt) }
            )
            csvBytes[FILE_DETAIL_TAGIHAN] = buildCsv(
                listOf("id", "tagihan_id", "presensi_id", "nilai_pertemuan", "subtotal"),
                dao.getDetailTagihan().map { listOf(it.id, it.tagihanId, it.presensiId, it.nilaiPertemuan.toString(), it.subtotal.toString()) }
            )
            csvBytes[FILE_PEMBAYARAN_TAGIHAN] = buildCsv(
                listOf("id", "tagihan_id", "tanggal", "nominal", "catatan"),
                dao.getPembayaranTagihan().map { listOf(it.id, it.tagihanId, it.tanggal, it.nominal.toString(), it.catatan) }
            )
            csvBytes[FILE_PEMBAYARAN_HONOR] = buildCsv(
                listOf("id", "tutor_id", "tanggal", "total"),
                dao.getPembayaranHonor().map { listOf(it.id, it.tutorId, it.tanggal, it.total.toString()) }
            )
            csvBytes[FILE_DETAIL_HONOR] = buildCsv(
                listOf("id", "pembayaran_honor_id", "presensi_id", "honor"),
                dao.getDetailPembayaranHonor().map { listOf(it.id, it.pembayaranHonorId, it.presensiId, it.honor.toString()) }
            )
            csvBytes[FILE_KOREKSI_HONOR] = buildCsv(
                listOf("id", "pembayaran_honor_id", "tanggal", "nominal", "catatan", "created_at"),
                dao.getKoreksiHonor().map { listOf(it.id, it.pembayaranHonorId, it.tanggal, it.nominal.toString(), it.catatan, it.createdAt) }
            )
            csvBytes[FILE_PENGATURAN] = buildCsv(
                listOf("key", "value"),
                dao.getSettings().map { listOf(it.key, it.value) }
            )
            csvBytes[FILE_PENGECUALIAN] = buildCsv(
                listOf(
                    "id", "jadwal_id", "tanggal", "jenis", "pengganti_tanggal", "pengganti_jam_mulai", "pengganti_jam_selesai",
                    "pengganti_tutor_id", "pengganti_tarif", "pengganti_honor", "pengganti_lokasi", "catatan", "riwayat_perubahan", "created_at"
                ),
                dao.getPengecualian().map {
                    listOf(
                        it.id, it.jadwalId, it.tanggal, it.jenis, it.penggantiTanggal ?: "", it.penggantiJamMulai ?: "",
                        it.penggantiJamSelesai ?: "", it.penggantiTutorId ?: "", it.penggantiTarif?.toString() ?: "",
                        it.penggantiHonor?.toString() ?: "", it.penggantiLokasi ?: "", it.catatan, it.riwayatPerubahan, it.createdAt
                    )
                }
            )

            csvBytes[FILE_KETIDAKHIRAN] = buildCsv(
                listOf("id", "jadwal_id", "tanggal", "murid_id", "status", "catatan", "created_at", "sesi_key"),
                dao.getKetidakhadiran().map {
                    listOf(it.id, it.jadwalId, it.tanggal, it.muridId, it.status, it.catatan, it.createdAt, it.sesiKey)
                }
            )

            val checksum = CsvUtil.sha256(csvBytes.values.joinToString("\n").toByteArray(Charsets.UTF_8))
            val softDeletedCount = dao.getAllMuridAny().count { it.deletedAt != null } +
                dao.getAllTutorAny().count { it.deletedAt != null } +
                                    dao.getAllJadwalAny().count { it.deletedAt != null } +
                    dao.getAllKompetensiAny().count { it.deletedAt != null } +
                    dao.getAllKetersediaanAny().count { it.deletedAt != null }
            val metadataRows = mutableListOf(
                listOf("key", "value"),
                listOf("schema_version", AppDatabase.VERSION.toString()),
                listOf("app_version", BuildConfig.VERSION_NAME),
                listOf("exported_at", Formats.isoDateTime(java.time.LocalDateTime.now())),
                listOf("checksum_sha256", checksum),
                listOf("soft_deleted_count", softDeletedCount.toString())
            )
            for ((name, content) in csvBytes) {
                val count = CsvUtil.parse(content).size - 1
                metadataRows.add(listOf("row_count:$name", count.coerceAtLeast(0).toString()))
            }

            val bytes = ByteArrayOutputStream()
            ZipOutputStream(bytes).use { zip ->
                for ((name, content) in csvBytes) {
                    zip.putNextEntry(ZipEntry(name))
                    zip.write(content.toByteArray(Charsets.UTF_8))
                    zip.closeEntry()
                }
                zip.putNextEntry(ZipEntry(FILE_METADATA))
                zip.write(buildCsvFromRows(metadataRows).toByteArray(Charsets.UTF_8))
                zip.closeEntry()
            }
            RepoResult.Ok(bytes.toByteArray())
        } catch (e: Exception) {
            RepoResult.Err("Backup gagal dibuat. Coba lagi.")
        }
    }

    private fun buildCsv(header: List<String>, rows: List<List<String>>): String {
        val sb = StringBuilder()
        sb.append(CsvUtil.line(header)).append("\n")
        for (r in rows) sb.append(CsvUtil.line(r)).append("\n")
        return sb.toString()
    }

    private fun buildCsvFromRows(rows: List<List<String>>): String =
        rows.joinToString("\n") { CsvUtil.line(it) } + "\n"

    // ---------- Parse & validate ----------
    private fun unzip(bytes: ByteArray): Map<String, String> {
        val map = LinkedHashMap<String, String>()
        ZipInputStream(bytes.inputStream()).use { zip ->
            var entry: ZipEntry? = zip.nextEntry
            while (entry != null) {
                if (!entry.isDirectory) {
                    val out = ByteArrayOutputStream()
                    val buf = ByteArray(8192)
                    var n = zip.read(buf)
                    var total = 0
                    while (n > 0) {
                        total += n
                        if (total > 50 * 1024 * 1024) throw IllegalStateException("File backup terlalu besar untuk dibuka.")
                        out.write(buf, 0, n)
                        n = zip.read(buf)
                    }
                    map[entry.name] = out.toString(Charsets.UTF_8.name())
                }
                zip.closeEntry()
                entry = zip.nextEntry
            }
        }
        return map
    }

    private fun parseRows(text: String, requiredHeaders: List<String>): Pair<List<Map<String, String>>, List<String>> {
        val errors = mutableListOf<String>()
        val all = CsvUtil.parse(text)
        if (all.isEmpty()) return emptyList<Map<String, String>>() to listOf("File backup kosong atau tidak lengkap.")
        val header = all.first().map { it.trim() }
        val missing = requiredHeaders.filter { it !in header }
        if (missing.isNotEmpty()) {
            errors.add("File backup tidak lengkap. Coba file backup lain.")
            return emptyList<Map<String, String>>() to errors
        }
        val rows = all.drop(1).mapIndexed { idx, cols ->
            val map = LinkedHashMap<String, String>()
            header.forEachIndexed { i, h -> map[h] = cols.getOrElse(i) { "" } }
            map
        }
        return rows to errors
    }

    private fun cleanCell(v: String): String {
        return if (v.length >= 2 && v[0] == '\'' && (v[1] in charArrayOf('=', '+', '-', '@'))) v.substring(1) else v
    }

    private fun parseDate(v: String): String? {
        if (v.isBlank()) return null
        return try {
            java.time.LocalDate.parse(v.take(10))
            v
        } catch (e: Exception) {
            null
        }
    }

    private fun parseDeletedAt(v: String): String? {
        if (v.isBlank()) return null
        return parseDate(v)
    }

    private fun parseInt(v: String): Int? = v.trim().toIntOrNull()

    suspend fun preview(zipBytes: ByteArray): RepoResult<ImportPreview> {
        return try {
            val files = unzip(zipBytes)
            val issues = mutableListOf<String>()
            if (FILE_METADATA !in files) return RepoResult.Err("File backup rusak atau tidak lengkap. Coba file backup lain.")
            val metaRows = CsvUtil.parse(files[FILE_METADATA]!!).drop(1)
            val meta = metaRows.associate { it.getOrElse(0) { "" } to it.getOrElse(1) { "" } }
            val schemaVersion = meta["schema_version"]?.toIntOrNull()
                ?: return RepoResult.Err("File backup rusak atau tidak lengkap. Coba file backup lain.")
            if (schemaVersion > AppDatabase.VERSION) {
                return RepoResult.Err("File backup berasal dari versi aplikasi yang lebih baru. Update aplikasi terlebih dahulu.")
            }
            if (schemaVersion < 5) {
                return RepoResult.Err("Backup versi skema lama ($schemaVersion) tidak didukung lagi. Buat backup baru dari aplikasi versi ini.")
            }
            val appVersion = meta["app_version"] ?: "-"
            val exportedAt = meta["exported_at"] ?: "-"
            val expectedChecksum = meta["checksum_sha256"]
            if (expectedChecksum != null) {
                val joined = TABLES.filter { it in files }.joinToString("\n") { files[it]!! }
                val actual = CsvUtil.sha256(joined.toByteArray(Charsets.UTF_8))
                if (actual != expectedChecksum) issues.add("File backup rusak atau tidak lengkap.")
            }
            val missing = TABLES.filter {
                it != FILE_JENJANG && it != FILE_KELAS && it !in files &&
                    !(it == FILE_KETIDAKHIRAN && schemaVersion < 6)
            }
            if (missing.isNotEmpty()) issues.add("File backup tidak lengkap.")
            val counts = LinkedHashMap<String, Int>()
            for (table in TABLES) {
                files[table]?.let { counts[table] = (CsvUtil.parse(it).size - 1).coerceAtLeast(0) }
            }
            val softDeleted = meta["soft_deleted_count"]?.toIntOrNull() ?: 0
            RepoResult.Ok(ImportPreview(schemaVersion, appVersion, exportedAt, counts, softDeleted, issues))
        } catch (e: Exception) {
            RepoResult.Err("File backup tidak bisa dibuka.")
        }
    }

    suspend fun importZip(zipBytes: ByteArray, restore: Boolean): ImportReport {
        return try {
            val files = unzip(zipBytes)
            val errors = mutableListOf<String>()
            if (FILE_METADATA !in files) return ImportReport(false, "File backup rusak atau tidak lengkap. Coba file backup lain.", listOf("Daftar isi file backup tidak ditemukan."))
            val meta = CsvUtil.parse(files[FILE_METADATA]!!).drop(1).associate { it.getOrElse(0) { "" } to it.getOrElse(1) { "" } }
            val schemaVersion = meta["schema_version"]?.toIntOrNull()
            if (schemaVersion == null) return ImportReport(false, "File backup rusak atau tidak lengkap. Coba file backup lain.", listOf("Versi file backup tidak terbaca."))
            if (schemaVersion > AppDatabase.VERSION) {
                return ImportReport(false, "File backup berasal dari versi aplikasi yang lebih baru. Update aplikasi terlebih dahulu.", listOf("Versi file backup ($schemaVersion) belum didukung aplikasi ini."))
            }
            if (schemaVersion < 5) {
                return ImportReport(false, "Backup versi skema lama ($schemaVersion) tidak didukung lagi. Buat backup baru dari aplikasi versi ini.", listOf("versi skema $schemaVersion tidak didukung"))
            }
            val expectedChecksum = meta["checksum_sha256"]
            if (expectedChecksum != null) {
                val joined = TABLES.filter { it in files }.joinToString("\n") { files[it]!! }
                if (CsvUtil.sha256(joined.toByteArray(Charsets.UTF_8)) != expectedChecksum) {
                    return ImportReport(false, "File backup rusak atau tidak lengkap.", listOf("Isi file backup tidak cocok dengan data aslinya."))
                }
            }
            for (table in TABLES) {
                if (table != FILE_JENJANG && table != FILE_KELAS && table !in files &&
                    !(table == FILE_KETIDAKHIRAN && schemaVersion < 6)
                ) errors.add("File $table tidak ditemukan.")
            }
            if (errors.isNotEmpty()) return ImportReport(false, "File backup tidak lengkap. Coba file backup lain.", errors)

            // Parse every table
            val muridRows = parseRows(files[FILE_MURID]!!, listOf("id", "nama", "jenjang_id", "kelas", "alamat", "telepon", "catatan", "status", "created_at", "deleted_at"))
            val tutorRows = parseRows(files[FILE_TUTOR]!!, listOf("id", "nama", "telepon", "catatan", "domisili", "rekening", "status", "created_at", "deleted_at"))
            val jenjangRows = if (FILE_JENJANG in files) parseRows(files[FILE_JENJANG]!!, listOf("id", "nama")) else emptyList<Map<String, String>>() to emptyList<String>()
            val kelasRows = if (FILE_KELAS in files) parseRows(files[FILE_KELAS]!!, listOf("id", "nama")) else emptyList<Map<String, String>>() to emptyList<String>()
            val kompRows = parseRows(files[FILE_KOMPETENSI]!!, listOf("id", "tutor_id", "mapel_id", "jenjang_id", "deleted_at"))
            val ketRows = parseRows(files[FILE_KETERSEDIAAN]!!, listOf("id", "tutor_id", "hari", "jam_mulai", "jam_selesai", "deleted_at"))
            val mapelRows = parseRows(files[FILE_MAPEL]!!, listOf("id", "nama"))
            val jadwalRows = parseRows(files[FILE_JADWAL]!!, listOf("id", "tutor_id", "murid_id", "mapel_id", "hari", "jam_mulai", "jam_selesai", "tarif_murid", "honor_tutor", "lokasi", "status", "catatan", "created_at", "deleted_at"))
            val presensiRows = parseRows(files[FILE_PRESENSI]!!, listOf("id", "jadwal_id", "tanggal", "murid_id", "mapel_id", "tutor_id", "tarif_murid", "honor_tutor", "jam_mulai_aktual", "jam_selesai_aktual", "catatan", "created_at", "sesi_key"))
            val pengecualianRows = parseRows(
                files[FILE_PENGECUALIAN]!!,
                listOf(
                    "id", "jadwal_id", "tanggal", "jenis", "pengganti_tanggal", "pengganti_jam_mulai", "pengganti_jam_selesai",
                    "pengganti_tutor_id", "pengganti_tarif", "pengganti_honor", "pengganti_lokasi", "catatan", "riwayat_perubahan", "created_at"
                )
            )
            val ketidakhadiranRows = if (FILE_KETIDAKHIRAN in files) {
                parseRows(
                    files[FILE_KETIDAKHIRAN]!!,
                    listOf("id", "jadwal_id", "tanggal", "murid_id", "status", "catatan", "created_at")
                )
            } else {
                emptyList<Map<String, String>>() to emptyList<String>()
            }
            val tagihanRows = parseRows(files[FILE_TAGIHAN]!!, listOf("id", "nomor", "murid_id", "periode_mulai", "periode_akhir", "subtotal", "total", "catatan", "created_at"))
            val detailTagihanRows = parseRows(files[FILE_DETAIL_TAGIHAN]!!, listOf("id", "tagihan_id", "presensi_id", "nilai_pertemuan", "subtotal"))
            val bayarRows = parseRows(files[FILE_PEMBAYARAN_TAGIHAN]!!, listOf("id", "tagihan_id", "tanggal", "nominal", "catatan"))
            val honorRows = parseRows(files[FILE_PEMBAYARAN_HONOR]!!, listOf("id", "tutor_id", "tanggal", "total"))
            val detailHonorRows = parseRows(files[FILE_DETAIL_HONOR]!!, listOf("id", "pembayaran_honor_id", "presensi_id", "honor"))
            val koreksiRows = parseRows(files[FILE_KOREKSI_HONOR]!!, listOf("id", "pembayaran_honor_id", "tanggal", "nominal", "catatan", "created_at"))
            val settingRows = parseRows(files[FILE_PENGATURAN]!!, listOf("key", "value"))
            val parseErrors = listOf(
                muridRows, tutorRows, jenjangRows, kelasRows, kompRows, ketRows, mapelRows, jadwalRows, presensiRows, pengecualianRows, ketidakhadiranRows, tagihanRows,
                detailTagihanRows, bayarRows, honorRows, detailHonorRows, koreksiRows, settingRows
            ).flatMap { it.second }
            errors.addAll(parseErrors)
            if (errors.isNotEmpty()) return ImportReport(false, "Ada data yang tidak cocok di file backup. Data tidak diubah.", errors.take(20))

            val muridList = mutableListOf<Murid>()
            val muridIds = mutableSetOf<String>()
            for (r in muridRows.first) {
                val id = r["id"].orEmpty(); val nama = cleanCell(r["nama"].orEmpty()).trim()
                if (id.isBlank() || nama.isBlank()) { errors.add("Murid: id/nama wajib diisi."); continue }
                if (!muridIds.add(id)) { errors.add("Murid: ID duplikat $id"); continue }
                val status = r["status"].orEmpty()
                if (status !in CutiLogic.VALID_STATUS) errors.add("Murid $id: status tidak dikenal ($status)")
                val deletedRaw = r["deleted_at"].orEmpty()
                val deleted = parseDeletedAt(deletedRaw)
                if (deletedRaw.isNotBlank() && deleted == null) errors.add("Murid $id: deleted_at tidak valid")
                val created = parseDate(r["created_at"].orEmpty())
                if (created == null) errors.add("Murid $id: created_at tidak valid")
                val cutiMulaiRaw = r["cuti_mulai"].orEmpty().trim()
                val cutiKembaliRaw = r["cuti_kembali"].orEmpty().trim()
                val cutiMulai = if (cutiMulaiRaw.isBlank()) null else parseDate(cutiMulaiRaw)
                val cutiKembali = if (cutiKembaliRaw.isBlank()) null else parseDate(cutiKembaliRaw)
                if (status == CutiLogic.CUTI) {
                    if (cutiMulaiRaw.isBlank() || cutiKembaliRaw.isBlank()) {
                        errors.add("Murid $id: cuti_mulai dan cuti_kembali wajib diisi untuk status Cuti")
                    } else {
                        if (cutiMulai == null) errors.add("Murid $id: cuti_mulai tidak valid")
                        if (cutiKembali == null) errors.add("Murid $id: cuti_kembali tidak valid")
                        val mulaiDate = CutiLogic.parseDate(cutiMulaiRaw)
                        val kembaliDate = CutiLogic.parseDate(cutiKembaliRaw)
                        if (mulaiDate != null && kembaliDate != null && !kembaliDate.isAfter(mulaiDate)) {
                            errors.add("Murid $id: cuti_kembali harus setelah cuti_mulai")
                        }
                    }
                } else if (cutiMulaiRaw.isNotBlank() || cutiKembaliRaw.isNotBlank()) {
                    errors.add("Murid $id: cuti_mulai/cuti_kembali harus kosong bila status bukan Cuti")
                }
                muridList.add(Murid(id, nama, r["jenjang_id"]?.toIntOrNull(), cleanCell(r["kelas"].orEmpty()), cleanCell(r["alamat"].orEmpty()), cleanCell(r["telepon"].orEmpty()), cleanCell(r["catatan"].orEmpty()), status, created ?: "", deleted, cleanCell(r["nama_wali"].orEmpty()), cutiMulai, cutiKembali))
            }
            val muridStatusById = (muridList.associate { it.id to it.status } +
                if (restore) emptyMap() else dao.getAllMuridAny().associate { it.id to it.status })
            val tutorList = mutableListOf<Tutor>()
            val tutorIds = mutableSetOf<String>()
            for (r in tutorRows.first) {
                val id = r["id"].orEmpty(); val nama = cleanCell(r["nama"].orEmpty()).trim()
                if (id.isBlank() || nama.isBlank()) { errors.add("Tutor: id/nama wajib diisi."); continue }
                if (!tutorIds.add(id)) { errors.add("Tutor: ID duplikat $id"); continue }
                val status = r["status"].orEmpty()
                if (status !in listOf("Aktif", "Nonaktif")) errors.add("Tutor $id: status tidak dikenal ($status)")
                val deletedRaw = r["deleted_at"].orEmpty()
                val deleted = parseDeletedAt(deletedRaw)
                if (deletedRaw.isNotBlank() && deleted == null) errors.add("Tutor $id: deleted_at tidak valid")
                val created = parseDate(r["created_at"].orEmpty())
                if (created == null) errors.add("Tutor $id: created_at tidak valid")
                tutorList.add(Tutor(id, nama, cleanCell(r["telepon"].orEmpty()), cleanCell(r["catatan"].orEmpty()), cleanCell(r["domisili"].orEmpty()), cleanCell(r["rekening"].orEmpty()), status, created ?: "", deleted))
            }
            val jenjangList = mutableListOf<Jenjang>()
            val jenjangIds = mutableSetOf<Int>()
            if (FILE_JENJANG in files) {
                for (r in jenjangRows.first) {
                    val idStr = r["id"].orEmpty()
                    val nama = cleanCell(r["nama"].orEmpty()).trim()
                    val id = idStr.toIntOrNull()
                    if (id == null) { errors.add("Jenjang: id wajib berupa angka ($idStr)."); continue }
                    if (nama.isEmpty()) { errors.add("Jenjang $id: nama wajib diisi."); continue }
                    if (!jenjangIds.add(id)) { errors.add("Jenjang: ID duplikat $id"); continue }
                    jenjangList.add(Jenjang(id, nama))
                }
            } else {
                // Backup lama tanpa jenjang.csv: gunakan jenjang yang sudah ada di DB
                dao.getJenjang().forEach { jenjangIds.add(it.id) }
            }
            // Validasi referensi jenjang pada murid
            for (m in muridList) {
                val jid = m.jenjangId
                if (jid != null && jid !in jenjangIds) {
                    errors.add("Murid ${m.id}: jenjang_id $jid tidak dikenal.")
                }
            }
            // Master kelas: dari kelas.csv, atau default 1–12 + nilai lama murid untuk backup lama.
            val kelasList = mutableListOf<Kelas>()
            val existingKelas = dao.getKelas()
            if (FILE_KELAS in files) {
                val kelasIds = mutableSetOf<Int>()
                val kelasNames = mutableSetOf<String>()
                for (r in kelasRows.first) {
                    val idStr = r["id"].orEmpty()
                    val nama = cleanCell(r["nama"].orEmpty()).trim()
                    val id = idStr.toIntOrNull()
                    if (id == null) { errors.add("Kelas: id wajib berupa angka ($idStr)."); continue }
                    if (nama.isEmpty()) { errors.add("Kelas $id: nama wajib diisi."); continue }
                    if (!kelasIds.add(id)) { errors.add("Kelas: ID duplikat $id"); continue }
                    if (!kelasNames.add(nama.lowercase())) { errors.add("Kelas: nama duplikat $nama"); continue }
                    kelasList.add(Kelas(id, nama))
                }
                for (m in muridList) {
                    val k = m.kelas.trim()
                    if (k.isNotEmpty() && k.lowercase() !in kelasNames)
                        errors.add("Murid ${m.id}: kelas $k tidak ada di kelas.csv.")
                }
            } else {
                val derived = (LespriRepository.DEFAULT_KELAS + muridList.map { it.kelas })
                    .map { it.trim() }.filter { it.isNotEmpty() }
                    .distinctBy { it.lowercase() }
                val known = if (restore) emptySet() else existingKelas.map { it.nama.trim().lowercase() }.toSet()
                var nextId = if (restore) 1 else (existingKelas.maxOfOrNull { it.id } ?: 0).coerceAtLeast(12) + 1
                for (nama in derived) {
                    if (nama.lowercase() in known) continue
                    kelasList.add(Kelas(nextId++, nama))
                }
            }
            // Validasi referensi jenjang pada kompetensi (akan dicek lagi saat loop komp)
            val mapelList = mutableListOf<MataPelajaran>()
            val mapelIds = mutableSetOf<String>()
            for (r in mapelRows.first) {
                val id = r["id"].orEmpty(); val nama = cleanCell(r["nama"].orEmpty()).trim()
                if (id.isBlank() || nama.isBlank()) { errors.add("Mata pelajaran: id/nama wajib diisi."); continue }
                if (!mapelIds.add(id)) { errors.add("Mata pelajaran: ID duplikat $id"); continue }
                mapelList.add(MataPelajaran(id, nama))
            }

            val existingMurid = if (restore) emptySet() else dao.getAllMuridAny().map { it.id }.toSet()
            val existingTutor = if (restore) emptySet() else dao.getAllTutorAny().map { it.id }.toSet()
            val existingMapel = if (restore) emptySet() else dao.getMapel().map { it.id }.toSet()
            val knownMurid = muridIds + existingMurid
            val knownTutor = tutorIds + existingTutor
            val knownMapel = mapelIds + existingMapel
            val existingJadwalIds = if (restore) emptySet() else dao.getJadwal().map { it.id }.toSet()

            val kompList = mutableListOf<KompetensiTutor>()
            for (r in kompRows.first) {
                val id = r["id"].orEmpty()
                val tutorId = r["tutor_id"].orEmpty(); val mapelId = r["mapel_id"].orEmpty()
                val jenjangId = parseInt(r["jenjang_id"].orEmpty())
                if (id.isBlank()) { errors.add("Kompetensi: id wajib diisi."); continue }
                if (tutorId !in knownTutor) errors.add("Kompetensi $id: tutor $tutorId tidak ditemukan")
                if (mapelId !in knownMapel) errors.add("Kompetensi $id: mapel $mapelId tidak ditemukan")
                if (jenjangId == null || jenjangId !in jenjangIds) errors.add("Kompetensi $id: jenjang tidak valid")
                val deletedRaw = r["deleted_at"].orEmpty()
                val deleted = parseDeletedAt(deletedRaw)
                if (deletedRaw.isNotBlank() && deleted == null) errors.add("Kompetensi $id: deleted_at tidak valid")
                kompList.add(KompetensiTutor(id, tutorId, mapelId, jenjangId ?: 0, deleted))
            }
            val ketList = mutableListOf<KetersediaanTutor>()
            for (r in ketRows.first) {
                val id = r["id"].orEmpty()
                val tutorId = r["tutor_id"].orEmpty()
                val hari = parseInt(r["hari"].orEmpty())
                if (id.isBlank()) { errors.add("Ketersediaan: id wajib diisi."); continue }
                if (tutorId !in knownTutor) errors.add("Ketersediaan $id: tutor $tutorId tidak ditemukan")
                if (hari == null || hari !in 1..7) errors.add("Ketersediaan $id: hari tidak valid")
                if (Formats.parseTime(r["jam_mulai"].orEmpty()) == null || Formats.parseTime(r["jam_selesai"].orEmpty()) == null) {
                    errors.add("Ketersediaan $id: jam tidak valid")
                }
                val deletedRaw = r["deleted_at"].orEmpty()
                val deleted = parseDeletedAt(deletedRaw)
                if (deletedRaw.isNotBlank() && deleted == null) errors.add("Ketersediaan $id: deleted_at tidak valid")
                ketList.add(KetersediaanTutor(id, tutorId, hari ?: 0, r["jam_mulai"].orEmpty(), r["jam_selesai"].orEmpty(), deleted))
            }
            val jadwalList = mutableListOf<Jadwal>()
            val jadwalIds = mutableSetOf<String>()
            for (r in jadwalRows.first) {
                val id = r["id"].orEmpty()
                val muridId = r["murid_id"].orEmpty(); val mapelId = r["mapel_id"].orEmpty()
                val tutorId = r["tutor_id"].orEmpty().ifBlank { null }
                val hari = parseInt(r["hari"].orEmpty())
                val tarif = parseInt(r["tarif_murid"].orEmpty()); val honor = parseInt(r["honor_tutor"].orEmpty())
                if (id.isBlank()) { errors.add("Jadwal: id wajib diisi."); continue }
                if (!jadwalIds.add(id)) { errors.add("Jadwal: ID duplikat $id"); continue }
                if (muridId !in knownMurid) errors.add("Jadwal $id: murid $muridId tidak ditemukan")
                if (mapelId !in knownMapel) errors.add("Jadwal $id: mapel $mapelId tidak ditemukan")
                if (tutorId != null && tutorId !in knownTutor) errors.add("Jadwal $id: tutor $tutorId tidak ditemukan")
                if (hari == null || hari !in 1..7) errors.add("Jadwal $id: hari tidak valid")
                if (tarif == null || tarif < 0) errors.add("Jadwal $id: tarif_murid tidak valid")
                if (honor == null || honor < 0) errors.add("Jadwal $id: honor_tutor tidak valid")
                val status = r["status"].orEmpty()
                if (status !in listOf("Aktif", "Nonaktif")) errors.add("Jadwal $id: status tidak dikenal")
                val created = parseDate(r["created_at"].orEmpty())
                if (created == null) errors.add("Jadwal $id: created_at tidak valid")
                val deletedRaw = r["deleted_at"].orEmpty()
                val deleted = parseDeletedAt(deletedRaw)
                if (deletedRaw.isNotBlank() && deleted == null) errors.add("Jadwal $id: deleted_at tidak valid")
                val cutiFlagRaw = r["nonaktif_karena_cuti"].orEmpty().trim()
                val nonaktifKarenaCuti = when (cutiFlagRaw) {
                    "1" -> true
                    "0", "" -> false
                    else -> {
                        errors.add("Jadwal $id: nonaktif_karena_cuti tidak valid ($cutiFlagRaw)")
                        false
                    }
                }
                if (nonaktifKarenaCuti) {
                    if (status != "Nonaktif") errors.add("Jadwal $id: nonaktif_karena_cuti=1 mensyaratkan status Nonaktif")
                    if (muridStatusById[muridId] != CutiLogic.CUTI) errors.add("Jadwal $id: nonaktif_karena_cuti=1 mensyaratkan murid berstatus Cuti")
                }
                jadwalList.add(Jadwal(id, tutorId, muridId, mapelId, hari ?: 0, r["jam_mulai"].orEmpty(), r["jam_selesai"].orEmpty(), tarif ?: 0, honor ?: 0, cleanCell(r["lokasi"].orEmpty()), status, cleanCell(r["catatan"].orEmpty()), created ?: "", deleted, nonaktifKarenaCuti))
            }
            val knownJadwal = jadwalIds + existingJadwalIds

            // Pengecualian sesi (GAP-05)
            val pengecualianList = mutableListOf<PengecualianSesi>()
            val pengecualianIds = mutableSetOf<String>()
            val filePengecualianIds = pengecualianRows.first.map { it["id"].orEmpty() }.toSet()
            val pengecualianKey = mutableSetOf<Pair<String, String>>()
            val penggantiKey = mutableSetOf<Pair<String, String>>()
            if (!restore) {
                for (e in dao.getPengecualian().filter { it.id !in filePengecualianIds }) {
                    pengecualianKey.add(e.jadwalId to e.tanggal)
                    if (e.jenis == PengecualianLogic.PINDAH) e.penggantiTanggal?.let { penggantiKey.add(e.jadwalId to it) }
                }
            }
            for (r in pengecualianRows.first) {
                val id = r["id"].orEmpty()
                val jadwalId = r["jadwal_id"].orEmpty()
                val tanggal = r["tanggal"].orEmpty()
                val jenis = r["jenis"].orEmpty()
                if (id.isBlank()) { errors.add("Pengecualian: id wajib diisi."); continue }
                if (!pengecualianIds.add(id)) { errors.add("Pengecualian: ID duplikat $id"); continue }
                if (jadwalId !in knownJadwal) errors.add("Pengecualian $id: jadwal $jadwalId tidak ditemukan")
                val tgl = parseDate(tanggal)
                if (tgl == null || tanggal.isBlank()) errors.add("Pengecualian $id: tanggal tidak valid")
                if (!PengecualianLogic.validJenis(jenis)) errors.add("Pengecualian $id: jenis tidak dikenal ($jenis)")
                if (tgl != null && !pengecualianKey.add(jadwalId to tanggal)) errors.add("Pengecualian $id: duplikat (jadwal_id, tanggal)")
                val created = parseDate(r["created_at"].orEmpty())
                if (created == null) errors.add("Pengecualian $id: created_at tidak valid")
                val penggantiTanggal = r["pengganti_tanggal"].orEmpty().ifBlank { null }
                val penggantiJamMulai = r["pengganti_jam_mulai"].orEmpty().ifBlank { null }
                val penggantiJamSelesai = r["pengganti_jam_selesai"].orEmpty().ifBlank { null }
                val penggantiTutorId = r["pengganti_tutor_id"].orEmpty().ifBlank { null }
                val tarifRaw = r["pengganti_tarif"].orEmpty().trim()
                val honorRaw = r["pengganti_honor"].orEmpty().trim()
                val penggantiTarif = if (tarifRaw.isBlank()) null else parseInt(tarifRaw)
                val penggantiHonor = if (honorRaw.isBlank()) null else parseInt(honorRaw)
                val penggantiLokasi = r["pengganti_lokasi"].orEmpty().ifBlank { null }
                if (jenis == PengecualianLogic.PINDAH) {
                    val pDate = parseDate(penggantiTanggal.orEmpty())
                    if (pDate == null) errors.add("Pengecualian $id: pengganti_tanggal tidak valid")
                    if (penggantiTanggal != null && tgl != null && pDate == tgl) errors.add("Pengecualian $id: pengganti_tanggal harus berbeda dari tanggal asal")
                    if (pDate != null && penggantiTanggal != null && !penggantiKey.add(jadwalId to penggantiTanggal)) {
                        errors.add("Pengecualian $id: duplikat (jadwal_id, pengganti_tanggal)")
                    }
                    if (Formats.parseTime(penggantiJamMulai.orEmpty()) == null || Formats.parseTime(penggantiJamSelesai.orEmpty()) == null) {
                        errors.add("Pengecualian $id: jam pengganti tidak valid")
                    } else if (!com.lespri.app.domain.ScheduleLogic.validTimeRange(penggantiJamMulai.orEmpty(), penggantiJamSelesai.orEmpty())) {
                        errors.add("Pengecualian $id: rentang jam pengganti tidak valid")
                    }
                    if (penggantiTutorId != null && penggantiTutorId !in knownTutor) {
                        errors.add("Pengecualian $id: tutor pengganti $penggantiTutorId tidak ditemukan")
                    }
                    if (tarifRaw.isNotBlank() && (penggantiTarif == null || penggantiTarif < 0)) {
                        errors.add("Pengecualian $id: pengganti_tarif tidak valid")
                    }
                    if (honorRaw.isNotBlank() && (penggantiHonor == null || penggantiHonor < 0)) {
                        errors.add("Pengecualian $id: pengganti_honor tidak valid")
                    }
                } else {
                    if (!penggantiTanggal.isNullOrBlank() || !penggantiJamMulai.isNullOrBlank() || !penggantiJamSelesai.isNullOrBlank() ||
                        !penggantiTutorId.isNullOrBlank() || tarifRaw.isNotBlank() || honorRaw.isNotBlank() || !penggantiLokasi.isNullOrBlank()
                    ) {
                        errors.add("Pengecualian $id: field pengganti harus kosong untuk Libur/Batal")
                    }
                }
                pengecualianList.add(
                    PengecualianSesi(
                        id = id, jadwalId = jadwalId, tanggal = tanggal, jenis = jenis,
                        penggantiTanggal = penggantiTanggal, penggantiJamMulai = penggantiJamMulai, penggantiJamSelesai = penggantiJamSelesai,
                        penggantiTutorId = penggantiTutorId, penggantiTarif = penggantiTarif, penggantiHonor = penggantiHonor,
                        penggantiLokasi = penggantiLokasi, catatan = cleanCell(r["catatan"].orEmpty()),
                        riwayatPerubahan = cleanCell(r["riwayat_perubahan"].orEmpty()), createdAt = created ?: ""
                    )
                )
            }

            val presensiList = mutableListOf<Presensi>()
            val presensiIds = mutableSetOf<String>()
            val jadwalTanggal = mutableSetOf<Triple<String, String, String>>()
            val existingAbsenKey: Set<Triple<String, String, String>> =
                if (restore) emptySet() else dao.getKetidakhadiran().map { Triple(it.jadwalId, it.tanggal, it.sesiKey) }.toSet()
            for (r in presensiRows.first) {
                val id = r["id"].orEmpty()
                val jadwalId = r["jadwal_id"].orEmpty(); val tanggal = r["tanggal"].orEmpty()
                val muridId = r["murid_id"].orEmpty(); val mapelId = r["mapel_id"].orEmpty()
                val tutorId = r["tutor_id"].orEmpty().ifBlank { null }
                val tarif = parseInt(r["tarif_murid"].orEmpty()); val honor = parseInt(r["honor_tutor"].orEmpty())
                if (id.isBlank()) { errors.add("Presensi: id wajib diisi."); continue }
                if (!presensiIds.add(id)) { errors.add("Presensi: ID duplikat $id"); continue }
                if (jadwalId !in knownJadwal) errors.add("Presensi $id: jadwal $jadwalId tidak ditemukan")
                if (muridId !in knownMurid) errors.add("Presensi $id: murid $muridId tidak ditemukan")
                if (mapelId !in knownMapel) errors.add("Presensi $id: mapel $mapelId tidak ditemukan")
                if (tutorId != null && tutorId !in knownTutor) errors.add("Presensi $id: tutor $tutorId tidak ditemukan")
                val tgl = parseDate(tanggal)
                if (tgl == null || tanggal.isBlank()) errors.add("Presensi $id: tanggal tidak valid")
                val sesiKey = r["sesi_key"].orEmpty().ifBlank { PengecualianLogic.KEY_REGULER }
                if (!jadwalTanggal.add(Triple(jadwalId, tanggal, sesiKey))) errors.add("Presensi $id: duplikat (jadwal_id, tanggal, sesi_key)")
                if (Triple(jadwalId, tanggal, sesiKey) in existingAbsenKey) {
                    errors.add("Presensi $id: bertabrakan dengan ketidakhadiran pada (jadwal_id, tanggal, sesi_key) yang sama")
                }
                if (sesiKey != PengecualianLogic.KEY_REGULER) {
                    val ex = pengecualianList.find { it.id == sesiKey }
                    if (ex == null) {
                        errors.add("Presensi $id: sesi_key $sesiKey tidak ditemukan di pengecualian_sesi")
                    } else if (ex.jadwalId != jadwalId || ex.jenis != PengecualianLogic.PINDAH || ex.penggantiTanggal != tanggal) {
                        errors.add("Presensi $id: sesi_key $sesiKey tidak cocok dengan sesi pengganti")
                    }
                } else if (pengecualianList.any { it.jadwalId == jadwalId && it.tanggal == tanggal }) {
                    errors.add("Presensi $id: tanggal asal dikecualikan sehingga tidak boleh ada Presensi")
                }
                if (tarif == null || tarif < 0) errors.add("Presensi $id: tarif_murid tidak valid")
                if (honor == null || honor < 0) errors.add("Presensi $id: honor_tutor tidak valid")
                val created = parseDate(r["created_at"].orEmpty())
                if (created == null) errors.add("Presensi $id: created_at tidak valid")
                presensiList.add(Presensi(id, jadwalId, tanggal, muridId, mapelId, tutorId, tarif ?: 0, honor ?: 0, r["jam_mulai_aktual"].orEmpty(), r["jam_selesai_aktual"].orEmpty(), cleanCell(r["catatan"].orEmpty()), created ?: "", sesiKey))
            }

            // Ketidakhadiran (GAP-06)
            val ketidakhadiranList = mutableListOf<Ketidakhadiran>()
            val ketidakhadiranIds = mutableSetOf<String>()
            val jadwalById = jadwalList.associateBy { it.id } +
                if (restore) emptyMap() else dao.getJadwal().associateBy { it.id }
            val allPengecualian = pengecualianList +
                if (restore) emptyList() else dao.getPengecualian().filter { e -> pengecualianList.none { it.id == e.id } }
            val existingPresensiKey: Set<Triple<String, String, String>> =
                if (restore) emptySet() else dao.getPresensi().map { Triple(it.jadwalId, it.tanggal, it.sesiKey) }.toSet()
            val ketidakhadiranKey = mutableSetOf<Triple<String, String, String>>()
            if (!restore) {
                for (k in dao.getKetidakhadiran().filter { it.id !in ketidakhadiranRows.first.map { r -> r["id"].orEmpty() }.toSet() }) {
                    ketidakhadiranKey.add(Triple(k.jadwalId, k.tanggal, k.sesiKey))
                }
            }
            for (r in ketidakhadiranRows.first) {
                val id = r["id"].orEmpty()
                val jadwalId = r["jadwal_id"].orEmpty()
                val tanggal = r["tanggal"].orEmpty()
                val muridId = r["murid_id"].orEmpty()
                val status = r["status"].orEmpty()
                val sesiKey = r["sesi_key"].orEmpty().ifBlank { PengecualianLogic.KEY_REGULER }
                if (id.isBlank()) { errors.add("Ketidakhadiran: id wajib diisi."); continue }
                if (!ketidakhadiranIds.add(id)) { errors.add("Ketidakhadiran: ID duplikat $id"); continue }
                if (!AttendanceLogic.validStatus(status)) errors.add("Ketidakhadiran $id: status tidak dikenal ($status)")
                val jadwal = jadwalById[jadwalId]
                if (jadwal == null) errors.add("Ketidakhadiran $id: jadwal $jadwalId tidak ditemukan")
                if (muridId !in knownMurid) errors.add("Ketidakhadiran $id: murid $muridId tidak ditemukan")
                if (jadwal != null && jadwal.muridId != muridId) errors.add("Ketidakhadiran $id: murid_id harus sama dengan murid jadwal")
                if (parseDate(tanggal) == null || tanggal.isBlank()) errors.add("Ketidakhadiran $id: tanggal tidak valid")
                val created = parseDate(r["created_at"].orEmpty())
                if (created == null) errors.add("Ketidakhadiran $id: created_at tidak valid")
                if (!ketidakhadiranKey.add(Triple(jadwalId, tanggal, sesiKey))) errors.add("Ketidakhadiran $id: duplikat (jadwal_id, tanggal, sesi_key)")
                if (Triple(jadwalId, tanggal, sesiKey) in jadwalTanggal || Triple(jadwalId, tanggal, sesiKey) in existingPresensiKey) {
                    errors.add("Ketidakhadiran $id: bertabrakan dengan Presensi pada (jadwal_id, tanggal, sesi_key) yang sama")
                }
                if (sesiKey != PengecualianLogic.KEY_REGULER) {
                    val ex = allPengecualian.find { it.id == sesiKey }
                    if (ex == null) {
                        errors.add("Ketidakhadiran $id: sesi_key $sesiKey tidak ditemukan di pengecualian_sesi")
                    } else if (ex.jadwalId != jadwalId || ex.jenis != PengecualianLogic.PINDAH || ex.penggantiTanggal != tanggal) {
                        errors.add("Ketidakhadiran $id: sesi_key $sesiKey tidak cocok dengan sesi pengganti")
                    }
                } else if (allPengecualian.any { it.jadwalId == jadwalId && it.tanggal == tanggal }) {
                    errors.add("Ketidakhadiran $id: tanggal asal dikecualikan sehingga tidak boleh ada ketidakhadiran")
                }
                ketidakhadiranList.add(
                    Ketidakhadiran(
                        id = id, jadwalId = jadwalId, tanggal = tanggal, muridId = muridId,
                        status = status, catatan = cleanCell(r["catatan"].orEmpty()), createdAt = created ?: "", sesiKey = sesiKey
                    )
                )
            }

            val tagihanList = mutableListOf<Tagihan>()
            val tagihanIds = mutableSetOf<String>()
            for (r in tagihanRows.first) {
                val id = r["id"].orEmpty(); val nomor = r["nomor"].orEmpty(); val muridId = r["murid_id"].orEmpty()
                val subtotal = parseInt(r["subtotal"].orEmpty()); val total = parseInt(r["total"].orEmpty())
                if (id.isBlank() || nomor.isBlank()) { errors.add("Tagihan: id/nomor wajib diisi."); continue }
                if (!tagihanIds.add(id)) { errors.add("Tagihan: ID duplikat $id"); continue }
                if (muridId !in knownMurid) errors.add("Tagihan $id: murid $muridId tidak ditemukan")
                if (parseDate(r["periode_mulai"].orEmpty()) == null || parseDate(r["periode_akhir"].orEmpty()) == null) errors.add("Tagihan $id: periode tidak valid")
                if (subtotal == null || total == null) errors.add("Tagihan $id: nominal tidak valid")
                val created = parseDate(r["created_at"].orEmpty())
                if (created == null) errors.add("Tagihan $id: created_at tidak valid")
                tagihanList.add(Tagihan(id, nomor, muridId, r["periode_mulai"].orEmpty(), r["periode_akhir"].orEmpty(), subtotal ?: 0, total ?: 0, cleanCell(r["catatan"].orEmpty()), created ?: ""))
            }
            val existingTagihanIds = if (restore) emptySet() else dao.getTagihan().map { it.id }.toSet()
            val knownTagihan = tagihanIds + existingTagihanIds
            val detailTagihanList = mutableListOf<DetailTagihan>()
            val detailTagihanIds = mutableSetOf<String>()
            val presensiInTagihan = mutableSetOf<String>()
            for (r in detailTagihanRows.first) {
                val id = r["id"].orEmpty(); val tagihanId = r["tagihan_id"].orEmpty(); val presensiId = r["presensi_id"].orEmpty()
                val nilai = parseInt(r["nilai_pertemuan"].orEmpty()); val subtotal = parseInt(r["subtotal"].orEmpty())
                if (id.isBlank()) { errors.add("DetailTagihan: id wajib diisi."); continue }
                if (!detailTagihanIds.add(id)) { errors.add("DetailTagihan: ID duplikat $id"); continue }
                if (tagihanId !in knownTagihan) errors.add("DetailTagihan $id: tagihan $tagihanId tidak ditemukan")
                if (presensiId !in presensiIds) errors.add("DetailTagihan $id: presensi $presensiId tidak ditemukan")
                if (!presensiInTagihan.add(presensiId)) errors.add("DetailTagihan $id: presensi $presensiId dirujuk lebih dari satu tagihan")
                if (nilai == null || subtotal == null) errors.add("DetailTagihan $id: nominal tidak valid")
                detailTagihanList.add(DetailTagihan(id, tagihanId, presensiId, nilai ?: 0, subtotal ?: 0))
            }
            val bayarList = mutableListOf<PembayaranTagihan>()
            val bayarIds = mutableSetOf<String>()
            for (r in bayarRows.first) {
                val id = r["id"].orEmpty(); val tagihanId = r["tagihan_id"].orEmpty()
                val nominal = parseInt(r["nominal"].orEmpty())
                if (id.isBlank()) { errors.add("PembayaranTagihan: id wajib diisi."); continue }
                if (!bayarIds.add(id)) { errors.add("PembayaranTagihan: ID duplikat $id"); continue }
                if (tagihanId !in knownTagihan) errors.add("PembayaranTagihan $id: tagihan $tagihanId tidak ditemukan")
                if (parseDate(r["tanggal"].orEmpty()) == null || r["tanggal"].orEmpty().isBlank()) errors.add("PembayaranTagihan $id: tanggal tidak valid")
                if (nominal == null) errors.add("PembayaranTagihan $id: nominal tidak valid")
                bayarList.add(PembayaranTagihan(id, tagihanId, r["tanggal"].orEmpty(), nominal ?: 0, cleanCell(r["catatan"].orEmpty())))
            }
            val honorList = mutableListOf<PembayaranHonor>()
            val honorIds = mutableSetOf<String>()
            for (r in honorRows.first) {
                val id = r["id"].orEmpty(); val tutorId = r["tutor_id"].orEmpty()
                val total = parseInt(r["total"].orEmpty())
                if (id.isBlank()) { errors.add("PembayaranHonor: id wajib diisi."); continue }
                if (!honorIds.add(id)) { errors.add("PembayaranHonor: ID duplikat $id"); continue }
                if (tutorId !in knownTutor) errors.add("PembayaranHonor $id: tutor $tutorId tidak ditemukan")
                if (parseDate(r["tanggal"].orEmpty()) == null || r["tanggal"].orEmpty().isBlank()) errors.add("PembayaranHonor $id: tanggal tidak valid")
                if (total == null) errors.add("PembayaranHonor $id: total tidak valid")
                honorList.add(PembayaranHonor(id, tutorId, r["tanggal"].orEmpty(), total ?: 0))
            }
            val existingHonorIds = if (restore) emptySet() else dao.getPembayaranHonor().map { it.id }.toSet()
            val knownHonor = honorIds + existingHonorIds
            val detailHonorList = mutableListOf<DetailPembayaranHonor>()
            val detailHonorIds = mutableSetOf<String>()
            val presensiInHonor = mutableSetOf<String>()
            for (r in detailHonorRows.first) {
                val id = r["id"].orEmpty(); val phId = r["pembayaran_honor_id"].orEmpty(); val presensiId = r["presensi_id"].orEmpty()
                val honor = parseInt(r["honor"].orEmpty())
                if (id.isBlank()) { errors.add("DetailPembayaranHonor: id wajib diisi."); continue }
                if (!detailHonorIds.add(id)) { errors.add("DetailPembayaranHonor: ID duplikat $id"); continue }
                if (phId !in knownHonor) errors.add("DetailPembayaranHonor $id: pembayaran honor $phId tidak ditemukan")
                if (presensiId !in presensiIds) errors.add("DetailPembayaranHonor $id: presensi $presensiId tidak ditemukan")
                if (!presensiInHonor.add(presensiId)) errors.add("DetailPembayaranHonor $id: presensi $presensiId dibayar lebih dari sekali")
                if (honor == null) errors.add("DetailPembayaranHonor $id: honor tidak valid")
                detailHonorList.add(DetailPembayaranHonor(id, phId, presensiId, honor ?: 0))
            }
            val koreksiList = mutableListOf<PembayaranHonorKoreksi>()
            val koreksiIds = mutableSetOf<String>()
            for (r in koreksiRows.first) {
                val id = r["id"].orEmpty(); val phId = r["pembayaran_honor_id"].orEmpty()
                val nominal = parseInt(r["nominal"].orEmpty())
                if (id.isBlank()) { errors.add("PembayaranHonorKoreksi: id wajib diisi."); continue }
                if (!koreksiIds.add(id)) { errors.add("PembayaranHonorKoreksi: ID duplikat $id"); continue }
                if (phId !in knownHonor) errors.add("PembayaranHonorKoreksi $id: pembayaran honor $phId tidak ditemukan")
                if (parseDate(r["tanggal"].orEmpty()) == null || r["tanggal"].orEmpty().isBlank()) errors.add("PembayaranHonorKoreksi $id: tanggal tidak valid")
                if (nominal == null) errors.add("PembayaranHonorKoreksi $id: nominal tidak valid")
                val created = parseDate(r["created_at"].orEmpty())
                if (created == null) errors.add("PembayaranHonorKoreksi $id: created_at tidak valid")
                koreksiList.add(PembayaranHonorKoreksi(id, phId, r["tanggal"].orEmpty(), nominal ?: 0, cleanCell(r["catatan"].orEmpty()), created ?: ""))
            }
            val settingList = settingRows.first.mapNotNull { r ->
                val k = r["key"].orEmpty()
                if (k.isBlank()) { errors.add("Pengaturan: key kosong."); null } else Pengaturan(k, cleanCell(r["value"].orEmpty()))
            }

            if (errors.isNotEmpty()) {
                return ImportReport(false, "Backup tidak bisa dipulihkan karena ada data yang tidak cocok. Data lama tidak berubah.", errors.distinct().take(30))
            }

            database.withTransaction {
                if (restore) {
                    dao.deleteAllDetailTagihan()
                    dao.deleteAllPembayaranTagihan()
                    dao.deleteAllTagihan()
                    dao.deleteAllDetailHonor()
                    dao.deleteAllKoreksiHonor()
                    dao.deleteAllPembayaranHonor()
                    dao.deleteAllPresensi()
                    dao.deleteAllKetidakhadiran()
                    dao.deleteAllPengecualian()
                    dao.deleteAllJadwal()
                    dao.deleteAllKompetensi()
                    dao.deleteAllKetersediaan()
                    dao.deleteAllMapel()
                    dao.deleteAllMurid()
                    dao.deleteAllTutor()
                    dao.clearKelas()
                    dao.clearSettings()
                }
                if (muridList.isNotEmpty()) dao.upsertMurid(muridList)
                if (tutorList.isNotEmpty()) dao.upsertTutor(tutorList)
                if (jenjangList.isNotEmpty()) dao.insertJenjang(jenjangList)
                if (kelasList.isNotEmpty()) dao.insertKelas(kelasList)
                if (mapelList.isNotEmpty()) dao.upsertMapel(mapelList)
                if (kompList.isNotEmpty()) dao.upsertKompetensi(kompList)
                if (ketList.isNotEmpty()) dao.upsertKetersediaan(ketList)
                if (jadwalList.isNotEmpty()) dao.upsertJadwal(jadwalList)
                if (pengecualianList.isNotEmpty()) dao.upsertPengecualian(pengecualianList)
                if (presensiList.isNotEmpty()) dao.upsertPresensi(presensiList)
                if (ketidakhadiranList.isNotEmpty()) dao.upsertKetidakhadiran(ketidakhadiranList)
                if (tagihanList.isNotEmpty()) dao.upsertTagihan(tagihanList)
                if (detailTagihanList.isNotEmpty()) dao.upsertDetailTagihan(detailTagihanList)
                if (bayarList.isNotEmpty()) dao.upsertPembayaranTagihan(bayarList)
                if (honorList.isNotEmpty()) dao.upsertPembayaranHonor(honorList)
                if (detailHonorList.isNotEmpty()) dao.upsertDetailPembayaranHonor(detailHonorList)
                if (koreksiList.isNotEmpty()) dao.upsertKoreksiHonor(koreksiList)
                if (settingList.isNotEmpty()) dao.putSettings(settingList)
            }

            val counts = mapOf(
                "murid" to muridList.size, "tutor" to tutorList.size, "jenjang" to jenjangList.size, "kelas" to kelasList.size, "mapel" to mapelList.size,
                "jadwal" to jadwalList.size, "presensi" to presensiList.size, "tagihan" to tagihanList.size,
                "pembayaran" to bayarList.size, "honor" to honorList.size, "pengecualian_sesi" to pengecualianList.size,
                "ketidakhadiran" to ketidakhadiranList.size
            )
            val msg = if (restore) "Data berhasil dipulihkan dari backup." else "Data berhasil ditambahkan dari backup."
            ImportReport(true, msg, emptyList(), counts)
        } catch (e: Exception) {
            ImportReport(false, "Pemulihan gagal. Data lama tidak berubah.", listOf(e.message ?: "Terjadi kesalahan saat memulihkan."))
        }
    }
}
