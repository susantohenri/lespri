package com.lespri.app.domain

object WaTemplates {
    const val KEY_PENGINGAT_30 = "pengingat_30_menit_template"
    const val KEY_PENGINGAT_AKHIR = "pengingat_akhir_sesi_template"
    const val KEY_TAGIHAN = "tagihan_template"
    const val KEY_KONFIRMASI_BAYAR = "konfirmasi_pembayaran_template"
    const val KEY_KONFIRMASI_HONOR = "konfirmasi_honor_template"
    const val KEY_TANYA_AI_DISCLOSURE = "tanya_ai_disclosure_accepted"

    const val DEFAULT_PENGINGAT_30 =
        "halo kak {nama_tutor}, jangan lupa hari ini jam {jam:menit} ada jadwal mengajar {nama_murid} di {lokasi}"
    const val DEFAULT_PENGINGAT_AKHIR =
        "halo kak {nama_tutor}, setelah selesai sesi, jangan lupa absen sesuai format"
    const val DEFAULT_TAGIHAN =
        "halo kak, tagihan les {nama_murid} periode {tanggal_awal} sampai {tanggal_akhir} sebesar {total} sudah terbit. Nomor tagihan: {nomor_invoice}. Terima kasih."
    const val DEFAULT_KONFIRMASI_BAYAR =
        "halo kak, pembayaran tagihan {nama_murid} nomor {nomor_invoice} sebesar {nominal} sudah kami terima pada {tanggal_bayar}. Sisa tagihan: {sisa_tagihan}. Terima kasih."
    const val DEFAULT_KONFIRMASI_HONOR =
        "halo kak {nama_tutor}, honor mengajar {jumlah_sesi} sesi periode {tanggal_awal} sampai {tanggal_akhir} sebesar {total} sudah kami bayarkan pada {tanggal_bayar}. Terima kasih."

    data class TemplateDef(
        val key: String,
        val judul: String,
        val default: String,
        val placeholder: List<Pair<String, String>>
    )

    val all = listOf(
        TemplateDef(
            KEY_PENGINGAT_30,
            "Pengingat 30 menit sebelum sesi",
            DEFAULT_PENGINGAT_30,
            listOf(
                "{nama_tutor}" to "nama tutor pada jadwal",
                "{nama_murid}" to "nama murid pada jadwal",
                "{lokasi}" to "teks Lokasi Belajar jadwal (default alamat murid bila tidak diubah)",
                "{jam:menit}" to "jam mulai jadwal format 24 jam HH:mm, misalnya 15:30"
            )
        ),
        TemplateDef(
            KEY_PENGINGAT_AKHIR,
            "Pengingat saat sesi selesai",
            DEFAULT_PENGINGAT_AKHIR,
            listOf(
                "{nama_tutor}" to "nama tutor pada jadwal",
                "{nama_murid}" to "nama murid pada jadwal",
                "{lokasi}" to "teks Lokasi Belajar jadwal (default alamat murid bila tidak diubah)",
                "{jam:menit}" to "jam mulai jadwal format 24 jam HH:mm, misalnya 15:30"
            )
        ),
        TemplateDef(
            KEY_TAGIHAN,
            "Tagihan",
            DEFAULT_TAGIHAN,
            listOf(
                "{nama_murid}" to "nama murid pada tagihan",
                "{nomor_invoice}" to "nomor invoice tagihan",
                "{tanggal_awal}" to "tanggal sesi pertama pada tagihan, format tanggal Indonesia",
                "{tanggal_akhir}" to "tanggal sesi terakhir pada tagihan, format tanggal Indonesia",
                "{total}" to "total tagihan dalam Rupiah, misalnya Rp1.200.000"
            )
        ),
        TemplateDef(
            KEY_KONFIRMASI_BAYAR,
            "Konfirmasi pembayaran murid",
            DEFAULT_KONFIRMASI_BAYAR,
            listOf(
                "{nama_murid}" to "nama murid pada tagihan",
                "{nomor_invoice}" to "nomor invoice tagihan",
                "{nominal}" to "nominal pembayaran yang dicatat, dalam Rupiah",
                "{tanggal_bayar}" to "tanggal pembayaran pada record, format tanggal Indonesia",
                "{sisa_tagihan}" to "sisa tagihan setelah pembayaran ini; Rp0 jika sudah lunas atau lebih bayar"
            )
        ),
        TemplateDef(
            KEY_KONFIRMASI_HONOR,
            "Konfirmasi honor tutor",
            DEFAULT_KONFIRMASI_HONOR,
            listOf(
                "{nama_tutor}" to "nama tutor pada pembayaran honor",
                "{jumlah_sesi}" to "jumlah sesi dalam pembayaran honor",
                "{tanggal_awal}" to "tanggal sesi paling awal dalam pembayaran",
                "{tanggal_akhir}" to "tanggal sesi paling akhir dalam pembayaran",
                "{total}" to "total pembayaran honor setelah koreksi dalam Rupiah",
                "{tanggal_bayar}" to "tanggal pembayaran honor, format tanggal Indonesia"
            )
        )
    )

    fun def(key: String): TemplateDef = all.first { it.key == key }

    fun render(template: String, values: Map<String, String>): String {
        var result = template
        for ((k, v) in values) {
            result = result.replace(k, v)
        }
        return result
    }
}
