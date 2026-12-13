package com.example.redznet.data

import com.example.redznet.data.session.TokenManager
import com.example.redznet.model.Booking
import com.example.redznet.model.Paket
import com.example.redznet.model.Station
import com.example.redznet.model.User
import com.example.redznet.network.ApiClient
import com.example.redznet.network.ApiService
import com.example.redznet.network.AuthResponse
import com.example.redznet.network.LoginRequest
import com.example.redznet.network.RegisterRequest
import com.example.redznet.utils.Constants
import com.example.redznet.utils.ValidationUtils
import retrofit2.Response

/**
 * Penghubung antara ViewModel dengan sumber data (REST API Supabase & File Storage lokal).
 * Implementasi method CRUDS, autentikasi JWT, aturan status booking, dan penanganan jaringan.
 */
class RedzNetRepository(
    private val apiService: ApiService,
    private val tokenManager: TokenManager
) {

    // === AUTENTIKASI ===

    suspend fun login(email: String, password: String): Resource<AuthResponse> {
        val response = safeApiCall {
            apiService.login(LoginRequest(email = email, password = password))
        }

        if (response is Resource.Success) {
            val authData = response.data
            val accessToken = authData.accessToken
            val refreshToken = authData.refreshToken
            if (!accessToken.isNullOrBlank() && !refreshToken.isNullOrBlank()) {
                tokenManager.saveTokens(accessToken, refreshToken)
            }
            authData.user?.let { user ->
                tokenManager.saveUserSession(
                    userId = user.id,
                    email = user.email,
                    role = user.role,
                    name = user.nama
                )
            }
        }
        return response
    }

    suspend fun register(nama: String, email: String, password: String): Resource<AuthResponse> {
        val response = safeApiCall {
            apiService.register(RegisterRequest(nama = nama, email = email, password = password))
        }

        if (response is Resource.Success) {
            val authData = response.data
            val accessToken = authData.accessToken
            val refreshToken = authData.refreshToken
            if (!accessToken.isNullOrBlank() && !refreshToken.isNullOrBlank()) {
                tokenManager.saveTokens(accessToken, refreshToken)
            }
            authData.user?.let { user ->
                tokenManager.saveUserSession(
                    userId = user.id,
                    email = user.email,
                    role = user.role,
                    name = user.nama
                )
            }
        }
        return response
    }

    fun logout() {
        tokenManager.clearSession()
        ApiClient.resetInstance()
    }

    fun isLoggedIn(): Boolean = tokenManager.isLoggedIn()

    fun isAdmin(): Boolean = tokenManager.isAdmin()

    fun getCurrentUserId(): String? = tokenManager.getUserId()

    fun getCurrentUserName(): String? = tokenManager.getUserName()

    fun getCurrentUserEmail(): String? = tokenManager.getUserEmail()

    fun getCurrentUserRole(): String? = tokenManager.getUserRole()

    // === USERS CRUDS ===

    suspend fun getUsers(searchQuery: String? = null): Resource<List<User>> {
        if (!tokenManager.isAdmin()) {
            return Resource.Error("Akses ditolak: hanya Admin yang dapat mencari daftar seluruh pengguna.")
        }
        val nameParam = if (!searchQuery.isNullOrBlank()) "ilike.*$searchQuery*" else null
        return safeApiCall { apiService.getUsers(nameQuery = nameParam) }
    }

    suspend fun getUserById(id: String): Resource<User?> {
        val response = safeApiCall { apiService.getUserById(idQuery = "eq.$id") }
        return when (response) {
            is Resource.Success -> Resource.Success(response.data.firstOrNull())
            is Resource.Error -> Resource.Error(response.message, response.cause)
            is Resource.Loading -> Resource.Loading
        }
    }

    suspend fun createUser(user: User): Resource<User?> {
        val response = safeApiCall { apiService.createUser(user) }
        return when (response) {
            is Resource.Success -> Resource.Success(response.data.firstOrNull())
            is Resource.Error -> Resource.Error(response.message, response.cause)
            is Resource.Loading -> Resource.Loading
        }
    }

    suspend fun updateUser(id: String, updates: Map<String, Any>): Resource<User?> {
        val response = safeApiCall { apiService.updateUser(idQuery = "eq.$id", updates = updates) }
        return when (response) {
            is Resource.Success -> Resource.Success(response.data.firstOrNull())
            is Resource.Error -> Resource.Error(response.message, response.cause)
            is Resource.Loading -> Resource.Loading
        }
    }

    suspend fun deleteUser(id: String): Resource<Unit> {
        return safeApiCall { apiService.deleteUser(idQuery = "eq.$id") }
    }

    // === STATIONS CRUDS ===

    suspend fun getStations(
        searchPc: String? = null,
        statusFilter: String? = null
    ): Resource<List<Station>> {
        val pcParam = if (!searchPc.isNullOrBlank()) "ilike.*$searchPc*" else null
        val statusParam = if (!statusFilter.isNullOrBlank()) "eq.$statusFilter" else null
        return safeApiCall {
            apiService.getStations(searchPc = pcParam, statusFilter = statusParam)
        }
    }

    suspend fun createStation(station: Station): Resource<Station?> {
        val response = safeApiCall { apiService.createStation(station) }
        return when (response) {
            is Resource.Success -> Resource.Success(response.data.firstOrNull())
            is Resource.Error -> Resource.Error(response.message, response.cause)
            is Resource.Loading -> Resource.Loading
        }
    }

    suspend fun updateStation(id: String, updates: Map<String, Any>): Resource<Station?> {
        val response = safeApiCall { apiService.updateStation(idQuery = "eq.$id", updates = updates) }
        return when (response) {
            is Resource.Success -> Resource.Success(response.data.firstOrNull())
            is Resource.Error -> Resource.Error(response.message, response.cause)
            is Resource.Loading -> Resource.Loading
        }
    }

    suspend fun deleteStation(id: String): Resource<Unit> {
        return safeApiCall { apiService.deleteStation(idQuery = "eq.$id") }
    }

    // === PAKETS CRUDS ===

    suspend fun getPakets(searchNama: String? = null): Resource<List<Paket>> {
        val namaParam = if (!searchNama.isNullOrBlank()) "ilike.*$searchNama*" else null
        return safeApiCall { apiService.getPakets(searchNama = namaParam) }
    }

    suspend fun createPaket(paket: Paket): Resource<Paket?> {
        val response = safeApiCall { apiService.createPaket(paket) }
        return when (response) {
            is Resource.Success -> Resource.Success(response.data.firstOrNull())
            is Resource.Error -> Resource.Error(response.message, response.cause)
            is Resource.Loading -> Resource.Loading
        }
    }

    suspend fun updatePaket(id: String, updates: Map<String, Any>): Resource<Paket?> {
        val response = safeApiCall { apiService.updatePaket(idQuery = "eq.$id", updates = updates) }
        return when (response) {
            is Resource.Success -> Resource.Success(response.data.firstOrNull())
            is Resource.Error -> Resource.Error(response.message, response.cause)
            is Resource.Loading -> Resource.Loading
        }
    }

    suspend fun deletePaket(id: String): Resource<Unit> {
        return safeApiCall { apiService.deletePaket(idQuery = "eq.$id") }
    }

    // === BOOKINGS CRUDS ===

    suspend fun getBookings(
        userIdFilter: String? = null,
        statusFilter: String? = null
    ): Resource<List<Booking>> {
        val userParam = if (!userIdFilter.isNullOrBlank()) "eq.$userIdFilter" else null
        val statusParam = if (!statusFilter.isNullOrBlank()) "eq.$statusFilter" else null
        return safeApiCall {
            apiService.getBookings(userIdFilter = userParam, statusFilter = statusParam)
        }
    }

    suspend fun hasScheduleConflict(
        stationId: String,
        jadwalWaktu: String,
        durasiJam: Int,
        excludeBookingId: String? = null
    ): Resource<Boolean> {
        val existingResult = getBookings()
        return when (existingResult) {
            is Resource.Success -> {
                val conflict = existingResult.data.any { existing ->
                    existing.stationId == stationId &&
                            existing.id != excludeBookingId &&
                            (existing.statusBooking == Constants.BOOKING_PENDING ||
                                    existing.statusBooking == Constants.BOOKING_CONFIRMED) &&
                            ValidationUtils.isScheduleOverlapping(
                                existingStartStr = existing.jadwalWaktu,
                                existingDurationHours = existing.durasiJam,
                                newStartStr = jadwalWaktu,
                                newDurationHours = durasiJam
                            )
                }
                Resource.Success(conflict)
            }
            is Resource.Error -> Resource.Error(existingResult.message, existingResult.cause)
            is Resource.Loading -> Resource.Loading
        }
    }

    suspend fun createBooking(booking: Booking): Resource<Booking?> {
        if (!ValidationUtils.isValidJadwalFormat(booking.jadwalWaktu)) {
            return Resource.Error("Format jadwal waktu tidak valid (gunakan YYYY-MM-DD HH:mm).")
        }
        when (val conflictCheck = hasScheduleConflict(booking.stationId, booking.jadwalWaktu, booking.durasiJam)) {
            is Resource.Success -> if (conflictCheck.data) {
                return Resource.Error("Jadwal bentrok! Unit PC sudah dipesan pada rentang waktu tersebut.")
            }
            is Resource.Error -> return Resource.Error(conflictCheck.message)
            is Resource.Loading -> Unit
        }

        val pendingBooking = booking.copy(statusBooking = Constants.BOOKING_PENDING)
        val response = safeApiCall { apiService.createBooking(pendingBooking) }
        return when (response) {
            is Resource.Success -> Resource.Success(response.data.firstOrNull())
            is Resource.Error -> Resource.Error(response.message, response.cause)
            is Resource.Loading -> Resource.Loading
        }
    }

    suspend fun updateBooking(
        currentBooking: Booking,
        updates: Map<String, Any>
    ): Resource<Booking?> {
        val isAdmin = tokenManager.isAdmin()
        if (!isAdmin) {
            if (currentBooking.statusBooking != Constants.BOOKING_PENDING) {
                return Resource.Error("Reservasi berstatus '${currentBooking.statusBooking}' bersifat read-only dan tidak dapat diubah.")
            }
            if (updates.containsKey("status_booking")) {
                return Resource.Error("Akses ditolak: hanya Admin yang dapat mengubah status reservasi.")
            }
        }

        val targetStationId = (updates["station_id"] as? String) ?: currentBooking.stationId
        val targetJadwal = (updates["jadwal_waktu"] as? String) ?: currentBooking.jadwalWaktu
        val targetDurasi = (updates["durasi_jam"] as? Int) ?: currentBooking.durasiJam

        if (updates.containsKey("station_id") || updates.containsKey("jadwal_waktu") || updates.containsKey("durasi_jam")) {
            if (!ValidationUtils.isValidJadwalFormat(targetJadwal)) {
                return Resource.Error("Format jadwal waktu tidak valid (gunakan YYYY-MM-DD HH:mm).")
            }
            when (val conflictCheck = hasScheduleConflict(targetStationId, targetJadwal, targetDurasi, currentBooking.id)) {
                is Resource.Success -> if (conflictCheck.data) {
                    return Resource.Error("Jadwal baru bentrok dengan reservasi lain pada unit PC ini.")
                }
                is Resource.Error -> return Resource.Error(conflictCheck.message)
                is Resource.Loading -> Unit
            }
        }

        val response = safeApiCall { apiService.updateBooking(idQuery = "eq.${currentBooking.id}", updates = updates) }
        return when (response) {
            is Resource.Success -> Resource.Success(response.data.firstOrNull())
            is Resource.Error -> Resource.Error(response.message, response.cause)
            is Resource.Loading -> Resource.Loading
        }
    }

    suspend fun deleteBooking(currentBooking: Booking): Resource<Unit> {
        if (!tokenManager.isAdmin() && currentBooking.statusBooking != Constants.BOOKING_PENDING) {
            return Resource.Error("Reservasi berstatus '${currentBooking.statusBooking}' tidak dapat dibatalkan oleh pengguna.")
        }
        return safeApiCall { apiService.deleteBooking(idQuery = "eq.${currentBooking.id}") }
    }

    // === HELPER EKSEKUSI API AMAN ===

    private suspend fun <T> safeApiCall(apiCall: suspend () -> Response<T>): Resource<T> {
        return try {
            val response = apiCall()
            if (response.isSuccessful) {
                val body = response.body()
                if (body != null) {
                    Resource.Success(body)
                } else if (response.code() == 204 || response.code() == 200) {
                    @Suppress("UNCHECKED_CAST")
                    Resource.Success(Unit as T)
                } else {
                    Resource.Error("Respon server kosong (HTTP ${response.code()})")
                }
            } else {
                val errorMessage = when (response.code()) {
                    400 -> "Permintaan tidak valid (HTTP 400)"
                    401 -> "Sesi telah berakhir, silakan login kembali (HTTP 401)"
                    403 -> "Akses ditolak (HTTP 403)"
                    404 -> "Data tidak ditemukan (HTTP 404)"
                    500 -> "Terjadi kesalahan pada server (HTTP 500)"
                    else -> "Gagal memproses data (HTTP ${response.code()})"
                }
                Resource.Error(errorMessage)
            }
        } catch (e: Exception) {
            Resource.Error("Terjadi kesalahan jaringan: ${e.localizedMessage ?: "Koneksi terputus"}", e)
        }
    }
}