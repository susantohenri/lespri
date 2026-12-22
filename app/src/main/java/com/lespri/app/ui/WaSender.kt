package com.lespri.app.ui

import android.content.Context
import android.content.Intent
import android.net.Uri
import com.lespri.app.domain.Formats

object WaSender {
    fun open(context: Context, phone: String, message: String, onError: (String) -> Unit) {
        val link = Formats.waLink(phone, message)
        if (link == null) {
            onError("Nomor WhatsApp tidak valid. Aksi WhatsApp dinonaktifkan sampai nomor diperbaiki.")
            return
        }
        try {
            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(link)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        } catch (e: Exception) {
            onError("WhatsApp tidak tersedia. Pesan dapat disalin manual: $message")
        }
    }

    fun copy(context: Context, message: String) {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
        clipboard.setPrimaryClip(android.content.ClipData.newPlainText("Pesan WhatsApp", message))
    }
}
