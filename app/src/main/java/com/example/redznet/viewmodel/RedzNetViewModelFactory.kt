package com.example.redznet.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.redznet.data.RedzNetRepository
import com.example.redznet.data.local.LocalFileRepository
import com.example.redznet.data.session.TokenManager
import com.example.redznet.network.ApiClient
import com.example.redznet.network.ApiService

class RedzNetViewModelFactory(
    context: Context,
    private val onUnauthorized: (() -> Unit)? = null
) : ViewModelProvider.Factory {

    private val appContext = context.applicationContext
    private val tokenManager = TokenManager(appContext)
    private val apiService = ApiClient.createService(
        context = appContext,
        serviceClass = ApiService::class.java,
        onUnauthorized = onUnauthorized
    )
    private val repository = RedzNetRepository(apiService, tokenManager)
    private val localFileRepository = LocalFileRepository(appContext)

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return when {
            modelClass.isAssignableFrom(AuthViewModel::class.java) ->
                AuthViewModel(repository) as T
            modelClass.isAssignableFrom(UserViewModel::class.java) ->
                UserViewModel(repository) as T
            modelClass.isAssignableFrom(StationViewModel::class.java) ->
                StationViewModel(repository) as T
            modelClass.isAssignableFrom(PaketViewModel::class.java) ->
                PaketViewModel(repository) as T
            modelClass.isAssignableFrom(BookingViewModel::class.java) ->
                BookingViewModel(repository, localFileRepository) as T
            modelClass.isAssignableFrom(LocalFileViewModel::class.java) ->
                LocalFileViewModel(localFileRepository) as T
            else -> throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
    }
}