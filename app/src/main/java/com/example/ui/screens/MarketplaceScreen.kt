package com.example.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.components.SectionHeader
import com.example.ui.theme.SagePrimary
import com.example.ui.viewmodel.HoreViewModel
import com.example.util.Formatters

@Composable
fun MarketplaceScreen(viewModel: HoreViewModel) {
    val settingsMap by viewModel.settingsMap.collectAsState()
    val hpp300 by viewModel.hpp300.collectAsState()
    val hpp500 by viewModel.hpp500.collectAsState()

    var selectedUkuran by remember { mutableStateOf("300ml") }
    var offlinePriceText by remember { mutableStateOf("20000") }

    // Simulation states
    var simPlatform by remember { mutableStateOf("GrabFood") }
    var simVoucherText by remember { mutableStateOf("0") }
    var simDiscountText by remember { mutableStateOf("0") }
    var simCommissionPctText by remember { mutableStateOf("20") }

    val pctGrab = settingsMap["pct_grab"]?.toDoubleOrNull() ?: 0.60
    val pctGoFood = settingsMap["pct_gofood"]?.toDoubleOrNull() ?: 0.60
    val pctShopeeFood = settingsMap["pct_shopeefood"]?.toDoubleOrNull() ?: 0.40

    val offlinePrice = offlinePriceText.toDoubleOrNull() ?: 20000.0

    // Marketplace Pricing Formulas
    val grabPrice = viewModel.calculateMarketplacePrice(offlinePrice, pctGrab)
    val gofoodPrice = viewModel.calculateMarketplacePrice(offlinePrice, pctGoFood)
    val shopeefoodPrice = viewModel.calculateMarketplacePrice(offlinePrice, pctShopeeFood)

    // Profit Simulation Calculation
    val currentHpp = if (selectedUkuran == "300ml") hpp300.totalHpp else hpp500.totalHpp
    val simPrice = when (simPlatform) {
        "GrabFood" -> grabPrice
        "GoFood" -> gofoodPrice
        "ShopeeFood" -> shopeefoodPrice
        else -> offlinePrice
    }
    val commPct = (simCommissionPctText.toDoubleOrNull() ?: 20.0) / 100.0
    val simVoucher = simVoucherText.toDoubleOrNull() ?: 0.0
    val simDiscount = simDiscountText.toDoubleOrNull() ?: 0.0

    val platformCut = (simPrice * commPct) + simVoucher + simDiscount
    val netReceived = (simPrice - platformCut).coerceAtLeast(0.0)
    val simProfit = netReceived - currentHpp
    val simMarginPct = if (simPrice > 0) (simProfit / simPrice) * 100.0 else 0.0

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                text = "Kalkulator Marketplace & Simulasi Profit",
                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold)
            )
            Text(
                text = "Hitung otomatis harga GrabFood, GoFood, ShopeeFood dan simulasi margin keuntungan",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.outline
            )
        }

        // Marketplace Auto Pricing Section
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
                        text = "1. Hitung Harga Jual Marketplace",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = selectedUkuran == "300ml",
                            onClick = {
                                selectedUkuran = "300ml"
                                offlinePriceText = "20000"
                            },
                            label = { Text("300ml") }
                        )
                        FilterChip(
                            selected = selectedUkuran == "500ml",
                            onClick = {
                                selectedUkuran = "500ml"
                                offlinePriceText = "40000"
                            },
                            label = { Text("500ml") }
                        )
                    }

                    OutlinedTextField(
                        value = offlinePriceText,
                        onValueChange = { offlinePriceText = it },
                        label = { Text("Harga Offline (Rp)") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))

                    MarketplaceResultRow(platform = "GrabFood", formula = "Offline ÷ $pctGrab (dibulatkan ke atas kelipatan Rp500)", price = grabPrice)
                    MarketplaceResultRow(platform = "GoFood", formula = "Offline ÷ $pctGoFood (dibulatkan ke atas kelipatan Rp500)", price = gofoodPrice)
                    MarketplaceResultRow(platform = "ShopeeFood", formula = "Offline ÷ $pctShopeeFood (dibulatkan ke atas kelipatan Rp500)", price = shopeefoodPrice)
                }
            }
        }

        // What-If Profit Simulation Section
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
                        text = "2. Simulasi Profit & Potongan Platform",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("GrabFood", "GoFood", "ShopeeFood", "Offline").forEach { plat ->
                            FilterChip(
                                selected = simPlatform == plat,
                                onClick = { simPlatform = plat },
                                label = { Text(plat, style = MaterialTheme.typography.bodySmall) }
                            )
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        OutlinedTextField(
                            value = simCommissionPctText,
                            onValueChange = { simCommissionPctText = it },
                            label = { Text("Komisi Platform (%)") },
                            modifier = Modifier.weight(1f),
                            singleLine = true
                        )
                        OutlinedTextField(
                            value = simVoucherText,
                            onValueChange = { simVoucherText = it },
                            label = { Text("Voucher (Rp)") },
                            modifier = Modifier.weight(1f),
                            singleLine = true
                        )
                    }

                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text("Hasil Simulasi Profit:", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
                            Spacer(modifier = Modifier.height(6.dp))
                            SimRow("Harga Menu Marketplace:", Formatters.formatRupiah(simPrice))
                            SimRow("Potongan Komisi & Promo:", "-${Formatters.formatRupiah(platformCut)}")
                            SimRow("Uang Bersih Diterima:", Formatters.formatRupiah(netReceived))
                            SimRow("Modal HPP Produk:", "-${Formatters.formatRupiah(currentHpp)}")
                            HorizontalDivider(modifier = Modifier.padding(vertical = 6.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Profit Bersih:", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                                Text(
                                    "${Formatters.formatRupiah(simProfit)} (${simMarginPct.toInt()}%)",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = SagePrimary
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun MarketplaceResultRow(platform: String, formula: String, price: Double) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(platform, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
            Text(formula, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.outline)
        }
        Text(
            Formatters.formatRupiah(price),
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = SagePrimary
        )
    }
}

@Composable
fun SimRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onPrimaryContainer)
        Text(value, style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold), color = MaterialTheme.colorScheme.onPrimaryContainer)
    }
}
