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
 * Kondisi halaman daftar akun yang dilihat UI.
 * Aturan validasi di sini disamakan dengan validasi backend
 * (lihat src/validations/auth.validation.js) supaya tidak ditolak server:
 * - username minimal 3 karakter dan tanpa spasi
 * - email harus format email
 * - password minimal 8 karakter
 */
data class RegisterUiState(
    val username: String = "",
    val email: String = "",
    val password: String = "",
    val confirmPassword: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val isSuccess: Boolean = false
)

/**
 * ViewModel halaman daftar akun.
 *
 * Backend TIDAK mengembalikan token saat register, jadi setelah berhasil
 * pengguna diarahkan kembali ke halaman login (tidak login otomatis).
 */
class RegisterViewModel(application: Application) : AndroidViewModel(application) {

    private val authRepository = AuthRepository(
        tokenDataStore = TokenDataStore(application.applicationContext)
    )

    private val _uiState = MutableStateFlow(RegisterUiState())
    val uiState: StateFlow<RegisterUiState> = _uiState.asStateFlow()

    // Setiap kali user mengetik, pesan error lama dihapus
    fun onUsernameChange(value: String) {
        _uiState.update { it.copy(username = value, errorMessage = null) }
    }

    fun onEmailChange(value: String) {
        _uiState.update { it.copy(email = value, errorMessage = null) }
    }

    fun onPasswordChange(value: String) {
        _uiState.update { it.copy(password = value, errorMessage = null) }
    }

    fun onConfirmPasswordChange(value: String) {
        _uiState.update { it.copy(confirmPassword = value, errorMessage = null) }
    }

    /**
     * Dipanggil saat tombol "Daftar" ditekan.
     * Urutan: validasi input -> loading -> panggil repository.
     */
    fun register() {
        val state = _uiState.value

        // Cegah tombol ditekan dua kali saat request masih berjalan
        if (state.isLoading) return

        val validationError = validate(state)
        if (validationError != null) {
            _uiState.update { it.copy(errorMessage = validationError) }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }

            val result = authRepository.register(
                username = state.username.trim(),
                email = state.email.trim(),
                password = state.password
            )

            when (result) {
                is ApiResult.Success -> {
                    _uiState.update { it.copy(isLoading = false, isSuccess = true) }
                }

                is ApiResult.Error -> {
                    // Pesan sudah ramah pengguna dari ErrorMapper
                    _uiState.update { it.copy(isLoading = false, errorMessage = result.message) }
                }

                ApiResult.Loading -> Unit
            }
        }
    }

    /** Mengembalikan pesan kesalahan, atau null kalau input sudah benar */
    private fun validate(state: RegisterUiState): String? {
        val username = state.username.trim()
        val email = state.email.trim()

        return when {
            username.isEmpty() -> "Username wajib diisi"
            username.length < 3 -> "Username minimal 3 karakter"
            username.contains(" ") -> "Username tidak boleh mengandung spasi"
            email.isEmpty() -> "Email wajib diisi"
            !Patterns.EMAIL_ADDRESS.matcher(email).matches() -> "Format email tidak valid"
            state.password.length < 8 -> "Password minimal 8 karakter"
            state.confirmPassword != state.password -> "Konfirmasi password tidak sama"
            else -> null
        }
    }
}
