package com.example.redznet.network

import com.example.redznet.data.session.TokenManager
import okhttp3.Interceptor
import okhttp3.Response

/**
 * Interceptor token JWT otomatis (W2-06).
 * Menyisipkan header Authorization: Bearer <access_token>
 * dan menangani respons 401 untuk alur refresh token / force logout tanpa race condition.
 */
class AuthInterceptor(
    private val tokenManager: TokenManager,
    private val onUnauthorized: (() -> Unit)? = null
) : Interceptor {

    companion object {
        private val lock = Any()
    }

    override fun intercept(chain: Interceptor.Chain): Response {
        val originalRequest = chain.request()
        val initialToken = tokenManager.getAccessToken()

        val requestBuilder = originalRequest.newBuilder()
        if (!initialToken.isNullOrBlank()) {
            requestBuilder.header(ApiConfig.HEADER_AUTHORIZATION, "Bearer $initialToken")
        }

        val response = chain.proceed(requestBuilder.build())

        // Penanganan respons HTTP 401 Unauthorized
        if (response.code == 401) {
            synchronized(lock) {
                val currentToken = tokenManager.getAccessToken()

                // 1. Cek apakah thread lain sudah berhasil memperbarui token saat menunggu lock
                if (!currentToken.isNullOrBlank() && currentToken != initialToken) {
                    response.close()
                    val retryRequest = originalRequest.newBuilder()
                        .header(ApiConfig.HEADER_AUTHORIZATION, "Bearer $currentToken")
                        .build()
                    return chain.proceed(retryRequest)
                }

                // 2. Jika token belum diperbarui, coba alur Refresh Token
                val refreshToken = tokenManager.getRefreshToken()
                if (!refreshToken.isNullOrBlank()) {
                    val isRefreshed = attemptRefreshToken(refreshToken)
                    if (isRefreshed) {
                        val newToken = tokenManager.getAccessToken()
                        if (!newToken.isNullOrBlank()) {
                            response.close()
                            val retryRequest = originalRequest.newBuilder()
                                .header(ApiConfig.HEADER_AUTHORIZATION, "Bearer $newToken")
                                .build()
                            return chain.proceed(retryRequest)
                        }
                    }
                }

                // 3. Jika pembaruan refresh token gagal atau token kosong -> bersihkan sesi & pemicu logout
                tokenManager.clearSession()
                ApiClient.resetInstance()
                onUnauthorized?.invoke()
            }
        }

        return response
    }

    /**
     * Alur pembaruan Refresh Token (JWT).
     * Memperbarui Access Token dan Refresh Token ke TokenManager jika berhasil.
     */
    private fun attemptRefreshToken(refreshToken: String): Boolean {
        return try {
            // Tempat panggilan synchronous HTTP POST ke endpoint Supabase refresh token (/auth/v1/token?grant_type=refresh_token)
            // tokenManager.saveTokens(newAccessToken, newRefreshToken)
            false
        } catch (_: Exception) {
            false
        }
    }
}
