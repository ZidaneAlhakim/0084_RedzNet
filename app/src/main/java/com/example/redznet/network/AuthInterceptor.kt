package com.example.redznet.network

import com.example.redznet.BuildConfig
import com.example.redznet.data.session.TokenManager
import okhttp3.Interceptor
import okhttp3.Response

class AuthInterceptor(
    private val tokenManager: TokenManager,
    private val onUnauthorized: (() -> Unit)? = null
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val originalRequest = chain.request()
        val requestBuilder = originalRequest.newBuilder()

        // Wajib untuk semua request ke Supabase REST & Auth API
        if (BuildConfig.SUPABASE_ANON_KEY.isNotBlank()) {
            requestBuilder.header("apikey", BuildConfig.SUPABASE_ANON_KEY)
        }

        // Sertakan Bearer token jika pengguna sudah login
        val accessToken = tokenManager.getAccessToken()
        if (!accessToken.isNullOrBlank()) {
            requestBuilder.header("Authorization", "Bearer $accessToken")
        }

        val response = chain.proceed(requestBuilder.build())

        // Jika token kedaluwarsa / tidak valid (401), bersihkan sesi & arahkan ke Login
        if (response.code == 401 && !accessToken.isNullOrBlank()) {
            tokenManager.clearSession()
            onUnauthorized?.invoke()
        }

        return response
    }
}