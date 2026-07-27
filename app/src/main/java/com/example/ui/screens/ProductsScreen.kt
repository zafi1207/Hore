package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.repository.CalculatedHpp
import com.example.ui.components.SectionHeader
import com.example.ui.theme.SagePrimary
import com.example.ui.viewmodel.HoreViewModel
import com.example.util.Formatters

@Composable
fun ProductsScreen(viewModel: HoreViewModel) {
    val hpp300 by viewModel.hpp300.collectAsState()
    val hpp500 by viewModel.hpp500.collectAsState()
    var selectedUkuran by remember { mutableStateOf("300ml") }

    val currentHpp = if (selectedUkuran == "300ml") hpp300 else hpp500

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                text = "Master Produk & Resep (HPP)",
                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold)
            )
            Text(
                text = "Atur resep dan lihat kalkulasi HPP otomatis secara real-time",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.outline
            )
        }

        // Product Card Header
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.fruit_salad_hero_1785123623554),
                            contentDescription = "Fruit Salad",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(80.dp)
                                .clip(RoundedCornerShape(16.dp))
                        )
                        Spacer(modifier = Modifier.width(16.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Signature Creamy Premium Fruit Salad",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                SuggestionChip(
                                    onClick = { },
                                    label = { Text("300ml • ${Formatters.formatRupiah(20000.0)}") }
                                )
                                SuggestionChip(
                                    onClick = { },
                                    label = { Text("500ml • ${Formatters.formatRupiah(40000.0)}") }
                                )
                            }
                        }
                    }
                }
            }
        }

        // Ukuran Switcher Tabs
        item {
            TabRow(
                selectedTabIndex = if (selectedUkuran == "300ml") 0 else 1,
                containerColor = MaterialTheme.colorScheme.surfaceVariant
            ) {
                Tab(
                    selected = selectedUkuran == "300ml",
                    onClick = { selectedUkuran = "300ml" },
                    text = { Text("Resep & HPP 300ml", fontWeight = FontWeight.Bold) }
                )
                Tab(
                    selected = selectedUkuran == "500ml",
                    onClick = { selectedUkuran = "500ml" },
                    text = { Text("Resep & HPP 500ml", fontWeight = FontWeight.Bold) }
                )
            }
        }

        // Realtime HPP Summary Card
        item {
            HppSummaryCard(hpp = currentHpp)
        }

        // Master Recipe Details List
        item {
            SectionHeader(
                title = "Komposisi Resep $selectedUkuran",
                subtitle = "${currentHpp.details.size} bahan baku terdaftar"
            )
        }

        items(currentHpp.details) { detail ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = detail.nama,
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold)
                        )
                        Text(
                            text = "${detail.kategori} • ${Formatters.formatNumber(detail.jumlah)} ${detail.satuan}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.outline
                        )
                    }
                    Text(
                        text = Formatters.formatRupiah(detail.totalCost),
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                        color = SagePrimary
                    )
                }
            }
        }
    }
}

@Composable
fun HppSummaryCard(hpp: CalculatedHpp) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Rincian Otomatis HPP & Profit Margin (${hpp.variantUkuran})",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                HppMetricColumn("Biaya Buah", Formatters.formatRupiah(hpp.biayaBuah))
                HppMetricColumn("Biaya Dressing", Formatters.formatRupiah(hpp.biayaDressing))
                HppMetricColumn("Biaya Keju", Formatters.formatRupiah(hpp.biayaKeju))
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                HppMetricColumn("Biaya Packaging", Formatters.formatRupiah(hpp.biayaPackaging))
                HppMetricColumn("Biaya Sticker", Formatters.formatRupiah(hpp.biayaSticker))
                HppMetricColumn("Harga Jual", Formatters.formatRupiah(hpp.hargaOffline))
            }

            Spacer(modifier = Modifier.height(12.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.2f))
            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Total HPP / Cup", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onPrimaryContainer)
                    Text(
                        text = Formatters.formatRupiah(hpp.totalHpp),
                        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                        color = SagePrimary
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text("Margin Profit (Rp)", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onPrimaryContainer)
                    Text(
                        text = "${Formatters.formatRupiah(hpp.marginRp)} (${hpp.marginPct.toInt()}%)",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Text(
                        text = "Food Cost: ${hpp.foodCostPct.toInt()}%",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                    )
                }
            }
        }
    }
}

@Composable
fun HppMetricColumn(title: String, value: String) {
    Column {
        Text(title, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f))
        Text(value, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold), color = MaterialTheme.colorScheme.onPrimaryContainer)
    }
}
