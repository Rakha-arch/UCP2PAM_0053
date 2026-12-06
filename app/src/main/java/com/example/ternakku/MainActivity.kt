package com.example.ternakku

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.ternakku.ui.screens.LoginScreen
import com.example.ternakku.ui.theme.TernakKUTheme

/**
 * Activity utama. Untuk sementara langsung menampilkan halaman login;
 * nanti diganti Navigation Compose saat halaman lain sudah ada.
 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TernakKUTheme {
                LoginScreen(
                    onLoginSuccess = {
                        // Halaman utama belum ada, jadi keberhasilan login
                        // untuk sementara ditandai dengan Toast.
                        Toast.makeText(this, "Login berhasil", Toast.LENGTH_SHORT).show()
                    }
                )
            }
        }
    }
}
