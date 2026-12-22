package com.lespri.app.domain

import java.security.MessageDigest

object CsvUtil {
    private val FORMULA_PREFIX = charArrayOf('=', '+', '@', '\t', '\r')

    /** Sanitasi sel yang berpotensi menjadi formula berbahaya saat dibuka di spreadsheet. */
    fun sanitize(value: String): String {
        if (value.isEmpty()) return value
        val first = value[0]
        val isNumber = value.toDoubleOrNull() != null
        if (first in FORMULA_PREFIX || (first == '-' && !isNumber)) {
            return "'$value"
        }
        return value
    }

    fun escape(value: String): String {
        val safe = sanitize(value)
        val needsQuote = safe.any { it == ',' || it == '"' || it == '\n' || it == '\r' }
        return if (needsQuote) "\"" + safe.replace("\"", "\"\"") + "\"" else safe
    }

    fun line(values: List<String>): String = values.joinToString(",") { escape(it) }

    /** Parser CSV sederhana yang mendukung tanda kutip ganda dan baris baru di dalam kutip. */
    fun parse(text: String): List<List<String>> {
        val rows = mutableListOf<List<String>>()
        var row = mutableListOf<String>()
        val field = StringBuilder()
        var inQuotes = false
        var i = 0
        val s = text.removePrefix("\uFEFF")
        while (i < s.length) {
            val c = s[i]
            if (inQuotes) {
                if (c == '"') {
                    if (i + 1 < s.length && s[i + 1] == '"') {
                        field.append('"'); i++
                    } else inQuotes = false
                } else field.append(c)
            } else {
                when (c) {
                    '"' -> inQuotes = true
                    ',' -> { row.add(field.toString()); field.setLength(0) }
                    '\r' -> { /* abaikan */ }
                    '\n' -> {
                        row.add(field.toString()); field.setLength(0)
                        if (row.any { it.isNotEmpty() }) rows.add(row)
                        row = mutableListOf()
                    }
                    else -> field.append(c)
                }
            }
            i++
        }
        if (field.isNotEmpty() || row.isNotEmpty()) {
            row.add(field.toString())
            if (row.any { it.isNotEmpty() }) rows.add(row)
        }
        return rows
    }

    fun sha256(bytes: ByteArray): String {
        val md = MessageDigest.getInstance("SHA-256")
        return md.digest(bytes).joinToString("") { "%02x".format(it) }
    }
}

object EmptyState {
    /** Database dianggap benar-benar kosong bila belum ada data aktif tersimpan. */
    fun isDatabaseEmpty(
        murid: Int,
        tutor: Int,
        mapel: Int,
        jadwal: Int,
        presensi: Int,
        tagihan: Int
    ): Boolean = murid == 0 && tutor == 0 && mapel == 0 && jadwal == 0 && presensi == 0 && tagihan == 0
}
