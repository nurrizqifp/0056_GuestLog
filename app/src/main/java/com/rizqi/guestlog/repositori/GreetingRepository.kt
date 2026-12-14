package com.rizqi.guestlog.repositori

import com.rizqi.guestlog.apiservice.ApiErrorParser
import com.rizqi.guestlog.apiservice.GuestLogApiService
import com.rizqi.guestlog.modeldata.ApiResult
import com.rizqi.guestlog.modeldata.DeletedResponse
import com.rizqi.guestlog.modeldata.GuestGreetingDto
import com.rizqi.guestlog.modeldata.MempelaiGreetingDto
import com.rizqi.guestlog.modeldata.UpsertGreetingRequest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

interface GreetingRepository {
    suspend fun getGuestGreeting(code: String): ApiResult<GuestGreetingDto>
    suspend fun upsertGuestGreeting(code: String, greeting: String): ApiResult<GuestGreetingDto>
    suspend fun deleteGuestGreeting(code: String): ApiResult<DeletedResponse>
    suspend fun getMempelaiGreetings(eventId: Int, query: String? = null): ApiResult<List<MempelaiGreetingDto>>
    suspend fun deleteMempelaiGreeting(id: Int): ApiResult<DeletedResponse>
}

class NetworkGreetingRepository(
    private val apiService: GuestLogApiService
) : GreetingRepository {
    override suspend fun getGuestGreeting(code: String): ApiResult<GuestGreetingDto> =
        withContext(Dispatchers.IO) {
            ApiErrorParser.safeApiCall { apiService.getGuestGreeting(code.trim().uppercase()) }
        }

    override suspend fun upsertGuestGreeting(
        code: String,
        greeting: String
    ): ApiResult<GuestGreetingDto> = withContext(Dispatchers.IO) {
        ApiErrorParser.safeApiCall {
            apiService.upsertGuestGreeting(
                code.trim().uppercase(),
                UpsertGreetingRequest(greeting.trim())
            )
        }
    }

    override suspend fun deleteGuestGreeting(code: String): ApiResult<DeletedResponse> =
        withContext(Dispatchers.IO) {
            ApiErrorParser.safeApiCall { apiService.deleteGuestGreeting(code.trim().uppercase()) }
        }

    override suspend fun getMempelaiGreetings(
        eventId: Int,
        query: String?
    ): ApiResult<List<MempelaiGreetingDto>> = withContext(Dispatchers.IO) {
        ApiErrorParser.safeApiCall {
            apiService.getMempelaiGreetings(eventId, query?.takeIf { it.isNotBlank() })
        }
    }

    override suspend fun deleteMempelaiGreeting(id: Int): ApiResult<DeletedResponse> =
        withContext(Dispatchers.IO) {
            ApiErrorParser.safeApiCall { apiService.deleteMempelaiGreeting(id) }
        }
}
