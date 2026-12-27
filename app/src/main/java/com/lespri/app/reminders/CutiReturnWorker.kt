package com.lespri.app.reminders

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.lespri.app.LespriApp
import com.lespri.app.domain.CutiLogic
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** Notifikasi lokal saat tanggal kembali cuti murid tiba. Tidak mengubah database. */
class CutiReturnWorker(appContext: Context, params: WorkerParameters) : CoroutineWorker(appContext, params) {
    override suspend fun doWork(): Result = withContext(Dispatchers.IO) {
        val muridId = inputData.getString(KEY_MURID_ID) ?: return@withContext Result.failure()
        val tanggal = inputData.getString(KEY_TANGGAL) ?: return@withContext Result.failure()
        val app = applicationContext as? LespriApp ?: return@withContext Result.failure()
        val murid = app.repository.dao.getMurid(muridId) ?: return@withContext Result.success()
        if (murid.status != CutiLogic.CUTI || murid.cutiKembali != tanggal) return@withContext Result.success()
        val title = "Cuti sudah berakhir"
        val message = "Cuti ${murid.nama} sudah berakhir. Buka Dashboard untuk mengaktifkan kembali murid."
        NotificationHelper.show(applicationContext, notifId(muridId), title, message, null)
        Result.success()
    }

    companion object {
        const val KEY_MURID_ID = "murid_id"
        const val KEY_TANGGAL = "tanggal_kembali"
        fun notifId(muridId: String): Int = "cutiReturn:$muridId".hashCode()
    }
}
