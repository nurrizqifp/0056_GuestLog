package com.rizqi.guestlog.repositori

import com.rizqi.guestlog.apiservice.ApiErrorParser
import com.rizqi.guestlog.apiservice.GuestLogApiService
import com.rizqi.guestlog.modeldata.ApiResult
import com.rizqi.guestlog.modeldata.CreateEventRequest
import com.rizqi.guestlog.modeldata.DeleteActionResponse
import com.rizqi.guestlog.modeldata.EventDto
import com.rizqi.guestlog.modeldata.PublicEventDto
import com.rizqi.guestlog.modeldata.UpdateEventRequest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

interface EventRepository {
    suspend fun getPublicEvents(): ApiResult<List<PublicEventDto>>
    suspend fun getPanitiaEvents(
        status: String? = null,
        query: String? = null,
        kategoriId: Int? = null,
        tanggal: String? = null
    ): ApiResult<List<EventDto>>
    suspend fun getEventDetail(id: Int): ApiResult<EventDto>
    suspend fun createEvent(request: CreateEventRequest): ApiResult<EventDto>
    suspend fun updateEvent(id: Int, request: UpdateEventRequest): ApiResult<EventDto>
    suspend fun deleteOrArchiveEvent(id: Int): ApiResult<DeleteActionResponse>
    suspend fun getMempelaiEvents(): ApiResult<List<EventDto>>
}

class NetworkEventRepository(
    private val apiService: GuestLogApiService
) : EventRepository {
    override suspend fun getPublicEvents(): ApiResult<List<PublicEventDto>> =
        withContext(Dispatchers.IO) {
            ApiErrorParser.safeApiCall { apiService.getPublicEvents() }
        }

    override suspend fun getPanitiaEvents(
        status: String?,
        query: String?,
        kategoriId: Int?,
        tanggal: String?
    ): ApiResult<List<EventDto>> = withContext(Dispatchers.IO) {
        ApiErrorParser.safeApiCall {
            apiService.getPanitiaEvents(
                status = status?.takeIf { it.isNotBlank() },
                query = query?.takeIf { it.isNotBlank() },
                kategoriId = kategoriId,
                tanggal = tanggal?.takeIf { it.isNotBlank() }
            )
        }
    }

    override suspend fun getEventDetail(id: Int): ApiResult<EventDto> =
        withContext(Dispatchers.IO) {
            ApiErrorParser.safeApiCall { apiService.getEventDetail(id) }
        }

    override suspend fun createEvent(request: CreateEventRequest): ApiResult<EventDto> =
        withContext(Dispatchers.IO) {
            ApiErrorParser.safeApiCall { apiService.createEvent(request) }
        }

    override suspend fun updateEvent(id: Int, request: UpdateEventRequest): ApiResult<EventDto> =
        withContext(Dispatchers.IO) {
            ApiErrorParser.safeApiCall { apiService.updateEvent(id, request) }
        }

    override suspend fun deleteOrArchiveEvent(id: Int): ApiResult<DeleteActionResponse> =
        withContext(Dispatchers.IO) {
            ApiErrorParser.safeApiCall { apiService.deleteOrArchiveEvent(id) }
        }

    override suspend fun getMempelaiEvents(): ApiResult<List<EventDto>> =
        withContext(Dispatchers.IO) {
            ApiErrorParser.safeApiCall { apiService.getMempelaiEvents() }
        }
}
