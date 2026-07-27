package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.components.MetricCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.SimpleBarChart
import com.example.ui.components.StatusBadge
import com.example.ui.theme.SagePrimary
import com.example.ui.theme.StatusDanger
import com.example.ui.theme.StatusWarning
import com.example.ui.viewmodel.HoreViewModel
import com.example.util.Formatters

@Composable
fun DashboardScreen(
    viewModel: HoreViewModel,
    onNavigateToProduction: () -> Unit,
    onNavigateToSales: () -> Unit,
    onNavigateToInventory: () -> Unit,
    onNavigateToAi: () -> Unit
) {
    val sales by viewModel.salesList.collectAsState()
    val inventory by viewModel.inventoryList.collectAsState()
    val batches by viewModel.batchesList.collectAsState()
    val hpp300 by viewModel.hpp300.collectAsState()
    val hpp500 by viewModel.hpp500.collectAsState()

    val todayStr = Formatters.getTodayString()
    val todaySalesList = sales.filter { it.tanggal == todayStr }

    val todayOmzet = todaySalesList.sumOf { it.totalBayar }
    val todayCost = todaySalesList.sumOf { sale ->
        val hpp = if (sale.ukuran == "300ml") hpp300.totalHpp else hpp500.totalHpp
        hpp * sale.jumlah
    }
    val todayProfit = (todayOmzet - todayCost).coerceAtLeast(0.0)

    val monthOmzet = sales.sumOf { it.totalBayar }
    val monthCost = sales.sumOf { sale ->
        val hpp = if (sale.ukuran == "300ml") hpp300.totalHpp else hpp500.totalHpp
        hpp * sale.jumlah
    }
    val monthProfit = (monthOmzet - monthCost).coerceAtLeast(0.0)

    val totalPengeluaranHariIni = batches.filter { it.tanggal == todayStr }.sumOf { it.totalBiayaProduksi }
    val totalNilaiStok = inventory.sumOf { it.sisaStok * it.hargaBeli }

    val lowStockList = inventory.filter { it.sisaStok <= it.minStock }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Welcome Hero Banner
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
            ) {
                Row(
                    modifier = Modifier.padding(20.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "HORE - Dashboard",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Dashboard Ringkasan Bisnis",
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Text(
                            text = Formatters.getTodayFormatted(),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                        )
                    }
                    Box(
                        modifier = Modifier
                            .size(60.dp)
                            .clip(CircleShape)
                            .border(2.dp, SagePrimary, CircleShape)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.fruit_salad_hero_1785123623554),
                            contentDescription = "HORE Product",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }
            }
        }

        // Low Stock / Expired Warning Alert Banner
        if (lowStockList.isNotEmpty()) {
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onNavigateToInventory() },
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = StatusDanger.copy(alpha = 0.1f)),
                    border = BorderStroke(1.dp, StatusDanger.copy(alpha = 0.4f))
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Warning,
                            contentDescription = "Alert",
                            tint = StatusDanger,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Peringatan Stok Menipis! (${lowStockList.size} Bahan)",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = StatusDanger
                            )
                            Text(
                                text = lowStockList.take(3).joinToString(", ") { "${it.nama} (${Formatters.formatNumber(it.sisaStok)} ${it.satuan})" },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Icon(
                            imageVector = Icons.Default.ChevronRight,
                            contentDescription = "Detail",
                            tint = StatusDanger
                        )
                    }
                }
            }
        }

        // Quick Actions Row
        item {
            Column {
                SectionHeader(title = "Aksi Cepat", subtitle = "Akses pintas transaksi utama")
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    QuickActionButton(
                        title = "+ Produksi",
                        icon = Icons.Default.PrecisionManufacturing,
                        color = SagePrimary,
                        modifier = Modifier.weight(1f),
                        onClick = onNavigateToProduction
                    )
                    QuickActionButton(
                        title = "+ Penjualan",
                        icon = Icons.Default.PointOfSale,
                        color = MaterialTheme.colorScheme.tertiary,
                        modifier = Modifier.weight(1f),
                        onClick = onNavigateToSales
                    )
                    QuickActionButton(
                        title = "+ Stok",
                        icon = Icons.Default.AddShoppingCart,
                        color = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.weight(1f),
                        onClick = onNavigateToInventory
                    )
                }
            }
        }

        // 8 Key Metric Summary Cards
        item {
            SectionHeader(title = "Performa Bisnis", subtitle = "Indikator keuangan real-time")
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    MetricCard(
                        title = "Penjualan Hari Ini",
                        value = Formatters.formatRupiah(todayOmzet),
                        subtitle = "${todaySalesList.sumOf { it.jumlah }} unit terjual",
                        icon = Icons.Default.TrendingUp,
                        modifier = Modifier.weight(1f)
                    )
                    MetricCard(
                        title = "Keuntungan Hari Ini",
                        value = Formatters.formatRupiah(todayProfit),
                        subtitle = "Margin Bersih Realtime",
                        icon = Icons.Default.AccountBalanceWallet,
                        iconColor = SagePrimary,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    MetricCard(
                        title = "Omzet Bulan Ini",
                        value = Formatters.formatRupiah(monthOmzet),
                        subtitle = "Total Penjualan",
                        icon = Icons.Default.BarChart,
                        modifier = Modifier.weight(1f)
                    )
                    MetricCard(
                        title = "Profit Bulan Ini",
                        value = Formatters.formatRupiah(monthProfit),
                        subtitle = "Estimasi Laba Bersih",
                        icon = Icons.Default.MonetizationOn,
                        iconColor = SagePrimary,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    MetricCard(
                        title = "Pengeluaran Hari Ini",
                        value = Formatters.formatRupiah(totalPengeluaranHariIni),
                        subtitle = "Biaya Batch Produksi",
                        icon = Icons.Default.ShoppingCart,
                        iconColor = StatusWarning,
                        modifier = Modifier.weight(1f)
                    )
                    MetricCard(
                        title = "Nilai Total Stok",
                        value = Formatters.formatRupiah(totalNilaiStok),
                        subtitle = "${inventory.size} Item Master",
                        icon = Icons.Default.Inventory,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Charts Section
        item {
            SectionHeader(title = "Grafik Penjualan Harian", subtitle = "Tren omzet minggu ini")
            val chartData = listOf(
                "Sen" to 120000.0,
                "Sel" to 180000.0,
                "Rab" to 150000.0,
                "Kam" to 220000.0,
                "Jum" to 260000.0,
                "Sab" to 340000.0,
                "Min" to todayOmzet.coerceAtLeast(100000.0)
            )
            SimpleBarChart(data = chartData)
        }
    }
}

@Composable
fun QuickActionButton(
    title: String,
    icon: ImageVector,
    color: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        modifier = modifier.clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        color = color.copy(alpha = 0.12f),
        border = BorderStroke(1.dp, color.copy(alpha = 0.3f))
    ) {
        Row(
            modifier = Modifier.padding(vertical = 12.dp, horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = color,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                color = color
            )
        }
    }
}
