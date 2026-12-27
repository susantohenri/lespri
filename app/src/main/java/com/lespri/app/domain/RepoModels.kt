package com.lespri.app.domain

sealed class RepoResult<out T> {
    data class Ok<T>(val data: T) : RepoResult<T>()
    data class Err(val message: String) : RepoResult<Nothing>()
}

data class JadwalInput(
    val id: String? = null,
    val muridId: String,
    val mapelId: String,
    val tutorId: String? = null,
    val hari: Int,
    val jamMulai: String,
    val jamSelesai: String,
    val tarifMurid: Int,
    val honorTutor: Int,
    val lokasi: String = "",
    val catatan: String = "",
    val alasanPerubahan: String = "",
    val asDraftOverride: Boolean = false
)

data class JadwalValidation(
    val errors: List<String> = emptyList(),
    val conflicts: List<JadwalInfo> = emptyList(),
    val tutorUnavailable: Boolean = false, // true = tutor tidak tersedia atau tutor terpilih tidak valid saat ubah
    val hasConflict: Boolean = false
)

data class TutorOption(
    val tutorId: String,
    val nama: String,
    val tersedia: Boolean,
    val alasan: String = ""
)

/** Hasil validasi satu hari dalam batch Tambah Jadwal. */
data class JadwalDayValidation(
    val hari: Int,
    val errors: List<String> = emptyList(),
    val conflicts: List<JadwalInfo> = emptyList(),
    val tutorUnavailable: Boolean = false,
    val hasConflict: Boolean = false
) {
    val isValid: Boolean get() = blockingMessages.isEmpty()

    /** Pesan yang menghalangi simpan, urut: error umum, tutor, lalu bentrok. */
    val blockingMessages: List<String> get() {
        val result = errors.filterNot { it.startsWith("Tutor tidak tersedia pada waktu jadwal") }.toMutableList()
        if (tutorUnavailable) result.add("Tutor tidak tersedia pada waktu jadwal. Ubah waktu jadwal atau pilih tutor lain.")
        if (hasConflict) {
            val detail = conflicts.firstOrNull()
            val info = if (detail == null) "" else
                " (${Formats.namaHari(detail.hari)} ${Formats.jam(detail.jamMulai)}–${Formats.jam(detail.jamSelesai)}, murid ${detail.muridId}, tutor ${detail.tutorId ?: "-"})"
            result.add("Jadwal bentrok dengan jadwal lain pada hari dan jam yang sama$info. Ubah hari atau jam jadwal.")
        }
        return result
    }
}

data class JadwalBatchValidation(val days: List<JadwalDayValidation>) {
    val isValid: Boolean get() = days.isNotEmpty() && days.all { it.isValid }
    fun day(hari: Int): JadwalDayValidation? = days.find { it.hari == hari }
}

data class JadwalBatchResult(val ids: List<String>, val hari: List<Int>)

/** Hasil simpan Libur Rentang Tanggal (bulk). */
data class BatchLiburResult(
    val dibuat: Int,
    val dilewati: Int,
    val jadwalTerdampak: Int
)

sealed class JadwalBatchSaveOutcome {
    data class Ok(val result: JadwalBatchResult) : JadwalBatchSaveOutcome()
    data class Invalid(val validation: JadwalBatchValidation) : JadwalBatchSaveOutcome()
    data class Err(val message: String) : JadwalBatchSaveOutcome()
}
