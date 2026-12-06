package com.example.ternakku.data.remote

import com.example.ternakku.data.model.ErrorResponse
import com.google.gson.Gson
import com.google.gson.JsonSyntaxException
import retrofit2.HttpException
import java.io.IOException
import java.net.ConnectException
import java.net.SocketTimeoutException
import java.net.UnknownHostException

/**
 * Kesalahan yang pesannya sudah disiapkan untuk pengguna.
 * Dilempar dari dalam repository kalau ada kondisi yang tidak wajar
 * tapi bukan berasal dari jaringan/server.
 */
class UserFacingException(message: String) : Exception(message)

/**
 * Menerjemahkan error teknis menjadi kalimat yang gampang dimengerti pengguna.
 *
 * Error teknis seperti "HTTP 401", "SocketTimeoutException", atau
 * "Connection refused" tidak boleh ditampilkan apa adanya ke pengguna.
 */
object ErrorMapper {

    private val gson = Gson()

    fun toUserMessage(error: Throwable): String = when (error) {

        // Pesan yang memang sudah ramah pengguna
        is UserFacingException -> error.message ?: DEFAULT_MESSAGE

        // Server lambat menjawab (harus dicek sebelum IOException karena subclass-nya)
        is SocketTimeoutException ->
            "Server terlalu lama merespons. Periksa koneksi lalu coba lagi."

        // Alamat server tidak bisa ditemukan
        is UnknownHostException ->
            "Server tidak ditemukan. Pastikan alamat server benar dan perangkat terhubung internet."

        // Server mati / backend belum dijalankan
        is ConnectException ->
            "Tidak dapat terhubung ke server. Pastikan backend sudah dijalankan."

        // Gangguan jaringan lain (WiFi mati, mode pesawat, dsb.)
        is IOException ->
            "Koneksi internet bermasalah. Periksa jaringan lalu coba lagi."

        // Server menjawab dengan status 4xx / 5xx
        is HttpException -> httpMessage(error)

        // Bentuk data dari server tidak sesuai model
        is JsonSyntaxException ->
            "Data dari server tidak dapat dibaca. Hubungi admin."

        else -> DEFAULT_MESSAGE
    }

    /** Terjemahan kode status HTTP dari backend */
    private fun httpMessage(error: HttpException): String {
        val serverMessage = parseServerMessage(error.response()?.errorBody()?.string())

        return when (error.code()) {
            400 -> serverMessage ?: "Data yang dikirim tidak valid. Periksa kembali isian Anda."

            401 -> unauthorizedMessage(serverMessage)

            403 -> "Sesi login sudah berakhir. Silakan login ulang."

            404 -> serverMessage ?: "Data yang dicari tidak ditemukan."

            500, 502, 503, 504 ->
                "Terjadi gangguan di server. Coba beberapa saat lagi."

            else -> serverMessage ?: "Permintaan gagal (kode ${error.code()})."
        }
    }

    /**
     * Backend memakai status 401 untuk dua hal yang berbeda:
     * - login gagal            -> { "message": "Password salah" } / "User tidak ditemukan"
     * - request tanpa token    -> { "message": "Akses ditolak, token tidak ada" }
     *
     * Pesan login diteruskan apa adanya karena memang informatif untuk pengguna.
     * Pesan soal token diganti kalimat yang lebih ramah.
     */
    private fun unauthorizedMessage(serverMessage: String?): String = when {
        serverMessage == null -> "Anda belum login. Silakan login terlebih dahulu."
        serverMessage.contains("token", ignoreCase = true) ->
            "Sesi login sudah berakhir. Silakan login ulang."
        else -> serverMessage
    }


    /**
     * Backend mengirim pesan error dalam beberapa bentuk:
     * - { "message": "Password salah" }
     * - { "success": false, "message": "..." }
     * - { "success": false, "errors": [ { "msg": "...", "path": "..." } ] }
     * Semua diambil lewat model [ErrorResponse].
     */
    private fun parseServerMessage(body: String?): String? {
        if (body.isNullOrBlank()) return null

        return try {
            val parsed = gson.fromJson(body, ErrorResponse::class.java)
            val validationMessage = parsed?.errors
                ?.firstOrNull { !it.msg.isNullOrBlank() }
                ?.msg

            validationMessage ?: parsed?.message?.takeIf { it.isNotBlank() }
        } catch (e: Exception) {
            // Body bukan JSON yang dikenali, biarkan pemanggil memakai pesan default
            null
        }
    }

    private const val DEFAULT_MESSAGE = "Terjadi kesalahan. Silakan coba lagi."
}
