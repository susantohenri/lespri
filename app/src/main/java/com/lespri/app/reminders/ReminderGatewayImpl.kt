package com.lespri.app.reminders

import android.app.PendingIntent
import android.content.Context
import androidx.work.Data
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import com.lespri.app.data.Jadwal
import com.lespri.app.data.ReminderGateway
import com.lespri.app.domain.Formats
import com.lespri.app.domain.ScheduleLogic
import java.time.Duration
import java.time.LocalDateTime
import java.util.concurrent.TimeUnit

class WorkManagerReminderGateway(private val context: Context) : ReminderGateway {

    private fun workName(type: String, jadwalId: String, tanggal: String) = "$type:$jadwalId:$tanggal"

    private fun enqueue(jadwal: Jadwal, type: String, tanggal: String, waktu: LocalDateTime, policy: ExistingWorkPolicy) {
        val delay = Duration.between(LocalDateTime.now(), waktu).toMillis()
        val data = Data.Builder()
            .putString(ReminderWorker.KEY_JADWAL_ID, jadwal.id)
            .putString(ReminderWorker.KEY_TYPE, type)
            .putString(ReminderWorker.KEY_DATE, tanggal)
            .build()
        val request = OneTimeWorkRequestBuilder<ReminderWorker>()
            .setInitialDelay(maxOf(delay, 0), TimeUnit.MILLISECONDS)
            .setInputData(data)
            .addTag("jadwal:${jadwal.id}")
            .build()
        WorkManager.getInstance(context).enqueueUniqueWork(
            workName(type, jadwal.id, tanggal), policy, request
        )
    }

    override fun cancelForJadwal(jadwalId: String) {
        WorkManager.getInstance(context).cancelAllWorkByTag("jadwal:$jadwalId")
    }

    override fun rescheduleForJadwal(jadwal: Jadwal) {
        cancelForJadwal(jadwal.id)
        scheduleUpcoming(jadwal, ExistingWorkPolicy.KEEP)
    }

    override fun reconcileAll(jadwalList: List<Jadwal>) {
        for (j in jadwalList) {
            if (j.deletedAt == null && j.status == "Aktif" && j.tutorId != null) {
                scheduleUpcoming(j, ExistingWorkPolicy.KEEP)
            }
        }
    }

    private fun scheduleUpcoming(jadwal: Jadwal, policy: ExistingWorkPolicy) {
        val plans = ScheduleLogic.nextReminders(jadwal.hari, jadwal.jamMulai, jadwal.jamSelesai, LocalDateTime.now())
        for (plan in plans) {
            enqueue(jadwal, plan.type, plan.tanggal.toString(), plan.waktu, policy)
        }
    }

    fun scheduleNext(jadwal: Jadwal, plans: List<com.lespri.app.domain.ReminderPlan>) {
        for (plan in plans) {
            enqueue(jadwal, plan.type, plan.tanggal.toString(), plan.waktu, ExistingWorkPolicy.KEEP)
        }
    }

    override fun cancelAll() {
        WorkManager.getInstance(context).cancelAllWork()
    }

    companion object {
        fun sameTag(tag: String, jadwalId: String) = tag == "jadwal:$jadwalId"
    }
}
