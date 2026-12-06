package com.example.ternakku.data.remote

/**
 * SATU-SATUNYA tempat alamat server disimpan.
 * Kalau alamat backend berubah, cukup ubah di sini.
 *
 * 10.0.2.2 adalah alamat khusus emulator Android untuk menembak
 * "localhost" milik komputer host (tempat backend Node.js jalan).
 * Harus diakhiri "/" agar Retrofit tidak memotong path endpoint.
 */
object ApiConfig {
    const val BASE_URL = "http://10.0.2.2:3000/"

    // Batas waktu koneksi & baca (detik)
    const val TIMEOUT_SECONDS = 30L
}
