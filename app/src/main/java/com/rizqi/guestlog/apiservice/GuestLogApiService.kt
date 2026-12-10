package com.rizqi.guestlog.apiservice

import com.rizqi.guestlog.modeldata.ApiResponse
import com.rizqi.guestlog.modeldata.AuthUserDto
import com.rizqi.guestlog.modeldata.CategoryDto
import com.rizqi.guestlog.modeldata.CategoryUpsertRequest
import com.rizqi.guestlog.modeldata.CreateEventRequest
import com.rizqi.guestlog.modeldata.CreateUserRequest
import com.rizqi.guestlog.modeldata.DeleteActionResponse
import com.rizqi.guestlog.modeldata.DeletedResponse
import com.rizqi.guestlog.modeldata.EventDto
import com.rizqi.guestlog.modeldata.GuestAttendanceStatusDto
import com.rizqi.guestlog.modeldata.GuestGreetingDto
import com.rizqi.guestlog.modeldata.LoginDataDto
import com.rizqi.guestlog.modeldata.LoginRequest
import com.rizqi.guestlog.modeldata.LogoutRequest
import com.rizqi.guestlog.modeldata.ManualAttendanceRequest
import com.rizqi.guestlog.modeldata.MempelaiAttendanceDto
import com.rizqi.guestlog.modeldata.MempelaiGreetingDto
import com.rizqi.guestlog.modeldata.MessageResponse
import com.rizqi.guestlog.modeldata.PanitiaAttendanceDto
import com.rizqi.guestlog.modeldata.PublicEventDto
import com.rizqi.guestlog.modeldata.RegisterRequest
import com.rizqi.guestlog.modeldata.SubmitAttendanceResponseDto
import com.rizqi.guestlog.modeldata.UpdateEventRequest
import com.rizqi.guestlog.modeldata.UpdateUserRequest
import com.rizqi.guestlog.modeldata.UpsertGreetingRequest
import com.rizqi.guestlog.modeldata.UserDto
import com.rizqi.guestlog.modeldata.VerifyAttendanceRequest
import okhttp3.MultipartBody
import okhttp3.RequestBody
import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Part
import retrofit2.http.Path
import retrofit2.http.Query
import retrofit2.http.Streaming

interface GuestLogApiService {
    // F1 Auth
    @POST("api/auth/register")
    suspend fun register(@Body request: RegisterRequest): ApiResponse<AuthUserDto>

    @POST("api/auth/login")
    suspend fun login(@Body request: LoginRequest): ApiResponse<LoginDataDto>

    @POST("api/auth/logout")
    suspend fun logout(@Body request: LogoutRequest): ApiResponse<MessageResponse>

    // F5 & F7 Public (Tamu)
    @GET("api/public/acara")
    suspend fun getPublicEvents(): ApiResponse<List<PublicEventDto>>

    @Multipart
    @POST("api/public/kehadiran")
    suspend fun submitAttendance(
        @Part("acaraId") acaraId: RequestBody,
        @Part("namaTamu") namaTamu: RequestBody,
        @Part("statusHadir") statusHadir: RequestBody,
        @Part("jumlahOrang") jumlahOrang: RequestBody,
        @Part bukti: MultipartBody.Part
    ): ApiResponse<SubmitAttendanceResponseDto>

    @GET("api/public/kehadiran/{kode}")
    suspend fun getAttendanceByCode(@Path("kode") code: String): ApiResponse<GuestAttendanceStatusDto>

    @Multipart
    @PUT("api/public/kehadiran/{kode}")
    suspend fun updateAttendanceByCode(
        @Path("kode") code: String,
        @Part("namaTamu") namaTamu: RequestBody? = null,
        @Part("statusHadir") statusHadir: RequestBody? = null,
        @Part("jumlahOrang") jumlahOrang: RequestBody? = null,
        @Part bukti: MultipartBody.Part? = null
    ): ApiResponse<GuestAttendanceStatusDto>

    @DELETE("api/public/kehadiran/{kode}")
    suspend fun deleteAttendanceByCode(@Path("kode") code: String): ApiResponse<DeletedResponse>

    @GET("api/public/kehadiran/{kode}/ucapan")
    suspend fun getGuestGreeting(@Path("kode") code: String): ApiResponse<GuestGreetingDto>

    @PUT("api/public/kehadiran/{kode}/ucapan")
    suspend fun upsertGuestGreeting(
        @Path("kode") code: String,
        @Body request: UpsertGreetingRequest
    ): ApiResponse<GuestGreetingDto>

    @DELETE("api/public/kehadiran/{kode}/ucapan")
    suspend fun deleteGuestGreeting(@Path("kode") code: String): ApiResponse<DeletedResponse>

    // F2 Acara (Panitia)
    @GET("api/panitia/acara")
    suspend fun getPanitiaEvents(
        @Query("status") status: String? = null,
        @Query("q") query: String? = null,
        @Query("kategoriId") kategoriId: Int? = null,
        @Query("tanggal") tanggal: String? = null
    ): ApiResponse<List<EventDto>>

    @POST("api/panitia/acara")
    suspend fun createEvent(@Body request: CreateEventRequest): ApiResponse<EventDto>

    @GET("api/panitia/acara/{id}")
    suspend fun getEventDetail(@Path("id") id: Int): ApiResponse<EventDto>

    @PUT("api/panitia/acara/{id}")
    suspend fun updateEvent(
        @Path("id") id: Int,
        @Body request: UpdateEventRequest
    ): ApiResponse<EventDto>

    @DELETE("api/panitia/acara/{id}")
    suspend fun deleteOrArchiveEvent(@Path("id") id: Int): ApiResponse<DeleteActionResponse>

    // F3 Kategori (Panitia)
    @GET("api/panitia/kategori")
    suspend fun getCategories(@Query("q") query: String? = null): ApiResponse<List<CategoryDto>>

    @POST("api/panitia/kategori")
    suspend fun createCategory(@Body request: CategoryUpsertRequest): ApiResponse<CategoryDto>

    @GET("api/panitia/kategori/{id}")
    suspend fun getCategoryDetail(@Path("id") id: Int): ApiResponse<CategoryDto>

    @PUT("api/panitia/kategori/{id}")
    suspend fun updateCategory(
        @Path("id") id: Int,
        @Body request: CategoryUpsertRequest
    ): ApiResponse<CategoryDto>

    @DELETE("api/panitia/kategori/{id}")
    suspend fun deleteCategory(@Path("id") id: Int): ApiResponse<DeletedResponse>

    // F4 Pengguna (Panitia)
    @GET("api/panitia/pengguna")
    suspend fun getUsers(
        @Query("status") status: String? = null,
        @Query("q") query: String? = null
    ): ApiResponse<List<UserDto>>

    @POST("api/panitia/pengguna")
    suspend fun createUser(@Body request: CreateUserRequest): ApiResponse<UserDto>

    @GET("api/panitia/pengguna/{id}")
    suspend fun getUserDetail(@Path("id") id: Int): ApiResponse<UserDto>

    @PUT("api/panitia/pengguna/{id}")
    suspend fun updateUser(
        @Path("id") id: Int,
        @Body request: UpdateUserRequest
    ): ApiResponse<UserDto>

    @DELETE("api/panitia/pengguna/{id}")
    suspend fun deleteUser(@Path("id") id: Int): ApiResponse<DeletedResponse>

    // F6 Verifikasi Kehadiran (Panitia)
    @GET("api/panitia/acara/{id}/kehadiran")
    suspend fun getPanitiaAttendances(
        @Path("id") eventId: Int,
        @Query("status") status: String? = null,
        @Query("q") query: String? = null
    ): ApiResponse<List<PanitiaAttendanceDto>>

    @POST("api/panitia/acara/{id}/kehadiran")
    suspend fun createManualAttendance(
        @Path("id") eventId: Int,
        @Body request: ManualAttendanceRequest
    ): ApiResponse<PanitiaAttendanceDto>

    @GET("api/panitia/kehadiran/{id}")
    suspend fun getPanitiaAttendanceDetail(@Path("id") id: Int): ApiResponse<PanitiaAttendanceDto>

    @PUT("api/panitia/kehadiran/{id}")
    suspend fun verifyAttendance(
        @Path("id") id: Int,
        @Body request: VerifyAttendanceRequest
    ): ApiResponse<PanitiaAttendanceDto>

    @DELETE("api/panitia/kehadiran/{id}")
    suspend fun deletePanitiaAttendance(@Path("id") id: Int): ApiResponse<DeletedResponse>

    @Streaming
    @GET("api/panitia/kehadiran/{id}/bukti")
    suspend fun downloadProof(@Path("id") attendanceId: Int): Response<ResponseBody>

    // F7 & F8 Mempelai
    @GET("api/mempelai/acara")
    suspend fun getMempelaiEvents(): ApiResponse<List<EventDto>>

    @GET("api/mempelai/acara/{id}/kehadiran")
    suspend fun getMempelaiAttendances(@Path("id") eventId: Int): ApiResponse<List<MempelaiAttendanceDto>>

    @Streaming
    @GET("api/mempelai/acara/{id}/kehadiran?format=csv")
    suspend fun exportAttendanceCsv(@Path("id") eventId: Int): Response<ResponseBody>

    @GET("api/mempelai/acara/{id}/ucapan")
    suspend fun getMempelaiGreetings(
        @Path("id") eventId: Int,
        @Query("q") query: String? = null
    ): ApiResponse<List<MempelaiGreetingDto>>

    @DELETE("api/mempelai/ucapan/{id}")
    suspend fun deleteMempelaiGreeting(@Path("id") id: Int): ApiResponse<DeletedResponse>
}
