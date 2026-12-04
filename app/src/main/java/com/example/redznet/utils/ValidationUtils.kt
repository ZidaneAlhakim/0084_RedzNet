package com.example.redznet.utils

import android.util.Patterns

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
}
