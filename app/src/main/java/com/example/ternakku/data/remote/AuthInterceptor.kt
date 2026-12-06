package com.example.ternakku.data.remote

import okhttp3.Interceptor
import okhttp3.Response

/**
 * Menyisipkan header Authorization ke setiap request.
 * Backend memakai format: Authorization: Bearer <token JWT>
 *
 * Token disimpan di properti [token]; nilainya diisi setelah login berhasil
 * dan dikosongkan lagi saat logout.
 */
class AuthInterceptor : Interceptor {

    @Volatile
    var token: String? = null

    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        val currentToken = token

        // Kalau belum login (token kosong), kirim request apa adanya
        if (currentToken.isNullOrBlank()) {
            return chain.proceed(request)
        }

        val authorizedRequest = request.newBuilder()
            .header("Authorization", "Bearer $currentToken")
            .build()

        return chain.proceed(authorizedRequest)
    }
}
