package com.example.ternakku.data.remote

import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow

/**
 * Penanda global bahwa sesi login sudah tidak berlaku.
 *
 * Dipakai karena error 401/403 bisa muncul di mana saja (repository mana pun),
 * sedangkan yang berhak memindahkan halaman hanya lapisan UI.
 * Jadi lapisan data cukup "berteriak" lewat [sessionExpired],
 * lalu AppNavHost yang menangkap dan mengarahkan user kembali ke login.
 */
object SessionManager {

    private val _sessionExpired = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
    val sessionExpired: SharedFlow<Unit> = _sessionExpired.asSharedFlow()

    /** Dipanggil saat server menjawab 401/403 untuk request yang butuh token */
    fun notifyExpired() {
        _sessionExpired.tryEmit(Unit)
    }
}
