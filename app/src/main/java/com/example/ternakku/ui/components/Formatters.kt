package com.example.ternakku.ui.components

import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Locale

/**
 * Pembantu format tampilan supaya angka dan tanggal mudah dibaca pengguna.
 */

private val localeIndonesia = Locale("id", "ID")

/** 45000000 -> "Rp 45.000.000" */
fun formatRupiah(nilai: Long?): String {
    if (nilai == null) return "-"
    val format = NumberFormat.getNumberInstance(localeIndonesia)
    return "Rp ${format.format(nilai)}"
}

/** "2023-05-20" (format dari backend) -> "20 Mei 2023" */
fun formatTanggal(tanggal: String?): String {
    if (tanggal.isNullOrBlank()) return "-"

    return try {
        val input = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val output = SimpleDateFormat("d MMMM yyyy", localeIndonesia)
        val hasil = input.parse(tanggal)
        if (hasil != null) output.format(hasil) else tanggal
    } catch (e: Exception) {
        // Kalau formatnya tidak dikenal, tampilkan apa adanya
        tanggal
    }
}
