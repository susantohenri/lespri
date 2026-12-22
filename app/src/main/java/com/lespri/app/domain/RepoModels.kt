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
