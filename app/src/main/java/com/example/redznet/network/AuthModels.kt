package com.example.redznet.network

import com.example.redznet.model.User
import com.google.gson.annotations.SerializedName

/**
 * Data Transfer Objects (DTO) untuk alur autentikasi & JWT REST API RedzNet.
 */
data class LoginRequest(
    @SerializedName("email") val email: String,
    @SerializedName("password") val password: String
)

data class RegisterRequest(
    @SerializedName("nama") val nama: String,
    @SerializedName("email") val email: String,
    @SerializedName("password") val password: String
)

data class AuthResponse(
    @SerializedName("access_token") val accessToken: String? = null,
    @SerializedName("refresh_token") val refreshToken: String? = null,
    @SerializedName("user") val user: User? = null
)

data class RefreshTokenRequest(
    @SerializedName("refresh_token") val refreshToken: String
)
