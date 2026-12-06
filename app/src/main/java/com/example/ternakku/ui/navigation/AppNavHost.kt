package com.example.ternakku.ui.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.ternakku.data.remote.SessionManager
import com.example.ternakku.ui.screens.CatalogScreen
import com.example.ternakku.ui.screens.LoginScreen
import com.example.ternakku.viewmodel.SessionViewModel

/**
 * Pengatur perpindahan halaman aplikasi.
 *
 * Alur saat aplikasi dibuka:
 * 1. SessionViewModel memeriksa token di DataStore
 * 2. Ada token   -> langsung ke halaman katalog
 * 3. Tidak ada   -> ke halaman login
 *
 * Kalau server menjawab 401/403 untuk request yang butuh token,
 * SessionManager mengirim sinyal, lalu di sini token dihapus dan user
 * dikembalikan ke halaman login.
 */
@Composable
fun AppNavHost(
    navController: NavHostController = rememberNavController(),
    sessionViewModel: SessionViewModel = viewModel()
) {
    // null selama token masih diperiksa
    val startRoute by sessionViewModel.startRoute.collectAsStateWithLifecycle()

    // Sesi habis (401/403 dari server): hapus token lalu kembali ke login
    LaunchedEffect(Unit) {
        SessionManager.sessionExpired.collect {
            sessionViewModel.logout {
                navController.navigate(Routes.LOGIN) {
                    popUpTo(navController.graph.startDestinationId) { inclusive = true }
                    launchSingleTop = true
                }
            }
        }
    }

    val start = startRoute
    if (start == null) {
        // Masih memeriksa token: tampilkan loading sebentar
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }

    NavHost(navController = navController, startDestination = start) {

        // ---------------- LOGIN ----------------
        composable(Routes.LOGIN) {
            LoginScreen(
                onLoginSuccess = {
                    // Login berhasil: masuk ke katalog, halaman login dibuang
                    // dari back stack supaya tombol back tidak balik ke login
                    navController.navigate(Routes.CATALOG) {
                        popUpTo(Routes.LOGIN) { inclusive = true }
                    }
                }
            )
        }

        // ---------------- KATALOG ----------------
        composable(Routes.CATALOG) {
            CatalogScreen(
                onHewanClick = { _ ->
                    // Halaman detail dibuat pada tahap berikutnya
                },
                onLogout = {
                    sessionViewModel.logout {
                        navController.navigate(Routes.LOGIN) {
                            popUpTo(navController.graph.startDestinationId) { inclusive = true }
                            launchSingleTop = true
                        }
                    }
                }
            )
        }
    }
}
