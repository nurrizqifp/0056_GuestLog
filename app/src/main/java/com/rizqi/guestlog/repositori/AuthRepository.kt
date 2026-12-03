package com.rizqi.guestlog.repositori

import com.rizqi.guestlog.apiservice.ApiErrorParser
import com.rizqi.guestlog.apiservice.GuestLogApiService
import com.rizqi.guestlog.modeldata.ApiResult
import com.rizqi.guestlog.modeldata.AuthUserDto
import com.rizqi.guestlog.modeldata.LoginDataDto
import com.rizqi.guestlog.modeldata.LoginRequest
import com.rizqi.guestlog.modeldata.LogoutRequest
import com.rizqi.guestlog.modeldata.RegisterRequest
import com.rizqi.guestlog.modeldata.UserSession
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.withContext

interface AuthRepository {
    val sessionFlow: Flow<UserSession?>
    val sessionExpiredEvent: SharedFlow<Unit>
    suspend fun getCurrentSession(): UserSession?
    suspend fun registerMempelai(nama: String, email: String, password: String): ApiResult<AuthUserDto>
    suspend fun login(email: String, password: String): ApiResult<LoginDataDto>
    suspend fun logout()
}

class NetworkAuthRepository(
    private val apiService: GuestLogApiService,
    private val tokenDataStore: TokenDataStore
) : AuthRepository {
    override val sessionFlow: Flow<UserSession?> = tokenDataStore.sessionFlow
    override val sessionExpiredEvent: SharedFlow<Unit> = tokenDataStore.sessionExpiredEvent

    override suspend fun getCurrentSession(): UserSession? = withContext(Dispatchers.IO) {
        tokenDataStore.getSessionSync()
    }

    override suspend fun registerMempelai(
        nama: String,
        email: String,
        password: String
    ): ApiResult<AuthUserDto> = withContext(Dispatchers.IO) {
        ApiErrorParser.safeApiCall {
            apiService.register(RegisterRequest(nama.trim(), email.trim(), password))
        }
    }

    override suspend fun login(email: String, password: String): ApiResult<LoginDataDto> =
        withContext(Dispatchers.IO) {
            val result = ApiErrorParser.safeApiCall {
                apiService.login(LoginRequest(email.trim(), password))
            }
            if (result is ApiResult.Success) {
                val data = result.data
                tokenDataStore.saveSession(
                    UserSession(
                        accessToken = data.accessToken,
                        refreshToken = data.refreshToken,
                        userId = data.user.id,
                        name = data.user.nama,
                        email = data.user.email,
                        role = data.user.role
                    )
                )
            }
            result
        }

    override suspend fun logout() = withContext(Dispatchers.IO) {
        val refreshToken = tokenDataStore.getSessionSync()?.refreshToken
        runCatching {
            apiService.logout(LogoutRequest(refreshToken))
        }
        tokenDataStore.clearSession()
    }
}
