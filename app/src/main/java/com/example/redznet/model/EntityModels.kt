package com.example.redznet.model

import com.google.gson.annotations.SerializedName

/**
 * Model data 4 entitas utama RedzNet sesuai SRS dan skema basis data Supabase (PostgreSQL).
 * Entitas bookings menghubungkan users, stations, dan pakets beserta field dinamis.
 */
data class User(
    @SerializedName("id")
    val id: String = "",

    @SerializedName("nama")
    val nama: String = "",

    @SerializedName("email")
    val email: String = "",

    @SerializedName("role")
    val role: String = "user",

    @SerializedName("created_at")
    val createdAt: String = ""
)

data class Station(
    @SerializedName("id")
    val id: String = "",

    @SerializedName("nomor_pc")
    val nomorPc: String = "",

    @SerializedName("kategori")
    val kategori: String = "",

    @SerializedName("tarif_per_hour")
    val tarifPerHour: Double = 0.0,

    @SerializedName("status")
    val status: String = "available",

    @SerializedName("spesifikasi")
    val spesifikasi: String = ""
)

data class Paket(
    @SerializedName("id")
    val id: String = "",

    @SerializedName("nama_paket")
    val namaPaket: String = "",

    @SerializedName("durasi_jam")
    val durasiJam: Int = 0,

    @SerializedName("harga")
    val harga: Double = 0.0,

    @SerializedName("deskripsi")
    val deskripsi: String = ""
)

data class Booking(
    @SerializedName("id")
    val id: String = "",

    @SerializedName("user_id")
    val userId: String = "",

    @SerializedName("station_id")
    val stationId: String = "",

    @SerializedName("paket_id")
    val paketId: String = "",

    @SerializedName("jadwal_waktu")
    val jadwalWaktu: String = "",

    @SerializedName("durasi_jam")
    val durasiJam: Int = 0,

    @SerializedName("total_biaya")
    val totalBiaya: Double = 0.0,

    @SerializedName("status_booking")
    val statusBooking: String = "pending",

    @SerializedName("bukti_reservasi_path")
    val buktiReservasiPath: String? = null,

    // Objek relasi opsional saat membaca JOIN response dari REST API Supabase
    @SerializedName("user")
    val user: User? = null,

    @SerializedName("station")
    val station: Station? = null,

    @SerializedName("paket")
    val paket: Paket? = null


)

/**
 * Model metadata berkas lokal pada Android File Storage (tanpa Room DB).
 * Selaras dengan Data Dictionary B.4 (atribut 26-30).
 */
data class LocalReceiptFile(
    val fileName: String,
    val relativePath: String,
    val directoryType: String,
    val fileSize: Long,
    val lastModified: Long,
    val content: String = ""
)
