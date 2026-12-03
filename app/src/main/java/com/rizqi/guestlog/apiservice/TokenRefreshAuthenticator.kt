package com.rizqi.guestlog.apiservice

import com.rizqi.guestlog.modeldata.RefreshRequest
import com.rizqi.guestlog.repositori.TokenDataStore
import kotlinx.coroutines.runBlocking
import okhttp3.Authenticator
import okhttp3.Request
import okhttp3.Response
import okhttp3.Route

/**
 * REQ-AUT-004: Saat API membalas 401, otomatis perbarui access token dengan refresh token.
 * Jika refresh gagal/tidak valid, bersihkan sesi dan arahkan user ke login.
 */
class TokenRefreshAuthenticator(
    private val tokenDataStore: TokenDataStore,
    private val authApiService: AuthApiService
) : Authenticator {
    private val lock = Any()

    override fun authenticate(route: Route?, response: Response): Request? {
        val path = response.request.url.encodedPath
        val isStaffEndpoint =
            path.startsWith("/api/panitia/") ||
                path.startsWith("/api/mempelai/") ||
                path == "/api/auth/logout"

        if (!isStaffEndpoint || responseCount(response) >= 2) {
            return null
        }

        synchronized(lock) {
            val currentSession = tokenDataStore.getSessionSync() ?: return null
            val requestToken = response.request.header("Authorization")
                ?.removePrefix("Bearer ")
                ?.trim()

            // Jika thread lain sudah me-refresh token sebelum lock didapat, ulangi dengan token terbaru
            if (requestToken != null && requestToken != currentSession.accessToken) {
                return response.request.newBuilder()
                    .header("Authorization", "Bearer ${currentSession.accessToken}")
                    .build()
            }

            return runBlocking {
                val refreshResult = runCatching {
                    authApiService.refresh(RefreshRequest(currentSession.refreshToken))
                }.getOrNull()

                if (refreshResult != null && refreshResult.isSuccessful) {
                    val data = refreshResult.body()?.data
                    if (data != null) {
                        tokenDataStore.updateTokens(data.accessToken, data.refreshToken)
                        return@runBlocking response.request.newBuilder()
                            .header("Authorization", "Bearer ${data.accessToken}")
                            .build()
                    }
                }

                tokenDataStore.expireSession()
                null
            }
        }
    }

    private fun responseCount(response: Response): Int {
        var count = 1
        var prior = response.priorResponse
        while (prior != null) {
            count++
            prior = prior.priorResponse
        }
        return count
    }
}
