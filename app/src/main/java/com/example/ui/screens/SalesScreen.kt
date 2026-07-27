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
import com.example.data.db.SalesTransactionEntity
import com.example.ui.components.SectionHeader
import com.example.ui.theme.SagePrimary
import com.example.ui.viewmodel.HoreViewModel
import com.example.util.Formatters

@Composable
fun SalesScreen(viewModel: HoreViewModel) {
    val context = LocalContext.current
    val sales by viewModel.salesList.collectAsState()

    var selectedUkuran by remember { mutableStateOf("300ml") }
    var jumlahText by remember { mutableStateOf("1") }
    var hargaUnitText by remember { mutableStateOf("20000") }
    var diskonText by remember { mutableStateOf("0") }
    var voucherText by remember { mutableStateOf("0") }
    var selectedPayment by remember { mutableStateOf("QRIS") }
    var selectedChannel by remember { mutableStateOf("Offline") }
    var customerName by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }

    // Auto update default price when size changes
    LaunchedEffect(selectedUkuran) {
        hargaUnitText = if (selectedUkuran == "300ml") "20000" else "40000"
    }

    val qty = jumlahText.toIntOrNull() ?: 1
    val unitPrice = hargaUnitText.toDoubleOrNull() ?: 20000.0
    val diskon = diskonText.toDoubleOrNull() ?: 0.0
    val voucher = voucherText.toDoubleOrNull() ?: 0.0
    val totalBayar = ((unitPrice * qty) - diskon - voucher).coerceAtLeast(0.0)

    val paymentMethods = listOf("Tunai", "QRIS", "Transfer", "E-Wallet")
    val channels = listOf("Offline", "GrabFood", "GoFood", "ShopeeFood")

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                text = "Kasir & Input Penjualan (POS)",
                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold)
            )
            Text(
                text = "Catat transaksi kasir dan pesanan online marketplace",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.outline
            )
        }

        // Input Form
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
                        text = "Form Kasir Baru",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )

                    // Size Switcher
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = selectedUkuran == "300ml",
                            onClick = { selectedUkuran = "300ml" },
                            label = { Text("300ml (Rp20.000)") }
                        )
                        FilterChip(
                            selected = selectedUkuran == "500ml",
                            onClick = { selectedUkuran = "500ml" },
                            label = { Text("500ml (Rp40.000)") }
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        OutlinedTextField(
                            value = jumlahText,
                            onValueChange = { jumlahText = it },
                            label = { Text("Jumlah (Qty)") },
                            modifier = Modifier.weight(1f),
                            singleLine = true
                        )
                        OutlinedTextField(
                            value = hargaUnitText,
                            onValueChange = { hargaUnitText = it },
                            label = { Text("Harga Satuan (Rp)") },
                            modifier = Modifier.weight(1f),
                            singleLine = true
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        OutlinedTextField(
                            value = diskonText,
                            onValueChange = { diskonText = it },
                            label = { Text("Diskon (Rp)") },
                            modifier = Modifier.weight(1f),
                            singleLine = true
                        )
                        OutlinedTextField(
                            value = voucherText,
                            onValueChange = { voucherText = it },
                            label = { Text("Voucher (Rp)") },
                            modifier = Modifier.weight(1f),
                            singleLine = true
                        )
                    }

                    // Channel Selector
                    Text("Channel Penjualan:", style = MaterialTheme.typography.labelMedium)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        channels.forEach { ch ->
                            FilterChip(
                                selected = selectedChannel == ch,
                                onClick = { selectedChannel = ch },
                                label = { Text(ch, style = MaterialTheme.typography.bodySmall) }
                            )
                        }
                    }

                    // Payment Method Selector
                    Text("Metode Pembayaran:", style = MaterialTheme.typography.labelMedium)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        paymentMethods.forEach { pm ->
                            FilterChip(
                                selected = selectedPayment == pm,
                                onClick = { selectedPayment = pm },
                                label = { Text(pm, style = MaterialTheme.typography.bodySmall) }
                            )
                        }
                    }

                    OutlinedTextField(
                        value = customerName,
                        onValueChange = { customerName = it },
                        label = { Text("Nama Pembeli / Customer") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    // Total Calculation Banner
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Total Pembayaran:", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                            Text(
                                Formatters.formatRupiah(totalBayar),
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                color = SagePrimary
                            )
                        }
                    }

                    Button(
                        onClick = {
                            viewModel.addSaleTransaction(
                                ukuran = selectedUkuran,
                                jumlah = qty,
                                hargaUnit = unitPrice,
                                diskon = diskon,
                                voucher = voucher,
                                metodePembayaran = selectedPayment,
                                channel = selectedChannel,
                                customer = customerName,
                                catatan = notes
                            ) {
                                Toast.makeText(context, "Transaksi $selectedUkuran x$qty berhasil dicatat!", Toast.LENGTH_SHORT).show()
                                customerName = ""
                                notes = ""
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Default.CheckCircle, contentDescription = "Simpan")
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Proses Transaksi & Simpan")
                    }
                }
            }
        }

        // Recent Transactions History
        item {
            SectionHeader(
                title = "Riwayat Transaksi Penjualan",
                subtitle = "${sales.size} transaksi tercatat"
            )
        }

        items(sales) { sale ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${sale.produkNama} (${sale.ukuran}) x${sale.jumlah}",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )
                        Text(
                            text = "Customer: ${sale.customer} • ${sale.channel} (${sale.metodePembayaran})",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.outline
                        )
                        Text(
                            text = Formatters.formatDateIndonesian(sale.tanggal),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }
                    Text(
                        text = Formatters.formatRupiah(sale.totalBayar),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = SagePrimary
                    )
                }
            }
        }
    }
}
