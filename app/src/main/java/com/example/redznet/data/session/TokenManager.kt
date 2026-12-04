package com.example.redznet.data.session

import android.content.Context
import android.content.SharedPreferences
import com.example.redznet.utils.Constants

/**
 * Pengelola token JWT & sesi pengguna aktif (W2-05).
 * Menyimpan, membaca, dan menghapus Access Token, Refresh Token, serta peran pengguna.
 */
class TokenManager(context: Context) {

    private val prefs: SharedPreferences = context.getSharedPreferences(
        Constants.PREF_NAME,
        Context.MODE_PRIVATE
    )

    fun saveTokens(accessToken: String, refreshToken: String) {
        prefs.edit()
            .putString(Constants.KEY_ACCESS_TOKEN, accessToken)
            .putString(Constants.KEY_REFRESH_TOKEN, refreshToken)
            .apply()
    }

    fun getAccessToken(): String? {
        return prefs.getString(Constants.KEY_ACCESS_TOKEN, null)
    }

    fun getRefreshToken(): String? {
        return prefs.getString(Constants.KEY_REFRESH_TOKEN, null)
    }

    fun saveUserSession(
        userId: String,
        email: String,
        role: String,
        name: String = ""
    ) {
        prefs.edit()
            .putString(Constants.KEY_USER_ID, userId)
            .putString(Constants.KEY_USER_EMAIL, email)
            .putString(Constants.KEY_USER_ROLE, role)
            .putString(Constants.KEY_USER_NAME, name)
            .apply()
    }

    fun getUserId(): String? {
        return prefs.getString(Constants.KEY_USER_ID, null)
    }

    fun getUserEmail(): String? {
        return prefs.getString(Constants.KEY_USER_EMAIL, null)
    }

    fun getUserRole(): String? {
        return prefs.getString(Constants.KEY_USER_ROLE, null)
    }

    fun getUserName(): String? {
        return prefs.getString(Constants.KEY_USER_NAME, null)
    }

    fun isLoggedIn(): Boolean {
        return !getAccessToken().isNull_or_blank()
    }

    fun isAdmin(): Boolean {
        return getUserRole() == Constants.ROLE_ADMIN
    }

    fun clearSession() {
        prefs.edit().clear().apply()
    }

    private fun String?.isNull_or_blank(): Boolean {
        return this.isNullOrBlank()
    }
}
