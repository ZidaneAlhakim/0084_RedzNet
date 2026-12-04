package com.example.redznet.network

import com.example.redznet.model.Booking
import com.example.redznet.model.Paket
import com.example.redznet.model.Station
import com.example.redznet.model.User
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Headers
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Query

/**
 * Antarmuka HTTP Retrofit REST API Supabase / Backend RedzNet.
 */
interface ApiService {

    // === AUTENTIKASI ===
    @POST("auth/v1/token?grant_type=password")
    suspend fun login(
        @Body request: LoginRequest
    ): Response<AuthResponse>

    @POST("auth/v1/signup")
    suspend fun register(
        @Body request: RegisterRequest
    ): Response<AuthResponse>

    @POST("auth/v1/token?grant_type=refresh_token")
    suspend fun refreshToken(
        @Body request: RefreshTokenRequest
    ): Response<AuthResponse>

    // === USERS CRUDS ===
    @GET("rest/v1/users")
    suspend fun getUsers(
        @Query("select") select: String = "*",
        @Query("nama") nameQuery: String? = null
    ): Response<List<User>>

    @GET("rest/v1/users")
    suspend fun getUserById(
        @Query("id") idQuery: String,
        @Query("select") select: String = "*"
    ): Response<List<User>>

    @Headers("Prefer: return=representation")
    @POST("rest/v1/users")
    suspend fun createUser(
        @Body user: User
    ): Response<List<User>>

    @Headers("Prefer: return=representation")
    @PATCH("rest/v1/users")
    suspend fun updateUser(
        @Query("id") idQuery: String,
        @Body updates: Map<String, @JvmSuppressWildcards Any>
    ): Response<List<User>>

    @DELETE("rest/v1/users")
    suspend fun deleteUser(
        @Query("id") idQuery: String
    ): Response<Unit>

    // === STATIONS CRUDS ===
    @GET("rest/v1/stations")
    suspend fun getStations(
        @Query("select") select: String = "*",
        @Query("nomor_pc") searchPc: String? = null,
        @Query("status") statusFilter: String? = null
    ): Response<List<Station>>

    @Headers("Prefer: return=representation")
    @POST("rest/v1/stations")
    suspend fun createStation(
        @Body station: Station
    ): Response<List<Station>>

    @Headers("Prefer: return=representation")
    @PATCH("rest/v1/stations")
    suspend fun updateStation(
        @Query("id") idQuery: String,
        @Body updates: Map<String, @JvmSuppressWildcards Any>
    ): Response<List<Station>>

    @DELETE("rest/v1/stations")
    suspend fun deleteStation(
        @Query("id") idQuery: String
    ): Response<Unit>

    // === PAKETS CRUDS ===
    @GET("rest/v1/pakets")
    suspend fun getPakets(
        @Query("select") select: String = "*",
        @Query("nama_paket") searchNama: String? = null
    ): Response<List<Paket>>

    @Headers("Prefer: return=representation")
    @POST("rest/v1/pakets")
    suspend fun createPaket(
        @Body paket: Paket
    ): Response<List<Paket>>

    @Headers("Prefer: return=representation")
    @PATCH("rest/v1/pakets")
    suspend fun updatePaket(
        @Query("id") idQuery: String,
        @Body updates: Map<String, @JvmSuppressWildcards Any>
    ): Response<List<Paket>>

    @DELETE("rest/v1/pakets")
    suspend fun deletePaket(
        @Query("id") idQuery: String
    ): Response<Unit>

    // === BOOKINGS CRUDS ===
    @GET("rest/v1/bookings")
    suspend fun getBookings(
        @Query("select") select: String = "*,user:users(*),station:stations(*),paket:pakets(*)",
        @Query("user_id") userIdFilter: String? = null,
        @Query("status_booking") statusFilter: String? = null
    ): Response<List<Booking>>

    @Headers("Prefer: return=representation")
    @POST("rest/v1/bookings")
    suspend fun createBooking(
        @Body booking: Booking
    ): Response<List<Booking>>

    @Headers("Prefer: return=representation")
    @PATCH("rest/v1/bookings")
    suspend fun updateBooking(
        @Query("id") idQuery: String,
        @Body updates: Map<String, @JvmSuppressWildcards Any>
    ): Response<List<Booking>>

    @DELETE("rest/v1/bookings")
    suspend fun deleteBooking(
        @Query("id") idQuery: String
    ): Response<Unit>
}
