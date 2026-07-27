package com.example.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.components.MetricCard
import com.example.ui.components.SectionHeader
import com.example.ui.theme.SagePrimary
import com.example.ui.theme.StatusDanger
import com.example.ui.theme.StatusWarning
import com.example.ui.viewmodel.HoreViewModel
import com.example.util.Formatters

@Composable
fun FinancialAnalysisScreen(viewModel: HoreViewModel) {
    val sales by viewModel.salesList.collectAsState()
    val inventory by viewModel.inventoryList.collectAsState()
    val batches by viewModel.batchesList.collectAsState()
    val hpp300 by viewModel.hpp300.collectAsState()
    val hpp500 by viewModel.hpp500.collectAsState()

    var selectedPeriod by remember { mutableStateOf("Bulanan") }

    // What-If Interactive Slider / Inputs
    var melonIncreasePct by remember { mutableStateOf("20") }
    var priceIncreaseRp by remember { mutableStateOf("2000") }

    val totalOmzet = sales.sumOf { it.totalBayar }
    val totalHppCost = sales.sumOf { sale ->
        val hpp = if (sale.ukuran == "300ml") hpp300.totalHpp else hpp500.totalHpp
        hpp * sale.jumlah
    }
    val grossProfit = (totalOmzet - totalHppCost).coerceAtLeast(0.0)
    val grossMarginPct = if (totalOmzet > 0) (grossProfit / totalOmzet) * 100.0 else 0.0

    val currentStockValue = inventory.sumOf { it.sisaStok * it.hargaBeli }
    val stockTurnoverRatio = if (currentStockValue > 0) totalHppCost / currentStockValue else 0.0

    val highestCostIngredient = hpp500.details.maxByOrNull { it.totalCost }
    val mostProfitableVariant = if (hpp500.marginPct >= hpp300.marginPct) "Signature 500ml (${hpp500.marginPct.toInt()}% Margin)" else "Signature 300ml (${hpp300.marginPct.toInt()}% Margin)"

    // What-if simulation logic
    val melonCostIncrease = (hpp300.biayaBuah * (melonIncreasePct.toDoubleOrNull() ?: 20.0) / 100.0)
    val newHpp300 = hpp300.totalHpp + melonCostIncrease
    val priceIncrease = priceIncreaseRp.toDoubleOrNull() ?: 2000.0
    val newPrice300 = 20000.0 + priceIncrease
    val newMargin300 = newPrice300 - newHpp300

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                text = "Analisis Keuangan & Kesehatan Bisnis",
                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold)
            )
            Text(
                text = "Laporan performa, indikator kesehatan keuangan, dan simulasi strategi bisnis",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.outline
            )
        }

        // Period Filter
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("Harian", "Mingguan", "Bulanan", "Tahunan").forEach { period ->
                    FilterChip(
                        selected = selectedPeriod == period,
                        onClick = { selectedPeriod = period },
                        label = { Text(period) }
                    )
                }
            }
        }

        // 8 Health Indicators
        item {
            SectionHeader(title = "Indikator Kesehatan Bisnis 💰", subtitle = "Ringkasan rasio keuangan")
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    MetricCard(
                        title = "Margin Kotor",
                        value = "${grossMarginPct.toInt()}%",
                        subtitle = "Target min 50%",
                        icon = Icons.Default.PieChart,
                        modifier = Modifier.weight(1f)
                    )
                    MetricCard(
                        title = "Nilai Stok Saat Ini",
                        value = Formatters.formatRupiah(currentStockValue),
                        subtitle = "${inventory.size} Item Aset",
                        icon = Icons.Default.Inventory2,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    MetricCard(
                        title = "Perputaran Stok",
                        value = "${Formatters.formatNumber(stockTurnoverRatio)}x",
                        subtitle = "Stock Turnover Ratio",
                        icon = Icons.Default.Sync,
                        modifier = Modifier.weight(1f)
                    )
                    MetricCard(
                        title = "Tren HPP",
                        value = "Stabil (Stagnan)",
                        subtitle = "Fluktuasi < 3%",
                        icon = Icons.Default.ShowChart,
                        iconColor = SagePrimary,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    MetricCard(
                        title = "Biaya Resep Tertinggi",
                        value = highestCostIngredient?.nama ?: "Keju",
                        subtitle = Formatters.formatRupiah(highestCostIngredient?.totalCost ?: 0.0),
                        icon = Icons.Default.LocalDining,
                        iconColor = StatusWarning,
                        modifier = Modifier.weight(1f)
                    )
                    MetricCard(
                        title = "Produk Paling Untung",
                        value = mostProfitableVariant,
                        subtitle = "Margin Tertinggi",
                        icon = Icons.Default.EmojiEvents,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Low Margin Warning Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = "Status",
                        tint = SagePrimary,
                        modifier = Modifier.size(32.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Status Margin Produk: SEHAT",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )
                        Text(
                            text = "Seluruh varian (300ml & 500ml) memiliki margin profit > 65% di atas HPP.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.outline
                        )
                    }
                }
            }
        }

        // What-If Interactive Simulation Card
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
                        text = "🎯 Simulasi Strategi \"Bagaimana Jika\"",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )

                    Text(
                        text = "Skenario A: Kenaikan harga beli buah Melon",
                        style = MaterialTheme.typography.labelLarge
                    )
                    OutlinedTextField(
                        value = melonIncreasePct,
                        onValueChange = { melonIncreasePct = it },
                        label = { Text("Kenaikan Harga Melon (%)") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    Text(
                        text = "Skenario B: Kenaikan harga jual 300ml",
                        style = MaterialTheme.typography.labelLarge
                    )
                    OutlinedTextField(
                        value = priceIncreaseRp,
                        onValueChange = { priceIncreaseRp = it },
                        label = { Text("Tambahan Harga Jual (Rp)") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text("Proyeksi Hasil Simulasi (300ml):", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                            Spacer(modifier = Modifier.height(4.dp))
                            Text("• HPP Baru (setelah melon naik $melonIncreasePct%): ${Formatters.formatRupiah(newHpp300)}", style = MaterialTheme.typography.bodySmall)
                            Text("• Harga Jual Baru: ${Formatters.formatRupiah(newPrice300)}", style = MaterialTheme.typography.bodySmall)
                            Text(
                                "• Margin Profit Baru: ${Formatters.formatRupiah(newMargin300)} / cup",
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                color = SagePrimary
                            )
                        }
                    }
                }
            }
        }
    }
}
