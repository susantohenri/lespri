package com.lespri.app.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        Jenjang::class,
        Kelas::class,
        Murid::class,
        Tutor::class,
        KompetensiTutor::class,
        KetersediaanTutor::class,
        MataPelajaran::class,
        Jadwal::class,
        Presensi::class,
        PengecualianSesi::class,
        Tagihan::class,
        DetailTagihan::class,
        PembayaranTagihan::class,
        PembayaranHonor::class,
        DetailPembayaranHonor::class,
        PembayaranHonorKoreksi::class,
        Pengaturan::class
    ],
    version = AppDatabase.VERSION,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun dao(): LespriDao

    /** DAO baca-baca untuk Asisten Lespri. Tidak mengubah skema atau versi database. */
    abstract fun helpReadOnlyDao(): HelpReadOnlyDao

    companion object {
        /**
         * Versi skema 5: kolom `sesiKey` di `presensi` (kunci unik `(jadwalId, tanggal, sesiKey)`)
         * dan tabel `pengecualian_sesi` untuk GAP-05 (keputusan #14: tanpa migrasi data lama).
         */
        const val VERSION = 5
        const val NAME = "lespri.db"

        fun build(context: Context): AppDatabase =
            Room.databaseBuilder(context.applicationContext, AppDatabase::class.java, NAME)
                .fallbackToDestructiveMigration()
                .build()
    }
}
