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
import com.example.redznet.network.RefreshTokenRequest
import com.example.redznet.network.RegisterRequest
import com.example.redznet.utils.Constants
import com.example.redznet.utils.ValidationUtils
import retrofit2.Response
import java.io.IOException

class RedzNetRepository(
    private val apiService: ApiService,
    private val tokenManager: TokenManager
) {

    // === INFORMASI SESI LOKAL ===
    fun isLoggedIn(): Boolean = tokenManager.isLoggedIn()
    fun isAdmin(): Boolean = tokenManager.isAdmin()
    fun getCurrentUserId(): String? = tokenManager.getUserId()
    fun getCurrentUserEmail(): String? = tokenManager.getUserEmail()
    fun getCurrentUserName(): String? = tokenManager.getUserName()
    fun getCurrentUserRole(): String? = tokenManager.getUserRole()

    fun logout() {
        tokenManager.clearSession()
        ApiClient.resetInstance()
    }

    // === AUTENTIKASI ===
    suspend fun login(email: String, password: String): Resource<AuthResponse> {
        return safeApiCall {
            val response = apiService.login(LoginRequest(email = email, password = password))
            if (response.isSuccessful) {
                val body = response.body()
                if (body != null && !body.accessToken.isNullOrBlank()) {
                    tokenManager.saveTokens(
                        accessToken = body.accessToken,
                        refreshToken = body.refreshToken.orEmpty()
                    )
                    val authUser = body.user
                    val userId = authUser?.id.orEmpty()

                    // Ambil nama & role asli dari tabel public.users
                    var realRole = Constants.ROLE_USER
                    var realName = authUser?.nama.orEmpty()
                    if (userId.isNotBlank()) {
                        val profileRes = getUserById(userId)
                        if (profileRes is Resource.Success) {
                            realRole = profileRes.data.role
                            realName = profileRes.data.nama
                        }
                    }

                    tokenManager.saveUserSession(
                        userId = userId,
                        email = authUser?.email ?: email,
                        role = realRole,
                        name = realName
                    )
                    Resource.Success(body)
                } else {
                    Resource.Error("Gagal memuat data akun. Silakan coba lagi.")
                }
            } else {
                Resource.Error(parseHttpError(response.code(), response.errorBody()?.string()))
            }
        }
    }

    suspend fun register(nama: String, email: String, password: String): Resource<AuthResponse> {
        return safeApiCall {
            val response = apiService.register(
                RegisterRequest(email = email, password = password, nama = nama)
            )
            if (response.isSuccessful) {
                val body = response.body()
                if (body != null) {
                    if (!body.accessToken.isNullOrBlank()) {
                        tokenManager.saveTokens(
                            accessToken = body.accessToken,
                            refreshToken = body.refreshToken.orEmpty()
                        )
                        val authUser = body.user
                        tokenManager.saveUserSession(
                            userId = authUser?.id.orEmpty(),
                            email = authUser?.email ?: email,
                            role = Constants.ROLE_USER,
                            name = nama
                        )
                    }
                    Resource.Success(body)
                } else {
                    Resource.Error("Pendaftaran belum berhasil. Silakan coba lagi.")
                }
            } else {
                Resource.Error(parseHttpError(response.code(), response.errorBody()?.string()))
            }
        }
    }

    suspend fun refreshToken(): Resource<AuthResponse> {
        val currentRefreshToken = tokenManager.getRefreshToken()
        if (currentRefreshToken.isNullOrBlank()) {
            return Resource.Error("Sesi Anda telah berakhir. Silakan masuk kembali.")
        }
        return safeApiCall {
            val response = apiService.refreshToken(RefreshTokenRequest(currentRefreshToken))
            if (response.isSuccessful) {
                val body = response.body()
                if (body != null && !body.accessToken.isNullOrBlank()) {
                    tokenManager.saveTokens(
                        accessToken = body.accessToken,
                        refreshToken = body.refreshToken ?: currentRefreshToken
                    )
                    Resource.Success(body)
                } else {
                    Resource.Error("Gagal memperbarui sesi. Silakan masuk kembali.")
                }
            } else {
                Resource.Error(parseHttpError(response.code(), response.errorBody()?.string()))
            }
        }
    }

    // === USERS CRUDS ===
    suspend fun getUsers(searchQuery: String = ""): Resource<List<User>> {
        if (!tokenManager.isAdmin()) {
            return Resource.Error("Hanya admin yang dapat melihat daftar semua pengguna.")
        }
        return safeApiCall {
            val nameFilter = if (searchQuery.isNotBlank()) "ilike.*${searchQuery.trim()}*" else null
            val response = apiService.getUsers(nameQuery = nameFilter)
            handleListResponse(response)
        }
    }

    suspend fun getUserById(userId: String): Resource<User> {
        return safeApiCall {
            val response = apiService.getUserById(idQuery = "eq.$userId")
            if (response.isSuccessful) {
                val user = response.body()?.firstOrNull()
                if (user != null) Resource.Success(user)
                else Resource.Error("Data pengguna tidak ditemukan.")
            } else {
                Resource.Error(parseHttpError(response.code(), response.errorBody()?.string()))
            }
        }
    }

    suspend fun createUser(user: User): Resource<User> {
        if (!tokenManager.isAdmin()) {
            return Resource.Error("Hanya admin yang dapat menambahkan pengguna baru.")
        }
        return safeApiCall {
            val response = apiService.createUser(user)
            handleSingleFromListResponse(response, "Gagal menambahkan data pengguna.")
        }
    }

    suspend fun updateUser(id: String, updates: Map<String, Any>): Resource<User> {
        val currentId = tokenManager.getUserId()
        if (!tokenManager.isAdmin() && id != currentId) {
            return Resource.Error("Anda hanya dapat mengubah profil milik Anda sendiri.")
        }
        return safeApiCall {
            val response = apiService.updateUser(idQuery = "eq.$id", updates = updates)
            handleSingleFromListResponse(response, "Gagal memperbarui data pengguna.")
        }
    }

    suspend fun deleteUser(id: String): Resource<Unit> {
        if (!tokenManager.isAdmin()) {
            return Resource.Error("Hanya admin yang dapat menghapus akun pengguna.")
        }
        return safeApiCall {
            val response = apiService.deleteUser(idQuery = "eq.$id")
            handleUnitResponse(response)
        }
    }

    // === STATIONS CRUDS ===
    suspend fun getStations(searchQuery: String = "", statusFilter: String = ""): Resource<List<Station>> {
        return safeApiCall {
            val pcFilter = if (searchQuery.isNotBlank()) "ilike.*${searchQuery.trim()}*" else null
            val statusQuery = if (statusFilter.isNotBlank()) "eq.${statusFilter.trim()}" else null
            val response = apiService.getStations(searchPc = pcFilter, statusFilter = statusQuery)
            handleListResponse(response)
        }
    }

    suspend fun createStation(station: Station): Resource<Station> {
        if (!tokenManager.isAdmin()) {
            return Resource.Error("Hanya admin yang dapat menambah unit PC.")
        }
        return safeApiCall {
            val response = apiService.createStation(station)
            handleSingleFromListResponse(response, "Gagal menambahkan unit PC.")
        }
    }

    suspend fun updateStation(id: String, updates: Map<String, Any>): Resource<Station> {
        if (!tokenManager.isAdmin()) {
            return Resource.Error("Hanya admin yang dapat mengubah data unit PC.")
        }
        return safeApiCall {
            val response = apiService.updateStation(idQuery = "eq.$id", updates = updates)
            handleSingleFromListResponse(response, "Gagal memperbarui data unit PC.")
        }
    }

    suspend fun deleteStation(id: String): Resource<Unit> {
        if (!tokenManager.isAdmin()) {
            return Resource.Error("Hanya admin yang dapat menghapus unit PC.")
        }
        return safeApiCall {
            val response = apiService.deleteStation(idQuery = "eq.$id")
            handleUnitResponse(response)
        }
    }

    // === PAKETS CRUDS ===
    suspend fun getPakets(searchQuery: String = ""): Resource<List<Paket>> {
        return safeApiCall {
            val namaFilter = if (searchQuery.isNotBlank()) "ilike.*${searchQuery.trim()}*" else null
            val response = apiService.getPakets(searchNama = namaFilter)
            handleListResponse(response)
        }
    }

    suspend fun createPaket(paket: Paket): Resource<Paket> {
        if (!tokenManager.isAdmin()) {
            return Resource.Error("Hanya admin yang dapat menambah paket layanan.")
        }
        return safeApiCall {
            val response = apiService.createPaket(paket)
            handleSingleFromListResponse(response, "Gagal menambahkan paket layanan.")
        }
    }

    suspend fun updatePaket(id: String, updates: Map<String, Any>): Resource<Paket> {
        if (!tokenManager.isAdmin()) {
            return Resource.Error("Hanya admin yang dapat mengubah paket layanan.")
        }
        return safeApiCall {
            val response = apiService.updatePaket(idQuery = "eq.$id", updates = updates)
            handleSingleFromListResponse(response, "Gagal memperbarui paket layanan.")
        }
    }

    suspend fun deletePaket(id: String): Resource<Unit> {
        if (!tokenManager.isAdmin()) {
            return Resource.Error("Hanya admin yang dapat menghapus paket layanan.")
        }
        return safeApiCall {
            val response = apiService.deletePaket(idQuery = "eq.$id")
            handleUnitResponse(response)
        }
    }

    // === BOOKINGS CRUDS + ATURAN BISNIS SRS ===
    suspend fun getBookings(
        userIdFilter: String? = null,
        statusFilter: String? = null
    ): Resource<List<Booking>> {
        return safeApiCall {
            val uidQuery = if (!userIdFilter.isNullOrBlank()) "eq.$userIdFilter" else null
            val stQuery = if (!statusFilter.isNullOrBlank()) "eq.$statusFilter" else null
            val response = apiService.getBookings(userIdFilter = uidQuery, statusFilter = stQuery)
            handleListResponse(response)
        }
    }

    suspend fun createBooking(booking: Booking): Resource<Booking> {
        if (!ValidationUtils.isValidJadwalFormat(booking.jadwalWaktu)) {
            return Resource.Error("Format jadwal belum sesuai. Gunakan contoh: 2026-12-29 19:00.")
        }

        val conflictResult = checkScheduleConflict(
            stationId = booking.stationId,
            jadwalWaktu = booking.jadwalWaktu,
            durasiJam = booking.durasiJam
        )
        if (conflictResult != null) {
            return Resource.Error(conflictResult)
        }

        // Kirim hanya kolom asli tabel bookings (tanpa objek relasi user/station/paket)
        val payload = booking.copy(
            user = null,
            station = null,
            paket = null
        )

        return safeApiCall {
            val response = apiService.createBooking(payload)
            handleSingleFromListResponse(response, "Gagal membuat reservasi. Silakan coba lagi.")
        }
    }

    suspend fun updateBooking(existingBooking: Booking, updates: Map<String, Any>): Resource<Booking> {
        if (!tokenManager.isAdmin() && existingBooking.statusBooking != Constants.BOOKING_PENDING) {
            return Resource.Error("Reservasi yang sudah diproses tidak dapat diubah lagi.")
        }

        val newJadwal = updates["jadwal_waktu"] as? String ?: existingBooking.jadwalWaktu
        val newStationId = updates["station_id"] as? String ?: existingBooking.stationId
        val newDurasi = (updates["durasi_jam"] as? Number)?.toInt() ?: existingBooking.durasiJam

        if (updates.containsKey("jadwal_waktu") || updates.containsKey("station_id") || updates.containsKey("durasi_jam")) {
            if (!ValidationUtils.isValidJadwalFormat(newJadwal)) {
                return Resource.Error("Format jadwal belum sesuai. Gunakan contoh: 2026-12-29 19:00.")
            }
            val conflictResult = checkScheduleConflict(
                stationId = newStationId,
                jadwalWaktu = newJadwal,
                durasiJam = newDurasi,
                excludeBookingId = existingBooking.id
            )
            if (conflictResult != null) {
                return Resource.Error(conflictResult)
            }
        }

        return safeApiCall {
            val response = apiService.updateBooking(idQuery = "eq.${existingBooking.id}", updates = updates)
            handleSingleFromListResponse(response, "Gagal memperbarui reservasi.")
        }
    }

    suspend fun deleteBooking(booking: Booking): Resource<Unit> {
        if (!tokenManager.isAdmin() && booking.statusBooking != Constants.BOOKING_PENDING) {
            return Resource.Error("Reservasi yang sudah diproses tidak dapat dibatalkan.")
        }
        return safeApiCall {
            val response = apiService.deleteBooking(idQuery = "eq.${booking.id}")
            handleUnitResponse(response)
        }
    }

    private suspend fun checkScheduleConflict(
        stationId: String,
        jadwalWaktu: String,
        durasiJam: Int,
        excludeBookingId: String? = null
    ): String? {
        val allBookingsResult = getBookings()
        if (allBookingsResult is Resource.Success) {
            val hasConflict = allBookingsResult.data.any { existing ->
                existing.id != excludeBookingId &&
                        existing.stationId == stationId &&
                        existing.statusBooking != Constants.BOOKING_CANCELLED &&
                        ValidationUtils.isScheduleOverlapping(
                            existingStartStr = existing.jadwalWaktu,
                            existingDurationHours = existing.durasiJam,
                            newStartStr = jadwalWaktu,
                            newDurationHours = durasiJam
                        )
            }
            if (hasConflict) {
                return "Jadwal tersebut sudah dipesan orang lain. Silakan pilih jam atau PC lain."
            }
        }
        return null
    }

    // === HELPER RESPONS & ERROR RAMAH PENGGUNA ===
    private suspend fun <T> safeApiCall(block: suspend () -> Resource<T>): Resource<T> {
        return try {
            block()
        } catch (e: IOException) {
            Resource.Error("Tidak ada koneksi internet. Periksa jaringan Anda lalu coba lagi.")
        } catch (e: Exception) {
            Resource.Error("Terjadi kendala saat memproses permintaan. Silakan coba lagi.")
        }
    }

    private fun <T> handleListResponse(response: Response<List<T>>): Resource<List<T>> {
        return if (response.isSuccessful) {
            Resource.Success(response.body() ?: emptyList())
        } else {
            Resource.Error(parseHttpError(response.code(), response.errorBody()?.string()))
        }
    }

    private fun <T> handleSingleFromListResponse(
        response: Response<List<T>>,
        emptyMessage: String
    ): Resource<T> {
        return if (response.isSuccessful) {
            val item = response.body()?.firstOrNull()
            if (item != null) Resource.Success(item)
            else Resource.Error(emptyMessage)
        } else {
            Resource.Error(parseHttpError(response.code(), response.errorBody()?.string()))
        }
    }

    private fun handleUnitResponse(response: Response<Unit>): Resource<Unit> {
        return if (response.isSuccessful) {
            Resource.Success(Unit)
        } else {
            Resource.Error(parseHttpError(response.code(), response.errorBody()?.string()))
        }
    }

    private fun parseHttpError(code: Int, rawError: String? = null): String {
        return when (code) {
            400 -> when {
                rawError?.contains("Invalid login credentials", ignoreCase = true) == true ->
                    "Email atau password salah. Silakan cek kembali."
                rawError?.contains("Email not confirmed", ignoreCase = true) == true ->
                    "Akun belum diverifikasi. Silakan konfirmasi email Anda terlebih dahulu."
                rawError?.contains("already registered", ignoreCase = true) == true ->
                    "Email ini sudah terdaftar. Silakan langsung masuk."
                else -> "Data yang dimasukkan belum sesuai. Silakan periksa kembali."
            }
            401 -> "Sesi Anda telah berakhir. Silakan masuk kembali."
            403 -> "Anda tidak memiliki izin untuk melakukan tindakan ini."
            404 -> "Data yang dicari tidak ditemukan."
            409 -> "Data sudah ada atau jadwal bentrok dengan pesanan lain."
            422 -> "Data tidak dapat diproses. Pastikan semua kolom sudah benar."
            429 -> "Terlalu banyak percobaan dalam waktu singkat. Silakan tunggu sebentar lalu coba lagi."
            in 500..599 -> "Server sedang bermasalah. Coba beberapa saat lagi."
            else -> "Terjadi gangguan koneksi. Silakan coba lagi."
        }
    }
}