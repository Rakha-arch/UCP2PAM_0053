package com.example.ternakku.data.remote

import com.example.ternakku.data.ApiResult
import kotlinx.coroutines.CancellationException

/**
 * Membungkus pemanggilan API supaya tidak pernah melempar exception ke ViewModel.
 *
 * Hasilnya selalu [ApiResult]:
 * - berhasil -> ApiResult.Success(data)
 * - gagal    -> ApiResult.Error(pesan ramah pengguna dari [ErrorMapper])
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
        ApiResult.Error(ErrorMapper.toUserMessage(e))
    }
}
