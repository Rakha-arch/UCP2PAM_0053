package com.example.ternakku.data.remote

import com.example.ternakku.data.model.HewanListResponse
import com.example.ternakku.data.model.HewanRequest
import com.example.ternakku.data.model.HewanResponse
import com.example.ternakku.data.model.HealthResponse
import com.example.ternakku.data.model.LoginRequest
import com.example.ternakku.data.model.LoginResponse
import com.example.ternakku.data.model.MessageResponse
import com.example.ternakku.data.model.RegisterRequest
import com.example.ternakku.data.model.RegisterResponse
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

/**
 * Seluruh endpoint backend Node.js.
 *
 * Base URL ada di [ApiConfig.BASE_URL] (satu tempat saja).
 * Header "Authorization: Bearer <token>" TIDAK ditulis di sini karena
 * sudah ditempel otomatis oleh [AuthInterceptor].
 */
interface ApiService {

    // ---------- CEK SERVER ----------

    /** GET /health -> status server + koneksi database */
    @GET("health")
    suspend fun health(): HealthResponse

    // ---------- AUTH (tanpa token) ----------

    /** POST /api/v1/auth/register -> 201 { message, data } */
    @POST("api/v1/auth/register")
    suspend fun register(@Body body: RegisterRequest): RegisterResponse

    /** POST /api/v1/auth/login -> 200 { message, token, user } */
    @POST("api/v1/auth/login")
    suspend fun login(@Body body: LoginRequest): LoginResponse

    // ---------- HEWAN (wajib token) ----------

    /** GET /api/v1/hewan -> { success, message, data: [ ... ] } */
    @GET("api/v1/hewan")
    suspend fun getAllHewan(): HewanListResponse

    /** GET /api/v1/hewan/{id} -> { success, message, data: { ... } } */
    @GET("api/v1/hewan/{id}")
    suspend fun getHewanById(@Path("id") id: Int): HewanResponse

    /** POST /api/v1/hewan -> 201 { success, message, data: { ... } } */
    @POST("api/v1/hewan")
    suspend fun createHewan(@Body body: HewanRequest): HewanResponse

    /** PUT /api/v1/hewan/{id} -> 200 { success, message, data: { ... } } */
    @PUT("api/v1/hewan/{id}")
    suspend fun updateHewan(@Path("id") id: Int, @Body body: HewanRequest): HewanResponse

    /** DELETE /api/v1/hewan/{id} -> 200 { success, message } */
    @DELETE("api/v1/hewan/{id}")
    suspend fun deleteHewan(@Path("id") id: Int): MessageResponse
}
