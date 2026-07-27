package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.db.InventoryEntity
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusBadge
import com.example.ui.theme.SagePrimary
import com.example.ui.viewmodel.HoreViewModel
import com.example.util.Formatters

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InventoryScreen(viewModel: HoreViewModel) {
    val inventoryList by viewModel.inventoryList.collectAsState()
    var selectedCategory by remember { mutableStateOf("Semua") }
    var searchQuery by remember { mutableStateOf("") }
    var showAddDialog by remember { mutableStateOf(false) }
    var editingItem by remember { mutableStateOf<InventoryEntity?>(null) }

    val categories = listOf("Semua", "Buah", "Bahan Dressing", "Packaging", "Bahan Pendukung")

    val filteredList = inventoryList.filter { item ->
        val matchCat = selectedCategory == "Semua" || item.kategori.equals(selectedCategory, ignoreCase = true)
        val matchSearch = item.nama.contains(searchQuery, ignoreCase = true) || item.supplier.contains(searchQuery, ignoreCase = true)
        matchCat && matchSearch
    }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    editingItem = null
                    showAddDialog = true
                },
                containerColor = SagePrimary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            ) {
                Icon(imageVector = Icons.Default.Add, contentDescription = "Tambah Stok")
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {
            Text(
                text = "Modul Inventory & Stok",
                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold)
            )
            Text(
                text = "Kelola seluruh stok bahan baku, dressing, dan packaging",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.outline
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Search Bar
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Cari nama bahan atau supplier...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Cari") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Category Filter Pills
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(categories) { category ->
                    FilterChip(
                        selected = selectedCategory == category,
                        onClick = { selectedCategory = category },
                        label = { Text(category) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Inventory List
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(filteredList) { item ->
                    val status = when {
                        item.sisaStok <= 0 -> "Habis"
                        item.sisaStok <= item.minStock -> "Menipis"
                        else -> "Aman"
                    }

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                editingItem = item
                                showAddDialog = true
                            },
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = item.nama,
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                                    )
                                    Text(
                                        text = "${item.kategori} • Supplier: ${item.supplier}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.outline
                                    )
                                }
                                StatusBadge(status = status)
                            }

                            Spacer(modifier = Modifier.height(8.dp))
                            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
                            Spacer(modifier = Modifier.height(8.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column {
                                    Text("Sisa Stok", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.outline)
                                    Text(
                                        text = "${Formatters.formatNumber(item.sisaStok)} ${item.satuan}",
                                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                        color = if (status != "Aman") MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface
                                    )
                                }
                                Column {
                                    Text("Harga Beli", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.outline)
                                    Text(
                                        text = "${Formatters.formatRupiah(item.hargaBeli)}/${item.satuan}",
                                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold)
                                    )
                                }
                                Column {
                                    Text("Min. Stock", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.outline)
                                    Text(
                                        text = "${Formatters.formatNumber(item.minStock)} ${item.satuan}",
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                }
                            }

                            if (item.tglExpired.isNotBlank() && item.tglExpired != "-") {
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Expired: ${Formatters.formatDateIndonesian(item.tglExpired)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.secondary
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        AddEditInventoryDialog(
            item = editingItem,
            onDismiss = { showAddDialog = false },
            onSave = { id, nama, kat, sup, hrg, sat, dibeli, sisa, min, exp, cat ->
                viewModel.saveInventoryItem(id, nama, kat, sup, hrg, sat, dibeli, sisa, min, exp, cat)
                showAddDialog = false
            },
            onDelete = {
                editingItem?.let { viewModel.deleteInventoryItem(it) }
                showAddDialog = false
            }
        )
    }
}

@Composable
fun AddEditInventoryDialog(
    item: InventoryEntity?,
    onDismiss: () -> Unit,
    onSave: (Int, String, String, String, Double, String, Double, Double, Double, String, String) -> Unit,
    onDelete: () -> Unit
) {
    var nama by remember { mutableStateOf(item?.nama ?: "") }
    var kategori by remember { mutableStateOf(item?.kategori ?: "Buah") }
    var supplier by remember { mutableStateOf(item?.supplier ?: "") }
    var hargaBeli by remember { mutableStateOf(item?.hargaBeli?.toInt()?.toString() ?: "0") }
    var satuan by remember { mutableStateOf(item?.satuan ?: "kg") }
    var jumlahDibeli by remember { mutableStateOf(item?.jumlahDibeli?.toString() ?: "0") }
    var sisaStok by remember { mutableStateOf(item?.sisaStok?.toString() ?: "0") }
    var minStock by remember { mutableStateOf(item?.minStock?.toString() ?: "1") }
    var tglExpired by remember { mutableStateOf(item?.tglExpired ?: Formatters.getTodayString()) }
    var catatan by remember { mutableStateOf(item?.catatan ?: "") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (item == null) "Tambah Bahan / Stok" else "Edit Stok Item") },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = nama,
                    onValueChange = { nama = it },
                    label = { Text("Nama Bahan") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                OutlinedTextField(
                    value = supplier,
                    onValueChange = { supplier = it },
                    label = { Text("Supplier") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = hargaBeli,
                        onValueChange = { hargaBeli = it },
                        label = { Text("Harga Beli (Rp)") },
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = satuan,
                        onValueChange = { satuan = it },
                        label = { Text("Satuan (kg/liter/pcs)") },
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = sisaStok,
                        onValueChange = { sisaStok = it },
                        label = { Text("Sisa Stok") },
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = minStock,
                        onValueChange = { minStock = it },
                        label = { Text("Min. Stock") },
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                }
                OutlinedTextField(
                    value = tglExpired,
                    onValueChange = { tglExpired = it },
                    label = { Text("Tgl Expired (YYYY-MM-DD)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val hrg = hargaBeli.toDoubleOrNull() ?: 0.0
                    val dibeli = jumlahDibeli.toDoubleOrNull() ?: 0.0
                    val sisa = sisaStok.toDoubleOrNull() ?: 0.0
                    val min = minStock.toDoubleOrNull() ?: 1.0
                    onSave(item?.id ?: 0, nama, kategori, supplier, hrg, satuan, dibeli, sisa, min, tglExpired, catatan)
                }
            ) {
                Text("Simpan")
            }
        },
        dismissButton = {
            Row {
                if (item != null) {
                    TextButton(onClick = onDelete, colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)) {
                        Text("Hapus")
                    }
                }
                TextButton(onClick = onDismiss) {
                    Text("Batal")
                }
            }
        }
    )
}
