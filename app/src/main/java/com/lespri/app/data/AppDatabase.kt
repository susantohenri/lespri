package com.lespri.app.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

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
        const val VERSION = 2
        const val NAME = "lespri.db"

        /** Menambah tabel master kelas. Data murid tidak diubah. */
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("CREATE TABLE IF NOT EXISTS `kelas` (`id` INTEGER NOT NULL, `nama` TEXT NOT NULL, PRIMARY KEY(`id`))")
            }
        }

        fun build(context: Context): AppDatabase =
            Room.databaseBuilder(context.applicationContext, AppDatabase::class.java, NAME)
                .addMigrations(MIGRATION_1_2)
                .fallbackToDestructiveMigrationOnDowngrade(false)
                .build()
    }
}
