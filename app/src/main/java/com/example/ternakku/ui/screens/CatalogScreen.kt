package com.example.ternakku.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
 * Kondisi yang ditangani: memuat, gagal, kosong, tidak ada hasil pencarian,
 * dan daftar berisi data.
 */
@Composable
fun CatalogScreen(
    onHewanClick: (Int) -> Unit,
    onAddClick: () -> Unit,
    onLogout: () -> Unit,
    viewModel: CatalogViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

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
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            Surface(color = MaterialTheme.colorScheme.background) {
                Button(
                    onClick = onAddClick,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                        .height(52.dp)
                ) {
                    Text(text = "+ Tambah Hewan", style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Judul + tombol logout
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 8.dp, top = 16.dp, bottom = 4.dp),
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
                        text = "Sistem Manajemen Peternakan",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                OutlinedButton(
                    onClick = onLogout,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
                ) {
                    Text(text = "Keluar", style = MaterialTheme.typography.labelSmall)
                }
            }

            // Kolom pencarian
            if (state.hewanList.isNotEmpty()) {
                OutlinedTextField(
                    value = state.query,
                    onValueChange = onQueryChange,
                    label = { Text("Cari nama atau jenis hewan") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                        focusedLabelColor = MaterialTheme.colorScheme.primary,
                        unfocusedLabelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        cursorColor = MaterialTheme.colorScheme.primary,
                        focusedContainerColor = MaterialTheme.colorScheme.surface,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surface
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp)
                )
            }

            when {
                state.isLoading -> CenterBox { CircularProgressIndicator() }

                state.errorMessage != null -> CenterBox {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = state.errorMessage,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.error,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(
                            onClick = onRetry,
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(text = "Coba lagi")
                        }
                    }
                }

                state.isEmpty -> CenterBox {
                    Text(
                        text = "Belum ada data hewan.\nTekan tombol di bawah untuk menambah.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }

                state.isNoResult -> CenterBox {
                    Text(
                        text = "Tidak ada hewan yang cocok dengan \"${state.query.trim()}\".",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }

                else -> LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 16.dp),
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

// ---------------- Preview ----------------

private val contohHewan = Hewan(
    id = 1,
    nama = "Sapi Limousin",
    jenis = "Sapi",
    tanggalLahir = "2024-01-15",
    harga = 18_500_000,
    status = "tersedia",
    createdAt = null,
    updatedAt = null
)

@Preview(showBackground = true, name = "Katalog - ada data")
@Composable
private fun CatalogContentPreview() {
    TernakKUTheme {
        CatalogContent(
            state = CatalogUiState(hewanList = listOf(contohHewan), isLoading = false),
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
            state = CatalogUiState(hewanList = emptyList(), isLoading = false),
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
            state = CatalogUiState(
                isLoading = false,
                errorMessage = "Tidak dapat terhubung ke server. Pastikan backend sudah dijalankan."
            ),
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
