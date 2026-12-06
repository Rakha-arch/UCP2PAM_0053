package com.example.ternakku

import com.example.ternakku.data.model.Hewan
import com.example.ternakku.viewmodel.CatalogUiState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Menguji logika pencarian di aplikasi (bukan di server).
 */
class CatalogUiStateTest {

    private fun hewan(id: Int, nama: String, jenis: String) = Hewan(
        id = id,
        nama = nama,
        jenis = jenis,
        tanggalLahir = "2023-05-20",
        harga = 10_000_000,
        status = "tersedia",
        createdAt = null,
        updatedAt = null
    )

    private val data = listOf(
        hewan(1, "Kambing Anubis", "Kambing"),
        hewan(2, "Sapi Limosin", "Sapi"),
        hewan(3, "Ayam Kampung", "Ayam")
    )

    @Test
    fun `tanpa kata kunci semua data tampil`() {
        val state = CatalogUiState(hewanList = data)

        assertEquals(3, state.filteredList.size)
        assertFalse(state.isNoResult)
    }

    @Test
    fun `cari berdasarkan nama`() {
        val state = CatalogUiState(hewanList = data, query = "anubis")

        assertEquals(1, state.filteredList.size)
        assertEquals("Kambing Anubis", state.filteredList.first().nama)
    }

    @Test
    fun `cari berdasarkan jenis`() {
        val state = CatalogUiState(hewanList = data, query = "sapi")

        assertEquals(1, state.filteredList.size)
        assertEquals("Sapi Limosin", state.filteredList.first().nama)
    }

    @Test
    fun `pencarian tidak membedakan huruf besar kecil`() {
        val state = CatalogUiState(hewanList = data, query = "KAMBING")

        assertEquals(1, state.filteredList.size)
    }

    @Test
    fun `kata kunci dengan spasi di ujung tetap jalan`() {
        val state = CatalogUiState(hewanList = data, query = "  ayam  ")

        assertEquals(1, state.filteredList.size)
        assertEquals("Ayam Kampung", state.filteredList.first().nama)
    }

    @Test
    fun `tidak ada yang cocok ditandai isNoResult`() {
        val state = CatalogUiState(hewanList = data, query = "kerbau")

        assertTrue(state.filteredList.isEmpty())
        assertTrue(state.isNoResult)
        // Datanya sendiri tetap ada, jadi bukan isEmpty
        assertFalse(state.isEmpty)
    }

    @Test
    fun `belum ada data sama sekali ditandai isEmpty`() {
        val state = CatalogUiState(hewanList = emptyList())

        assertTrue(state.isEmpty)
        assertFalse(state.isNoResult)
    }

    @Test
    fun `saat memuat tidak dianggap kosong`() {
        val state = CatalogUiState(isLoading = true)

        assertFalse(state.isEmpty)
        assertFalse(state.isNoResult)
    }
}
