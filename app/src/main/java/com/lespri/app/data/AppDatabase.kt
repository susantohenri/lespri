package com.lespri.app.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        Jenjang::class,
        Murid::class,
        Tutor::class,
        KompetensiTutor::class,
        KetersediaanTutor::class,
        MataPelajaran::class,
        Jadwal::class,
        Presensi::class,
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

    companion object {
        const val VERSION = 1
        const val NAME = "lespri.db"

        fun build(context: Context): AppDatabase =
            Room.databaseBuilder(context.applicationContext, AppDatabase::class.java, NAME)
                .fallbackToDestructiveMigrationOnDowngrade(false)
                .build()
    }
}
