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
 *
 * [filteredList] = hasil pencarian yang ditampilkan.
 * [isEmpty]      = belum ada data sama sekali dari server.
 * [isNoResult]   = ada data, tapi tidak ada yang cocok dengan kata kunci.
 */
data class CatalogUiState(
    val isLoading: Boolean = false,
    val hewanList: List<Hewan> = emptyList(),
    val query: String = "",
    val errorMessage: String? = null
) {
    val filteredList: List<Hewan>
        get() {
            val kataKunci = query.trim()
            if (kataKunci.isEmpty()) return hewanList

            return hewanList.filter { hewan ->
                hewan.nama?.contains(kataKunci, ignoreCase = true) == true ||
                    hewan.jenis?.contains(kataKunci, ignoreCase = true) == true
            }
        }

    val isEmpty: Boolean
        get() = !isLoading && errorMessage == null && hewanList.isEmpty()

    val isNoResult: Boolean
        get() = !isLoading &&
            errorMessage == null &&
            hewanList.isNotEmpty() &&
            filteredList.isEmpty()
}

/**
 * ViewModel halaman katalog (daftar hewan).
 *
 * ================= PENCARIAN: DIFILTER DI APLIKASI =================
 * Backend TernakKU TIDAK punya endpoint pencarian:
 *   - tidak ada route seperti /hewan/search
 *   - GET /api/v1/hewan tidak menerima parameter ?q= / ?nama= / ?jenis=
 *     (controller getMany hanya memanggil HewanService.getAll() lalu
 *      mengurutkan createdAt DESC)
 *   - tidak ada pemakaian req.query sama sekali di kode backend
 *
 * Karena itu pencarian dilakukan sendiri di aplikasi: seluruh data yang
 * sudah diambil disaring berdasarkan nama dan jenis, tanpa membedakan
 * huruf besar/kecil. Cara ini tidak menambah request ke server dan
 * hasilnya langsung muncul saat user mengetik.
 *
 * Konsekuensinya: data harus sudah dimuat semua (memang begitu, karena
 * GET /hewan mengembalikan seluruh data). Kalau nanti jumlah hewan
 * sangat banyak atau backend menambah parameter pencarian, bagian
 * [filteredList] ini yang perlu diganti menjadi pemanggilan API.
 * ==================================================================
 */
class CatalogViewModel : ViewModel() {

    private val repository = HewanRepository()

    // Mulai dengan isLoading = true supaya layar langsung menampilkan spinner.
    // Kalau tidak, frame pertama sempat menampilkan "Belum ada data hewan."
    // sebelum LaunchedEffect memanggil loadData().
    private val _uiState = MutableStateFlow(CatalogUiState(isLoading = true))
    val uiState: StateFlow<CatalogUiState> = _uiState.asStateFlow()

    // Penanda data sudah pernah diambil dari server
    private var sudahDimuat = false

    /**
     * Dipanggil CatalogScreen saat halaman tampil.
     *
     * Data hanya diambil SEKALI. Ini penting: LaunchedEffect di layar ikut
     * jalan ulang setiap kali layar dibuat ulang (misal HP diputar), padahal
     * ViewModel beserta datanya masih hidup. Tanpa penanda ini, memutar layar
     * akan memunculkan spinner dan menimpa daftar yang sudah tampil.
     */
    fun loadData() {
        // Cukup penanda sudahDimuat; JANGAN cek isLoading di sini, karena
        // state awal memang sudah isLoading = true dan pemuatan pertama
        // akan ikut terblokir.
        if (sudahDimuat) return

        sudahDimuat = true
        ambilData()
    }

    /** Ambil ulang paksa, dipakai tombol "Coba lagi" */
    fun muatUlang() {
        if (_uiState.value.isLoading) return
        ambilData()
    }

    private fun ambilData() {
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

    /** Dipanggil setiap kali isi kolom pencarian berubah (tanpa request baru) */
    fun onQueryChange(value: String) {
        _uiState.update { it.copy(query = value) }
    }
}
