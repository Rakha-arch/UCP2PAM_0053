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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import com.example.ternakku.viewmodel.HewanFormUiState
import com.example.ternakku.viewmodel.HewanFormViewModel

/**
 * Form hewan untuk TAMBAH dan EDIT.
 *
 * @param hewanId null = mode tambah, berisi id = mode edit
 */
@Composable
fun HewanFormScreen(
    hewanId: Int?,
    onBack: () -> Unit,
    onSuccess: () -> Unit,
    viewModel: HewanFormViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(hewanId) {
        viewModel.mulai(hewanId)
    }

    LaunchedEffect(state.isSuccess) {
        if (state.isSuccess) onSuccess()
    }

    HewanFormContent(
        state = state,
        onNamaChange = viewModel::onNamaChange,
        onJenisChange = viewModel::onJenisChange,
        onTanggalChange = viewModel::onTanggalChange,
        onHargaChange = viewModel::onHargaChange,
        onStatusChange = viewModel::onStatusChange,
        onSimpan = viewModel::simpan,
        onRetryLoad = viewModel::muatDataUlang,
        onBack = onBack
    )
}

@Composable
private fun HewanFormContent(
    state: HewanFormUiState,
    onNamaChange: (String) -> Unit,
    onJenisChange: (String) -> Unit,
    onTanggalChange: (String) -> Unit,
    onHargaChange: (String) -> Unit,
    onStatusChange: (String) -> Unit,
    onSimpan: () -> Unit,
    onRetryLoad: () -> Unit,
    onBack: () -> Unit
) {
    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Bar atas
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(onClick = onBack, enabled = !state.isLoading) {
                    Text(text = "Kembali", style = MaterialTheme.typography.labelLarge)
                }
                Spacer(modifier = Modifier.weight(1f))
                Text(
                    text = if (state.isEdit) "Edit Hewan" else "Tambah Hewan",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.weight(1f))
                Spacer(modifier = Modifier.size(64.dp))
            }

            when {
                state.isLoadingData -> Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }

                state.loadErrorMessage != null -> Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = state.loadErrorMessage,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.error,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(onClick = onRetryLoad, shape = RoundedCornerShape(12.dp)) {
                            Text(text = "Coba lagi")
                        }
                    }
                }

                else -> FormIsi(
                    state = state,
                    onNamaChange = onNamaChange,
                    onJenisChange = onJenisChange,
                    onTanggalChange = onTanggalChange,
                    onHargaChange = onHargaChange,
                    onStatusChange = onStatusChange,
                    onSimpan = onSimpan,
                    onBack = onBack
                )
            }
        }
    }
}

@Composable
private fun FormIsi(
    state: HewanFormUiState,
    onNamaChange: (String) -> Unit,
    onJenisChange: (String) -> Unit,
    onTanggalChange: (String) -> Unit,
    onHargaChange: (String) -> Unit,
    onStatusChange: (String) -> Unit,
    onSimpan: () -> Unit,
    onBack: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
    ) {
        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = if (state.isEdit) "Edit data hewan" else "Data hewan baru",
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.primary
        )

        Spacer(modifier = Modifier.height(20.dp))

        OutlinedTextField(
            value = state.nama,
            onValueChange = onNamaChange,
            label = { Text("Nama hewan") },
            singleLine = true,
            enabled = !state.isLoading,
            isError = state.namaError != null,
            supportingText = state.namaError?.let { { Text(it) } },
            shape = RoundedCornerShape(14.dp),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
            colors = formFieldColors(),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(10.dp))

        OutlinedTextField(
            value = state.jenis,
            onValueChange = onJenisChange,
            label = { Text("Jenis") },
            singleLine = true,
            enabled = !state.isLoading,
            isError = state.jenisError != null,
            supportingText = state.jenisError?.let { { Text(it) } },
            shape = RoundedCornerShape(14.dp),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
            colors = formFieldColors(),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(10.dp))

        OutlinedTextField(
            value = state.tanggalLahir,
            onValueChange = onTanggalChange,
            label = { Text("Tanggal lahir") },
            singleLine = true,
            enabled = !state.isLoading,
            isError = state.tanggalError != null,
            supportingText = state.tanggalError?.let { { Text(it) } },
            shape = RoundedCornerShape(14.dp),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
            colors = formFieldColors(),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(10.dp))

        OutlinedTextField(
            value = state.harga,
            onValueChange = onHargaChange,
            label = { Text("Harga (Rp)") },
            singleLine = true,
            enabled = !state.isLoading,
            isError = state.hargaError != null,
            supportingText = state.hargaError?.let { { Text(it) } },
            shape = RoundedCornerShape(14.dp),
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Number,
                imeAction = ImeAction.Done
            ),
            colors = formFieldColors(),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(16.dp))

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

        if (state.errorMessage != null) {
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = state.errorMessage,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.error
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Tombol aksi
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedButton(
                onClick = onBack,
                enabled = !state.isLoading,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier
                    .weight(1f)
                    .height(50.dp)
            ) {
                Text(text = "Batal", style = MaterialTheme.typography.labelLarge)
            }

            Button(
                onClick = onSimpan,
                enabled = !state.isLoading,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(50.dp)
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
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}

/** Warna field agar menyatu dengan tema gelap */
@Composable
private fun formFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = MaterialTheme.colorScheme.primary,
    unfocusedBorderColor = MaterialTheme.colorScheme.outline,
    focusedLabelColor = MaterialTheme.colorScheme.primary,
    unfocusedLabelColor = MaterialTheme.colorScheme.onSurfaceVariant,
    cursorColor = MaterialTheme.colorScheme.primary,
    focusedContainerColor = MaterialTheme.colorScheme.surface,
    unfocusedContainerColor = MaterialTheme.colorScheme.surface
)

// ---------------- Preview ----------------

@Preview(showBackground = true, name = "Form - tambah")
@Composable
private fun FormTambahPreview() {
    TernakKUTheme {
        HewanFormContent(
            state = HewanFormUiState(isLoadingData = false),
            onNamaChange = {},
            onJenisChange = {},
            onTanggalChange = {},
            onHargaChange = {},
            onStatusChange = {},
            onSimpan = {},
            onRetryLoad = {},
            onBack = {}
        )
    }
}

@Preview(showBackground = true, name = "Form - edit")
@Composable
private fun FormEditPreview() {
    TernakKUTheme {
        HewanFormContent(
            state = HewanFormUiState(
                isEdit = true,
                isLoadingData = false,
                nama = "Sapi Limousin",
                jenis = "Sapi",
                tanggalLahir = "2024-01-15",
                harga = "18500000",
                status = "tersedia"
            ),
            onNamaChange = {},
            onJenisChange = {},
            onTanggalChange = {},
            onHargaChange = {},
            onStatusChange = {},
            onSimpan = {},
            onRetryLoad = {},
            onBack = {}
        )
    }
}
