package com.lespri.app.reminders

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.lespri.app.LespriApp
import com.lespri.app.domain.Formats
import com.lespri.app.domain.PengecualianLogic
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
        val isPengganti = inputData.getBoolean(KEY_PENGGANTI, false)
        val pengecualianId = inputData.getString(KEY_PENGECUALIAN_ID)
        val app = applicationContext as? LespriApp ?: return@withContext Result.failure()
        val dao = app.repository.dao

        val jadwal = dao.getJadwalById(jadwalId) ?: return@withContext Result.success()
        if (jadwal.deletedAt != null || jadwal.status != "Aktif") return@withContext Result.success()

        // Tentukan jam efektif dan tutor sasaran; tolak bila pengecualian tidak lagi relevan.
        val jamMulai: String
        val jamSelesai: String
        val tutorId: String?
        if (isPengganti) {
            val e = pengecualianId?.let { dao.getPengecualianById(it) } ?: return@withContext Result.success()
            if (e.jadwalId != jadwalId || e.jenis != PengecualianLogic.PINDAH || e.penggantiTanggal != tanggalStr) {
                return@withContext Result.success()
            }
            jamMulai = PengecualianLogic.penggantiJamMulai(jadwal, e)
            jamSelesai = PengecualianLogic.penggantiJamSelesai(jadwal, e)
            tutorId = PengecualianLogic.effectivePenggantiTutor(jadwal, e)
        } else {
            // Tanggal asal yang dikecualikan: jangan tampilkan pengingat rutin.
            if (dao.countPengecualianByJadwalTanggal(jadwalId, tanggalStr) > 0) return@withContext Result.success()
            jamMulai = jadwal.jamMulai
            jamSelesai = jadwal.jamSelesai
            tutorId = jadwal.tutorId
        }
        val tutor = tutorId?.let { dao.getTutor(it) }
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
                "{jam:menit}" to Formats.jam(jamMulai)
            )
        )

        // Tampilkan hanya bila kemunculan masih relevan (belum lewat seluruh sesi).
        val endTime = Formats.parseTime(jamSelesai)
        val endDateTime = endTime?.let { LocalDateTime.of(occurrenceDate, it) }
        val stillRelevant = endDateTime != null && now.isBefore(endDateTime.plusHours(6)) && !occurrenceDate.isBefore(now.toLocalDate())
        if (stillRelevant) {
            val waUrl = Formats.waLink(phone, message)
            val notifKey = if (isPengganti && pengecualianId != null) "$type:$jadwalId:$tanggalStr:p:$pengecualianId" else "$type:$jadwalId:$tanggalStr"
            val notifId = notifKey.hashCode()
            val title = when {
                isPengganti && type == "rem30" -> "Pengingat sesi pengganti"
                isPengganti -> "Sesi pengganti selesai"
                type == "rem30" -> "Pengingat jadwal les"
                else -> "Sesi selesai"
            }
            NotificationHelper.show(applicationContext, notifId, title, message, waUrl)
        }

        // Setelah remEnd (atau rem30 yang terlewat), jadwalkan kemunculan berikutnya dengan pengecualian terbaru.
        if (type == "remEnd") {
            val exceptions = dao.getPengecualianByJadwal(jadwalId)
            val plans = PengecualianLogic.nextRemindersWithExceptions(jadwal, exceptions, now)
            app.reminderGateway.schedulePlans(jadwal, plans)
        }
        Result.success()
    }

    companion object {
        const val KEY_JADWAL_ID = "jadwal_id"
        const val KEY_TYPE = "type"
        const val KEY_DATE = "tanggal"
        const val KEY_PENGGANTI = "is_pengganti"
        const val KEY_PENGECUALIAN_ID = "pengecualian_id"
        const val KEY_JAM_MULAI = "jam_mulai"
        const val KEY_JAM_SELESAI = "jam_selesai"
        const val KEY_TANGGAL_ASAL = "tanggal_asal"
        const val KEY_TUTOR_ID = "tutor_pengganti_id"
    }
}
