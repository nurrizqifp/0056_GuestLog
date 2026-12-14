package com.rizqi.guestlog.repositori

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import com.rizqi.guestlog.apiservice.ApiErrorParser
import com.rizqi.guestlog.apiservice.GuestLogApiService
import com.rizqi.guestlog.modeldata.ApiResult
import com.rizqi.guestlog.modeldata.DeletedResponse
import com.rizqi.guestlog.modeldata.GuestAttendanceStatusDto
import com.rizqi.guestlog.modeldata.ManualAttendanceRequest
import com.rizqi.guestlog.modeldata.MempelaiAttendanceDto
import com.rizqi.guestlog.modeldata.PanitiaAttendanceDto
import com.rizqi.guestlog.modeldata.ProofFileData
import com.rizqi.guestlog.modeldata.SubmitAttendanceResponseDto
import com.rizqi.guestlog.modeldata.VerifyAttendanceRequest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody

interface AttendanceRepository {
    suspend fun submitAttendance(
        acaraId: Int,
        namaTamu: String,
        statusHadir: String,
        jumlahOrang: Int,
        proofUri: Uri
    ): ApiResult<SubmitAttendanceResponseDto>

    suspend fun getAttendanceByCode(code: String): ApiResult<GuestAttendanceStatusDto>

    suspend fun updateAttendanceByCode(
        code: String,
        namaTamu: String?,
        statusHadir: String?,
        jumlahOrang: Int?,
        proofUri: Uri?
    ): ApiResult<GuestAttendanceStatusDto>

    suspend fun deleteAttendanceByCode(code: String): ApiResult<DeletedResponse>

    suspend fun getPanitiaAttendances(
        eventId: Int,
        status: String? = null,
        query: String? = null
    ): ApiResult<List<PanitiaAttendanceDto>>

    suspend fun createManualAttendance(
        eventId: Int,
        request: ManualAttendanceRequest
    ): ApiResult<PanitiaAttendanceDto>

    suspend fun getPanitiaAttendanceDetail(id: Int): ApiResult<PanitiaAttendanceDto>

    suspend fun verifyAttendance(
        id: Int,
        statusVerifikasi: String,
        alasan: String?
    ): ApiResult<PanitiaAttendanceDto>

    suspend fun deletePanitiaAttendance(id: Int): ApiResult<DeletedResponse>

    suspend fun downloadProof(attendanceId: Int): ApiResult<ProofFileData>

    suspend fun getMempelaiAttendances(eventId: Int): ApiResult<List<MempelaiAttendanceDto>>

    suspend fun downloadAttendanceCsv(eventId: Int): ApiResult<ByteArray>
}

class NetworkAttendanceRepository(
    private val apiService: GuestLogApiService,
    private val appContext: Context
) : AttendanceRepository {

    private val maxProofSizeBytes = 2 * 1024 * 1024 // 2 MB (G-14)

    override suspend fun submitAttendance(
        acaraId: Int,
        namaTamu: String,
        statusHadir: String,
        jumlahOrang: Int,
        proofUri: Uri
    ): ApiResult<SubmitAttendanceResponseDto> = withContext(Dispatchers.IO) {
        val partResult = buildProofPart(proofUri)
        if (partResult is ApiResult.Error) {
            return@withContext partResult
        }
        val proofPart = (partResult as ApiResult.Success).data
        val textType = "text/plain".toMediaTypeOrNull()

        ApiErrorParser.safeApiCall {
            apiService.submitAttendance(
                acaraId = acaraId.toString().toRequestBody(textType),
                namaTamu = namaTamu.trim().toRequestBody(textType),
                statusHadir = statusHadir.toRequestBody(textType),
                jumlahOrang = jumlahOrang.toString().toRequestBody(textType),
                bukti = proofPart
            )
        }
    }

    override suspend fun getAttendanceByCode(code: String): ApiResult<GuestAttendanceStatusDto> =
        withContext(Dispatchers.IO) {
            ApiErrorParser.safeApiCall {
                apiService.getAttendanceByCode(code.trim().uppercase())
            }
        }

    override suspend fun updateAttendanceByCode(
        code: String,
        namaTamu: String?,
        statusHadir: String?,
        jumlahOrang: Int?,
        proofUri: Uri?
    ): ApiResult<GuestAttendanceStatusDto> = withContext(Dispatchers.IO) {
        val proofPart = if (proofUri != null) {
            when (val res = buildProofPart(proofUri)) {
                is ApiResult.Error -> return@withContext res
                is ApiResult.Success -> res.data
            }
        } else {
            null
        }
        val textType = "text/plain".toMediaTypeOrNull()
        ApiErrorParser.safeApiCall {
            apiService.updateAttendanceByCode(
                code = code.trim().uppercase(),
                namaTamu = namaTamu?.trim()?.toRequestBody(textType),
                statusHadir = statusHadir?.toRequestBody(textType),
                jumlahOrang = jumlahOrang?.toString()?.toRequestBody(textType),
                bukti = proofPart
            )
        }
    }

    override suspend fun deleteAttendanceByCode(code: String): ApiResult<DeletedResponse> =
        withContext(Dispatchers.IO) {
            ApiErrorParser.safeApiCall {
                apiService.deleteAttendanceByCode(code.trim().uppercase())
            }
        }

    override suspend fun getPanitiaAttendances(
        eventId: Int,
        status: String?,
        query: String?
    ): ApiResult<List<PanitiaAttendanceDto>> = withContext(Dispatchers.IO) {
        ApiErrorParser.safeApiCall {
            apiService.getPanitiaAttendances(
                eventId = eventId,
                status = status?.takeIf { it.isNotBlank() },
                query = query?.takeIf { it.isNotBlank() }
            )
        }
    }

    override suspend fun createManualAttendance(
        eventId: Int,
        request: ManualAttendanceRequest
    ): ApiResult<PanitiaAttendanceDto> = withContext(Dispatchers.IO) {
        ApiErrorParser.safeApiCall {
            apiService.createManualAttendance(eventId, request)
        }
    }

    override suspend fun getPanitiaAttendanceDetail(id: Int): ApiResult<PanitiaAttendanceDto> =
        withContext(Dispatchers.IO) {
            ApiErrorParser.safeApiCall { apiService.getPanitiaAttendanceDetail(id) }
        }

    override suspend fun verifyAttendance(
        id: Int,
        statusVerifikasi: String,
        alasan: String?
    ): ApiResult<PanitiaAttendanceDto> = withContext(Dispatchers.IO) {
        ApiErrorParser.safeApiCall {
            apiService.verifyAttendance(
                id,
                VerifyAttendanceRequest(
                    statusVerifikasi = statusVerifikasi,
                    alasan = alasan?.trim()?.ifBlank { null }
                )
            )
        }
    }

    override suspend fun deletePanitiaAttendance(id: Int): ApiResult<DeletedResponse> =
        withContext(Dispatchers.IO) {
            ApiErrorParser.safeApiCall { apiService.deletePanitiaAttendance(id) }
        }

    override suspend fun downloadProof(attendanceId: Int): ApiResult<ProofFileData> =
        withContext(Dispatchers.IO) {
            try {
                val response = apiService.downloadProof(attendanceId)
                if (!response.isSuccessful) {
                    return@withContext ApiErrorParser.parseHttpError(
                        response.code(),
                        response.errorBody()?.string()
                    )
                }
                val body = response.body()
                    ?: return@withContext ApiResult.Error("EMPTY_BODY", "Bukti undangan kosong.")
                val contentType = response.headers()["Content-Type"]
                    ?: body.contentType()?.toString()
                    ?: "application/octet-stream"
                ApiResult.Success(ProofFileData(bytes = body.bytes(), contentType = contentType))
            } catch (t: Throwable) {
                ApiErrorParser.parseException(t)
            }
        }

    override suspend fun getMempelaiAttendances(eventId: Int): ApiResult<List<MempelaiAttendanceDto>> =
        withContext(Dispatchers.IO) {
            ApiErrorParser.safeApiCall { apiService.getMempelaiAttendances(eventId) }
        }

    override suspend fun downloadAttendanceCsv(eventId: Int): ApiResult<ByteArray> =
        withContext(Dispatchers.IO) {
            try {
                val response = apiService.exportAttendanceCsv(eventId)
                if (!response.isSuccessful) {
                    return@withContext ApiErrorParser.parseHttpError(
                        response.code(),
                        response.errorBody()?.string()
                    )
                }
                val body = response.body()
                    ?: return@withContext ApiResult.Error("EMPTY_BODY", "File CSV kosong.")
                ApiResult.Success(body.bytes())
            } catch (t: Throwable) {
                ApiErrorParser.parseException(t)
            }
        }

    private fun buildProofPart(uri: Uri): ApiResult<MultipartBody.Part> {
        val resolver = appContext.contentResolver
        val mimeType = resolver.getType(uri) ?: "application/octet-stream"
        val allowedMimes = setOf("image/jpeg", "image/jpg", "image/png", "application/pdf")
        if (mimeType !in allowedMimes) {
            return ApiResult.Error(
                code = "INVALID_FILE_TYPE",
                message = "Format berkas harus JPG, PNG, atau PDF.",
                fields = mapOf("bukti" to "Format berkas harus JPG, PNG, atau PDF.")
            )
        }

        val fileName = resolveFileName(uri) ?: when (mimeType) {
            "application/pdf" -> "bukti.pdf"
            "image/png" -> "bukti.png"
            else -> "bukti.jpg"
        }

        val bytes = resolver.openInputStream(uri)?.use { it.readBytes() }
            ?: return ApiResult.Error(
                code = "FILE_READ_ERROR",
                message = "Gagal membaca berkas yang dipilih.",
                fields = mapOf("bukti" to "Gagal membaca berkas.")
            )

        if (bytes.size > maxProofSizeBytes) {
            return ApiResult.Error(
                code = "FILE_TOO_LARGE",
                message = "Ukuran berkas maksimal 2 MB.",
                fields = mapOf("bukti" to "Ukuran berkas melebihi 2 MB.")
            )
        }

        val requestBody = bytes.toRequestBody(mimeType.toMediaTypeOrNull())
        return ApiResult.Success(MultipartBody.Part.createFormData("bukti", fileName, requestBody))
    }

    private fun resolveFileName(uri: Uri): String? {
        return runCatching {
            appContext.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)
                ?.use { cursor ->
                    if (cursor.moveToFirst()) {
                        val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                        if (idx >= 0) cursor.getString(idx) else null
                    } else {
                        null
                    }
                }
        }.getOrNull()
    }
}
