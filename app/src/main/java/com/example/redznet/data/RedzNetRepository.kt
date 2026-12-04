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
import retrofit2.Response

/**
 * Penghubung antara ViewModel dengan sumber data (REST API Supabase & File Storage lokal).
 * Implementasi method CRUDS, autentikasi JWT, dan penanganan respons jaringan.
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

    // === USERS CRUDS ===

    suspend fun getUsers(searchQuery: String? = null): Resource<List<User>> {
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

    suspend fun createBooking(booking: Booking): Resource<Booking?> {
        val response = safeApiCall { apiService.createBooking(booking) }
        return when (response) {
            is Resource.Success -> Resource.Success(response.data.firstOrNull())
            is Resource.Error -> Resource.Error(response.message, response.cause)
            is Resource.Loading -> Resource.Loading
        }
    }

    suspend fun updateBooking(id: String, updates: Map<String, Any>): Resource<Booking?> {
        val response = safeApiCall { apiService.updateBooking(idQuery = "eq.$id", updates = updates) }
        return when (response) {
            is Resource.Success -> Resource.Success(response.data.firstOrNull())
            is Resource.Error -> Resource.Error(response.message, response.cause)
            is Resource.Loading -> Resource.Loading
        }
    }

    suspend fun deleteBooking(id: String): Resource<Unit> {
        return safeApiCall { apiService.deleteBooking(idQuery = "eq.$id") }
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
