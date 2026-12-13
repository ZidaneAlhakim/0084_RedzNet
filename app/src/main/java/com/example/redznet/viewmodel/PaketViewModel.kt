package com.example.redznet.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.redznet.data.RedzNetRepository
import com.example.redznet.data.Resource
import com.example.redznet.model.Paket
import com.example.redznet.utils.ValidationUtils
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

data class PaketUiState(
    val isLoading: Boolean = false,
    val isAdmin: Boolean = false,
    val pakets: List<Paket> = emptyList(),
    val searchQuery: String = "",
    val errorMessage: String? = null,
    val successMessage: String? = null
)

class PaketViewModel(
    private val repository: RedzNetRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(PaketUiState(isAdmin = repository.isAdmin()))
    val uiState: StateFlow<PaketUiState> = _uiState.asStateFlow()

    fun loadPakets(query: String = _uiState.value.searchQuery) {
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoading = true,
                    isAdmin = repository.isAdmin(),
                    searchQuery = query,
                    errorMessage = null
                )
            }
            when (val result = repository.getPakets(query)) {
                is Resource.Success -> _uiState.update {
                    it.copy(isLoading = false, pakets = result.data)
                }
                is Resource.Error -> _uiState.update {
                    it.copy(isLoading = false, errorMessage = result.message)
                }
                is Resource.Loading -> Unit
            }
        }
    }

    fun createPaket(
        namaPaket: String,
        durasiStr: String,
        hargaStr: String,
        deskripsi: String
    ) {
        if (namaPaket.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Nama paket wajib diisi.") }
            return
        }
        if (!ValidationUtils.isValidDurasi(durasiStr)) {
            _uiState.update { it.copy(errorMessage = "Durasi jam harus berupa angka lebih dari 0.") }
            return
        }
        if (!ValidationUtils.isValidHarga(hargaStr)) {
            _uiState.update { it.copy(errorMessage = "Harga paket harus lebih dari 0.") }
            return
        }

        val paket = Paket(
            id = UUID.randomUUID().toString(),
            namaPaket = namaPaket.trim(),
            durasiJam = durasiStr.toInt(),
            harga = hargaStr.toDouble(),
            deskripsi = deskripsi.trim()
        )

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val result = repository.createPaket(paket)) {
                is Resource.Success -> {
                    _uiState.update { it.copy(isLoading = false, successMessage = "Paket layanan berhasil ditambahkan.") }
                    loadPakets()
                }
                is Resource.Error -> _uiState.update {
                    it.copy(isLoading = false, errorMessage = result.message)
                }
                is Resource.Loading -> Unit
            }
        }
    }

    fun updatePaket(
        id: String,
        namaPaket: String,
        durasiStr: String,
        hargaStr: String,
        deskripsi: String
    ) {
        if (namaPaket.isBlank() || !ValidationUtils.isValidDurasi(durasiStr) || !ValidationUtils.isValidHarga(hargaStr)) {
            _uiState.update { it.copy(errorMessage = "Pastikan nama, durasi (>0), dan harga (>0) valid.") }
            return
        }

        val updates = mapOf<String, Any>(
            "nama_paket" to namaPaket.trim(),
            "durasi_jam" to durasiStr.toInt(),
            "harga" to hargaStr.toDouble(),
            "deskripsi" to deskripsi.trim()
        )

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val result = repository.updatePaket(id, updates)) {
                is Resource.Success -> {
                    _uiState.update { it.copy(isLoading = false, successMessage = "Paket layanan berhasil diperbarui.") }
                    loadPakets()
                }
                is Resource.Error -> _uiState.update {
                    it.copy(isLoading = false, errorMessage = result.message)
                }
                is Resource.Loading -> Unit
            }
        }
    }

    fun deletePaket(id: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val result = repository.deletePaket(id)) {
                is Resource.Success -> {
                    _uiState.update { it.copy(isLoading = false, successMessage = "Paket layanan berhasil dihapus.") }
                    loadPakets()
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