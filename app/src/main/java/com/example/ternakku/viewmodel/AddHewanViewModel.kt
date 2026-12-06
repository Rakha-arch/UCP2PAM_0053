package com.example.ternakku.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ternakku.data.ApiResult
import com.example.ternakku.data.model.HewanRequest
import com.example.ternakku.data.repository.HewanRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Locale

/**
 * Kondisi form tambah hewan.
 * Error per isian dipisah supaya bisa ditampilkan di bawah field masing-masing.
 */
data class AddHewanUiState(
    val nama: String = "",
    val jenis: String = "",
    val tanggalLahir: String = "",
    val harga: String = "",
    val status: String = "tersedia",

    val namaError: String? = null,
    val jenisError: String? = null,
    val tanggalError: String? = null,
    val hargaError: String? = null,

    val isLoading: Boolean = false,
    // Error dari server (jaringan / validasi backend)
    val errorMessage: String? = null,
    val isSuccess: Boolean = false
)

/**
 * ViewModel form tambah hewan.
 * Alur: validasi semua isian -> kirim ke API -> berhasil/gagal.
 */
class AddHewanViewModel : ViewModel() {

    private val repository = HewanRepository()

    private val _uiState = MutableStateFlow(AddHewanUiState())
    val uiState: StateFlow<AddHewanUiState> = _uiState.asStateFlow()

    // Setiap kali isian diubah, error isian itu dihapus
    fun onNamaChange(value: String) {
        _uiState.update { it.copy(nama = value, namaError = null, errorMessage = null) }
    }

    fun onJenisChange(value: String) {
        _uiState.update { it.copy(jenis = value, jenisError = null, errorMessage = null) }
    }

    fun onTanggalChange(value: String) {
        _uiState.update { it.copy(tanggalLahir = value, tanggalError = null, errorMessage = null) }
    }

    fun onHargaChange(value: String) {
        // Hanya izinkan angka supaya tidak perlu validasi tambahan saat mengetik
        val hanyaAngka = value.filter { it.isDigit() }
        _uiState.update { it.copy(harga = hanyaAngka, hargaError = null, errorMessage = null) }
    }

    fun onStatusChange(value: String) {
        _uiState.update { it.copy(status = value) }
    }

    /** Dipanggil saat tombol "Simpan" ditekan */
    fun simpan() {
        val state = _uiState.value

        // Cegah klik ganda saat request masih berjalan
        if (state.isLoading) return

        // 1. Cek semua isian dulu
        if (!validate(state)) return

        viewModelScope.launch {
            // 2. Tampilkan loading
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }

            val request = HewanRequest(
                nama = state.nama.trim(),
                jenis = state.jenis.trim(),
                tanggalLahir = state.tanggalLahir.trim(),
                harga = state.harga.trim().toLong(),
                status = state.status
            )

            // 3. Kirim ke server
            when (val result = repository.create(request)) {
                is ApiResult.Success -> _uiState.update {
                    it.copy(isLoading = false, isSuccess = true)
                }

                is ApiResult.Error -> _uiState.update {
                    it.copy(isLoading = false, errorMessage = result.message)
                }

                ApiResult.Loading -> Unit
            }
        }
    }

    /** Mengisi error per isian; true kalau semua isian valid */
    private fun validate(state: AddHewanUiState): Boolean {
        val nama = state.nama.trim()
        val jenis = state.jenis.trim()
        val tanggal = state.tanggalLahir.trim()
        val harga = state.harga.trim()

        val namaError = if (nama.isEmpty()) "Nama hewan wajib diisi" else null
        val jenisError = if (jenis.isEmpty()) "Jenis hewan wajib diisi" else null

        val tanggalError = when {
            tanggal.isEmpty() -> "Tanggal lahir wajib diisi"
            !isTanggalValid(tanggal) -> "Format tanggal harus YYYY-MM-DD, contoh 2023-05-20"
            else -> null
        }

        val hargaError = when {
            harga.isEmpty() -> "Harga wajib diisi"
            (harga.toLongOrNull() ?: 0L) <= 0L -> "Harga harus lebih dari 0"
            else -> null
        }

        _uiState.update {
            it.copy(
                namaError = namaError,
                jenisError = jenisError,
                tanggalError = tanggalError,
                hargaError = hargaError
            )
        }

        return namaError == null &&
            jenisError == null &&
            tanggalError == null &&
            hargaError == null
    }

    /** Memastikan tanggal benar-benar ada (menolak 2023-02-30) */
    private fun isTanggalValid(tanggal: String): Boolean {
        val format = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
            isLenient = false
        }

        return try {
            val hasil = format.parse(tanggal) ?: return false
            // Cek balik: hasil format harus sama dengan input
            format.format(hasil) == tanggal
        } catch (e: Exception) {
            false
        }
    }
}
