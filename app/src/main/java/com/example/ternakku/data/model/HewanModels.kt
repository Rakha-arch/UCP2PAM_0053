package com.example.ternakku.data.model

import com.google.gson.annotations.SerializedName

/**
 * Model data hewan, mengikuti tabel `Hewans` di backend.
 * Field `tanggal_lahir` sengaja tetap snake_case karena begitulah nama
 * aslinya di JSON, jadi tidak perlu dipetakan ulang.
 */
data class Hewan(
    @SerializedName("id") val id: Int?,
    @SerializedName("nama") val nama: String?,
    @SerializedName("jenis") val jenis: String?,
    @SerializedName("tanggal_lahir") val tanggalLahir: String?,
    @SerializedName("harga") val harga: Long?,
    @SerializedName("status") val status: String?,
    @SerializedName("createdAt") val createdAt: String?,
    @SerializedName("updatedAt") val updatedAt: String?
)

// Body POST dan PUT /api/v1/hewan
data class HewanRequest(
    @SerializedName("nama") val nama: String,
    @SerializedName("jenis") val jenis: String,
    @SerializedName("tanggal_lahir") val tanggalLahir: String,
    @SerializedName("harga") val harga: Long,
    @SerializedName("status") val status: String
)

// Response GET /api/v1/hewan -> { success, message, data: [ ... ] }
data class HewanListResponse(
    @SerializedName("success") val success: Boolean?,
    @SerializedName("message") val message: String?,
    @SerializedName("data") val data: List<Hewan>?
)

// Response GET/POST/PUT /api/v1/hewan/:id -> { success, message, data: { ... } }
data class HewanResponse(
    @SerializedName("success") val success: Boolean?,
    @SerializedName("message") val message: String?,
    @SerializedName("data") val data: Hewan?
)

// Response DELETE /api/v1/hewan/:id -> { success, message }
data class MessageResponse(
    @SerializedName("success") val success: Boolean?,
    @SerializedName("message") val message: String?
)
