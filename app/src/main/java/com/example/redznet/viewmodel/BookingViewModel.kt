package com.example.redznet.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.redznet.data.RedzNetRepository
import com.example.redznet.data.Resource
import com.example.redznet.data.local.LocalFileRepository
import com.example.redznet.model.Booking
import com.example.redznet.model.Paket
import com.example.redznet.model.Station
import com.example.redznet.utils.Constants
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

data class BookingUiState(
    val isLoading: Boolean = false,
    val isAdmin: Boolean = false,
    val bookings: List<Booking> = emptyList(),
    val filteredBookings: List<Booking> = emptyList(),
    val availableStations: List<Station> = emptyList(),
    val pakets: List<Paket> = emptyList(),
    val searchQuery: String = "",
    val statusFilter: String = "",
    val errorMessage: String? = null,
    val successMessage: String? = null
)

class BookingViewModel(
    private val repository: RedzNetRepository,
    private val localFileRepository: LocalFileRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(BookingUiState(isAdmin = repository.isAdmin()))
    val uiState: StateFlow<BookingUiState> = _uiState.asStateFlow()

    fun loadAllData() {
        val admin = repository.isAdmin()
        val userIdFilter = if (admin) null else repository.getCurrentUserId()

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, isAdmin = admin, errorMessage = null) }

            val stationsRes = repository.getStations()
            val paketsRes = repository.getPakets()
            val bookingsRes = repository.getBookings(userIdFilter = userIdFilter)

            val stationsList = (stationsRes as? Resource.Success)?.data ?: emptyList()
            val paketsList = (paketsRes as? Resource.Success)?.data ?: emptyList()

            when (bookingsRes) {
                is Resource.Success -> {
                    val filtered = filterList(
                        list = bookingsRes.data,
                        query = _uiState.value.searchQuery,
                        status = _uiState.value.statusFilter
                    )
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            bookings = bookingsRes.data,
                            filteredBookings = filtered,
                            availableStations = stationsList,
                            pakets = paketsList
                        )
                    }
                }
                is Resource.Error -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            availableStations = stationsList,
                            pakets = paketsList,
                            errorMessage = bookingsRes.message
                        )
                    }
                }
                is Resource.Loading -> Unit
            }
        }
    }

    fun onSearchOrFilterChange(query: String = _uiState.value.searchQuery, status: String = _uiState.value.statusFilter) {
        val filtered = filterList(_uiState.value.bookings, query, status)
        _uiState.update {
            it.copy(searchQuery = query, statusFilter = status, filteredBookings = filtered)
        }
    }

    private fun filterList(list: List<Booking>, query: String, status: String): List<Booking> {
        val keyword = query.trim().lowercase()
        return list.filter { b ->
            val matchStatus = status.isBlank() || b.statusBooking.equals(status, ignoreCase = true)
            val matchKeyword = keyword.isEmpty() ||
                    b.jadwalWaktu.lowercase().contains(keyword) ||
                    b.statusBooking.lowercase().contains(keyword) ||
                    (b.station?.nomorPc?.lowercase()?.contains(keyword) == true) ||
                    (b.paket?.namaPaket?.lowercase()?.contains(keyword) == true) ||
                    (b.user?.nama?.lowercase()?.contains(keyword) == true)
            matchStatus && matchKeyword
        }
    }

    fun createBooking(
        station: Station,
        paket: Paket,
        jadwalWaktu: String,
        saveLocalReceipt: Boolean = true
    ) {
        val userId = repository.getCurrentUserId()
        if (userId.isNullOrBlank()) {
            _uiState.update { it.copy(errorMessage = "Sesi pengguna tidak valid. Silakan login ulang.") }
            return
        }

        val bookingId = UUID.randomUUID().toString()
        val totalBiaya = paket.harga
        val draftBooking = Booking(
            id = bookingId,
            userId = userId,
            stationId = station.id,
            paketId = paket.id,
            jadwalWaktu = jadwalWaktu.trim(),
            durasiJam = paket.durasiJam,
            totalBiaya = totalBiaya,
            statusBooking = Constants.BOOKING_PENDING,
            station = station,
            paket = paket
        )

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            var receiptPath: String? = null
            if (saveLocalReceipt) {
                val receiptRes = localFileRepository.generateBookingReceipt(draftBooking)
                if (receiptRes is Resource.Success) {
                    receiptPath = receiptRes.data.relativePath
                }
            }

            val finalBooking = draftBooking.copy(buktiReservasiPath = receiptPath)
            when (val result = repository.createBooking(finalBooking)) {
                is Resource.Success -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            successMessage = "Reservasi berhasil dibuat (Status: pending). Bayar on-site di kasir."
                        )
                    }
                    loadAllData()
                }
                is Resource.Error -> _uiState.update {
                    it.copy(isLoading = false, errorMessage = result.message)
                }
                is Resource.Loading -> Unit
            }
        }
    }

    fun updateUserBooking(
        booking: Booking,
        newStationId: String,
        newPaket: Paket,
        newJadwalWaktu: String
    ) {
        val updates = mapOf<String, Any>(
            "station_id" to newStationId,
            "paket_id" to newPaket.id,
            "jadwal_waktu" to newJadwalWaktu.trim(),
            "durasi_jam" to newPaket.durasiJam,
            "total_biaya" to newPaket.harga
        )

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val result = repository.updateBooking(booking, updates)) {
                is Resource.Success -> {
                    _uiState.update { it.copy(isLoading = false, successMessage = "Detail reservasi diperbarui.") }
                    loadAllData()
                }
                is Resource.Error -> _uiState.update {
                    it.copy(isLoading = false, errorMessage = result.message)
                }
                is Resource.Loading -> Unit
            }
        }
    }

    fun updateBookingStatusByAdmin(booking: Booking, newStatus: String) {
        val updates = mapOf<String, Any>("status_booking" to newStatus)
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val result = repository.updateBooking(booking, updates)) {
                is Resource.Success -> {
                    _uiState.update {
                        it.copy(isLoading = false, successMessage = "Status reservasi diubah ke '$newStatus'.")
                    }
                    loadAllData()
                }
                is Resource.Error -> _uiState.update {
                    it.copy(isLoading = false, errorMessage = result.message)
                }
                is Resource.Loading -> Unit
            }
        }
    }

    fun deleteBooking(booking: Booking) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val result = repository.deleteBooking(booking)) {
                is Resource.Success -> {
                    _uiState.update { it.copy(isLoading = false, successMessage = "Reservasi berhasil dibatalkan/dihapus.") }
                    loadAllData()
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