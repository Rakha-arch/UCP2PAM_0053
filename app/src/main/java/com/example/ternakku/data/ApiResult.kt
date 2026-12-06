package com.example.ternakku.data

/**
 * Status hasil pemanggilan API, dipakai bersama oleh Repository dan ViewModel.
 *
 * - [Loading]  : request sedang berjalan, UI bisa menampilkan spinner
 * - [Success]  : request berhasil, [Success.data] berisi hasilnya
 * - [Error]    : request gagal, [Error.message] sudah berupa kalimat
 *                yang mudah dimengerti pengguna (bukan pesan teknis)
 *
 * Catatan pemakaian:
 * Repository mengembalikan [Success] atau [Error].
 * Status [Loading] di-set oleh ViewModel tepat sebelum memanggil repository,
 * jadi urutan yang dilihat UI selalu: Loading -> Success / Error.
 *
 * Contoh di ViewModel:
 *   _state.value = ApiResult.Loading
 *   _state.value = hewanRepository.getAll()
 */
sealed class ApiResult<out T> {

    data object Loading : ApiResult<Nothing>()

    data class Success<T>(val data: T) : ApiResult<T>()

    data class Error(val message: String) : ApiResult<Nothing>()
}
