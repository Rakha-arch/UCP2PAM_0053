package com.example.ternakku

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.ternakku.ui.navigation.AppNavHost
import com.example.ternakku.ui.theme.TernakKUTheme

/**
 * Activity utama: memasang tema lalu menyerahkan urusan halaman
 * ke AppNavHost (Navigation Compose).
 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TernakKUTheme {
                AppNavHost()
            }
        }
    }
}
