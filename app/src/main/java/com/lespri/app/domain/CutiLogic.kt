package com.lespri.app.domain

import java.time.LocalDate

/** Aturan status murid dan cuti sementara (GAP-10). */
object CutiLogic {
    const val AKTIF = "Aktif"
    const val CUTI = "Cuti"
    const val NONAKTIF = "Nonaktif"
    val VALID_STATUS = listOf(AKTIF, CUTI, NONAKTIF)

    fun validStatusMurid(status: String): Boolean = status in VALID_STATUS

    fun parseDate(iso: String?): LocalDate? = try {
        if (iso.isNullOrBlank()) null else LocalDate.parse(iso.take(10))
    } catch (e: Exception) {
        null
    }

    /** Validasi tanggal kembali saat mulai cuti: wajib valid dan setelah hari ini (minimal H+1). */
    fun validasiMulaiCuti(tanggalKembali: String, today: LocalDate): String? {
        val kembali = parseDate(tanggalKembali) ?: return if (tanggalKembali.isBlank()) {
            "Tanggal kembali wajib diisi."
        } else {
            "Tanggal kembali tidak valid."
        }
        if (!kembali.isAfter(today)) return "Tanggal kembali harus setelah hari ini."
        return null
    }

    /** Validasi tanggal kembali saat mengubah cuti: tidak sebelum hari ini dan tetap setelah cutiMulai. */
    fun validasiUbahTanggalKembali(tanggalKembali: String, cutiMulai: String?, today: LocalDate): String? {
        val kembali = parseDate(tanggalKembali) ?: return if (tanggalKembali.isBlank()) {
            "Tanggal kembali wajib diisi."
        } else {
            "Tanggal kembali tidak valid."
        }
        if (kembali.isBefore(today)) return "Tanggal kembali tidak boleh sebelum hari ini."
        val mulai = parseDate(cutiMulai)
        if (mulai != null && !kembali.isAfter(mulai)) return "Tanggal kembali harus setelah tanggal mulai cuti."
        return null
    }

    /** True bila tanggal kembali sudah tiba atau terlewat dibanding hari ini. */
    fun cutiSudahBerakhir(cutiKembali: String?, today: LocalDate): Boolean {
        val kembali = parseDate(cutiKembali) ?: return false
        return !kembali.isAfter(today)
    }

    /** Label status cuti untuk daftar/detail, mis. `Cuti sampai 31 Jan 2027`. */
    fun labelCuti(cutiKembali: String?): String {
        val kembali = parseDate(cutiKembali) ?: return CUTI
        return "Cuti sampai ${Formats.tanggalIndonesia(kembali.toString())}"
    }
}
