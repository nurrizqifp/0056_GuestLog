package com.rizqi.guestlog.apiservice

import com.rizqi.guestlog.repositori.TokenDataStore
import okhttp3.Interceptor
import okhttp3.Response

class AuthInterceptor(
    private val tokenDataStore: TokenDataStore
) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val original = chain.request()
        val path = original.url.encodedPath

        val requiresStaffToken =
            path.startsWith("/api/panitia/") ||
                path.startsWith("/api/mempelai/") ||
                path == "/api/auth/logout"

        if (!requiresStaffToken) {
            return chain.proceed(original)
        }

        val token = tokenDataStore.getSessionSync()?.accessToken
        if (token.isNullOrBlank()) {
            return chain.proceed(original)
        }

        val authorized = original.newBuilder()
            .header("Authorization", "Bearer $token")
            .build()
        return chain.proceed(authorized)
    }
}
