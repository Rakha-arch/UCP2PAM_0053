package com.example.ternakku.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ternakku.ui.theme.TernakKUTheme
import com.example.ternakku.viewmodel.AddHewanUiState
import com.example.ternakku.viewmodel.AddHewanViewModel

/**
 * Halaman form tambah hewan.
 *
 * @param onBack kembali ke daftar tanpa menyimpan
 * @param onSuccess kembali ke daftar setelah data berhasil disimpan
 */
@Composable
fun AddHewanScreen(
    onBack: () -> Unit,
    onSuccess: () -> Unit,
    viewModel: AddHewanViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    // Setelah server menjawab sukses, kembali ke daftar
    LaunchedEffect(state.isSuccess) {
        if (state.isSuccess) onSuccess()
    }

    AddHewanContent(
        state = state,
        onNamaChange = viewModel::onNamaChange,
        onJenisChange = viewModel::onJenisChange,
        onTanggalChange = viewModel::onTanggalChange,
        onHargaChange = viewModel::onHargaChange,
        onStatusChange = viewModel::onStatusChange,
        onSimpan = viewModel::simpan,
        onBack = onBack
    )
}

@Composable
private fun AddHewanContent(
    state: AddHewanUiState,
    onNamaChange: (String) -> Unit,
    onJenisChange: (String) -> Unit,
    onTanggalChange: (String) -> Unit,
    onHargaChange: (String) -> Unit,
    onStatusChange: (String) -> Unit,
    onSimpan: () -> Unit,
    onBack: () -> Unit
) {
    Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 8.dp)
        ) {
            // Bagian atas
            Row(verticalAlignment = Alignment.CenterVertically) {
                TextButton(onClick = onBack, enabled = !state.isLoading) {
                    Text(text = "Kembali")
                }
            }

            Text(
                text = "Tambah Hewan",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.primary
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Nama
            OutlinedTextField(
                value = state.nama,
                onValueChange = onNamaChange,
                label = { Text("Nama hewan") },
                singleLine = true,
                enabled = !state.isLoading,
                isError = state.namaError != null,
                supportingText = state.namaError?.let { { Text(it) } },
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Jenis
            OutlinedTextField(
                value = state.jenis,
                onValueChange = onJenisChange,
                label = { Text("Jenis") },
                singleLine = true,
                enabled = !state.isLoading,
                isError = state.jenisError != null,
                supportingText = state.jenisError?.let { { Text(it) } },
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Tanggal lahir
            OutlinedTextField(
                value = state.tanggalLahir,
                onValueChange = onTanggalChange,
                label = { Text("Tanggal lahir") },
                singleLine = true,
                enabled = !state.isLoading,
                isError = state.tanggalError != null,
                supportingText = state.tanggalError?.let { { Text(it) } },
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Harga
            OutlinedTextField(
                value = state.harga,
                onValueChange = onHargaChange,
                label = { Text("Harga") },
                singleLine = true,
                enabled = !state.isLoading,
                isError = state.hargaError != null,
                supportingText = state.hargaError?.let { { Text(it) } },
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Number,
                    imeAction = ImeAction.Done
                ),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Status
            Text(
                text = "Status",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = state.status == "tersedia",
                    onClick = { onStatusChange("tersedia") },
                    enabled = !state.isLoading,
                    label = { Text("Tersedia") }
                )
                FilterChip(
                    selected = state.status == "terjual",
                    onClick = { onStatusChange("terjual") },
                    enabled = !state.isLoading,
                    label = { Text("Terjual") }
                )
            }

            // Pesan gagal dari server
            if (state.errorMessage != null) {
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = state.errorMessage,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.error,
                    textAlign = TextAlign.Start
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Tombol simpan
            Button(
                onClick = onSimpan,
                enabled = !state.isLoading,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                if (state.isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                } else {
                    Text(text = "Simpan", style = MaterialTheme.typography.labelLarge)
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

// ---------------- Preview ----------------

@Preview(showBackground = true, name = "Tambah hewan - kosong")
@Composable
private fun AddHewanContentPreview() {
    TernakKUTheme {
        AddHewanContent(
            state = AddHewanUiState(),
            onNamaChange = {},
            onJenisChange = {},
            onTanggalChange = {},
            onHargaChange = {},
            onStatusChange = {},
            onSimpan = {},
            onBack = {}
        )
    }
}

@Preview(showBackground = true, name = "Tambah hewan - error isian")
@Composable
private fun AddHewanContentErrorPreview() {
    TernakKUTheme {
        AddHewanContent(
            state = AddHewanUiState(
                namaError = "Nama hewan wajib diisi",
                jenisError = "Jenis hewan wajib diisi",
                tanggalError = "Format tanggal harus YYYY-MM-DD, contoh 2023-05-20",
                hargaError = "Harga wajib diisi"
            ),
            onNamaChange = {},
            onJenisChange = {},
            onTanggalChange = {},
            onHargaChange = {},
            onStatusChange = {},
            onSimpan = {},
            onBack = {}
        )
    }
}
