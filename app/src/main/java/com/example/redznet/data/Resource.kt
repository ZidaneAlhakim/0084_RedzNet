package com.example.redznet.data

/**
 * Wrapper status hasil respons data / jaringan untuk ViewModel & UI RedzNet.
 */
sealed class Resource<out T> {
    data class Success<out T>(val data: T) : Resource<T>()
    data class Error(val message: String, val cause: Throwable? = null) : Resource<Nothing>()
    data object Loading : Resource<Nothing>()
}
