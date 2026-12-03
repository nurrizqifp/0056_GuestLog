package com.rizqi.guestlog.apiservice

import okhttp3.Interceptor
import okhttp3.Response
import java.io.IOException

/**
 * G-17: Request GET boleh diulang maksimal 2 kali saat terjadi error jaringan.
 */
class GetRetryInterceptor(
    private val maxRetries: Int = 2
) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        if (!request.method.equals("GET", ignoreCase = true)) {
            return chain.proceed(request)
        }

        var attempt = 0
        var lastException: IOException? = null
        while (attempt <= maxRetries) {
            try {
                return chain.proceed(request)
            } catch (e: IOException) {
                lastException = e
                attempt++
                if (attempt > maxRetries) {
                    throw e
                }
            }
        }
        throw lastException ?: IOException("Gagal melakukan request GET")
    }
}
