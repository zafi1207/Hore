package com.example.ui.screens

import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.db.ProductionBatchEntity
import com.example.ui.components.SectionHeader
import com.example.ui.theme.SagePrimary
import com.example.ui.viewmodel.HoreViewModel
import com.example.util.Formatters

@Composable
fun ProductionScreen(viewModel: HoreViewModel) {
    val context = LocalContext.current
    val batches by viewModel.batchesList.collectAsState()
    val hpp300 by viewModel.hpp300.collectAsState()
    val hpp500 by viewModel.hpp500.collectAsState()

    var qty300mlText by remember { mutableStateOf("10") }
    var qty500mlText by remember { mutableStateOf("10") }
    var isProcessing by remember { mutableStateOf(false) }

    val q300 = qty300mlText.toIntOrNull() ?: 0
    val q500 = qty500mlText.toIntOrNull() ?: 0

    val estBuahCost = (hpp300.biayaBuah * q300) + (hpp500.biayaBuah * q500)
    val estDressingCost = (hpp300.biayaDressing * q300) + (hpp500.biayaDressing * q500)
    val estKejuCost = (hpp300.biayaKeju * q300) + (hpp500.biayaKeju * q500)
    val estPkgCost = (hpp300.biayaPackaging * q300) + (hpp500.biayaPackaging * q500)
    val estStickerCost = (hpp300.biayaSticker * q300) + (hpp500.biayaSticker * q500)
    val estTotalCost = estBuahCost + estDressingCost + estKejuCost + estPkgCost + estStickerCost
    val totalVolumeMl = (300 * q300) + (500 * q500)
    val estCostPerMl = if (totalVolumeMl > 0) estTotalCost / totalVolumeMl else 0.0

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                text = "Menu Produksi Batch",
                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold)
            )
            Text(
                text = "Input jumlah produksi. Stok bahan & packaging akan otomatis terpotong.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.outline
            )
        }

        // Input Production Form Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Input Batch Produksi Hari Ini",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        OutlinedTextField(
                            value = qty300mlText,
                            onValueChange = { qty300mlText = it },
                            label = { Text("Jumlah 300ml (Cup)") },
                            modifier = Modifier.weight(1f),
                            singleLine = true
                        )
                        OutlinedTextField(
                            value = qty500mlText,
                            onValueChange = { qty500mlText = it },
                            label = { Text("Jumlah 500ml (Cup)") },
                            modifier = Modifier.weight(1f),
                            singleLine = true
                        )
                    }

                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text("Estimasi Kalkulasi Otomatis Batch:", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold))
                            Spacer(modifier = Modifier.height(4.dp))
                            Text("• Total Biaya Buah: ${Formatters.formatRupiah(estBuahCost)}", style = MaterialTheme.typography.bodySmall)
                            Text("• Total Biaya Dressing: ${Formatters.formatRupiah(estDressingCost)}", style = MaterialTheme.typography.bodySmall)
                            Text("• Total Biaya Keju: ${Formatters.formatRupiah(estKejuCost)}", style = MaterialTheme.typography.bodySmall)
                            Text("• Total Packaging & Sticker: ${Formatters.formatRupiah(estPkgCost + estStickerCost)}", style = MaterialTheme.typography.bodySmall)
                            Text("• Total Volume: $totalVolumeMl ml (${Formatters.formatRupiah(estCostPerMl)}/ml)", style = MaterialTheme.typography.bodySmall)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                "Total Biaya Produksi: ${Formatters.formatRupiah(estTotalCost)}",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = SagePrimary
                            )
                        }
                    }

                    Button(
                        onClick = {
                            if (q300 <= 0 && q500 <= 0) {
                                Toast.makeText(context, "Masukkan jumlah produksi!", Toast.LENGTH_SHORT).show()
                                return@Button
                            }
                            isProcessing = true
                            viewModel.processBatchProduction(q300, q500) { success, msg ->
                                isProcessing = false
                                Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        enabled = !isProcessing
                    ) {
                        if (isProcessing) {
                            CircularProgressIndicator(modifier = Modifier.size(20.dp), color = MaterialTheme.colorScheme.onPrimary)
                        } else {
                            Icon(Icons.Default.Save, contentDescription = "Simpan")
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Simpan Batch & Potong Stok")
                        }
                    }
                }
            }
        }

        // Production History
        item {
            SectionHeader(
                title = "Riwayat Batch Produksi",
                subtitle = "${batches.size} batch tercatat"
            )
        }

        items(batches) { batch ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = batch.nomorBatch,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                            )
                            Text(
                                text = "Tanggal: ${Formatters.formatDateIndonesian(batch.tanggal)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.outline
                            )
                        }
                        Surface(
                            color = SagePrimary.copy(alpha = 0.15f),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = "300ml: ${batch.qty300ml} | 500ml: ${batch.qty500ml}",
                                color = SagePrimary,
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("Total Biaya", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.outline)
                            Text(Formatters.formatRupiah(batch.totalBiayaProduksi), style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold))
                        }
                        Column {
                            Text("HPP 300ml", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.outline)
                            Text(Formatters.formatRupiah(batch.hpp300ml), style = MaterialTheme.typography.bodyMedium)
                        }
                        Column {
                            Text("HPP 500ml", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.outline)
                            Text(Formatters.formatRupiah(batch.hpp500ml), style = MaterialTheme.typography.bodyMedium)
                        }
                        Column {
                            Text("Biaya/ml", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.outline)
                            Text("${Formatters.formatRupiah(batch.biayaPerMl)}/ml", style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            }
        }
    }
}
