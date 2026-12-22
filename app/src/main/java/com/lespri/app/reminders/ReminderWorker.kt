package com.lespri.app.reminders

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.lespri.app.LespriApp
import com.lespri.app.domain.Formats
import com.lespri.app.domain.ScheduleLogic
import com.lespri.app.domain.WaTemplates
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.time.LocalDate
import java.time.LocalDateTime

class ReminderWorker(appContext: Context, params: WorkerParameters) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result = withContext(Dispatchers.IO) {
        val jadwalId = inputData.getString(KEY_JADWAL_ID) ?: return@withContext Result.failure()
        val type = inputData.getString(KEY_TYPE) ?: return@withContext Result.failure()
        val tanggalStr = inputData.getString(KEY_DATE) ?: return@withContext Result.failure()
        val app = applicationContext as? LespriApp ?: return@withContext Result.failure()
        val dao = app.repository.dao

        val jadwal = dao.getJadwalById(jadwalId) ?: return@withContext Result.success()
        if (jadwal.deletedAt != null || jadwal.status != "Aktif") return@withContext Result.success()
        val tutor = jadwal.tutorId?.let { dao.getTutor(it) }
        if (tutor == null || tutor.status != "Aktif") return@withContext Result.success()
        val phone = Formats.normalizePhone(tutor.telepon) ?: return@withContext Result.success()
        val murid = dao.getMurid(jadwal.muridId) ?: return@withContext Result.success()
        val lokasi = jadwal.lokasi.ifBlank { murid.alamat }

        val occurrenceDate = try { LocalDate.parse(tanggalStr) } catch (e: Exception) { return@withContext Result.success() }
        val now = LocalDateTime.now()

        val key = if (type == "rem30") WaTemplates.KEY_PENGINGAT_30 else WaTemplates.KEY_PENGINGAT_AKHIR
        val template = app.repository.template(key)
        val message = WaTemplates.render(
            template,
            mapOf(
                "{nama_tutor}" to tutor.nama,
                "{nama_murid}" to murid.nama,
                "{lokasi}" to lokasi,
                "{jam:menit}" to Formats.jam(jadwal.jamMulai)
            )
        )

        // Tampilkan hanya bila kemunculan masih relevan (belum lewat seluruh sesi).
        val endTime = Formats.parseTime(jadwal.jamSelesai)
        val endDateTime = endTime?.let { LocalDateTime.of(occurrenceDate, it) }
        val stillRelevant = endDateTime != null && now.isBefore(endDateTime.plusHours(6)) && !occurrenceDate.isBefore(now.toLocalDate())
        if (stillRelevant) {
            val waUrl = Formats.waLink(phone, message)
            val notifId = "$type:$jadwalId:$tanggalStr".hashCode()
            val title = if (type == "rem30") "Pengingat jadwal les" else "Sesi selesai"
            NotificationHelper.show(applicationContext, notifId, title, message, waUrl)
        }

        // Setelah remEnd (atau rem30 yang terlewat), jadwalkan kemunculan minggu berikutnya.
        if (type == "remEnd") {
            val plans = ScheduleLogic.nextReminders(jadwal.hari, jadwal.jamMulai, jadwal.jamSelesai, now)
            app.reminderGateway.scheduleNext(jadwal, plans)
        }
        Result.success()
    }

    companion object {
        const val KEY_JADWAL_ID = "jadwal_id"
        const val KEY_TYPE = "type"
        const val KEY_DATE = "tanggal"
    }
}
