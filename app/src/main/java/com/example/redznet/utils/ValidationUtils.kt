package com.example.redznet.utils

import android.util.Patterns
import java.text.SimpleDateFormat
import java.util.Locale

object ValidationUtils {

    fun isValidEmail(email: String): Boolean {
        return email.isNotBlank() && Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches()
    }

    fun isValidPassword(password: String): Boolean {
        return password.length >= 6
    }

    fun isValidNama(nama: String): Boolean {
        return nama.trim().length >= 2
    }

    fun isValidNomorPc(nomorPc: String): Boolean {
        return nomorPc.trim().isNotEmpty()
    }

    fun isValidHarga(hargaStr: String): Boolean {
        val harga = hargaStr.toDoubleOrNull()
        return harga != null && harga > 0
    }

    fun isValidDurasi(durasiStr: String): Boolean {
        val durasi = durasiStr.toIntOrNull()
        return durasi != null && durasi > 0
    }

    fun validateLoginInput(email: String, password: String): String? {
        if (!isValidEmail(email)) {
            return "Format email tidak valid"
        }
        if (!isValidPassword(password)) {
            return "Password minimal harus 6 karakter"
        }
        return null
    }

    fun validateRegisterInput(nama: String, email: String, password: String): String? {
        if (!isValidNama(nama)) {
            return "Nama minimal 2 karakter"
        }
        if (!isValidEmail(email)) {
            return "Format email tidak valid"
        }
        if (!isValidPassword(password)) {
            return "Password minimal harus 6 karakter"
        }
        return null
    }

    fun isValidJadwalFormat(jadwalWaktu: String): Boolean {
        return parseEpochMillis(jadwalWaktu) != null
    }

    /**
     * Mengecek apakah dua rentang jadwal saling beririsan (time-slot overlap):
     * StartA < EndB && StartB < EndA
     */
    fun isScheduleOverlapping(
        existingStartStr: String,
        existingDurationHours: Int,
        newStartStr: String,
        newDurationHours: Int
    ): Boolean {
        val startA = parseEpochMillis(existingStartStr) ?: return false
        val startB = parseEpochMillis(newStartStr) ?: return false
        val endA = startA + (existingDurationHours.coerceAtLeast(1) * 3_600_000L)
        val endB = startB + (newDurationHours.coerceAtLeast(1) * 3_600_000L)
        return startA < endB && startB < endA
    }

    private fun parseEpochMillis(raw: String): Long? {
        val cleaned = raw.trim().replace("T", " ").take(16)
        val formats = listOf("yyyy-MM-dd HH:mm", "yyyy-MM-dd HH:mm:ss")
        for (pattern in formats) {
            try {
                val sdf = SimpleDateFormat(pattern, Locale.US).apply {
                    isLenient = false
                }
                val date = sdf.parse(cleaned)
                if (date != null) return date.time
            } catch (_: Exception) {
            }
        }
        return null
    }
}