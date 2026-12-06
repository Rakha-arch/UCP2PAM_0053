package com.example.ternakku.ui.screens

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ternakku.data.model.Hewan
import com.example.ternakku.ui.components.formatRupiah
import com.example.ternakku.ui.components.formatTanggal
import com.example.ternakku.ui.theme.TernakKUTheme
import com.example.ternakku.viewmodel.DetailUiState
import com.example.ternakku.viewmodel.DetailViewModel

/**
 * Halaman detail satu hewan.
 * Menampilkan kondisi memuat, gagal (dengan tombol coba lagi),
 * data tidak ditemukan, dan data lengkap.
 *
 * @param hewanId id hewan yang dipilih dari halaman katalog
 * @param onBack kembali ke halaman katalog
 * @param onEdit membuka form edit untuk hewan ini
 */
@Composable
fun DetailScreen(
    hewanId: Int,
    onBack: () -> Unit,
    onEdit: () -> Unit,
    viewModel: DetailViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    // Dimuat setiap kali halaman ini tampil, jadi data ikut ter-update
    // setelah user menyimpan perubahan lewat form edit.
    LaunchedEffect(hewanId) {
        viewModel.load(hewanId)
    }

    DetailContent(
        state = state,
        onBack = onBack,
        onEdit = onEdit,
        onRetry = viewModel::retry
    )
}

@Composable
private fun DetailContent(
    state: DetailUiState,
    onBack: () -> Unit,
    onEdit: () -> Unit,
    onRetry: () -> Unit
) {
    val hewan = state.hewan
    val errorMessage = state.errorMessage

    Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Bagian atas: tombol kembali + tombol edit
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(onClick = onBack) {
                    Text(text = "Kembali")
                }

                Spacer(modifier = Modifier.weight(1f))

                // Edit baru bisa ditekan kalau datanya sudah termuat
                TextButton(onClick = onEdit, enabled = hewan != null) {
                    Text(text = "Edit")
                }
            }

            when {
                // 1. Sedang memuat
                state.isLoading -> CenterBox {
                    CircularProgressIndicator()
                }

                // 2. Gagal memuat
                errorMessage != null -> CenterBox {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = errorMessage,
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

                // 3. Berhasil tapi data tidak ada
                hewan == null -> CenterBox {
                    Text(
                        text = "Data hewan tidak ditemukan.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }

                // 4. Data lengkap
                else -> Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 24.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = hewan.nama.orEmpty(),
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.primary
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    DetailRow(label = "Jenis", value = hewan.jenis.orEmpty())
                    DetailRow(label = "Tanggal lahir", value = formatTanggal(hewan.tanggalLahir))
                    DetailRow(label = "Harga", value = formatRupiah(hewan.harga))
                    DetailRow(label = "Status", value = hewan.status.orEmpty())
                }
            }
        }
    }
}

/** Satu baris keterangan: label kecil di atas, nilainya di bawah */
@Composable
private fun DetailRow(label: String, value: String) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = value.ifBlank { "-" },
            style = MaterialTheme.typography.bodyLarge
        )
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

// ---------------- Preview ----------------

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

@Preview(showBackground = true, name = "Detail - ada data")
@Composable
private fun DetailContentPreview() {
    TernakKUTheme {
        DetailContent(
            state = DetailUiState(hewan = contohHewan),
            onBack = {},
            onEdit = {},
            onRetry = {}
        )
    }
}

@Preview(showBackground = true, name = "Detail - gagal")
@Composable
private fun DetailContentErrorPreview() {
    TernakKUTheme {
        DetailContent(
            state = DetailUiState(errorMessage = "Tidak dapat terhubung ke server. Pastikan backend sudah dijalankan."),
            onBack = {},
            onEdit = {},
            onRetry = {}
        )
    }
}

@Preview(showBackground = true, name = "Detail - memuat")
@Composable
private fun DetailContentLoadingPreview() {
    TernakKUTheme {
        DetailContent(
            state = DetailUiState(isLoading = true),
            onBack = {},
            onEdit = {},
            onRetry = {}
        )
    }
}
