package com.lespri.app.data

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "jenjang")
data class Jenjang(
    @PrimaryKey val id: Int,
    val nama: String
)

@Entity(tableName = "kelas")
data class Kelas(
    @PrimaryKey val id: Int,
    val nama: String
)

@Entity(
    tableName = "murid",
    indices = [Index("nama"), Index("telepon")]
)
data class Murid(
    @PrimaryKey val id: String,
    val nama: String,
    val jenjangId: Int? = null,
    val kelas: String = "",
    val alamat: String = "",
    val telepon: String = "",
    val catatan: String = "",
    val status: String = "Aktif",
    val createdAt: String,
    val deletedAt: String? = null,
    val namaWali: String = "",
    val cutiMulai: String? = null,
    val cutiKembali: String? = null
)

@Entity(tableName = "tutor", indices = [Index("nama")])
data class Tutor(
    @PrimaryKey val id: String,
    val nama: String,
    val telepon: String = "",
    val catatan: String = "",
    val domisili: String = "",
    val rekening: String = "",
    val status: String = "Aktif",
    val createdAt: String,
    val deletedAt: String? = null
)

@Entity(
    tableName = "kompetensi_tutor",
    foreignKeys = [
        ForeignKey(entity = Tutor::class, parentColumns = ["id"], childColumns = ["tutorId"], onDelete = ForeignKey.CASCADE),
        ForeignKey(entity = MataPelajaran::class, parentColumns = ["id"], childColumns = ["mapelId"], onDelete = ForeignKey.RESTRICT)
    ],
    indices = [Index("tutorId"), Index("mapelId"), Index(value = ["tutorId", "mapelId", "jenjangId"]), Index("jenjangId")]
)
data class KompetensiTutor(
    @PrimaryKey val id: String,
    val tutorId: String,
    val mapelId: String,
    val jenjangId: Int,
    val deletedAt: String? = null
)

@Entity(
    tableName = "ketersediaan_tutor",
    foreignKeys = [ForeignKey(entity = Tutor::class, parentColumns = ["id"], childColumns = ["tutorId"], onDelete = ForeignKey.CASCADE)],
    indices = [Index("tutorId")]
)
data class KetersediaanTutor(
    @PrimaryKey val id: String,
    val tutorId: String,
    val hari: Int,
    val jamMulai: String,
    val jamSelesai: String,
    val deletedAt: String? = null
)

@Entity(tableName = "mata_pelajaran", indices = [Index("nama")])
data class MataPelajaran(
    @PrimaryKey val id: String,
    val nama: String
)

@Entity(
    tableName = "jadwal",
    foreignKeys = [
        ForeignKey(entity = Murid::class, parentColumns = ["id"], childColumns = ["muridId"], onDelete = ForeignKey.RESTRICT),
        ForeignKey(entity = MataPelajaran::class, parentColumns = ["id"], childColumns = ["mapelId"], onDelete = ForeignKey.RESTRICT),
        ForeignKey(entity = Tutor::class, parentColumns = ["id"], childColumns = ["tutorId"], onDelete = ForeignKey.RESTRICT)
    ],
    indices = [Index("tutorId"), Index("muridId"), Index("mapelId")]
)
data class Jadwal(
    @PrimaryKey val id: String,
    val tutorId: String? = null,
    val muridId: String,
    val mapelId: String,
    val hari: Int,
    val jamMulai: String,
    val jamSelesai: String,
    val tarifMurid: Int,
    val honorTutor: Int,
    val lokasi: String = "",
    val status: String = "Aktif",
    val catatan: String = "",
    val createdAt: String,
    val deletedAt: String? = null,
    val nonaktifKarenaCuti: Boolean = false
)

@Entity(
    tableName = "ketidakhadiran",
    foreignKeys = [
        ForeignKey(entity = Jadwal::class, parentColumns = ["id"], childColumns = ["jadwalId"], onDelete = ForeignKey.RESTRICT),
        ForeignKey(entity = Murid::class, parentColumns = ["id"], childColumns = ["muridId"], onDelete = ForeignKey.RESTRICT)
    ],
    indices = [
        Index(value = ["jadwalId", "tanggal", "sesiKey"], unique = true),
        Index("muridId"),
        Index("tanggal")
    ]
)
data class Ketidakhadiran(
    @PrimaryKey val id: String,
    val jadwalId: String,
    val tanggal: String,
    val muridId: String,
    val status: String, // Izin | Sakit | Alpa
    val catatan: String = "",
    val createdAt: String,
    val sesiKey: String = "reguler"
)

@Entity(
    tableName = "presensi",
    foreignKeys = [
        ForeignKey(entity = Jadwal::class, parentColumns = ["id"], childColumns = ["jadwalId"], onDelete = ForeignKey.RESTRICT),
        ForeignKey(entity = Murid::class, parentColumns = ["id"], childColumns = ["muridId"], onDelete = ForeignKey.RESTRICT),
        ForeignKey(entity = MataPelajaran::class, parentColumns = ["id"], childColumns = ["mapelId"], onDelete = ForeignKey.RESTRICT)
    ],
    indices = [
        Index(value = ["jadwalId", "tanggal", "sesiKey"], unique = true),
        Index("muridId"), Index("tutorId"), Index("mapelId"), Index("tanggal")
    ]
)
data class Presensi(
    @PrimaryKey val id: String,
    val jadwalId: String,
    val tanggal: String,
    val muridId: String,
    val mapelId: String,
    val tutorId: String? = null,
    val tarifMurid: Int,
    val honorTutor: Int,
    val jamMulaiAktual: String = "",
    val jamSelesaiAktual: String = "",
    val catatan: String = "",
    val createdAt: String,
    val sesiKey: String = "reguler"
)

@Entity(
    tableName = "pengecualian_sesi",
    foreignKeys = [
        ForeignKey(entity = Jadwal::class, parentColumns = ["id"], childColumns = ["jadwalId"], onDelete = ForeignKey.RESTRICT)
    ],
    indices = [
        Index(value = ["jadwalId", "tanggal"], unique = true),
        Index("tanggal"),
        Index("penggantiTanggal")
    ]
)
data class PengecualianSesi(
    @PrimaryKey val id: String,
    val jadwalId: String,
    val tanggal: String,
    val jenis: String,
    val penggantiTanggal: String? = null,
    val penggantiJamMulai: String? = null,
    val penggantiJamSelesai: String? = null,
    val penggantiTutorId: String? = null,
    val penggantiTarif: Int? = null,
    val penggantiHonor: Int? = null,
    val penggantiLokasi: String? = null,
    val catatan: String = "",
    val riwayatPerubahan: String = "",
    val createdAt: String
)

@Entity(
    tableName = "tagihan",
    foreignKeys = [ForeignKey(entity = Murid::class, parentColumns = ["id"], childColumns = ["muridId"], onDelete = ForeignKey.RESTRICT)],
    indices = [Index(value = ["nomor"], unique = true), Index("muridId")]
)
data class Tagihan(
    @PrimaryKey val id: String,
    val nomor: String,
    val muridId: String,
    val periodeMulai: String,
    val periodeAkhir: String,
    val subtotal: Int,
    val total: Int,
    val catatan: String = "",
    val createdAt: String
)

@Entity(
    tableName = "detail_tagihan",
    foreignKeys = [
        ForeignKey(entity = Tagihan::class, parentColumns = ["id"], childColumns = ["tagihanId"], onDelete = ForeignKey.CASCADE),
        ForeignKey(entity = Presensi::class, parentColumns = ["id"], childColumns = ["presensiId"], onDelete = ForeignKey.RESTRICT)
    ],
    indices = [Index(value = ["presensiId"], unique = true), Index("tagihanId")]
)
data class DetailTagihan(
    @PrimaryKey val id: String,
    val tagihanId: String,
    val presensiId: String,
    val nilaiPertemuan: Int,
    val subtotal: Int
)

@Entity(
    tableName = "pembayaran_tagihan",
    foreignKeys = [ForeignKey(entity = Tagihan::class, parentColumns = ["id"], childColumns = ["tagihanId"], onDelete = ForeignKey.CASCADE)],
    indices = [Index("tagihanId")]
)
data class PembayaranTagihan(
    @PrimaryKey val id: String,
    val tagihanId: String,
    val tanggal: String,
    val nominal: Int,
    val catatan: String = ""
)

@Entity(
    tableName = "pembayaran_honor",
    foreignKeys = [ForeignKey(entity = Tutor::class, parentColumns = ["id"], childColumns = ["tutorId"], onDelete = ForeignKey.RESTRICT)],
    indices = [Index("tutorId")]
)
data class PembayaranHonor(
    @PrimaryKey val id: String,
    val tutorId: String,
    val tanggal: String,
    val total: Int
)

@Entity(
    tableName = "detail_pembayaran_honor",
    foreignKeys = [
        ForeignKey(entity = PembayaranHonor::class, parentColumns = ["id"], childColumns = ["pembayaranHonorId"], onDelete = ForeignKey.CASCADE),
        ForeignKey(entity = Presensi::class, parentColumns = ["id"], childColumns = ["presensiId"], onDelete = ForeignKey.RESTRICT)
    ],
    indices = [Index(value = ["presensiId"], unique = true), Index("pembayaranHonorId")]
)
data class DetailPembayaranHonor(
    @PrimaryKey val id: String,
    val pembayaranHonorId: String,
    val presensiId: String,
    val honor: Int
)

@Entity(
    tableName = "pembayaran_honor_koreksi",
    foreignKeys = [ForeignKey(entity = PembayaranHonor::class, parentColumns = ["id"], childColumns = ["pembayaranHonorId"], onDelete = ForeignKey.CASCADE)],
    indices = [Index("pembayaranHonorId")]
)
data class PembayaranHonorKoreksi(
    @PrimaryKey val id: String,
    val pembayaranHonorId: String,
    val tanggal: String,
    val nominal: Int,
    val catatan: String = "",
    val createdAt: String
)

@Entity(tableName = "pengaturan")
data class Pengaturan(
    @PrimaryKey val key: String,
    val value: String
)

data class SisaTagihanMurid(
    val muridId: String,
    val sisa: Int
)
