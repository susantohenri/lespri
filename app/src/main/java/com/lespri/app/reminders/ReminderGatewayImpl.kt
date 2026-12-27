package com.lespri.app.reminders

import android.content.Context
import androidx.core.app.NotificationManagerCompat
import androidx.work.Data
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import com.lespri.app.data.Jadwal
import com.lespri.app.data.Murid
import com.lespri.app.data.PengecualianSesi
import com.lespri.app.data.ReminderGateway
import com.lespri.app.domain.CutiLogic
import com.lespri.app.domain.PengecualianLogic
import com.lespri.app.domain.ReminderPlan
import java.time.Duration
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.util.concurrent.TimeUnit

class WorkManagerReminderGateway(private val context: Context) : ReminderGateway {

    private fun workName(type: String, jadwalId: String, tanggal: String, pengganti: Boolean, pengecualianId: String?): String =
        if (pengganti && !pengecualianId.isNullOrBlank()) "$type:$jadwalId:$tanggal:p:$pengecualianId"
        else "$type:$jadwalId:$tanggal"

    private fun enqueue(jadwal: Jadwal, plan: ReminderPlan, policy: ExistingWorkPolicy) {
        val tanggal = plan.tanggal.toString()
        val delay = Duration.between(LocalDateTime.now(), plan.waktu).toMillis()
        val data = Data.Builder()
            .putString(ReminderWorker.KEY_JADWAL_ID, jadwal.id)
            .putString(ReminderWorker.KEY_TYPE, plan.type)
            .putString(ReminderWorker.KEY_DATE, tanggal)
            .putBoolean(ReminderWorker.KEY_PENGGANTI, plan.pengganti)
            .putString(ReminderWorker.KEY_PENGECUALIAN_ID, plan.pengecualianId)
            .putString(ReminderWorker.KEY_JAM_MULAI, plan.jamMulai)
            .putString(ReminderWorker.KEY_JAM_SELESAI, plan.jamSelesai)
            .putString(ReminderWorker.KEY_TANGGAL_ASAL, plan.tanggalAsal)
            .putString(ReminderWorker.KEY_TUTOR_ID, plan.tutorId)
            .build()
        val request = OneTimeWorkRequestBuilder<ReminderWorker>()
            .setInitialDelay(maxOf(delay, 0), TimeUnit.MILLISECONDS)
            .setInputData(data)
            .addTag("jadwal:${jadwal.id}")
            .build()
        WorkManager.getInstance(context).enqueueUniqueWork(
            workName(plan.type, jadwal.id, tanggal, plan.pengganti, plan.pengecualianId), policy, request
        )
    }

    override fun cancelForJadwal(jadwalId: String) {
        WorkManager.getInstance(context).cancelAllWorkByTag("jadwal:$jadwalId")
    }

    override fun rescheduleForJadwal(jadwal: Jadwal, exceptions: List<PengecualianSesi>) {
        cancelForJadwal(jadwal.id)
        scheduleUpcoming(jadwal, exceptions, ExistingWorkPolicy.KEEP)
    }

    override fun reconcileAll(jadwalList: List<Jadwal>, exceptions: List<PengecualianSesi>) {
        val byJadwal = exceptions.groupBy { it.jadwalId }
        for (j in jadwalList) {
            if (j.deletedAt == null && j.status == "Aktif") {
                val ex = byJadwal[j.id].orEmpty()
                val hasTutor = j.tutorId != null || ex.any { it.jenis == PengecualianLogic.PINDAH && it.penggantiTutorId != null }
                if (hasTutor) scheduleUpcoming(j, ex, ExistingWorkPolicy.KEEP)
            }
        }
    }

    /** Jadwalkan rencana pengingat yang sudah dihitung (dipakai worker setelah remEnd). */
    fun schedulePlans(jadwal: Jadwal, plans: List<ReminderPlan>) {
        for (plan in plans) {
            val tutorId = if (plan.pengganti) (plan.tutorId ?: jadwal.tutorId) else jadwal.tutorId
            if (tutorId == null) continue
            enqueue(jadwal, plan, ExistingWorkPolicy.KEEP)
        }
    }

    private fun scheduleUpcoming(jadwal: Jadwal, exceptions: List<PengecualianSesi>, policy: ExistingWorkPolicy) {
        val plans = PengecualianLogic.nextRemindersWithExceptions(jadwal, exceptions, LocalDateTime.now())
        for (plan in plans) {
            val tutorId = if (plan.pengganti) (plan.tutorId ?: jadwal.tutorId) else jadwal.tutorId
            if (tutorId == null) continue
            enqueue(jadwal, plan, policy)
        }
    }

    override fun scheduleCutiReturn(muridId: String, tanggalKembali: String, namaMurid: String) {
        val date = CutiLogic.parseDate(tanggalKembali) ?: return
        val target = LocalDateTime.of(date, LocalTime.of(8, 0))
        if (!target.isAfter(LocalDateTime.now())) return
        val delay = Duration.between(LocalDateTime.now(), target).toMillis()
        val data = Data.Builder()
            .putString(CutiReturnWorker.KEY_MURID_ID, muridId)
            .putString(CutiReturnWorker.KEY_TANGGAL, tanggalKembali)
            .putString("nama_murid", namaMurid)
            .build()
        val request = OneTimeWorkRequestBuilder<CutiReturnWorker>()
            .setInitialDelay(maxOf(delay, 0), TimeUnit.MILLISECONDS)
            .setInputData(data)
            .addTag("cuti:$muridId")
            .build()
        WorkManager.getInstance(context).enqueueUniqueWork(
            "cutiReturn:$muridId", ExistingWorkPolicy.REPLACE, request
        )
    }

    override fun cancelCutiReturn(muridId: String) {
        WorkManager.getInstance(context).cancelAllWorkByTag("cuti:$muridId")
        NotificationManagerCompat.from(context).cancel(CutiReturnWorker.notifId(muridId))
    }

    override fun reconcileCuti(muridList: List<Murid>) {
        for (m in muridList) {
            val aktifCuti = m.deletedAt == null && m.status == CutiLogic.CUTI && !m.cutiKembali.isNullOrBlank()
            if (aktifCuti) {
                scheduleCutiReturn(m.id, m.cutiKembali!!, m.nama)
            } else {
                cancelCutiReturn(m.id)
            }
        }
    }

    override fun cancelAll() {
        WorkManager.getInstance(context).cancelAllWork()
    }

    companion object {
        fun sameTag(tag: String, jadwalId: String) = tag == "jadwal:$jadwalId"
    }
}
