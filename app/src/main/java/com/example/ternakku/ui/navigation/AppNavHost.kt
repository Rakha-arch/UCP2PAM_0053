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
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ternakku.data.remote.SessionManager
import com.example.ternakku.ui.screens.CatalogScreen
import com.example.ternakku.ui.screens.DetailScreen
import com.example.ternakku.ui.screens.HewanFormScreen
import com.example.ternakku.ui.screens.RegisterScreen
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

        /**
         * Setelah data berubah (tambah/ubah/hapus), katalog dibuka ulang
         * sebagai entri baru. Dengan begitu ViewModel katalog yang baru
         * langsung memuat data terbaru dari server, tanpa perlu sinyal
         * tambahan antar-layar.
         */
        fun bukaKatalogBaru() {
            navController.navigate(Routes.CATALOG) {
                popUpTo(Routes.CATALOG) { inclusive = true }
            }
        }

        // ---------------- LOGIN ----------------
        composable(Routes.LOGIN) {
            LoginScreen(
                onLoginSuccess = {
                    // Login berhasil: masuk ke katalog, halaman login dibuang
                    // dari back stack supaya tombol back tidak balik ke login
                    navController.navigate(Routes.CATALOG) {
                        popUpTo(Routes.LOGIN) { inclusive = true }
                    }
                },
                onRegister = {
                    // Pindah ke halaman daftar akun
                    navController.navigate(Routes.REGISTER)
                }
            )
        }

        // ---------------- DAFTAR AKUN ----------------
        composable(Routes.REGISTER) {
            RegisterScreen(
                // Kembali ke halaman masuk, baik lewat tautan, tombol back,
                // maupun setelah pendaftaran berhasil
                onBackToLogin = {
                    navController.popBackStack(Routes.LOGIN, inclusive = false)
                }
            )
        }

        // ---------------- KATALOG ----------------
        composable(Routes.CATALOG) {
            CatalogScreen(
                onHewanClick = { id ->
                    navController.navigate(Routes.hewanDetail(id))
                },
                onAddClick = {
                    navController.navigate(Routes.ADD_HEWAN)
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

        // ---------------- TAMBAH HEWAN ----------------
        composable(Routes.ADD_HEWAN) {
            HewanFormScreen(
                hewanId = null, // null = mode tambah
                onBack = { navController.popBackStack() },
                onSuccess = {
                    // Data baru sudah tersimpan: kembali ke daftar yang
                    // dimuat ulang supaya hewan baru langsung terlihat
                    bukaKatalogBaru()
                }
            )
        }

        // ---------------- EDIT HEWAN ----------------
        composable(
            route = Routes.EDIT_HEWAN,
            arguments = listOf(navArgument(Routes.ARG_HEWAN_ID) { type = NavType.IntType })
        ) { backStackEntry ->
            val hewanId = backStackEntry.arguments?.getInt(Routes.ARG_HEWAN_ID) ?: 0

            HewanFormScreen(
                hewanId = hewanId, // berisi id = mode edit, form terisi data lama
                onBack = { navController.popBackStack() },
                onSuccess = {
                    // Perubahan tersimpan: kembali ke daftar yang dimuat ulang
                    // supaya data terbaru langsung terlihat
                    bukaKatalogBaru()
                }
            )
        }

        // ---------------- DETAIL HEWAN ----------------
        composable(
            route = Routes.HEWAN_DETAIL,
            arguments = listOf(navArgument(Routes.ARG_HEWAN_ID) { type = NavType.IntType })
        ) { backStackEntry ->
            val hewanId = backStackEntry.arguments?.getInt(Routes.ARG_HEWAN_ID) ?: 0

            DetailScreen(
                hewanId = hewanId,
                onBack = { navController.popBackStack() },
                onEdit = { navController.navigate(Routes.hewanEdit(hewanId)) },
                onDeleted = { bukaKatalogBaru() }
            )
        }
    }
}
