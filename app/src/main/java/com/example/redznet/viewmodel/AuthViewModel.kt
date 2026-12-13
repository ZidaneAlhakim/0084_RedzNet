package com.example.redznet.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.redznet.data.RedzNetRepository
import com.example.redznet.data.Resource
import com.example.redznet.utils.Constants
import com.example.redznet.utils.ValidationUtils
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AuthUiState(
    val isLoading: Boolean = false,
    val isLoggedIn: Boolean = false,
    val userRole: String = Constants.ROLE_USER,
    val userName: String = "",
    val userEmail: String = "",
    val errorMessage: String? = null,
    val successMessage: String? = null
)

class AuthViewModel(
    private val repository: RedzNetRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        AuthUiState(
            isLoggedIn = repository.isLoggedIn(),
            userRole = repository.getCurrentUserRole() ?: Constants.ROLE_USER,
            userName = repository.getCurrentUserName().orEmpty(),
            userEmail = repository.getCurrentUserEmail().orEmpty()
        )
    )
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    fun login(email: String, password: String) {
        val validationError = ValidationUtils.validateLoginInput(email, password)
        if (validationError != null) {
            _uiState.update { it.copy(errorMessage = validationError, successMessage = null) }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null, successMessage = null) }
            when (val result = repository.login(email.trim(), password)) {
                is Resource.Success -> {
                    val role = result.data.user?.role
                        ?: repository.getCurrentUserRole()
                        ?: Constants.ROLE_USER
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            isLoggedIn = true,
                            userRole = role,
                            userName = repository.getCurrentUserName().orEmpty(),
                            userEmail = repository.getCurrentUserEmail().orEmpty(),
                            successMessage = "Login berhasil"
                        )
                    }
                }
                is Resource.Error -> {
                    _uiState.update { it.copy(isLoading = false, errorMessage = result.message) }
                }
                is Resource.Loading -> Unit
            }
        }
    }

    fun register(nama: String, email: String, password: String) {
        val validationError = ValidationUtils.validateRegisterInput(nama, email, password)
        if (validationError != null) {
            _uiState.update { it.copy(errorMessage = validationError, successMessage = null) }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null, successMessage = null) }
            when (val result = repository.register(nama.trim(), email.trim(), password)) {
                is Resource.Success -> {
                    val loggedIn = repository.isLoggedIn()
                    val role = result.data.user?.role ?: Constants.ROLE_USER
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            isLoggedIn = loggedIn,
                            userRole = role,
                            userName = nama.trim(),
                            userEmail = email.trim(),
                            successMessage = "Registrasi berhasil! Silakan masuk."
                        )
                    }
                }
                is Resource.Error -> {
                    _uiState.update { it.copy(isLoading = false, errorMessage = result.message) }
                }
                is Resource.Loading -> Unit
            }
        }
    }

    fun logout() {
        repository.logout()
        _uiState.value = AuthUiState(isLoggedIn = false)
    }

    fun clearMessages() {
        _uiState.update { it.copy(errorMessage = null, successMessage = null) }
    }
}