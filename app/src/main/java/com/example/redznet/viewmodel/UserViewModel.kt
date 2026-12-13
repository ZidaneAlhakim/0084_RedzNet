package com.example.redznet.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.redznet.data.RedzNetRepository
import com.example.redznet.data.Resource
import com.example.redznet.model.User
import com.example.redznet.utils.Constants
import com.example.redznet.utils.ValidationUtils
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

data class UserUiState(
    val isLoading: Boolean = false,
    val isAdmin: Boolean = false,
    val users: List<User> = emptyList(),
    val currentUser: User? = null,
    val searchQuery: String = "",
    val errorMessage: String? = null,
    val successMessage: String? = null
)

class UserViewModel(
    private val repository: RedzNetRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(UserUiState(isAdmin = repository.isAdmin()))
    val uiState: StateFlow<UserUiState> = _uiState.asStateFlow()

    fun loadInitialData() {
        val admin = repository.isAdmin()
        _uiState.update { it.copy(isAdmin = admin) }
        if (admin) {
            loadAllUsers()
        } else {
            loadOwnProfile()
        }
    }

    fun loadAllUsers(query: String = _uiState.value.searchQuery) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null, searchQuery = query) }
            when (val result = repository.getUsers(query)) {
                is Resource.Success -> _uiState.update {
                    it.copy(isLoading = false, users = result.data)
                }
                is Resource.Error -> _uiState.update {
                    it.copy(isLoading = false, errorMessage = result.message)
                }
                is Resource.Loading -> Unit
            }
        }
    }

    fun loadOwnProfile() {
        val userId = repository.getCurrentUserId()
        if (userId.isNullOrBlank()) {
            _uiState.update { it.copy(errorMessage = "Sesi pengguna tidak ditemukan.") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val result = repository.getUserById(userId)) {
                is Resource.Success -> _uiState.update {
                    it.copy(isLoading = false, currentUser = result.data)
                }
                is Resource.Error -> _uiState.update {
                    it.copy(isLoading = false, errorMessage = result.message)
                }
                is Resource.Loading -> Unit
            }
        }
    }

    fun createUser(nama: String, email: String, role: String = Constants.ROLE_USER) {
        if (!ValidationUtils.isValidNama(nama)) {
            _uiState.update { it.copy(errorMessage = "Nama minimal 2 karakter.") }
            return
        }
        if (!ValidationUtils.isValidEmail(email)) {
            _uiState.update { it.copy(errorMessage = "Format email tidak valid.") }
            return
        }

        val newUser = User(
            id = UUID.randomUUID().toString(),
            nama = nama.trim(),
            email = email.trim(),
            role = if (role == Constants.ROLE_ADMIN) Constants.ROLE_ADMIN else Constants.ROLE_USER
        )

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val result = repository.createUser(newUser)) {
                is Resource.Success -> {
                    _uiState.update { it.copy(isLoading = false, successMessage = "Pengguna berhasil ditambahkan.") }
                    loadAllUsers()
                }
                is Resource.Error -> _uiState.update {
                    it.copy(isLoading = false, errorMessage = result.message)
                }
                is Resource.Loading -> Unit
            }
        }
    }

    fun updateUser(id: String, nama: String, email: String, role: String? = null) {
        if (!ValidationUtils.isValidNama(nama)) {
            _uiState.update { it.copy(errorMessage = "Nama minimal 2 karakter.") }
            return
        }
        if (!ValidationUtils.isValidEmail(email)) {
            _uiState.update { it.copy(errorMessage = "Format email tidak valid.") }
            return
        }

        val updates = mutableMapOf<String, Any>(
            "nama" to nama.trim(),
            "email" to email.trim()
        )
        if (repository.isAdmin() && !role.isNullOrBlank()) {
            updates["role"] = role
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val result = repository.updateUser(id, updates)) {
                is Resource.Success -> {
                    _uiState.update { it.copy(isLoading = false, successMessage = "Data pengguna berhasil diperbarui.") }
                    loadInitialData()
                }
                is Resource.Error -> _uiState.update {
                    it.copy(isLoading = false, errorMessage = result.message)
                }
                is Resource.Loading -> Unit
            }
        }
    }

    fun deleteUser(id: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val result = repository.deleteUser(id)) {
                is Resource.Success -> {
                    _uiState.update { it.copy(isLoading = false, successMessage = "Pengguna berhasil dihapus.") }
                    loadAllUsers()
                }
                is Resource.Error -> _uiState.update {
                    it.copy(isLoading = false, errorMessage = result.message)
                }
                is Resource.Loading -> Unit
            }
        }
    }

    fun clearMessages() {
        _uiState.update { it.copy(errorMessage = null, successMessage = null) }
    }
}