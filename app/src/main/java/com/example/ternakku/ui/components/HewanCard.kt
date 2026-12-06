package com.example.ternakku.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.ternakku.data.model.Hewan
import com.example.ternakku.ui.theme.StatusTerjual
import com.example.ternakku.ui.theme.StatusTersedia

/**
 * Kartu satu data hewan untuk ditampilkan di halaman katalog.
 *
 * @param onClick dipanggil saat kartu disentuh (menuju halaman detail)
 */
@Composable
fun HewanCard(
    hewan: Hewan,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable { onClick() }
    ) {
        Column(modifier = Modifier.padding(16.dp)) {

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = hewan.nama.orEmpty(),
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.weight(1f)
                )
                StatusChip(status = hewan.status)
            }

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = hewan.jenis.orEmpty(),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = formatRupiah(hewan.harga),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

/** Label kecil "tersedia" / "terjual" dengan warna berbeda. Dipakai juga di halaman detail. */
@Composable
fun StatusChip(status: String?) {
    val warna = if (status.equals("terjual", ignoreCase = true)) StatusTerjual else StatusTersedia

    Surface(
        color = warna.copy(alpha = 0.15f),
        shape = RoundedCornerShape(50)
    ) {
        Text(
            text = status ?: "-",
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            style = MaterialTheme.typography.labelSmall,
            color = warna
        )
    }
}
