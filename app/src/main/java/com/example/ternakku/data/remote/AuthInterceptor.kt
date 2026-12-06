package com.example.ternakku.data.remote

import okhttp3.Interceptor
import okhttp3.Response

/**
 * Interceptor yang otomatis menempelkan token JWT ke header
 * `Authorization: Bearer <token>` pada setiap request.
 *
 * KENAPA PAKAI INTERCEPTOR (bukan @Header di setiap method ApiService):
 * 1. Satu tempat saja. Kalau ditulis manual, setiap method di ApiService
 *    harus menambah parameter @Header("Authorization"), dan setiap
 *    pemanggilnya harus ingat mengirim token. Dengan interceptor, token
 *    hanya diurus di sini.
 * 2. Tidak ada request yang "kelupaan" memakai token, karena semua request
 *    lewat jalur yang sama sebelum dikirim ke server.
 * 3. Mudah dirawat. Kalau format header berubah (misal jadi "Token xxx"),
 *    cukup ubah satu baris di sini tanpa menyentuh ApiService.
 *
 * Endpoint login dan register dikecualikan karena pada saat itu user
 * belum punya token.
 */
class AuthInterceptor : Interceptor {

    /**
     * Token disimpan di memori karena intercept() dijalankan di thread
     * jaringan dan tidak boleh memanggil fungsi suspend (DataStore).
     * Salinan permanennya ada di TokenDataStore; nilai di sini diisi
     * setelah login berhasil dan dikosongkan lagi saat logout.
     */
    @Volatile
    var token: String? = null

    // Endpoint yang tidak butuh token
    private val publicPaths = listOf("/api/v1/auth/login", "/api/v1/auth/register")

    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        val path = request.url.encodedPath
        val currentToken = token

        val isPublicEndpoint = publicPaths.any { path.endsWith(it) }

        // Lewatkan endpoint publik, atau kalau user belum punya token
        if (isPublicEndpoint || currentToken.isNullOrBlank()) {
            return chain.proceed(request)
        }

        // Tempelkan token ke header Authorization
        val authorizedRequest = request.newBuilder()
            .header("Authorization", "Bearer $currentToken")
            .build()

        return chain.proceed(authorizedRequest)
    }
}
