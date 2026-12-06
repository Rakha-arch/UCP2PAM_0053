package com.example.ternakku.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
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
import com.example.ternakku.ui.components.formatUmur
import com.example.ternakku.ui.theme.TernakKUTheme
import com.example.ternakku.viewmodel.DetailUiState
import com.example.ternakku.viewmodel.DetailViewModel

/**
 * Halaman detail satu hewan.
 *
 * @param hewanId id hewan yang dipilih dari halaman katalog
 * @param onBack kembali ke halaman katalog
 * @param onEdit membuka form edit
 * @param onDeleted kembali ke katalog setelah data dihapus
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

    LaunchedEffect(hewanId) {
        viewModel.load(hewanId)
    }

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

    var tampilkanDialog by remember { mutableStateOf(false) }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Bar atas: kembali + judul
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(onClick = onBack) {
                    Text(text = "Kembali", style = MaterialTheme.typography.labelLarge)
                }
                Spacer(modifier = Modifier.weight(1f))
                Text(
                    text = "Detail Hewan",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.weight(1f))
                // Penyeimbang lebar tombol kembali
                Spacer(modifier = Modifier.width(64.dp))
            }

            when {
                state.isLoading -> CenterBox { CircularProgressIndicator() }

                errorMessage != null -> CenterBox {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = errorMessage,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.error,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(onClick = onRetry, shape = RoundedCornerShape(12.dp)) {
                            Text(text = "Coba lagi")
                        }
                    }
                }

                hewan == null -> CenterBox {
                    Text(
                        text = "Data hewan tidak ditemukan.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }

                else -> Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 20.dp)
                ) {
                    Spacer(modifier = Modifier.height(8.dp))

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

                    Spacer(modifier = Modifier.height(18.dp))

                    // Kartu informasi
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(18.dp)) {
                            InfoRow(label = "Jenis", value = hewan.jenis.orEmpty())
                            InfoRow(label = "Umur", value = formatUmur(hewan.tanggalLahir))
                            InfoRow(label = "Tanggal lahir", value = formatTanggal(hewan.tanggalLahir))
                            InfoRow(label = "Harga", value = formatRupiah(hewan.harga), warnaPrimary = true)
                            InfoRow(label = "Status", value = hewan.status.orEmpty(), terakhir = true)
                        }
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    if (state.deleteErrorMessage != null) {
                        Text(
                            text = state.deleteErrorMessage,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.error
                        )
                        Spacer(modifier = Modifier.height(10.dp))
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
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    // Tombol aksi
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        OutlinedButton(
                            onClick = { tampilkanDialog = true },
                            enabled = !state.isDeleting,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.error),
                            modifier = Modifier
                                .weight(1f)
                                .height(50.dp)
                        ) {
                            Text(
                                text = "Hapus",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.error
                            )
                        }

                        Button(
                            onClick = onEdit,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(50.dp)
                        ) {
                            Text(text = "Edit", style = MaterialTheme.typography.labelLarge)
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))
                }
            }
        }
    }

    if (tampilkanDialog) {
        AlertDialog(
            onDismissRequest = { tampilkanDialog = false },
            containerColor = MaterialTheme.colorScheme.surface,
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

/** Satu baris informasi di kartu detail */
@Composable
private fun InfoRow(
    label: String,
    value: String,
    warnaPrimary: Boolean = false,
    terakhir: Boolean = false
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value.ifBlank { "-" },
            style = MaterialTheme.typography.titleMedium,
            color = if (warnaPrimary) MaterialTheme.colorScheme.primary
            else MaterialTheme.colorScheme.onSurface
        )
    }

    if (!terakhir) {
        Surface(
            color = MaterialTheme.colorScheme.outline,
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
        ) {}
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

@Preview(showBackground = true, name = "Detail - ada data")
@Composable
private fun DetailContentPreview() {
    TernakKUTheme {
        DetailContent(
            state = DetailUiState(isLoading = false, hewan = contohHewan),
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
