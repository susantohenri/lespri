package com.lespri.app.data

import android.content.Context
import java.io.File
import java.io.RandomAccessFile
import java.nio.ByteBuffer

/**
 * Backup database lokal secara programatis sebelum migrasi, dan restore otomatis bila migrasi gagal.
 * Versi skema dibaca dari header SQLite (offset 60, 4 byte big-endian).
 */
object MigrationManager {
    private const val BACKUP_SUFFIX = "-pre-migration.bak"
    private const val FLAG_FILE = "migration_pending"

    fun dbFile(context: Context): File = context.getDatabasePath(AppDatabase.NAME)
    fun backupFile(context: Context): File = context.getDatabasePath(AppDatabase.NAME + BACKUP_SUFFIX)
    fun flagFile(context: Context): File = File(context.filesDir, FLAG_FILE)

    fun readSchemaVersion(file: File): Int? {
        if (!file.exists()) return null
        return try {
            RandomAccessFile(file, "r").use { raf ->
                raf.seek(60)
                val bytes = ByteArray(4)
                if (raf.read(bytes) < 4) return null
                ByteBuffer.wrap(bytes).int
            }
        } catch (e: Exception) {
            null
        }
    }

    /** Salin file database (+ wal/shm) ke backup. Mengembalikan true bila backup dibuat. */
    fun backupDatabase(context: Context): Boolean {
        val db = dbFile(context)
        if (!db.exists()) return false
        return try {
            val target = backupFile(context)
            if (target.exists()) target.delete()
            db.copyTo(target, overwrite = true)
            for (suffix in listOf("-wal", "-shm")) {
                val side = File(db.path + suffix)
                if (side.exists()) side.copyTo(File(target.path + suffix), overwrite = true)
            }
            true
        } catch (e: Exception) {
            false
        }
    }

    fun restoreBackup(context: Context): Boolean {
        val bak = backupFile(context)
        val db = dbFile(context)
        if (!bak.exists()) return false
        return try {
            bak.copyTo(db, overwrite = true)
            for (suffix in listOf("-wal", "-shm")) {
                val side = File(bak.path + suffix)
                val target = File(db.path + suffix)
                if (side.exists()) side.copyTo(target, overwrite = true) else if (target.exists()) target.delete()
            }
            true
        } catch (e: Exception) {
            false
        }
    }

    fun clearBackup(context: Context) {
        backupFile(context).delete()
        for (suffix in listOf("-wal", "-shm")) File(backupFile(context).path + suffix).delete()
        flagFile(context).delete()
    }

    /** Dipanggil sebelum database dibuka. Mengembalikan status: ada migrasi yang perlu backup. */
    fun prepareBeforeOpen(context: Context, targetVersion: Int): Boolean {
        val db = dbFile(context)
        if (!db.exists()) return false
        // Pemulihan bila percobaan sebelumnya gagal.
        if (flagFile(context).exists()) {
            restoreBackup(context)
            flagFile(context).delete()
            return false
        }
        val current = readSchemaVersion(db) ?: return false
        if (current < targetVersion) {
            if (backupDatabase(context)) {
                flagFile(context).createNewFile()
                return true
            }
        }
        return false
    }

    /** Setelah database berhasil dibuka: migrasi sukses, hapus backup dan flag. */
    fun onOpenSuccess(context: Context) {
        if (flagFile(context).exists()) {
            clearBackup(context)
        }
    }

    fun onOpenFailure(context: Context): Boolean {
        val restored = restoreBackup(context)
        flagFile(context).delete()
        return restored
    }
}
