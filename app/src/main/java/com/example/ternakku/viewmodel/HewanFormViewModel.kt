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
 * Kondisi form hewan. Dipakai untuk dua mode:
 * - Tambah (id null)
 * - Edit   (id terisi, form diisi data lama lebih dulu)
 */
data class HewanFormUiState(
    val isEdit: Boolean = false,

    // Kondisi saat mengambil data lama (khusus mode edit)
    val isLoadingData: Boolean = false,
    val loadErrorMessage: String? = null,

    val nama: String = "",
    val jenis: String = "",
    val tanggalLahir: String = "",
    val harga: String = "",
    val status: String = "tersedia",

    // Error per isian
    val namaError: String? = null,
    val jenisError: String? = null,
    val tanggalError: String? = null,
    val hargaError: String? = null,

    // Kondisi saat mengirim data
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val isSuccess: Boolean = false
)

/**
 * ViewModel satu form untuk tambah DAN edit hewan.
 *
 * Kalau [mulai] dipanggil dengan id, data lama diambil dulu lewat
 * GET /api/v1/hewan/{id} lalu isian diisi otomatis.
 * Saat menyimpan: id null -> POST (tambah), id ada -> PUT (ubah).
 */
class HewanFormViewModel : ViewModel() {

    private val repository = HewanRepository()

    // Mulai dengan isLoadingData = true supaya frame pertama menampilkan
    // spinner, bukan form kosong sesaat sebelum data lama terisi (mode edit).
    private val _uiState = MutableStateFlow(HewanFormUiState(isLoadingData = true))
    val uiState: StateFlow<HewanFormUiState> = _uiState.asStateFlow()

    // Id yang sedang diedit; null berarti mode tambah
    private var hewanId: Int? = null

    // Penanda data lama sudah diambil, supaya tidak diambil ulang
    // saat layar dibuat ulang (misal setelah rotasi)
    private var sudahDimuat = false

    /**
     * Dipanggil sekali saat halaman dibuka.
     * @param id null untuk tambah, berisi id untuk edit
     */
    fun mulai(id: Int?) {
        if (id == null) {
            hewanId = null
            // Mode tambah tidak perlu mengambil data apa pun
            _uiState.update { it.copy(isEdit = false, isLoadingData = false) }
            return
        }

        _uiState.update { it.copy(isEdit = true) }

        if (sudahDimuat && hewanId == id) return

        hewanId = id
        muatDataLama(id)
    }

    /** Ambil data lama lalu isi ke form */
    private fun muatDataLama(id: Int) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingData = true, loadErrorMessage = null) }

            when (val result = repository.getById(id)) {
                is ApiResult.Success -> {
                    val hewan = result.data
                    _uiState.update {
                        it.copy(
                            isLoadingData = false,
                            nama = hewan.nama.orEmpty(),
                            jenis = hewan.jenis.orEmpty(),
                            tanggalLahir = hewan.tanggalLahir.orEmpty(),
                            harga = hewan.harga?.toString().orEmpty(),
                            status = hewan.status ?: "tersedia"
                        )
                    }
                    sudahDimuat = true
                }

                is ApiResult.Error -> _uiState.update {
                    it.copy(isLoadingData = false, loadErrorMessage = result.message)
                }

                ApiResult.Loading -> Unit
            }
        }
    }

    /** Tombol "Coba lagi" saat gagal mengambil data lama */
    fun muatDataUlang() {
        hewanId?.let { muatDataLama(it) }
    }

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
        // Hanya izinkan angka
        val hanyaAngka = value.filter { it.isDigit() }
        _uiState.update { it.copy(harga = hanyaAngka, hargaError = null, errorMessage = null) }
    }

    fun onStatusChange(value: String) {
        _uiState.update { it.copy(status = value) }
    }

    /** Dipanggil saat tombol "Simpan" ditekan */
    fun simpan() {
        val state = _uiState.value

        if (state.isLoading || state.isLoadingData) return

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

            // 3. POST kalau tambah, PUT kalau edit
            val id = hewanId
            val result = if (id == null) {
                repository.create(request)
            } else {
                repository.update(id, request)
            }

            when (result) {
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
    private fun validate(state: HewanFormUiState): Boolean {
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
            format.format(hasil) == tanggal
        } catch (e: Exception) {
            false
        }
    }
}
