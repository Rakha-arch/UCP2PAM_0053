package com.example.ternakku.data.remote

import com.example.ternakku.data.ApiResult
import kotlinx.coroutines.CancellationException
import retrofit2.HttpException

/**
 * Membungkus pemanggilan API supaya tidak pernah melempar exception ke ViewModel.
 *
 * Hasilnya selalu [ApiResult]:
 * - berhasil -> ApiResult.Success(data)
 * - gagal    -> ApiResult.Error(pesan ramah pengguna dari [ErrorMapper])
 *
 * Selain itu, kalau server menjawab 401/403 untuk request yang butuh token,
 * fungsi ini memberi sinyal ke [SessionManager] agar aplikasi menghapus token
 * dan kembali ke halaman login.
 *
 * CancellationException sengaja dilempar ulang: itu bukan error, melainkan
 * tanda coroutine dibatalkan (misal layar ditutup), jadi tidak boleh
 * ditampilkan sebagai pesan error ke pengguna.
 */
suspend fun <T> safeApiCall(call: suspend () -> T): ApiResult<T> {
    return try {
        ApiResult.Success(call())
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        if (e is HttpException && isSessionExpired(e)) {
            SessionManager.notifyExpired()
        }
        ApiResult.Error(ErrorMapper.toUserMessage(e))
    }
}

/**
 * Apakah error ini berarti sesi login sudah tidak berlaku?
 *
 * Hanya 401/403 dari endpoint yang butuh token. Endpoint login dan register
 * dikecualikan, karena 401 di sana artinya password/email salah,
 * bukan sesi habis.
 */
private fun isSessionExpired(error: HttpException): Boolean {
    if (error.code() != 401 && error.code() != 403) return false

    val path = error.response()?.raw()?.request?.url?.encodedPath ?: return true

    val isAuthEndpoint = path.endsWith("/auth/login") || path.endsWith("/auth/register")
    return !isAuthEndpoint
}
