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
import java.io.ByteArrayOutputStream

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
        val reportedSize = resolveFileSize(uri)
        if (reportedSize != null && reportedSize > maxProofSizeBytes) {
            return ApiResult.Error(
                code = "FILE_TOO_LARGE",
                message = "Ukuran berkas maksimal 2 MB.",
                fields = mapOf("bukti" to "Ukuran berkas melebihi 2 MB.")
            )
        }

        val bytes = resolver.openInputStream(uri)?.use { input ->
            val output = ByteArrayOutputStream()
            val buffer = ByteArray(8 * 1024)
            var total = 0
            while (true) {
                val read = input.read(buffer)
                if (read == -1) break
                total += read
                if (total > maxProofSizeBytes) {
                    return ApiResult.Error(
                        code = "FILE_TOO_LARGE",
                        message = "Ukuran berkas maksimal 2 MB.",
                        fields = mapOf("bukti" to "Ukuran berkas melebihi 2 MB.")
                    )
                }
                output.write(buffer, 0, read)
            }
            output.toByteArray()
        } ?: return ApiResult.Error(
            code = "FILE_READ_ERROR",
            message = "Gagal membaca berkas yang dipilih.",
            fields = mapOf("bukti" to "Gagal membaca berkas.")
        )

        val detectedMime = detectMimeFromMagicBytes(bytes)
            ?: return ApiResult.Error(
                code = "INVALID_FILE_TYPE",
                message = "Format berkas harus JPG, PNG, atau PDF.",
                fields = mapOf("bukti" to "Isi berkas bukan JPG, PNG, atau PDF yang valid.")
            )

        val fileName = resolveFileName(uri) ?: when (detectedMime) {
            "application/pdf" -> "bukti.pdf"
            "image/png" -> "bukti.png"
            else -> "bukti.jpg"
        }

        val requestBody = bytes.toRequestBody(detectedMime.toMediaTypeOrNull())
        return ApiResult.Success(MultipartBody.Part.createFormData("bukti", fileName, requestBody))
    }

    private fun detectMimeFromMagicBytes(bytes: ByteArray): String? {
        if (bytes.size >= 3 &&
            (bytes[0].toInt() and 0xFF) == 0xFF &&
            (bytes[1].toInt() and 0xFF) == 0xD8 &&
            (bytes[2].toInt() and 0xFF) == 0xFF
        ) {
            return "image/jpeg"
        }
        if (bytes.size >= 8 &&
            (bytes[0].toInt() and 0xFF) == 0x89 &&
            (bytes[1].toInt() and 0xFF) == 0x50 &&
            (bytes[2].toInt() and 0xFF) == 0x4E &&
            (bytes[3].toInt() and 0xFF) == 0x47 &&
            (bytes[4].toInt() and 0xFF) == 0x0D &&
            (bytes[5].toInt() and 0xFF) == 0x0A &&
            (bytes[6].toInt() and 0xFF) == 0x1A &&
            (bytes[7].toInt() and 0xFF) == 0x0A
        ) {
            return "image/png"
        }
        if (bytes.size >= 5 &&
            bytes[0] == '%'.code.toByte() &&
            bytes[1] == 'P'.code.toByte() &&
            bytes[2] == 'D'.code.toByte() &&
            bytes[3] == 'F'.code.toByte() &&
            bytes[4] == '-'.code.toByte()
        ) {
            return "application/pdf"
        }
        return null
    }

    private fun resolveFileSize(uri: Uri): Long? {
        return runCatching {
            appContext.contentResolver.query(uri, arrayOf(OpenableColumns.SIZE), null, null, null)
                ?.use { cursor ->
                    if (cursor.moveToFirst()) {
                        val idx = cursor.getColumnIndex(OpenableColumns.SIZE)
                        if (idx >= 0 && !cursor.isNull(idx)) cursor.getLong(idx) else null
                    } else {
                        null
                    }
                }
        }.getOrNull()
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
