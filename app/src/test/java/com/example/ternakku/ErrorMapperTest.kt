package com.example.ternakku

import com.example.ternakku.data.remote.ErrorMapper
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response
import java.io.IOException
import java.net.ConnectException
import java.net.SocketTimeoutException
import java.net.UnknownHostException

class ErrorMapperTest {

    private fun http(code: Int, body: String = ""): HttpException =
        HttpException(
            Response.error<Any>(code, body.toResponseBody("application/json".toMediaType()))
        )

    @Test
    fun `timeout jadi kalimat ramah`() {
        assertEquals(
            "Server terlalu lama merespons. Periksa koneksi lalu coba lagi.",
            ErrorMapper.toUserMessage(SocketTimeoutException())
        )
    }

    @Test
    fun `internet mati jadi kalimat ramah`() {
        assertEquals(
            "Koneksi internet bermasalah. Periksa jaringan lalu coba lagi.",
            ErrorMapper.toUserMessage(IOException("failed"))
        )
    }

    @Test
    fun `server tidak ditemukan`() {
        assertEquals(
            "Server tidak ditemukan. Pastikan alamat server benar dan perangkat terhubung internet.",
            ErrorMapper.toUserMessage(UnknownHostException("10.0.2.2"))
        )
    }

    @Test
    fun `backend mati`() {
        assertEquals(
            "Tidak dapat terhubung ke server. Pastikan backend sudah dijalankan.",
            ErrorMapper.toUserMessage(ConnectException("Connection refused"))
        )
    }

    @Test
    fun `400 pakai pesan validasi dari server`() {
        val body = """{"success":false,"errors":[{"type":"field","msg":"Username minimal 3 karakter","path":"username","location":"body"}]}"""
        assertEquals("Username minimal 3 karakter", ErrorMapper.toUserMessage(http(400, body)))
    }

    @Test
    fun `400 tanpa body tetap ramah`() {
        assertEquals(
            "Data yang dikirim tidak valid. Periksa kembali isian Anda.",
            ErrorMapper.toUserMessage(http(400))
        )
    }

    @Test
    fun `401 karena password salah pakai pesan server`() {
        assertEquals(
            "Password salah",
            ErrorMapper.toUserMessage(http(401, """{"message":"Password salah"}"""))
        )
    }

    @Test
    fun `401 karena user tidak ada pakai pesan server`() {
        assertEquals(
            "User tidak ditemukan",
            ErrorMapper.toUserMessage(http(401, """{"message":"User tidak ditemukan"}"""))
        )
    }

    @Test
    fun `401 karena token tidak ada jadi kalimat sesi`() {
        assertEquals(
            "Sesi login sudah berakhir. Silakan login ulang.",
            ErrorMapper.toUserMessage(http(401, """{"message":"Akses ditolak, token tidak ada"}"""))
        )
    }

    @Test
    fun `401 tanpa body`() {
        assertEquals(
            "Anda belum login. Silakan login terlebih dahulu.",
            ErrorMapper.toUserMessage(http(401))
        )
    }

    @Test
    fun `403 sesi berakhir`() {
        assertEquals(
            "Sesi login sudah berakhir. Silakan login ulang.",
            ErrorMapper.toUserMessage(http(403, """{"message":"Token tidak valid atau kadaluarsa"}"""))
        )
    }

    @Test
    fun `404 pakai pesan server`() {
        assertEquals(
            "Hewan tidak ditemukan",
            ErrorMapper.toUserMessage(http(404, """{"success":false,"message":"Hewan tidak ditemukan"}"""))
        )
    }

    @Test
    fun `500 gangguan server`() {
        assertEquals(
            "Terjadi gangguan di server. Coba beberapa saat lagi.",
            ErrorMapper.toUserMessage(http(500))
        )
    }

    @Test
    fun `body bukan json tidak bikin crash`() {
        assertEquals(
            "Data yang dikirim tidak valid. Periksa kembali isian Anda.",
            ErrorMapper.toUserMessage(http(400, "<html>Bad Request</html>"))
        )
    }
}
