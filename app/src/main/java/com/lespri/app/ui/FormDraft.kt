package com.lespri.app.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember

/**
 * Draft isian form di memori aplikasi.
 *
 * Nilai yang sedang tampil ditampung di [pending] dan baru disalin ke [drafts]
 * ketika pengguna berpindah lewat menu bawah atau menu titik tiga ([commit]).
 * Draft dihapus saat form berhasil disimpan.
 */
class FormDraftStore {
    private val drafts = mutableMapOf<String, Any?>()
    private val pending = linkedMapOf<String, () -> Any?>()

    fun putPending(key: String, getter: () -> Any?) {
        pending[key] = getter
    }

    fun removePending(key: String) {
        pending.remove(key)
    }

    /** Salin semua isian form yang sedang tampil ke penyimpanan draft. */
    fun commit() {
        for ((key, getter) in pending.toMap()) {
            drafts[key] = getter()
        }
    }

    fun get(key: String): Any? = drafts[key]

    fun put(key: String, value: Any?) {
        drafts[key] = value
    }

    fun clearKey(key: String) {
        drafts.remove(key)
    }

    fun clearPrefix(prefix: String) {
        drafts.keys.filter { it.startsWith(prefix) }.forEach { drafts.remove(it) }
    }

    fun clearAll() {
        drafts.clear()
    }
}

@Suppress("UNCHECKED_CAST")
@Composable
fun <T> rememberFormDraft(store: FormDraftStore, key: String, initial: () -> T): MutableState<T> {
    val state = remember(key) { mutableStateOf((store.get(key) as? T) ?: initial()) }
    DisposableEffect(key) {
        store.putPending(key) { state.value }
        onDispose { store.removePending(key) }
    }
    return state
}
