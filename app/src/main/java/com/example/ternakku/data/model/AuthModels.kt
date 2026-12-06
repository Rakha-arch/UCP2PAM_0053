package com.example.ternakku.data.model

import com.google.gson.annotations.SerializedName

/**
 * Model untuk endpoint autentikasi.
 *
 * Nama field di JSON harus sama persis dengan backend, jadi setiap field
 * diberi @SerializedName. Nilai di Kotlin ditulis camelCase agar sesuai
 * gaya penulisan Kotlin, sedangkan nama aslinya tetap nama JSON.
 */

// Body POST /api/v1/auth/register
data class RegisterRequest(
    @SerializedName("username") val username: String,
    @SerializedName("email") val email: String,
    @SerializedName("password") val password: String
)

// Body POST /api/v1/auth/login
data class LoginRequest(
    @SerializedName("email") val email: String,
    @SerializedName("password") val password: String
)

/**
 * Data user yang dikirim backend.
 * - Response register mengisi: id, username, email, createdAt, updatedAt
 * - Response login hanya mengisi: id, username
 * Karena itu semua field dibuat nullable.
 */
data class UserDto(
    @SerializedName("id") val id: String?,
    @SerializedName("username") val username: String?,
    @SerializedName("email") val email: String?,
    @SerializedName("createdAt") val createdAt: String?,
    @SerializedName("updatedAt") val updatedAt: String?
)

// Response register: { "message": "...", "data": { ... } }
data class RegisterResponse(
    @SerializedName("message") val message: String?,
    @SerializedName("data") val data: UserDto?
)

// Response login: { "message": "...", "token": "...", "user": { ... } }
data class LoginResponse(
    @SerializedName("message") val message: String?,
    @SerializedName("token") val token: String?,
    @SerializedName("user") val user: UserDto?
)
