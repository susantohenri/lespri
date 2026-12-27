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
        Ketidakhadiran::class,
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
         * Versi skema 6: tabel `ketidakhadiran` (GAP-06), kolom cuti di `murid` dan
         * `nonaktifKarenaCuti` di `jadwal` (GAP-10). Migrasi `5 → 6` menjaga data lama.
         */
        const val VERSION = 6
        const val NAME = "lespri.db"

        val MIGRATION_5_6 = object : androidx.room.migration.Migration(5, 6) {
            override fun migrate(db: androidx.sqlite.db.SupportSQLiteDatabase) {
                db.execSQL("CREATE TABLE IF NOT EXISTS `ketidakhadiran` (" +
                    "`id` TEXT NOT NULL, " +
                    "`jadwalId` TEXT NOT NULL, " +
                    "`tanggal` TEXT NOT NULL, " +
                    "`muridId` TEXT NOT NULL, " +
                    "`status` TEXT NOT NULL, " +
                    "`catatan` TEXT NOT NULL, " +
                    "`createdAt` TEXT NOT NULL, " +
                    "`sesiKey` TEXT NOT NULL DEFAULT 'reguler', " +
                    "PRIMARY KEY(`id`), " +
                    "FOREIGN KEY(`jadwalId`) REFERENCES `jadwal`(`id`) ON UPDATE NO ACTION ON DELETE RESTRICT, " +
                    "FOREIGN KEY(`muridId`) REFERENCES `murid`(`id`) ON UPDATE NO ACTION ON DELETE RESTRICT)")
                db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_ketidakhadiran_jadwalId_tanggal_sesiKey` ON `ketidakhadiran` (`jadwalId`, `tanggal`, `sesiKey`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_ketidakhadiran_muridId` ON `ketidakhadiran` (`muridId`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_ketidakhadiran_tanggal` ON `ketidakhadiran` (`tanggal`)")
                db.execSQL("ALTER TABLE `murid` ADD COLUMN `cutiMulai` TEXT")
                db.execSQL("ALTER TABLE `murid` ADD COLUMN `cutiKembali` TEXT")
                db.execSQL("ALTER TABLE `jadwal` ADD COLUMN `nonaktifKarenaCuti` INTEGER NOT NULL DEFAULT 0")
            }
        }

        fun build(context: Context): AppDatabase =
            Room.databaseBuilder(context.applicationContext, AppDatabase::class.java, NAME)
                .addMigrations(MIGRATION_5_6)
                .fallbackToDestructiveMigration()
                .build()
    }
}
