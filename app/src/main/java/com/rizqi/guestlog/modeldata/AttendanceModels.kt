package com.rizqi.guestlog.modeldata

import kotlinx.serialization.Serializable

@Serializable
data class SubmitAttendanceResponseDto(
    val id: Int,
    val acaraId: Int,
    val namaTamu: String,
    val statusHadir: String,
    val jumlahOrang: Int,
    val statusVerifikasi: String,
    val kodeKonfirmasi: String
)

@Serializable
data class GuestAttendanceStatusDto(
    val nama: String,
    val jumlahOrang: Int,
    val statusHadir: String,
    val statusVerifikasi: String
)

@Serializable
data class PanitiaAttendanceDto(
    val id: Int,
    val acaraId: Int,
    val verifiedBy: Int? = null,
    val namaTamu: String,
    val statusHadir: String,
    val jumlahOrang: Int,
    val statusVerifikasi: String,
    val alasan: String? = null,
    val hasBukti: Boolean = false,
    val verifiedAt: String? = null,
    val createdAt: String? = null,
    val updatedAt: String? = null
)

@Serializable
data class ManualAttendanceRequest(
    val namaTamu: String,
    val statusHadir: String = "HADIR",
    val jumlahOrang: Int,
    val alasan: String
)

@Serializable
data class VerifyAttendanceRequest(
    val statusVerifikasi: String,
    val alasan: String? = null
)

@Serializable
data class MempelaiAttendanceDto(
    val namaTamu: String,
    val jumlahOrang: Int,
    val statusHadir: String,
    val statusVerifikasi: String,
    val verifiedAt: String? = null
)

data class ProofFileData(
    val bytes: ByteArray,
    val contentType: String
)
