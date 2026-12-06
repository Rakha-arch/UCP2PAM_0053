package com.example.ternakku.data.model

import com.google.gson.annotations.SerializedName

/**
 * Model tambahan yang dipakai backend di luar data utama.
 */

// Response GET /health (dicek langsung ke root server, bukan di /api/v1)
data class HealthResponse(
    @SerializedName("status") val status: String?,
    @SerializedName("message") val message: String?,
    @SerializedName("timestamp") val timestamp: String?,
    @SerializedName("database") val database: String?,
    @SerializedName("error") val error: String?
)

/**
 * Bentuk body error dari backend. Retrofit menganggap status 4xx/5xx sebagai
 * kegagalan, jadi model ini dipakai nanti untuk membaca pesan errornya.
 *
 * Contoh:
 * - Auth gagal   -> { "message": "Password salah" }
 * - Hewan gagal  -> { "success": false, "message": "..." }
 * - Validasi     -> { "success": false, "errors": [ { "msg": "...", "path": "..." } ] }
 */
data class ErrorResponse(
    @SerializedName("success") val success: Boolean?,
    @SerializedName("message") val message: String?,
    @SerializedName("errors") val errors: List<ValidationError>?
)

// Satu baris error dari express-validator
data class ValidationError(
    @SerializedName("type") val type: String?,
    @SerializedName("value") val value: String?,
    @SerializedName("msg") val msg: String?,
    @SerializedName("path") val path: String?,
    @SerializedName("location") val location: String?
)
