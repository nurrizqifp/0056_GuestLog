package com.rizqi.guestlog.modeldata

import kotlinx.serialization.Serializable

@Serializable
data class ApiResponse<T>(
    val data: T
)

@Serializable
data class ApiErrorEnvelope(
    val error: ApiErrorDetail
)

@Serializable
data class ApiErrorDetail(
    val code: String,
    val message: String,
    val fields: Map<String, String> = emptyMap()
)

@Serializable
data class DeleteActionResponse(
    val id: Int,
    val action: String,
    val status: String? = null
)

@Serializable
data class DeletedResponse(
    val id: Int? = null,
    val deleted: Boolean = true
)

@Serializable
data class MessageResponse(
    val message: String
)

sealed interface ApiResult<out T> {
    data class Success<T>(val data: T) : ApiResult<T>
    data class Error(
        val code: String,
        val message: String,
        val fields: Map<String, String> = emptyMap(),
        val httpCode: Int? = null
    ) : ApiResult<Nothing>
}
