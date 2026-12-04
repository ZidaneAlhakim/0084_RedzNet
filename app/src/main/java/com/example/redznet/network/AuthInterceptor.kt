package com.example.redznet.network

import com.example.redznet.data.session.TokenManager
import okhttp3.Interceptor
import okhttp3.Response

/**
 * Interceptor token JWT otomatis (W2-06).
 * Menyisipkan header Authorization: Bearer <access_token>
 * dan menangani respons 401 untuk alur refresh token / force logout.
 */
class AuthInterceptor(
    private val tokenManager: TokenManager,
    private val onUnauthorized: (() -> Unit)? = null
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val originalRequest = chain.request()
        val accessToken = tokenManager.getAccessToken()

        val requestBuilder = originalRequest.newBuilder()
        if (!accessToken.isNullOrBlank()) {
            requestBuilder.header("Authorization", "Bearer $accessToken")
        }

        val response = chain.proceed(requestBuilder.build())

        // Penanganan respons HTTP 401 Unauthorized
        if (response.code == 401) {
            synchronized(this) {
                val refreshToken = tokenManager.getRefreshToken()
                if (!refreshToken.isNullOrBlank()) {
                    val isRefreshed = attemptRefreshToken(refreshToken)
                    if (isRefreshed) {
                        response.close()
                        val newAccessToken = tokenManager.getAccessToken()
                        val newRequest = originalRequest.newBuilder()
                            .header("Authorization", "Bearer $newAccessToken")
                            .build()
                        return chain.proceed(newRequest)
                    }
                }

                // Jika refresh token gagal atau tidak tersedia -> bersihkan sesi & pemicu logout
                tokenManager.clearSession()
                onUnauthorized?.invoke()
            }
        }

        return response
    }

    /**
     * Kerangka alur pembaruan Refresh Token (JWT).
     * Akan dihubungkan ke endpoint auth refresh Supabase / Backend.
     */
    private fun attemptRefreshToken(refreshToken: String): Boolean {
        // Implementasi panggilan synchronous refresh token
        return false
    }
}
