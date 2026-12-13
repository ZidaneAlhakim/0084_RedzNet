package com.example.redznet.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.redznet.data.RedzNetRepository
import com.example.redznet.data.Resource
import com.example.redznet.model.Station
import com.example.redznet.utils.Constants
import com.example.redznet.utils.ValidationUtils
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

data class StationUiState(
    val isLoading: Boolean = false,
    val isAdmin: Boolean = false,
    val stations: List<Station> = emptyList(),
    val searchQuery: String = "",
    val statusFilter: String = "",
    val errorMessage: String? = null,
    val successMessage: String? = null
)

class StationViewModel(
    private val repository: RedzNetRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(StationUiState(isAdmin = repository.isAdmin()))
    val uiState: StateFlow<StationUiState> = _uiState.asStateFlow()

    fun loadStations(
        query: String = _uiState.value.searchQuery,
        status: String = _uiState.value.statusFilter
    ) {
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoading = true,
                    isAdmin = repository.isAdmin(),
                    searchQuery = query,
                    statusFilter = status,
                    errorMessage = null
                )
            }
            when (val result = repository.getStations(query, status)) {
                is Resource.Success -> _uiState.update {
                    it.copy(isLoading = false, stations = result.data)
                }
                is Resource.Error -> _uiState.update {
                    it.copy(isLoading = false, errorMessage = result.message)
                }
                is Resource.Loading -> Unit
            }
        }
    }

    fun createStation(
        nomorPc: String,
        kategori: String,
        tarifStr: String,
        status: String = Constants.STATUS_AVAILABLE,
        spesifikasi: String
    ) {
        if (!ValidationUtils.isValidNomorPc(nomorPc)) {
            _uiState.update { it.copy(errorMessage = "Nomor PC wajib diisi.") }
            return
        }
        if (kategori.isBlank() || spesifikasi.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Kategori dan spesifikasi wajib diisi.") }
            return
        }
        if (!ValidationUtils.isValidHarga(tarifStr)) {
            _uiState.update { it.copy(errorMessage = "Tarif per jam harus berupa angka lebih dari 0.") }
            return
        }

        val station = Station(
            id = UUID.randomUUID().toString(),
            nomorPc = nomorPc.trim(),
            kategori = kategori.trim(),
            tarifPerHour = tarifStr.toDouble(),
            status = status,
            spesifikasi = spesifikasi.trim()
        )

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val result = repository.createStation(station)) {
                is Resource.Success -> {
                    _uiState.update { it.copy(isLoading = false, successMessage = "Unit station berhasil ditambahkan.") }
                    loadStations()
                }
                is Resource.Error -> _uiState.update {
                    it.copy(isLoading = false, errorMessage = result.message)
                }
                is Resource.Loading -> Unit
            }
        }
    }

    fun updateStation(
        id: String,
        nomorPc: String,
        kategori: String,
        tarifStr: String,
        status: String,
        spesifikasi: String
    ) {
        if (!ValidationUtils.isValidNomorPc(nomorPc) || kategori.isBlank() || spesifikasi.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Semua field station wajib diisi.") }
            return
        }
        if (!ValidationUtils.isValidHarga(tarifStr)) {
            _uiState.update { it.copy(errorMessage = "Tarif per jam harus lebih dari 0.") }
            return
        }

        val updates = mapOf<String, Any>(
            "nomor_pc" to nomorPc.trim(),
            "kategori" to kategori.trim(),
            "tarif_per_hour" to tarifStr.toDouble(),
            "status" to status,
            "spesifikasi" to spesifikasi.trim()
        )

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val result = repository.updateStation(id, updates)) {
                is Resource.Success -> {
                    _uiState.update { it.copy(isLoading = false, successMessage = "Data station berhasil diperbarui.") }
                    loadStations()
                }
                is Resource.Error -> _uiState.update {
                    it.copy(isLoading = false, errorMessage = result.message)
                }
                is Resource.Loading -> Unit
            }
        }
    }

    fun deleteStation(id: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val result = repository.deleteStation(id)) {
                is Resource.Success -> {
                    _uiState.update { it.copy(isLoading = false, successMessage = "Unit station berhasil dihapus.") }
                    loadStations()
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