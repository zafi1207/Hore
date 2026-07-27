package com.example.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.TakeoutDining
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.components.StatusBadge
import com.example.ui.theme.SagePrimary
import com.example.ui.viewmodel.HoreViewModel
import com.example.util.Formatters

@Composable
fun PackagingScreen(viewModel: HoreViewModel) {
    val inventory by viewModel.inventoryList.collectAsState()
    val packagingItems = inventory.filter { it.kategori.equals("Packaging", ignoreCase = true) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                text = "Modul Packaging",
                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold)
            )
            Text(
                text = "Kelola stok Cup 300ml, Cup 500ml, Sticker, Sendok, dan Tissue. Terpotong otomatis saat produksi.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.outline
            )
        }

        items(packagingItems) { item ->
            val status = when {
                item.sisaStok <= 0 -> "Habis"
                item.sisaStok <= item.minStock -> "Menipis"
                else -> "Aman"
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = item.nama,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )
                        Text(
                            text = "Supplier: ${item.supplier} • Harga: ${Formatters.formatRupiah(item.hargaBeli)}/pcs",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.outline
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Sisa Stok: ${Formatters.formatNumber(item.sisaStok)} pcs (Min: ${Formatters.formatNumber(item.minStock)})",
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                            color = if (status != "Aman") MaterialTheme.colorScheme.error else SagePrimary
                        )
                    }
                    StatusBadge(status = status)
                }
            }
        }
    }
}
