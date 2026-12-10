package com.example.ternakku.ui.navigation

/**
 * Nama route Navigation Compose.
 * Dikumpulkan di satu tempat supaya tidak ada typo string.
 */
object Routes {
    /** Halaman login */
    const val LOGIN = "login"

    /** Halaman daftar akun baru */
    const val REGISTER = "register"

    /** Halaman daftar katalog hewan (halaman utama setelah login) */
    const val CATALOG = "catalog"

    /** Halaman detail hewan; {id} diisi nomor id hewan */
    const val HEWAN_DETAIL = "hewan/{id}"

    /** Halaman form tambah hewan */
    const val ADD_HEWAN = "hewan_tambah"

    /** Halaman form edit hewan; {id} diisi nomor id hewan */
    const val EDIT_HEWAN = "hewan_edit/{id}"

    /** Membuat route edit untuk id tertentu, misal hewanEdit(3) -> "hewan_edit/3" */
    fun hewanEdit(id: Int): String = "hewan_edit/$id"

    /** Nama argumen id pada route detail */
    const val ARG_HEWAN_ID = "id"

    /** Membuat route detail untuk id tertentu, misal hewanDetail(3) -> "hewan/3" */
    fun hewanDetail(id: Int): String = "hewan/$id"
}
