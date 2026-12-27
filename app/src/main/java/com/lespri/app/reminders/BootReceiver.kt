package com.lespri.app.reminders

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.lespri.app.LespriApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val app = context.applicationContext as? LespriApp ?: return
        val pending = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                app.repository.ensureSeeded()
                app.reminderGateway.reconcileAll(app.repository.dao.getJadwal(), app.repository.dao.getPengecualian())
                app.reminderGateway.reconcileCuti(app.repository.dao.getAllMuridAny())
            } finally {
                pending.finish()
            }
        }
    }
}
