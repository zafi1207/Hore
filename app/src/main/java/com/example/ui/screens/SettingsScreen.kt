package com.example.ui.screens

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
import com.example.ui.theme.SagePrimary
import com.example.ui.viewmodel.HoreViewModel

@Composable
fun SettingsScreen(viewModel: HoreViewModel) {
    val context = LocalContext.current
    val settingsMap by viewModel.settingsMap.collectAsState()
    val activeRole by viewModel.activeRole.collectAsState()

    var namaUsaha by remember(settingsMap) { mutableStateOf(settingsMap["nama_usaha"] ?: "HORE Fruit Salad") }
    var alamat by remember(settingsMap) { mutableStateOf(settingsMap["alamat"] ?: "Jl. Boulevard Raya No. 12") }
    var wa by remember(settingsMap) { mutableStateOf(settingsMap["wa"] ?: "081234567890") }
    var instagram by remember(settingsMap) { mutableStateOf(settingsMap["instagram"] ?: "@hore.fruitsalad") }
    var rekening by remember(settingsMap) { mutableStateOf(settingsMap["rekening"] ?: "BCA 8801234567") }

    var pctGrab by remember(settingsMap) { mutableStateOf(settingsMap["pct_grab"] ?: "0.60") }
    var pctGoFood by remember(settingsMap) { mutableStateOf(settingsMap["pct_gofood"] ?: "0.60") }
    var pctShopeeFood by remember(settingsMap) { mutableStateOf(settingsMap["pct_shopeefood"] ?: "0.40") }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                text = "Pengaturan Aplikasi & Akses Role",
                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold)
            )
            Text(
                text = "Kelola profil toko, persentase marketplace, dan hak akses pengguna",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.outline
            )
        }

        // Role Access Switcher Card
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
                        text = "Hak Akses Pengguna (Role Switcher)",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                    Text(
                        text = "Role Aktif Saat Ini: $activeRole",
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                        color = SagePrimary
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("Owner", "Admin", "Kasir").forEach { role ->
                            FilterChip(
                                selected = activeRole == role,
                                onClick = {
                                    viewModel.setRole(role)
                                    Toast.makeText(context, "Mode Role diubah menjadi: $role", Toast.LENGTH_SHORT).show()
                                },
                                label = { Text(role) }
                            )
                        }
                    }
                }
            }
        }

        // Marketplace Fee Percentage Settings Card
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
                        text = "Rumus & Persentase Marketplace",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                    Text(
                        text = "Ubah pembagi persentase marketplace tanpa perlu mengubah kode aplikasi",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.outline
                    )

                    OutlinedTextField(
                        value = pctGrab,
                        onValueChange = { pctGrab = it },
                        label = { Text("GrabFood Pembagi (Default 0.60)") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = pctGoFood,
                        onValueChange = { pctGoFood = it },
                        label = { Text("GoFood Pembagi (Default 0.60)") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = pctShopeeFood,
                        onValueChange = { pctShopeeFood = it },
                        label = { Text("ShopeeFood Pembagi (Default 0.40)") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    Button(
                        onClick = {
                            viewModel.updateSetting("pct_grab", pctGrab)
                            viewModel.updateSetting("pct_gofood", pctGoFood)
                            viewModel.updateSetting("pct_shopeefood", pctShopeeFood)
                            Toast.makeText(context, "Persentase Marketplace Berhasil Disimpan!", Toast.LENGTH_SHORT).show()
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Simpan Persentase Marketplace")
                    }
                }
            }
        }

        // Business Profile Form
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
                        text = "Informasi Profil Toko",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )

                    OutlinedTextField(
                        value = namaUsaha,
                        onValueChange = { namaUsaha = it },
                        label = { Text("Nama Usaha") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = alamat,
                        onValueChange = { alamat = it },
                        label = { Text("Alamat Outlet") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = wa,
                        onValueChange = { wa = it },
                        label = { Text("Nomor WhatsApp / Telp") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = instagram,
                        onValueChange = { instagram = it },
                        label = { Text("Instagram") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = rekening,
                        onValueChange = { rekening = it },
                        label = { Text("Nomor Rekening Bank") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    Button(
                        onClick = {
                            viewModel.updateSetting("nama_usaha", namaUsaha)
                            viewModel.updateSetting("alamat", alamat)
                            viewModel.updateSetting("wa", wa)
                            viewModel.updateSetting("instagram", instagram)
                            viewModel.updateSetting("rekening", rekening)
                            Toast.makeText(context, "Pengaturan Toko Berhasil Disimpan!", Toast.LENGTH_SHORT).show()
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Simpan Profil Toko")
                    }
                }
            }
        }
    }
}
