package com.lespri.app

import android.app.Application
import com.lespri.app.data.AppDatabase
import com.lespri.app.data.LespriRepository
import com.lespri.app.data.MigrationManager
import com.lespri.app.data.UserPrefs
import com.lespri.app.reminders.NotificationHelper
import com.lespri.app.reminders.WorkManagerReminderGateway

class LespriApp : Application() {
    lateinit var database: AppDatabase
    lateinit var repository: LespriRepository
    lateinit var prefs: UserPrefs
    lateinit var reminderGateway: WorkManagerReminderGateway

    override fun onCreate() {
        super.onCreate()
        NotificationHelper.ensureChannel(this)
        prefs = UserPrefs(this)

        // Backup programatis sebelum migrasi; restore otomatis bila pembukaan/migrasi gagal.
        MigrationManager.prepareBeforeOpen(this, AppDatabase.VERSION)
        database = try {
            val db = AppDatabase.build(this)
            db.openHelper.writableDatabase
            MigrationManager.onOpenSuccess(this)
            db
        } catch (e: Exception) {
            MigrationManager.onOpenFailure(this)
            val restored = AppDatabase.build(this)
            restored.openHelper.writableDatabase
            restored
        }

        repository = LespriRepository(this, database, prefs)
        reminderGateway = WorkManagerReminderGateway(this)
        repository.reminderGateway = reminderGateway
    }
}
