package com.example.clutchteam.data.remote

import com.google.gson.annotations.SerializedName

/** Format respons seragam dari API: { success, message, data } */
data class ApiResponse<T>(
    val success: Boolean,
    val message: String,
    val data: T?
)

data class UserDto(
    val id: Long,
    val nama: String,
    val email: String,
    val role: String
) {
    val isKapten: Boolean get() = role == "kapten"
    val roleLabel: String get() = if (isKapten) "Kapten" else "Anggota"
}

data class TokenData(
    @SerializedName("access_token") val accessToken: String,
    @SerializedName("refresh_token") val refreshToken: String,
    @SerializedName("token_type") val tokenType: String,
    @SerializedName("expires_in") val expiresIn: Int,
    val user: UserDto
)

data class RegisterData(val user: UserDto)

data class MeData(val user: UserDto)

data class LoginRequest(val email: String, val password: String)

data class RegisterRequest(
    val nama: String,
    val email: String,
    val password: String,
    @SerializedName("konfirmasi_password") val konfirmasiPassword: String
)

data class RefreshRequest(@SerializedName("refresh_token") val refreshToken: String)

/** Bentuk respons kesalahan validasi (422): data.errors berisi pesan per kolom */
data class ErrorData(val errors: Map<String, String>?)

data class ErrorBody(val message: String?, val data: ErrorData?)
