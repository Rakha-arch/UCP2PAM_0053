package com.example.ternakku.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ternakku.data.model.Hewan
import com.example.ternakku.ui.components.HewanCard
import com.example.ternakku.ui.theme.TernakKUTheme
import com.example.ternakku.viewmodel.CatalogUiState
import com.example.ternakku.viewmodel.CatalogViewModel

/**
 * Halaman daftar katalog hewan.
 * Menampilkan kondisi: memuat, gagal (dengan tombol coba lagi), kosong,
 * tidak ada hasil pencarian, dan daftar hewan.
 *
 * @param onHewanClick membuka halaman detail hewan
 * @param onAddClick membuka form tambah hewan
 * @param onLogout keluar dari akun
 */
@Composable
fun CatalogScreen(
    onHewanClick: (Int) -> Unit,
    onAddClick: () -> Unit,
    onLogout: () -> Unit,
    viewModel: CatalogViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    // Dimuat setiap kali halaman ini tampil, sehingga daftar ikut ter-update
    // setelah user menambah/mengubah/menghapus data di halaman lain.
    LaunchedEffect(Unit) {
        viewModel.loadData()
    }

    CatalogContent(
        state = state,
        onHewanClick = onHewanClick,
        onAddClick = onAddClick,
        onLogout = onLogout,
        onQueryChange = viewModel::onQueryChange,
        onRetry = viewModel::muatUlang
    )
}

@Composable
private fun CatalogContent(
    state: CatalogUiState,
    onHewanClick: (Int) -> Unit,
    onAddClick: () -> Unit,
    onLogout: () -> Unit,
    onQueryChange: (String) -> Unit,
    onRetry: () -> Unit
) {
    Scaffold(
        modifier = Modifier.fillMaxSize(),
        floatingActionButton = {
            FloatingActionButton(onClick = onAddClick) {
                Text(
                    text = "+",
                    style = MaterialTheme.typography.headlineMedium
                )
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Bagian atas: judul + tombol logout
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 24.dp, end = 12.dp, top = 16.dp, bottom = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "TernakKU",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "Daftar hewan ternak",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                TextButton(onClick = onLogout) {
                    Text(text = "Logout")
                }
            }

            // Kolom pencarian: hanya muncul kalau sudah ada data
            if (state.hewanList.isNotEmpty()) {
                OutlinedTextField(
                    value = state.query,
                    onValueChange = onQueryChange,
                    label = { Text("Cari hewan") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                )
            }

            when {
                // 1. Sedang memuat
                state.isLoading -> CenterBox {
                    CircularProgressIndicator()
                }

                // 2. Gagal memuat (termasuk gangguan jaringan / sesi habis)
                state.errorMessage != null -> CenterBox {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = state.errorMessage,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.error,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(onClick = onRetry) {
                            Text(text = "Coba lagi")
                        }
                    }
                }

                // 3. Berhasil dimuat tapi belum ada data sama sekali
                state.isEmpty -> CenterBox {
                    Text(
                        text = "Belum ada data hewan.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }

                // 4. Ada data, tapi kata kunci tidak menemukan apa pun
                state.isNoResult -> CenterBox {
                    Text(
                        text = "Tidak ada hewan yang cocok dengan \"${state.query.trim()}\".",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }

                // 5. Ada data (sudah disaring sesuai pencarian)
                else -> LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    // Padding bawah dilebihkan supaya kartu terakhir tidak
                    // tertutup tombol tambah (+)
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 88.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(state.filteredList) { hewan ->
                        HewanCard(
                            hewan = hewan,
                            onClick = { hewan.id?.let(onHewanClick) }
                        )
                    }
                }
            }
        }
    }
}

/** Kotak tengah untuk isi kondisi loading / kosong / error */
@Composable
private fun CenterBox(content: @Composable () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        content()
    }
}

// ---------------- Preview tiap kondisi ----------------

private val contohHewan = Hewan(
    id = 1,
    nama = "Kambing Anubis",
    jenis = "Kambing",
    tanggalLahir = "2023-05-20",
    harga = 45_000_000,
    status = "tersedia",
    createdAt = null,
    updatedAt = null
)

@Preview(showBackground = true, name = "Katalog - ada data")
@Composable
private fun CatalogContentPreview() {
    TernakKUTheme {
        CatalogContent(
            state = CatalogUiState(hewanList = listOf(contohHewan)),
            onHewanClick = {},
            onAddClick = {},
            onLogout = {},
            onQueryChange = {},
            onRetry = {}
        )
    }
}

@Preview(showBackground = true, name = "Katalog - kosong")
@Composable
private fun CatalogContentEmptyPreview() {
    TernakKUTheme {
        CatalogContent(
            state = CatalogUiState(hewanList = emptyList()),
            onHewanClick = {},
            onAddClick = {},
            onLogout = {},
            onQueryChange = {},
            onRetry = {}
        )
    }
}

@Preview(showBackground = true, name = "Katalog - gagal")
@Composable
private fun CatalogContentErrorPreview() {
    TernakKUTheme {
        CatalogContent(
            state = CatalogUiState(errorMessage = "Tidak dapat terhubung ke server. Pastikan backend sudah dijalankan."),
            onHewanClick = {},
            onAddClick = {},
            onLogout = {},
            onQueryChange = {},
            onRetry = {}
        )
    }
}

@Preview(showBackground = true, name = "Katalog - memuat")
@Composable
private fun CatalogContentLoadingPreview() {
    TernakKUTheme {
        CatalogContent(
            state = CatalogUiState(isLoading = true),
            onHewanClick = {},
            onAddClick = {},
            onLogout = {},
            onQueryChange = {},
            onRetry = {}
        )
    }
}

@Preview(showBackground = true, name = "Katalog - pencarian tidak ketemu")
@Composable
private fun CatalogContentNoResultPreview() {
    TernakKUTheme {
        CatalogContent(
            state = CatalogUiState(hewanList = listOf(contohHewan), query = "sapi"),
            onHewanClick = {},
            onAddClick = {},
            onLogout = {},
            onQueryChange = {},
            onRetry = {}
        )
    }
}
