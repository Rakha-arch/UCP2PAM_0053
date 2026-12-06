package com.example.ternakku.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.ternakku.data.local.TokenDataStore
import com.example.ternakku.data.remote.RetrofitClient
import com.example.ternakku.data.repository.AuthRepository
import com.example.ternakku.ui.navigation.Routes
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * ViewModel yang mengurus sesi login di tingkat aplikasi:
 * menentukan halaman pertama saat aplikasi dibuka, dan menangani logout.
 */
class SessionViewModel(application: Application) : AndroidViewModel(application) {

    private val tokenDataStore = TokenDataStore(application.applicationContext)
    private val authRepository = AuthRepository(tokenDataStore = tokenDataStore)

    /** null = token masih diperiksa, UI menampilkan loading */
    private val _startRoute = MutableStateFlow<String?>(null)
    val startRoute: StateFlow<String?> = _startRoute.asStateFlow()

    init {
        checkSession()
    }

    /**
     * Saat aplikasi dibuka: ada token -> langsung ke katalog,
     * tidak ada token -> ke halaman login.
     */
    private fun checkSession() {
        viewModelScope.launch {
            // DataStore bisa gagal dibaca (misal file-nya rusak). Kalau itu
            // terjadi, jangan sampai aplikasi crash saat dibuka: anggap saja
            // belum login.
            val token = try {
                tokenDataStore.getToken()
            } catch (e: Exception) {
                null
            }

            if (token.isNullOrBlank()) {
                _startRoute.value = Routes.LOGIN
            } else {
                // Token lama dipasang lagi ke interceptor, kalau tidak,
                // request ke endpoint hewan akan ditolak 401.
                RetrofitClient.authInterceptor.token = token
                _startRoute.value = Routes.CATALOG
            }
        }
    }

    /**
     * Logout: hapus token dari DataStore dan dari interceptor.
     * [onDone] dipanggil setelah token benar-benar terhapus,
     * baru setelah itu UI boleh pindah ke halaman login.
     */
    fun logout(onDone: () -> Unit = {}) {
        viewModelScope.launch {
            authRepository.logout()
            onDone()
        }
    }
}
