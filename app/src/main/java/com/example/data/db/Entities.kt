package com.example.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "inventory_items")
data class InventoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val nama: String,
    val kategori: String, // Buah, Bahan Dressing, Packaging, Bahan Pendukung
    val supplier: String = "Supplier Utama",
    val tglPembelian: String = "",
    val hargaBeli: Double = 0.0,
    val satuan: String = "kg", // kg, gram, pcs, liter, ml
    val jumlahDibeli: Double = 0.0,
    val jumlahTerpakai: Double = 0.0,
    val sisaStok: Double = 0.0,
    val minStock: Double = 0.0,
    val tglExpired: String = "",
    val catatan: String = ""
)

@Entity(tableName = "products")
data class ProductEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val nama: String,
    val isAktif: Boolean = true
)

@Entity(tableName = "product_variants")
data class ProductVariantEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val productId: Int,
    val ukuran: String, // 300ml, 500ml
    val hargaOffline: Double,
    val volumeMl: Int
)

@Entity(tableName = "recipe_items")
data class RecipeItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val variantUkuran: String, // 300ml or 500ml
    val inventoryItemId: Int,
    val inventoryItemNama: String,
    val jumlah: Double, // e.g. 0.05 kg or 1 pcs
    val satuan: String
)

@Entity(tableName = "production_batches")
data class ProductionBatchEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val nomorBatch: String,
    val tanggal: String,
    val timestamp: Long = System.currentTimeMillis(),
    val qty300ml: Int,
    val qty500ml: Int,
    val totalBiayaBuah: Double,
    val totalBiayaDressing: Double,
    val totalBiayaKeju: Double,
    val totalBiayaPackaging: Double,
    val totalBiayaSticker: Double,
    val totalBiayaProduksi: Double,
    val hppPerBatch: Double,
    val hpp300ml: Double,
    val hpp500ml: Double,
    val biayaPerMl: Double
)

@Entity(tableName = "sales_transactions")
data class SalesTransactionEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val tanggal: String,
    val timestamp: Long = System.currentTimeMillis(),
    val produkNama: String,
    val ukuran: String,
    val jumlah: Int,
    val hargaUnit: Double,
    val diskon: Double = 0.0,
    val voucher: Double = 0.0,
    val totalBayar: Double,
    val metodePembayaran: String, // Tunai, QRIS, Transfer, E-Wallet
    val channel: String = "Offline", // Offline, GrabFood, GoFood, ShopeeFood
    val customer: String = "-",
    val catatan: String = ""
)

@Entity(tableName = "app_settings")
data class AppSettingsEntity(
    @PrimaryKey val key: String,
    val value: String
)
