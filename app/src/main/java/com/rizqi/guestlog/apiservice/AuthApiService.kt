package com.rizqi.guestlog.apiservice

import com.rizqi.guestlog.modeldata.ApiResponse
import com.rizqi.guestlog.modeldata.RefreshDataDto
import com.rizqi.guestlog.modeldata.RefreshRequest
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

interface AuthApiService {
    @POST("api/auth/refresh")
    suspend fun refresh(@Body request: RefreshRequest): Response<ApiResponse<RefreshDataDto>>
}
