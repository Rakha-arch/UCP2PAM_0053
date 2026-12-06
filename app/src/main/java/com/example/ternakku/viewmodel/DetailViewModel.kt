package com.example.ternakku.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ternakku.data.ApiResult
import com.example.ternakku.data.model.Hewan
import com.example.ternakku.data.repository.HewanRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Kondisi halaman detail hewan.
 */
data class DetailUiState(
    val isLoading: Boolean = false,
    val hewan: Hewan? = null,
    val errorMessage: String? = null,

    // Kondisi saat menghapus
    val isDeleting: Boolean = false,
    val deleteErrorMessage: String? = null,
    val isDeleted: Boolean = false
)

/**
 * ViewModel halaman detail.
 * Menangani memuat data, dan menghapus data setelah user mengonfirmasi.
 */
class DetailViewModel : ViewModel() {

    private val repository = HewanRepository()

    // Mulai dengan isLoading = true supaya frame pertama menampilkan spinner,
    // bukan "Data hewan tidak ditemukan." sesaat sebelum data diambil.
    private val _uiState = MutableStateFlow(DetailUiState(isLoading = true))
    val uiState: StateFlow<DetailUiState> = _uiState.asStateFlow()

    // Id terakhir yang dimuat, dipakai tombol "Coba lagi" dan saat menghapus
    private var hewanId: Int? = null

    // Id yang datanya sudah ada di state, supaya tidak diambil ulang
    // saat layar dibuat ulang (misal HP diputar)
    private var idDimuat: Int? = null

    /** Dipanggil sekali saat halaman detail dibuka */
    fun load(id: Int) {
        hewanId = id

        // Data id ini sudah ada: jangan ambil ulang, supaya layar tidak
        // "reset" jadi spinner ketika diputar.
        // Catatan: tidak perlu cek isLoading di sini, karena state awal
        // memang sudah isLoading = true (lihat _uiState di atas).
        if (idDimuat == id) return
        idDimuat = id

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }

            when (val result = repository.getById(id)) {
                is ApiResult.Success -> _uiState.update {
                    it.copy(isLoading = false, hewan = result.data)
                }

                is ApiResult.Error -> _uiState.update {
                    it.copy(isLoading = false, errorMessage = result.message)
                }

                ApiResult.Loading -> Unit
            }
        }
    }

    /** Muat ulang data yang sama setelah gagal */
    fun muatUlang() {
        idDimuat = null
        hewanId?.let { load(it) }
    }

    /**
     * Hapus hewan yang sedang ditampilkan.
     * Dipanggil HANYA setelah user menekan "Hapus" di dialog konfirmasi.
     */
    fun hapus() {
        val id = hewanId ?: return

        if (_uiState.value.isDeleting) return

        viewModelScope.launch {
            _uiState.update { it.copy(isDeleting = true, deleteErrorMessage = null) }

            when (val result = repository.delete(id)) {
                is ApiResult.Success -> _uiState.update {
                    it.copy(isDeleting = false, isDeleted = true)
                }

                is ApiResult.Error -> _uiState.update {
                    it.copy(isDeleting = false, deleteErrorMessage = result.message)
                }

                ApiResult.Loading -> Unit
            }
        }
    }
}
