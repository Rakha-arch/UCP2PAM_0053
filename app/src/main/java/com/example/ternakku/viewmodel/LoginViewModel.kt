package com.example.ternakku.viewmodel

import android.app.Application
import android.util.Patterns
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.ternakku.data.ApiResult
import com.example.ternakku.data.local.TokenDataStore
import com.example.ternakku.data.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Kondisi halaman login yang dilihat UI.
 * Semua yang berubah di layar (isian, loading, pesan error) ada di sini,
 * sehingga Composable hanya perlu menggambar ulang sesuai state.
 */
data class LoginUiState(
    val email: String = "",
    val password: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val isSuccess: Boolean = false
)

/**
 * ViewModel halaman login.
 *
 * Memakai AndroidViewModel karena butuh Context untuk membuat TokenDataStore.
 * Context yang dipakai adalah application context, umurnya sama dengan
 * aplikasi, jadi tidak menyebabkan kebocoran memori.
 */
class LoginViewModel(application: Application) : AndroidViewModel(application) {

    private val authRepository = AuthRepository(
        tokenDataStore = TokenDataStore(application.applicationContext)
    )

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    // Setiap kali user mengetik, pesan error lama dihapus
    fun onEmailChange(value: String) {
        _uiState.update { it.copy(email = value, errorMessage = null) }
    }

    fun onPasswordChange(value: String) {
        _uiState.update { it.copy(password = value, errorMessage = null) }
    }

    /**
     * Dipanggil saat tombol "Masuk" ditekan.
     * Urutan: validasi input -> tampilkan loading -> panggil repository.
     */
    fun login() {
        val state = _uiState.value

        // Cegah tombol ditekan dua kali saat request masih berjalan
        if (state.isLoading) return

        // 1. Validasi input tidak boleh kosong
        val validationError = validate(state)
        if (validationError != null) {
            _uiState.update { it.copy(errorMessage = validationError) }
            return
        }

        viewModelScope.launch {
            // 2. Tampilkan loading
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }

            // 3. Panggil repository (token disimpan di dalam repository)
            when (val result = authRepository.login(state.email.trim(), state.password)) {
                is ApiResult.Success -> {
                    _uiState.update { it.copy(isLoading = false, isSuccess = true) }
                }

                is ApiResult.Error -> {
                    // Pesan sudah ramah pengguna dari ErrorMapper
                    _uiState.update { it.copy(isLoading = false, errorMessage = result.message) }
                }

                // Tidak mungkin terjadi di sini, repository hanya mengembalikan
                // Success atau Error
                ApiResult.Loading -> Unit
            }
        }
    }

    /** Mengembalikan pesan kesalahan, atau null kalau input sudah benar */
    private fun validate(state: LoginUiState): String? {
        val email = state.email.trim()

        return when {
            email.isEmpty() -> "Email wajib diisi"
            !Patterns.EMAIL_ADDRESS.matcher(email).matches() -> "Format email tidak valid"
            state.password.isEmpty() -> "Password wajib diisi"
            else -> null
        }
    }
}
