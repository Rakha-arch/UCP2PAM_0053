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
    val errorMessage: String? = null
)

/**
 * ViewModel halaman detail.
 * Data diambil berdasarkan id yang dikirim dari halaman katalog.
 */
class DetailViewModel : ViewModel() {

    private val repository = HewanRepository()

    private val _uiState = MutableStateFlow(DetailUiState())
    val uiState: StateFlow<DetailUiState> = _uiState.asStateFlow()

    // Id terakhir yang dimuat, dipakai tombol "Coba lagi"
    private var hewanId: Int? = null

    /** Dipanggil sekali saat halaman detail dibuka */
    fun load(id: Int) {
        hewanId = id
        if (_uiState.value.isLoading) return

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
    fun retry() {
        hewanId?.let { load(it) }
    }
}
