package com.example.ternakku.data.repository

import com.example.ternakku.data.ApiResult
import com.example.ternakku.data.model.Hewan
import com.example.ternakku.data.model.HewanRequest
import com.example.ternakku.data.remote.ApiService
import com.example.ternakku.data.remote.RetrofitClient
import com.example.ternakku.data.remote.UserFacingException
import com.example.ternakku.data.remote.safeApiCall

/**
 * Repository data hewan: membungkus seluruh panggilan API hewan (CRUD).
 *
 * Sama seperti AuthRepository, semua method mengembalikan [ApiResult]
 * dan tidak pernah melempar exception ke ViewModel.
 */
class HewanRepository(
    private val api: ApiService = RetrofitClient.api
) {

    /** Ambil semua hewan. Backend sudah mengurutkan dari yang terbaru. */
    suspend fun getAll(): ApiResult<List<Hewan>> = safeApiCall {
        api.getAllHewan().data.orEmpty()
    }

    /** Ambil satu hewan berdasarkan id */
    suspend fun getById(id: Int): ApiResult<Hewan> = safeApiCall {
        api.getHewanById(id).data
            ?: throw UserFacingException("Data hewan tidak ditemukan.")
    }

    /** Tambah hewan baru */
    suspend fun create(request: HewanRequest): ApiResult<Hewan> = safeApiCall {
        api.createHewan(request).data
            ?: throw UserFacingException("Gagal menambah data hewan.")
    }

    /** Ubah data hewan */
    suspend fun update(id: Int, request: HewanRequest): ApiResult<Hewan> = safeApiCall {
        api.updateHewan(id, request).data
            ?: throw UserFacingException("Gagal mengubah data hewan.")
    }

    /** Hapus hewan, mengembalikan pesan sukses dari server */
    suspend fun delete(id: Int): ApiResult<String> = safeApiCall {
        api.deleteHewan(id).message ?: "Data hewan berhasil dihapus"
    }
}
