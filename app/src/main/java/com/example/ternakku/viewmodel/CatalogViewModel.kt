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
 * Kondisi halaman katalog.
 * [isEmpty] dipakai UI untuk membedakan "sedang memuat / error" dengan
 * "sudah selesai dimuat tapi memang belum ada data".
 */
data class CatalogUiState(
    val isLoading: Boolean = false,
    val hewanList: List<Hewan> = emptyList(),
    val errorMessage: String? = null
) {
    val isEmpty: Boolean
        get() = !isLoading && errorMessage == null && hewanList.isEmpty()
}

/**
 * ViewModel halaman katalog (daftar hewan).
 * Data diambil sekali saat halaman dibuka; tombol "Coba lagi" memanggil
 * [loadData] ulang.
 */
class CatalogViewModel : ViewModel() {

    private val repository = HewanRepository()

    private val _uiState = MutableStateFlow(CatalogUiState())
    val uiState: StateFlow<CatalogUiState> = _uiState.asStateFlow()

    // Catatan: data TIDAK dimuat di init, melainkan dipicu CatalogScreen
    // setiap kali halaman tampil, supaya daftar ter-update setelah menambah data.
    fun loadData() {
        // Cegah request ganda saat tombol ditekan berkali-kali
        if (_uiState.value.isLoading) return

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }

            when (val result = repository.getAll()) {
                is ApiResult.Success -> _uiState.update {
                    it.copy(isLoading = false, hewanList = result.data)
                }

                is ApiResult.Error -> _uiState.update {
                    it.copy(isLoading = false, errorMessage = result.message)
                }

                ApiResult.Loading -> Unit
            }
        }
    }
}
