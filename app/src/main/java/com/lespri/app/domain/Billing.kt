package com.lespri.app.domain

object Billing {
    const val STATUS_BELUM_BAYAR = "Belum Bayar"
    const val STATUS_SEBAGIAN = "Sebagian"
    const val STATUS_LUNAS = "Lunas"
    const val FILTER_BELUM_LUNAS = "Belum Lunas"
    const val FILTER_SEMUA = "Semua"

    /** Status bayar turunan dari total tagihan dan total pembayaran. */
    fun statusBayar(total: Int, dibayar: Int): String = when {
        dibayar <= 0 -> STATUS_BELUM_BAYAR
        dibayar < total -> STATUS_SEBAGIAN
        else -> STATUS_LUNAS
    }

    fun sisaTagihan(total: Int, dibayar: Int): Int = maxOf(0, total - dibayar)

    /** Selisih bayar = total pembayaran - total tagihan (negatif = kurang, positif = lebih). */
    fun selisihBayar(total: Int, dibayar: Int): Int = dibayar - total

    fun cocokFilterStatus(status: String, filter: String): Boolean = when (filter) {
        FILTER_SEMUA -> true
        FILTER_BELUM_LUNAS -> status == STATUS_BELUM_BAYAR || status == STATUS_SEBAGIAN
        else -> status == filter
    }

    fun totalTagihanDariPresensi(tarifList: List<Int>): Int = tarifList.sum()

    fun periodeTagihan(tanggalPresensi: List<String>): Pair<String, String>? {
        if (tanggalPresensi.isEmpty()) return null
        val sorted = tanggalPresensi.sorted()
        return sorted.first() to sorted.last()
    }

    /** Total pembayaran honor setelah koreksi. */
    fun totalHonorSetelahKoreksi(total: Int, koreksi: List<Int>): Int = total + koreksi.sum()

    fun selisihHonor(totalSetelahKoreksi: Int, totalHonorSesi: Int): Int = totalSetelahKoreksi - totalHonorSesi
}

data class TutorMatchInput(
    val tutorId: String,
    val tutorAktif: Boolean,
    val kompetensiMapelIds: Set<String>,
    val kompetensiJenjang: Set<Pair<String, Int>>,
    val slotHari: List<Pair<Int, Pair<String, String>>>,
    val jadwalAktif: List<JadwalInfo>,
    val domisili: String
)

data class MatchResult(val skor: Int, val domisiliCocok: Boolean, val alasan: List<String>)

object TutorMatcher {
    /**
     * Mengembalikan hasil kecocokan atau null bila salah satu syarat wajib gagal.
     * Syarat: tutor aktif, kompeten (mapel + jenjang murid), slot tersedia, tidak bentrok, jadwal aktif tanpa tutor.
     */
    fun match(
        tutor: TutorMatchInput,
        jadwal: JadwalInfo,
        mapelId: String,
        jenjangId: Int?,
        muridAlamat: String,
        lokasiJadwal: String
    ): MatchResult? {
        if (!tutor.tutorAktif) return null
        if (jadwal.status != "Aktif" || jadwal.tutorId != null) return null
        if (mapelId !in tutor.kompetensiMapelIds) return null
        if (jenjangId == null || (mapelId to jenjangId) !in tutor.kompetensiJenjang) return null
        val avail = tutor.slotHari.any { (h, jam) ->
            h == jadwal.hari && jam.first <= jadwal.jamMulai && jam.second >= jadwal.jamSelesai &&
                ScheduleLogic.validTimeRange(jam.first, jam.second)
        }
        if (!avail) return null
        val bentrok = tutor.jadwalAktif.any { other ->
            other.id != jadwal.id && other.tutorId == tutor.tutorId && other.status == "Aktif" &&
                other.hari == jadwal.hari &&
                ScheduleLogic.overlaps(jadwal.jamMulai, jadwal.jamSelesai, other.jamMulai, other.jamSelesai)
        }
        if (bentrok) return null
        val dom = tutor.domisili.trim().lowercase()
        val cocok = dom.isNotEmpty() && (
            (muridAlamat.isNotBlank() && muridAlamat.lowercase().contains(dom)) ||
                (lokasiJadwal.isNotBlank() && lokasiJadwal.lowercase().contains(dom))
            )
        val alasan = mutableListOf("Kompeten", "Slot tersedia", "Tidak bentrok")
        alasan.add(if (cocok) "Domisili cocok" else "Domisili belum terverifikasi")
        return MatchResult(if (cocok) 120 else 100, cocok, alasan)
    }
}
