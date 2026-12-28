package com.example.redznet.utils

object Constants {
    // Peran Pengguna (Roles)
    const val ROLE_ADMIN = "admin"
    const val ROLE_USER = "user"

    // Konfigurasi Klien Jaringan & Base URL (non-rahasia, tanpa token/secret hardcoded)
    const val BASE_URL = "https://hiusgbswpgztyuqapbdg.supabase.co/"

    // Nama Folder & Direktori Penyimpanan Lokal (Android File Storage)
    const val LOCAL_STORAGE_ROOT_DIR = "redznet_files"
    const val RECEIPT_STORAGE_DIR = "receipts"
    const val EXPORT_STORAGE_DIR = "exports"
    const val TEMP_STORAGE_DIR = "temp"

    // SharedPreferences / Session Keys
    const val PREF_NAME = "redznet_session_prefs"
    const val KEY_ACCESS_TOKEN = "access_token"
    const val KEY_REFRESH_TOKEN = "refresh_token"
    const val KEY_USER_ID = "user_id"
    const val KEY_USER_EMAIL = "user_email"
    const val KEY_USER_NAME = "user_name"
    const val KEY_USER_ROLE = "user_role"

    // Tabel Supabase / Endpoint Resources
    const val TABLE_USERS = "users"
    const val TABLE_STATIONS = "stations"
    const val TABLE_PAKETS = "pakets"
    const val TABLE_BOOKINGS = "bookings"

    // Status Stasiun PC
    const val STATUS_AVAILABLE = "available"
    const val STATUS_OCCUPIED = "occupied"
    const val STATUS_MAINTENANCE = "maintenance"

    // Status Booking
    const val BOOKING_PENDING = "pending"
    const val BOOKING_CONFIRMED = "confirmed"
    const val BOOKING_CANCELLED = "cancelled"
}
