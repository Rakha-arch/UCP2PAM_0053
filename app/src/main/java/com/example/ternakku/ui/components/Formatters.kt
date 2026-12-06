package com.example.ternakku.ui.components

import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

/**
 * Pembantu format tampilan supaya angka, tanggal, dan umur mudah dibaca.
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
        tanggal
    }
}

/**
 * Umur dihitung dari tanggal lahir, bukan disimpan di database
 * (backend tidak punya kolom umur).
 * "2023-05-20" -> "31 bulan"
 */
fun formatUmur(tanggalLahir: String?): String {
    if (tanggalLahir.isNullOrBlank()) return "-"

    return try {
        val input = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply { isLenient = false }
        val lahir = input.parse(tanggalLahir) ?: return "-"

        val sekarang = Calendar.getInstance()
        val tanggalLahirCal = Calendar.getInstance().apply { time = lahir }

        var bulan = (sekarang.get(Calendar.YEAR) - tanggalLahirCal.get(Calendar.YEAR)) * 12 +
            (sekarang.get(Calendar.MONTH) - tanggalLahirCal.get(Calendar.MONTH))

        // Kalau tanggalnya belum lewat di bulan ini, kurangi satu bulan
        if (sekarang.get(Calendar.DAY_OF_MONTH) < tanggalLahirCal.get(Calendar.DAY_OF_MONTH)) {
            bulan -= 1
        }

        if (bulan < 0) "0 bulan" else "$bulan bulan"
    } catch (e: Exception) {
        "-"
    }
}
