package com.example.redznet.network

import android.content.Context
import com.example.redznet.data.session.TokenManager
import com.example.redznet.utils.Constants
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

/**
 * Klien Jaringan OkHttp & Retrofit untuk RedzNet (W2-06).
 * Mengelola instance Retrofit tanpa menyimpan state sesi lama saat logout.
 */
object ApiClient {

    @Volatile
    private var retrofitInstance: Retrofit? = null

    fun getOkHttpClient(
        tokenManager: TokenManager,
        onUnauthorized: (() -> Unit)? = null
    ): OkHttpClient {
        val loggingInterceptor = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }

        val authInterceptor = AuthInterceptor(
            tokenManager = tokenManager,
            onUnauthorized = onUnauthorized
        )

        return OkHttpClient.Builder()
            .addInterceptor(authInterceptor)
            .addInterceptor(loggingInterceptor)
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .build()
    }

    fun getRetrofit(
        context: Context,
        baseUrl: String = Constants.BASE_URL,
        onUnauthorized: (() -> Unit)? = null
    ): Retrofit {
        return retrofitInstance ?: synchronized(this) {
            retrofitInstance ?: run {
                val tokenManager = TokenManager(context.applicationContext)
                val client = getOkHttpClient(tokenManager, onUnauthorized)

                Retrofit.Builder()
                    .baseUrl(baseUrl)
                    .client(client)
                    .addConverterFactory(GsonConverterFactory.create())
                    .build()
                    .also { retrofitInstance = it }
            }
        }
    }

    fun <T> createService(
        context: Context,
        serviceClass: Class<T>,
        onUnauthorized: (() -> Unit)? = null
    ): T {
        return getRetrofit(context, onUnauthorized = onUnauthorized).create(serviceClass)
    }

    /**
     * Membersihkan instance Retrofit yang tersimpan saat logout
     * agar tidak menggunakan instance atau token lama pada login berikutnya.
     */
    fun resetInstance() {
        synchronized(this) {
            retrofitInstance = null
        }
    }
}
