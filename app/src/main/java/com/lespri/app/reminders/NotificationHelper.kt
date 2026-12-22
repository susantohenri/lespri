package com.lespri.app.reminders

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.lespri.app.MainActivity
import com.lespri.app.R

object NotificationHelper {
    const val CHANNEL_ID = "pengingat_jadwal"
    const val ACTION_COPY = "com.lespri.app.action.COPY_MESSAGE"
    const val EXTRA_MESSAGE = "message"
    const val EXTRA_WA_URL = "wa_url"
    const val EXTRA_NOTIF_ID = "notif_id"

    fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            if (manager.getNotificationChannel(CHANNEL_ID) == null) {
                val channel = NotificationChannel(
                    CHANNEL_ID, "Pengingat jadwal", NotificationManager.IMPORTANCE_HIGH
                ).apply { description = "Pengingat 30 menit sebelum sesi dan saat sesi selesai" }
                manager.createNotificationChannel(channel)
            }
        }
    }

    fun hasPermission(context: Context): Boolean =
        NotificationManagerCompat.from(context).areNotificationsEnabled()

    fun show(context: Context, notifId: Int, title: String, message: String, waUrl: String?) {
        ensureChannel(context)
        if (!hasPermission(context)) return
        val openIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val contentPending = PendingIntent.getActivity(
            context, notifId, openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val builder = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_launcher)
            .setContentTitle(title)
            .setContentText(message)
            .setStyle(NotificationCompat.BigTextStyle().bigText(message))
            .setAutoCancel(true)
            .setContentIntent(contentPending)
            .setPriority(NotificationCompat.PRIORITY_HIGH)

        if (waUrl != null) {
            val waIntent = Intent(Intent.ACTION_VIEW, Uri.parse(waUrl)).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            val waPending = PendingIntent.getActivity(
                context, notifId + 1000, waIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            builder.addAction(0, "Chat tutor", waPending)
        }
        val copyIntent = Intent(context, CopyMessageReceiver::class.java).apply {
            action = ACTION_COPY
            putExtra(EXTRA_MESSAGE, message)
        }
        val copyPending = PendingIntent.getBroadcast(
            context, notifId + 2000, copyIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        builder.addAction(0, "Salin pesan", copyPending)
        NotificationManagerCompat.from(context).notify(notifId, builder.build())
    }
}

class CopyMessageReceiver : android.content.BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val msg = intent.getStringExtra(NotificationHelper.EXTRA_MESSAGE) ?: return
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        clipboard.setPrimaryClip(ClipData.newPlainText("Pesan pengingat", msg))
        android.widget.Toast.makeText(context, "Pesan disalin", android.widget.Toast.LENGTH_SHORT).show()
    }
}
