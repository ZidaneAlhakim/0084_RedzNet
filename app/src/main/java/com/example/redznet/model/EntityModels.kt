package com.example.redznet.model

/**
 * Model data 4 entitas utama RedzNet sesuai SRS dan skema basis data Supabase (PostgreSQL).
 * Entitas bookings menghubungkan users, stations, dan pakets beserta field dinamis.
 */
data class User(
    val id: String = "",
    val nama: String = "",
    val email: String = "",
    val role: String = "user",
    val createdAt: String = ""
)

data class Station(
    val id: String = "",
    val nomorPc: String = "",
    val kategori: String = "",
    val tarifPerHour: Double = 0.0,
    val status: String = "available",
    val spesifikasi: String = ""
)

data class Paket(
    val id: String = "",
    val namaPaket: String = "",
    val durasiJam: Int = 0,
    val harga: Double = 0.0,
    val deskripsi: String = ""
)

data class Booking(
    val id: String = "",
    val userId: String = "",
    val stationId: String = "",
    val paketId: String = "",
    val jadwalWaktu: String = "",
    val durasiJam: Int = 0,
    val totalBiaya: Double = 0.0,
    val statusBooking: String = "pending",
    val buktiReservasiPath: String? = null
)
