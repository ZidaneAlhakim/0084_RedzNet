package com.example.redznet.network

import com.example.redznet.utils.Constants

/**
 * Konfigurasi tunggal jaringan & header REST API Supabase RedzNet (W2-06).
 */
object ApiConfig {
    fun getBaseUrl(): String = Constants.BASE_URL

    const val HEADER_AUTHORIZATION = "Authorization"
    const val HEADER_API_KEY = "apikey"
    const val HEADER_CONTENT_TYPE = "Content-Type"
    const val CONTENT_TYPE_JSON = "application/json"
}
