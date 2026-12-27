package com.lespri.app.domain

/**
 * Teks ringkasan header accordion halaman detail.
 * Hanya memakai angka/status yang memang tampil di layar (tanpa nomor HP, rekening, atau alamat).
 */
object DetailRingkasan {
    fun jadwal(jumlah: Int, aktif: Int): String =
        if (jumlah == 0) "Belum ada jadwal" else "$jumlah jadwal · $aktif aktif"

    fun kehadiran(hadir: Int, izin: Int, sakit: Int, alpa: Int): String =
        "Hadir $hadir · Izin $izin · Sakit $sakit · Alpa $alpa"

    fun riwayat(jumlah: Int): String =
        if (jumlah == 0) "Belum ada riwayat" else "$jumlah catatan"

    fun tagihan(jumlah: Int, belumLunas: Int): String =
        if (jumlah == 0) "Belum ada tagihan" else "$jumlah tagihan · $belumLunas belum lunas"

    fun kompetensi(jumlah: Int): String =
        if (jumlah == 0) "Belum ada kompetensi" else "$jumlah kompetensi"

    fun ketersediaan(jumlah: Int): String =
        if (jumlah == 0) "Belum ada slot" else "$jumlah slot"

    fun jadwalCocok(jumlah: Int): String =
        if (jumlah == 0) "Tidak ada yang cocok" else "$jumlah jadwal cocok"

    fun jadwalMendatang(jumlah: Int): String =
        if (jumlah == 0) "Belum ada jadwal aktif" else "$jumlah jadwal aktif"

    fun pembayaranHonor(jumlah: Int): String =
        if (jumlah == 0) "Belum ada pembayaran" else "$jumlah pembayaran"

    fun pengecualian(jumlah: Int): String =
        if (jumlah == 0) "Belum ada" else "$jumlah pengecualian"

    fun rincianPertemuan(jumlah: Int): String = "$jumlah pertemuan"

    fun riwayatPembayaran(jumlah: Int, dibayar: String): String =
        if (jumlah == 0) "Belum ada pembayaran" else "$jumlah pembayaran · Dibayar $dibayar"

    fun tagihanDetail(statusBayar: String, sisa: String): String =
        if (statusBayar == Billing.STATUS_LUNAS) statusBayar else "$statusBayar · Sisa $sisa"
}
