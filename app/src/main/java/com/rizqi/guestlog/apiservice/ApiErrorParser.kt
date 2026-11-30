package com.rizqi.guestlog.apiservice

import com.rizqi.guestlog.modeldata.ApiErrorEnvelope
import com.rizqi.guestlog.modeldata.ApiResponse
import com.rizqi.guestlog.modeldata.ApiResult
import kotlinx.serialization.json.Json
import retrofit2.HttpException
import retrofit2.Response
import java.io.IOException
import java.net.SocketTimeoutException

object ApiErrorParser {
    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
    }

    fun parseException(throwable: Throwable): ApiResult.Error {
        return when (throwable) {
            is HttpException -> parseHttpError(throwable.code(), throwable.response()?.errorBody()?.string())
            is SocketTimeoutException -> ApiResult.Error(
                code = "TIMEOUT",
                message = "Koneksi ke server habis waktu (timeout 15 detik). Periksa jaringan Anda."
            )
            is IOException -> ApiResult.Error(
                code = "NETWORK_ERROR",
                message = "Tidak dapat terhubung ke server. Pastikan koneksi internet dan server backend aktif."
            )
            else -> ApiResult.Error(
                code = "UNKNOWN_ERROR",
                message = throwable.message ?: "Terjadi kesalahan yang tidak diketahui."
            )
        }
    }

    fun parseHttpError(httpCode: Int, rawBody: String?): ApiResult.Error {
        if (!rawBody.isNullOrBlank()) {
            val parsed = runCatching { json.decodeFromString<ApiErrorEnvelope>(rawBody) }.getOrNull()
            if (parsed != null) {
                return ApiResult.Error(
                    code = parsed.error.code,
                    message = parsed.error.message,
                    fields = parsed.error.fields,
                    httpCode = httpCode
                )
            }
        }
        val fallbackMsg = when (httpCode) {
            400 -> "Data permintaan tidak valid."
            401 -> "Sesi tidak valid atau kredensial salah."
            403 -> "Anda tidak memiliki izin untuk aksi ini."
            404 -> "Data tidak ditemukan."
            409 -> "Terjadi konflik data."
            429 -> "Terlalu banyak percobaan. Silakan coba lagi nanti."
            else -> "Terjadi kesalahan server ($httpCode)."
        }
        return ApiResult.Error(code = "HTTP_$httpCode", message = fallbackMsg, httpCode = httpCode)
    }

    suspend fun <T> safeApiCall(call: suspend () -> ApiResponse<T>): ApiResult<T> {
        return try {
            ApiResult.Success(call().data)
        } catch (t: Throwable) {
            parseException(t)
        }
    }

    suspend fun <T> safeDirectCall(call: suspend () -> T): ApiResult<T> {
        return try {
            ApiResult.Success(call())
        } catch (t: Throwable) {
            parseException(t)
        }
    }

    fun <T> parseResponse(response: Response<T>): ApiResult<T> {
        return if (response.isSuccessful) {
            val body = response.body()
            if (body != null) {
                ApiResult.Success(body)
            } else {
                ApiResult.Error("EMPTY_BODY", "Respons server kosong.", httpCode = response.code())
            }
        } else {
            parseHttpError(response.code(), response.errorBody()?.string())
        }
    }
}
