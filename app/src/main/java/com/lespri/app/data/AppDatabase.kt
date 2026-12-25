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

    /** DAO baca-baca untuk Asisten Lespri. Tidak mengubah skema atau versi database. */
    abstract fun helpReadOnlyDao(): HelpReadOnlyDao

    companion object {
        const val VERSION = 4
        const val NAME = "lespri.db"

        /** Menambah tabel master kelas. Data murid tidak diubah. */
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("CREATE TABLE IF NOT EXISTS `kelas` (`id` INTEGER NOT NULL, `nama` TEXT NOT NULL, PRIMARY KEY(`id`))")
            }
        }

        /** Menambah kolom wali opsional pada murid. Data murid lama tidak diubah. */
        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE `murid` ADD COLUMN `namaWali` TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE `murid` ADD COLUMN `teleponWali` TEXT NOT NULL DEFAULT ''")
            }
        }

        /** Menghapus kolom telepon wali dari murid. Nama wali dipertahankan. */
        val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("PRAGMA defer_foreign_keys = TRUE")
                db.execSQL("CREATE TABLE IF NOT EXISTS `murid_new` (`id` TEXT NOT NULL, `nama` TEXT NOT NULL, `jenjangId` INTEGER, `kelas` TEXT NOT NULL, `alamat` TEXT NOT NULL, `telepon` TEXT NOT NULL, `catatan` TEXT NOT NULL, `status` TEXT NOT NULL, `createdAt` TEXT NOT NULL, `deletedAt` TEXT, `namaWali` TEXT NOT NULL, PRIMARY KEY(`id`))")
                db.execSQL("INSERT INTO `murid_new` (`id`, `nama`, `jenjangId`, `kelas`, `alamat`, `telepon`, `catatan`, `status`, `createdAt`, `deletedAt`, `namaWali`) SELECT `id`, `nama`, `jenjangId`, `kelas`, `alamat`, `telepon`, `catatan`, `status`, `createdAt`, `deletedAt`, `namaWali` FROM `murid`")
                db.execSQL("DROP TABLE `murid`")
                db.execSQL("ALTER TABLE `murid_new` RENAME TO `murid`")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_murid_nama` ON `murid` (`nama`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_murid_telepon` ON `murid` (`telepon`)")
            }
        }

        fun build(context: Context): AppDatabase =
            Room.databaseBuilder(context.applicationContext, AppDatabase::class.java, NAME)
                .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4)
                .fallbackToDestructiveMigrationOnDowngrade(false)
                .build()
    }
}
