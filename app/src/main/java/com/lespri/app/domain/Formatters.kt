package com.lespri.app.domain

import java.net.URLEncoder
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale

object Formats {
    private val HARI = arrayOf("Senin", "Selasa", "Rabu", "Kamis", "Jumat", "Sabtu", "Minggu")
    private val BULAN = arrayOf(
        "Jan", "Feb", "Mar", "Apr", "Mei", "Jun",
        "Jul", "Agu", "Sep", "Okt", "Nov", "Des"
    )

    /** 1 = Senin ... 7 = Minggu */
    fun namaHari(hari: Int): String = HARI.getOrElse(hari - 1) { "-" }

    /** Daftar nama hari unik dan urut naik, mis. [3,1,3,5] -> "Senin, Rabu, Jumat". */
    fun namaHariList(days: List<Int>): String =
        days.filter { it in 1..7 }.distinct().sorted().joinToString(", ") { namaHari(it) }

    fun rupiah(value: Int): String {
        val symbols = DecimalFormatSymbols(Locale("id", "ID")).apply {
            groupingSeparator = '.'
            decimalSeparator = ','
        }
        val format = DecimalFormat("#,##0", symbols)
        val sign = if (value < 0) "-" else ""
        return "${sign}Rp${format.format(kotlin.math.abs(value.toLong()))}"
    }

    /** Parse nominal Rupiah dari input pengguna. Mengembalikan null bila tidak ada angka. */
    fun parseRupiah(input: String): Int? {
        val digits = input.filter { it.isDigit() }
        if (digits.isEmpty()) return null
        val value = digits.toLongOrNull() ?: return null
        if (value > Int.MAX_VALUE) return null
        return value.toInt()
    }

    /** Parse nominal bertanda untuk koreksi (boleh negatif). */
    fun parseSignedRupiah(input: String): Int? {
        val trimmed = input.trim()
        val negative = trimmed.startsWith("-")
        val abs = parseRupiah(trimmed) ?: return null
        return if (negative) -abs else abs
    }

    fun tanggalIndonesia(iso: String): String {
        return try {
            val date = LocalDate.parse(iso.take(10))
            "${date.dayOfMonth} ${BULAN[date.monthValue - 1]} ${date.year}"
        } catch (e: Exception) {
            iso
        }
    }

    fun tanggalIndonesiaPanjang(iso: String): String {
        return try {
            val date = LocalDate.parse(iso.take(10))
            namaHari(date.dayOfWeek.value) + ", " + tanggalIndonesia(iso)
        } catch (e: Exception) {
            iso
        }
    }

    fun jam(t: String): String = if (t.length >= 5) t.take(5) else t

    fun isoDateTime(dt: LocalDateTime): String = dt.format(DateTimeFormatter.ISO_LOCAL_DATE_TIME)

    fun parseIsoDateTime(s: String): LocalDateTime? = try {
        LocalDateTime.parse(s)
    } catch (e: Exception) {
        try {
            LocalDate.parse(s.take(10)).atStartOfDay()
        } catch (e2: Exception) {
            null
        }
    }

    fun isoDate(date: LocalDate): String = date.toString()

    fun parseTime(t: String): LocalTime? = try {
        LocalTime.parse(t.take(5))
    } catch (e: Exception) {
        null
    }

    fun normalizePhone(raw: String): String? {
        var digits = raw.filter { it.isDigit() }
        if (digits.isEmpty()) return null
        digits = when {
            digits.startsWith("620") -> "62" + digits.drop(3)
            digits.startsWith("62") -> digits
            digits.startsWith("0") -> "62" + digits.drop(1)
            digits.startsWith("8") -> "62$digits"
            else -> digits
        }
        if (digits.startsWith("620")) digits = "62" + digits.drop(3)
        if (!digits.startsWith("62")) return null
        if (digits.length < 10 || digits.length > 15) return null
        return digits
    }

    fun waLink(phone: String, message: String): String? {
        val n = normalizePhone(phone) ?: return null
        val encoded = URLEncoder.encode(message, "UTF-8").replace("+", "%20")
        return "https://wa.me/$n?text=$encoded"
    }

    fun genId(prefix: String, number: Int): String = String.format(Locale.US, "%s-%04d", prefix, number)

    fun genInvoiceNumber(year: Int, number: Int): String = String.format(Locale.US, "INV-%d-%04d", year, number)
}
