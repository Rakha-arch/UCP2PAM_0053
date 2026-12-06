package com.example.ternakku.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ternakku.data.model.Hewan
import com.example.ternakku.ui.components.StatusChip
import com.example.ternakku.ui.components.formatRupiah
import com.example.ternakku.ui.components.formatTanggal
import com.example.ternakku.ui.theme.TernakKUTheme
import com.example.ternakku.viewmodel.DetailUiState
import com.example.ternakku.viewmodel.DetailViewModel

/**
 * Halaman detail satu hewan.
 *
 * @param hewanId id hewan yang dipilih dari halaman katalog
 * @param onBack kembali ke halaman katalog
 * @param onEdit membuka form edit untuk hewan ini
 * @param onDeleted kembali ke katalog setelah data berhasil dihapus
 */
@Composable
fun DetailScreen(
    hewanId: Int,
    onBack: () -> Unit,
    onEdit: () -> Unit,
    onDeleted: () -> Unit,
    viewModel: DetailViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    // Dimuat setiap kali halaman ini tampil, jadi data ikut ter-update
    // setelah user menyimpan perubahan lewat form edit.
    LaunchedEffect(hewanId) {
        viewModel.load(hewanId)
    }

    // Setelah data terhapus, kembali ke daftar
    LaunchedEffect(state.isDeleted) {
        if (state.isDeleted) onDeleted()
    }

    DetailContent(
        state = state,
        onBack = onBack,
        onEdit = onEdit,
        onRetry = viewModel::muatUlang,
        onHapus = viewModel::hapus
    )
}

@Composable
private fun DetailContent(
    state: DetailUiState,
    onBack: () -> Unit,
    onEdit: () -> Unit,
    onRetry: () -> Unit,
    onHapus: () -> Unit
) {
    val hewan = state.hewan
    val errorMessage = state.errorMessage

    // Status dialog konfirmasi hapus (hanya untuk tampilan)
    var tampilkanDialog by remember { mutableStateOf(false) }

    Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Bagian atas: tombol kembali + edit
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
                        // Bisa digulir: jaga-jaga kalau layar pendek atau
                        // ukuran font perangkat diperbesar
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 24.dp, vertical = 8.dp)
                ) {
                    // Judul + label status (sama seperti di kartu katalog)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = hewan.nama.orEmpty(),
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.weight(1f)
                        )
                        StatusChip(status = hewan.status)
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    DetailRow(label = "Jenis", value = hewan.jenis.orEmpty())
                    DetailRow(label = "Tanggal lahir", value = formatTanggal(hewan.tanggalLahir))
                    DetailRow(label = "Harga", value = formatRupiah(hewan.harga))

                    Spacer(modifier = Modifier.height(24.dp))

                    // Pesan gagal saat menghapus
                    if (state.deleteErrorMessage != null) {
                        Text(
                            text = state.deleteErrorMessage,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.error
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                    }

                    if (state.isDeleting) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Menghapus...",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    } else {
                        TextButton(onClick = { tampilkanDialog = true }) {
                            Text(
                                text = "Hapus hewan",
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }
            }
        }
    }

    // Dialog konfirmasi sebelum benar-benar menghapus
    if (tampilkanDialog) {
        AlertDialog(
            onDismissRequest = { tampilkanDialog = false },
            title = { Text(text = "Hapus hewan?") },
            text = {
                Text(
                    text = "Data \"${state.hewan?.nama.orEmpty()}\" akan dihapus permanen " +
                        "dan tidak bisa dikembalikan."
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        tampilkanDialog = false
                        onHapus()
                    }
                ) {
                    Text(text = "Hapus", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { tampilkanDialog = false }) {
                    Text(text = "Batal")
                }
            }
        )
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
            onRetry = {},
            onHapus = {}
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
            onRetry = {},
            onHapus = {}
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
            onRetry = {},
            onHapus = {}
        )
    }
}
