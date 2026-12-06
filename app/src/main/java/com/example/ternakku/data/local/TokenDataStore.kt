package com.example.ternakku.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

/**
 * KENAPA PAKAI DATASTORE (bukan SharedPreferences):
 * - Datastore bersifat asynchronous dan aman dipanggil dari coroutine,
 *   jadi tidak memblokir UI thread seperti SharedPreferences.
 * - Datastore mengirim perubahan sebagai Flow, sehingga status login
 *   bisa langsung diamati (misal untuk pindah halaman otomatis).
 * - Datastore tidak menyimpan file XML yang mudah korup saat app ditutup
 *   di tengah proses tulis.
 *
 * File datastore wajib dibuat sebagai extension property Context di level atas.
 */
private val Context.sessionDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "ternakku_session"
)

/**
 * Tempat menyimpan sesi login: token JWT dan data user.
 * Berisi tiga operasi utama: simpan, ambil, dan hapus.
 */
class TokenDataStore(private val context: Context) {

    // Nama-nama key di dalam DataStore
    private object Keys {
        val TOKEN = stringPreferencesKey("token")
        val USER_ID = stringPreferencesKey("user_id")
        val USERNAME = stringPreferencesKey("username")
        val EMAIL = stringPreferencesKey("email")
    }

    // ---------------- AMBIL ----------------

    /** Token sebagai Flow: bisa di-observe, nilainya berubah otomatis */
    val tokenFlow: Flow<String?> = context.sessionDataStore.data.map { it[Keys.TOKEN] }

    /** Ambil token sekali baca (suspend), dipakai saat aplikasi baru dibuka */
    suspend fun getToken(): String? = context.sessionDataStore.data.first()[Keys.TOKEN]

    /** Ambil username yang tersimpan (untuk ditampilkan di halaman utama) */
    suspend fun getUsername(): String? = context.sessionDataStore.data.first()[Keys.USERNAME]

    /** Cek apakah user sudah punya token (sudah login) */
    suspend fun isLoggedIn(): Boolean = !getToken().isNullOrBlank()

    // ---------------- SIMPAN ----------------

    /**
     * Simpan sesi setelah login berhasil.
     * Email ikut disimpan karena response login backend hanya mengirim
     * id dan username, tidak mengirim email.
     */
    suspend fun saveSession(token: String, userId: String, username: String, email: String) {
        context.sessionDataStore.edit { prefs ->
            prefs[Keys.TOKEN] = token
            prefs[Keys.USER_ID] = userId
            prefs[Keys.USERNAME] = username
            prefs[Keys.EMAIL] = email
        }
    }

    // ---------------- HAPUS ----------------

    /** Hapus seluruh sesi (dipakai saat logout) */
    suspend fun clearSession() {
        context.sessionDataStore.edit { it.clear() }
    }
}
