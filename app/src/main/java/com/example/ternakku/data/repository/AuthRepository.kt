package com.example.ternakku.data.repository

import com.example.ternakku.data.ApiResult
import com.example.ternakku.data.local.TokenDataStore
import com.example.ternakku.data.model.LoginRequest
import com.example.ternakku.data.model.LoginResponse
import com.example.ternakku.data.model.RegisterRequest
import com.example.ternakku.data.model.RegisterResponse
import com.example.ternakku.data.remote.ApiService
import com.example.ternakku.data.remote.RetrofitClient
import com.example.ternakku.data.remote.UserFacingException
import com.example.ternakku.data.remote.safeApiCall

/**
 * Repository autentikasi: membungkus seluruh panggilan API auth.
 *
 * Semua method mengembalikan [ApiResult] sehingga ViewModel tidak perlu
 * menangani exception sama sekali. Pesan error sudah berupa kalimat
 * yang mudah dimengerti pengguna.
 */
class AuthRepository(
    private val api: ApiService = RetrofitClient.api,
    private val tokenDataStore: TokenDataStore
) {

    /**
     * Daftar akun baru.
     * Backend TIDAK mengembalikan token di sini, jadi setelah register
     * user tetap harus login.
     */
    suspend fun register(
        username: String,
        email: String,
        password: String
    ): ApiResult<RegisterResponse> = safeApiCall {
        api.register(
            RegisterRequest(username = username, email = email, password = password)
        )
    }

    /**
     * Login, lalu simpan token ke DataStore dan pasang ke interceptor
     * supaya request berikutnya otomatis membawa token.
     */
    suspend fun login(email: String, password: String): ApiResult<LoginResponse> = safeApiCall {
        val response = api.login(LoginRequest(email = email, password = password))

        val token = response.token
            ?: throw UserFacingException("Login gagal: server tidak mengirim token.")

        // Token untuk header Authorization (lihat AuthInterceptor)
        RetrofitClient.authInterceptor.token = token

        // Token untuk disimpan permanen (lihat TokenDataStore)
        tokenDataStore.saveSession(
            token = token,
            userId = response.user?.id.orEmpty(),
            username = response.user?.username.orEmpty(),
            email = email
        )

        response
    }

    /** Logout: hapus token dari interceptor dan dari DataStore */
    suspend fun logout() {
        RetrofitClient.authInterceptor.token = null
        tokenDataStore.clearSession()
    }

    /** Dipakai untuk menentukan halaman awal aplikasi */
    suspend fun isLoggedIn(): Boolean = tokenDataStore.isLoggedIn()
}
