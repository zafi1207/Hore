package com.example.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

@Database(
    entities = [
        InventoryEntity::class,
        ProductEntity::class,
        ProductVariantEntity::class,
        RecipeItemEntity::class,
        ProductionBatchEntity::class,
        SalesTransactionEntity::class,
        AppSettingsEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class HoreDatabase : RoomDatabase() {
    abstract fun inventoryDao(): InventoryDao
    abstract fun productDao(): ProductDao
    abstract fun recipeDao(): RecipeDao
    abstract fun productionBatchDao(): ProductionBatchDao
    abstract fun salesDao(): SalesDao
    abstract fun appSettingsDao(): AppSettingsDao

    companion object {
        @Volatile
        private var INSTANCE: HoreDatabase? = null

        fun getDatabase(context: Context, scope: CoroutineScope): HoreDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    HoreDatabase::class.java,
                    "hore_business.db"
                )
                    .addCallback(HoreDatabaseCallback(scope))
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }

    private class HoreDatabaseCallback(
        private val scope: CoroutineScope
    ) : RoomDatabase.Callback() {
        override fun onCreate(db: SupportSQLiteDatabase) {
            super.onCreate(db)
            INSTANCE?.let { database ->
                scope.launch(Dispatchers.IO) {
                    populateInitialData(database)
                }
            }
        }

        suspend fun populateInitialData(db: HoreDatabase) {
            val invDao = db.inventoryDao()
            val prodDao = db.productDao()
            val recipeDao = db.recipeDao()
            val salesDao = db.salesDao()
            val batchDao = db.productionBatchDao()
            val settingsDao = db.appSettingsDao()

            val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
            val todayStr = sdf.format(Date())

            // 1. Initial Settings
            settingsDao.setSetting(AppSettingsEntity("nama_usaha", "HORE Fruit Salad"))
            settingsDao.setSetting(AppSettingsEntity("alamat", "Jl. Boulevard Raya No. 12, Jakarta"))
            settingsDao.setSetting(AppSettingsEntity("wa", "081234567890"))
            settingsDao.setSetting(AppSettingsEntity("instagram", "@hore.fruitsalad"))
            settingsDao.setSetting(AppSettingsEntity("rekening", "BCA 8801234567 a/n HORE Business"))
            settingsDao.setSetting(AppSettingsEntity("pct_grab", "0.60")) // Offline / 0.60
            settingsDao.setSetting(AppSettingsEntity("pct_gofood", "0.60")) // Offline / 0.60
            settingsDao.setSetting(AppSettingsEntity("pct_shopeefood", "0.40")) // Offline / 0.40
            settingsDao.setSetting(AppSettingsEntity("target_penjualan_bulanan", "15000000"))
            settingsDao.setSetting(AppSettingsEntity("target_profit_bulanan", "6000000"))
            settingsDao.setSetting(AppSettingsEntity("active_role", "Owner"))

            // 2. Initial Master Inventory
            val items = listOf(
                InventoryEntity(nama = "Melon", kategori = "Buah", supplier = "Fruit Fresh Supplier", hargaBeli = 18000.0, satuan = "kg", sisaStok = 12.5, minStock = 3.0, tglExpired = "2026-08-05", catatan = "Melon Manis"),
                InventoryEntity(nama = "Apel", kategori = "Buah", supplier = "Fruit Fresh Supplier", hargaBeli = 35000.0, satuan = "kg", sisaStok = 8.0, minStock = 2.0, tglExpired = "2026-08-10", catatan = "Fuji Import"),
                InventoryEntity(nama = "Pir", kategori = "Buah", supplier = "Fruit Fresh Supplier", hargaBeli = 30000.0, satuan = "kg", sisaStok = 7.5, minStock = 2.0, tglExpired = "2026-08-08", catatan = "Pir Century"),
                InventoryEntity(nama = "Anggur", kategori = "Buah", supplier = "Import Fruit Store", hargaBeli = 65000.0, satuan = "kg", sisaStok = 4.0, minStock = 1.5, tglExpired = "2026-08-02", catatan = "Anggur Merah Seamless"),
                InventoryEntity(nama = "Kiwi", kategori = "Buah", supplier = "Import Fruit Store", hargaBeli = 85000.0, satuan = "kg", sisaStok = 3.0, minStock = 1.0, tglExpired = "2026-08-04", catatan = "Kiwi Hijau Premium"),
                InventoryEntity(nama = "Sunkist", kategori = "Buah", supplier = "Fruit Fresh Supplier", hargaBeli = 42000.0, satuan = "kg", sisaStok = 5.0, minStock = 1.5, tglExpired = "2026-08-12", catatan = "Sunkist Navel"),
                InventoryEntity(nama = "Kelengkeng", kategori = "Buah", supplier = "Local Farmer Market", hargaBeli = 38000.0, satuan = "kg", sisaStok = 4.5, minStock = 1.0, tglExpired = "2026-08-03", catatan = "Kelengkeng Bangkok"),
                InventoryEntity(nama = "Jelly", kategori = "Bahan Pendukung", supplier = "Toko Bahan Kue", hargaBeli = 22000.0, satuan = "kg", sisaStok = 10.0, minStock = 2.0, tglExpired = "2026-10-15", catatan = "Jelly Pandan & Nutrijell"),
                InventoryEntity(nama = "Nata de Coco", kategori = "Bahan Pendukung", supplier = "Toko Bahan Kue", hargaBeli = 18000.0, satuan = "kg", sisaStok = 9.0, minStock = 2.0, tglExpired = "2026-09-30", catatan = "Nata de coco cube"),
                InventoryEntity(nama = "Premium Mayonnaise", kategori = "Bahan Dressing", supplier = "PT Dressing Indonesia", hargaBeli = 45000.0, satuan = "kg", sisaStok = 10.0, minStock = 2.5, tglExpired = "2026-11-20", catatan = "Mayo Creamy Sweet"),
                InventoryEntity(nama = "Biokul Yogurt", kategori = "Bahan Dressing", supplier = "Supermarket Grosir", hargaBeli = 55000.0, satuan = "liter", sisaStok = 2.5, minStock = 3.0, tglExpired = "2026-07-29", catatan = "Hampir habis! Plain Yogurt"),
                InventoryEntity(nama = "Carnation", kategori = "Bahan Dressing", supplier = "Toko Sembako Jaya", hargaBeli = 16000.0, satuan = "kg", sisaStok = 12.0, minStock = 3.0, tglExpired = "2027-01-01", catatan = "Susu Kental Manis 370g"),
                InventoryEntity(nama = "Keju", kategori = "Bahan Dressing", supplier = "Grosir Keju Kraft", hargaBeli = 110000.0, satuan = "kg", sisaStok = 6.0, minStock = 1.5, tglExpired = "2026-12-01", catatan = "Keju Cheddar Olahan Parut"),
                InventoryEntity(nama = "Cup 300ml", kategori = "Packaging", supplier = "Plastik Jaya", hargaBeli = 600.0, satuan = "pcs", sisaStok = 450.0, minStock = 50.0, tglExpired = "-", catatan = "PET Thick Cup 300ml"),
                InventoryEntity(nama = "Cup 500ml", kategori = "Packaging", supplier = "Plastik Jaya", hargaBeli = 900.0, satuan = "pcs", sisaStok = 380.0, minStock = 50.0, tglExpired = "-", catatan = "PET Thick Cup 500ml"),
                InventoryEntity(nama = "Sticker", kategori = "Packaging", supplier = "Percetakan Custom", hargaBeli = 200.0, satuan = "pcs", sisaStok = 850.0, minStock = 100.0, tglExpired = "-", catatan = "Stiker Brand Waterproof HORE"),
                InventoryEntity(nama = "Sendok", kategori = "Packaging", supplier = "Plastik Jaya", hargaBeli = 150.0, satuan = "pcs", sisaStok = 600.0, minStock = 100.0, tglExpired = "-", catatan = "Sendok Bening Individu"),
                InventoryEntity(nama = "Tissue", kategori = "Packaging", supplier = "Plastik Jaya", hargaBeli = 50.0, satuan = "pcs", sisaStok = 900.0, minStock = 100.0, tglExpired = "-", catatan = "Sendok & Tissue Pack")
            )

            val invMap = mutableMapOf<String, Int>()
            items.forEach { item ->
                val id = invDao.insertInventory(item).toInt()
                invMap[item.nama] = id
            }

            // 3. Master Product & Variants
            val prodId = prodDao.insertProduct(ProductEntity(nama = "Signature Creamy Premium Fruit Salad", isAktif = true)).toInt()
            prodDao.insertVariant(ProductVariantEntity(productId = prodId, ukuran = "300ml", hargaOffline = 20000.0, volumeMl = 300))
            prodDao.insertVariant(ProductVariantEntity(productId = prodId, ukuran = "500ml", hargaOffline = 40000.0, volumeMl = 500))

            // 4. Recipes (300ml & 500ml)
            // 300ml recipe
            recipeDao.insertRecipe(RecipeItemEntity(variantUkuran = "300ml", inventoryItemId = invMap["Melon"] ?: 1, inventoryItemNama = "Melon", jumlah = 0.04, satuan = "kg"))
            recipeDao.insertRecipe(RecipeItemEntity(variantUkuran = "300ml", inventoryItemId = invMap["Apel"] ?: 2, inventoryItemNama = "Apel", jumlah = 0.03, satuan = "kg"))
            recipeDao.insertRecipe(RecipeItemEntity(variantUkuran = "300ml", inventoryItemId = invMap["Pir"] ?: 3, inventoryItemNama = "Pir", jumlah = 0.03, satuan = "kg"))
            recipeDao.insertRecipe(RecipeItemEntity(variantUkuran = "300ml", inventoryItemId = invMap["Anggur"] ?: 4, inventoryItemNama = "Anggur", jumlah = 0.02, satuan = "kg"))
            recipeDao.insertRecipe(RecipeItemEntity(variantUkuran = "300ml", inventoryItemId = invMap["Kiwi"] ?: 5, inventoryItemNama = "Kiwi", jumlah = 0.015, satuan = "kg"))
            recipeDao.insertRecipe(RecipeItemEntity(variantUkuran = "300ml", inventoryItemId = invMap["Sunkist"] ?: 6, inventoryItemNama = "Sunkist", jumlah = 0.015, satuan = "kg"))
            recipeDao.insertRecipe(RecipeItemEntity(variantUkuran = "300ml", inventoryItemId = invMap["Kelengkeng"] ?: 7, inventoryItemNama = "Kelengkeng", jumlah = 0.015, satuan = "kg"))
            recipeDao.insertRecipe(RecipeItemEntity(variantUkuran = "300ml", inventoryItemId = invMap["Jelly"] ?: 8, inventoryItemNama = "Jelly", jumlah = 0.02, satuan = "kg"))
            recipeDao.insertRecipe(RecipeItemEntity(variantUkuran = "300ml", inventoryItemId = invMap["Nata de Coco"] ?: 9, inventoryItemNama = "Nata de Coco", jumlah = 0.02, satuan = "kg"))
            recipeDao.insertRecipe(RecipeItemEntity(variantUkuran = "300ml", inventoryItemId = invMap["Premium Mayonnaise"] ?: 10, inventoryItemNama = "Premium Mayonnaise", jumlah = 0.03, satuan = "kg"))
            recipeDao.insertRecipe(RecipeItemEntity(variantUkuran = "300ml", inventoryItemId = invMap["Biokul Yogurt"] ?: 11, inventoryItemNama = "Biokul Yogurt", jumlah = 0.02, satuan = "liter"))
            recipeDao.insertRecipe(RecipeItemEntity(variantUkuran = "300ml", inventoryItemId = invMap["Carnation"] ?: 12, inventoryItemNama = "Carnation", jumlah = 0.02, satuan = "kg"))
            recipeDao.insertRecipe(RecipeItemEntity(variantUkuran = "300ml", inventoryItemId = invMap["Keju"] ?: 13, inventoryItemNama = "Keju", jumlah = 0.015, satuan = "kg"))
            recipeDao.insertRecipe(RecipeItemEntity(variantUkuran = "300ml", inventoryItemId = invMap["Cup 300ml"] ?: 14, inventoryItemNama = "Cup 300ml", jumlah = 1.0, satuan = "pcs"))
            recipeDao.insertRecipe(RecipeItemEntity(variantUkuran = "300ml", inventoryItemId = invMap["Sticker"] ?: 16, inventoryItemNama = "Sticker", jumlah = 1.0, satuan = "pcs"))
            recipeDao.insertRecipe(RecipeItemEntity(variantUkuran = "300ml", inventoryItemId = invMap["Sendok"] ?: 17, inventoryItemNama = "Sendok", jumlah = 1.0, satuan = "pcs"))
            recipeDao.insertRecipe(RecipeItemEntity(variantUkuran = "300ml", inventoryItemId = invMap["Tissue"] ?: 18, inventoryItemNama = "Tissue", jumlah = 1.0, satuan = "pcs"))

            // 500ml recipe
            recipeDao.insertRecipe(RecipeItemEntity(variantUkuran = "500ml", inventoryItemId = invMap["Melon"] ?: 1, inventoryItemNama = "Melon", jumlah = 0.07, satuan = "kg"))
            recipeDao.insertRecipe(RecipeItemEntity(variantUkuran = "500ml", inventoryItemId = invMap["Apel"] ?: 2, inventoryItemNama = "Apel", jumlah = 0.05, satuan = "kg"))
            recipeDao.insertRecipe(RecipeItemEntity(variantUkuran = "500ml", inventoryItemId = invMap["Pir"] ?: 3, inventoryItemNama = "Pir", jumlah = 0.05, satuan = "kg"))
            recipeDao.insertRecipe(RecipeItemEntity(variantUkuran = "500ml", inventoryItemId = invMap["Anggur"] ?: 4, inventoryItemNama = "Anggur", jumlah = 0.035, satuan = "kg"))
            recipeDao.insertRecipe(RecipeItemEntity(variantUkuran = "500ml", inventoryItemId = invMap["Kiwi"] ?: 5, inventoryItemNama = "Kiwi", jumlah = 0.025, satuan = "kg"))
            recipeDao.insertRecipe(RecipeItemEntity(variantUkuran = "500ml", inventoryItemId = invMap["Sunkist"] ?: 6, inventoryItemNama = "Sunkist", jumlah = 0.025, satuan = "kg"))
            recipeDao.insertRecipe(RecipeItemEntity(variantUkuran = "500ml", inventoryItemId = invMap["Kelengkeng"] ?: 7, inventoryItemNama = "Kelengkeng", jumlah = 0.025, satuan = "kg"))
            recipeDao.insertRecipe(RecipeItemEntity(variantUkuran = "500ml", inventoryItemId = invMap["Jelly"] ?: 8, inventoryItemNama = "Jelly", jumlah = 0.035, satuan = "kg"))
            recipeDao.insertRecipe(RecipeItemEntity(variantUkuran = "500ml", inventoryItemId = invMap["Nata de Coco"] ?: 9, inventoryItemNama = "Nata de Coco", jumlah = 0.035, satuan = "kg"))
            recipeDao.insertRecipe(RecipeItemEntity(variantUkuran = "500ml", inventoryItemId = invMap["Premium Mayonnaise"] ?: 10, inventoryItemNama = "Premium Mayonnaise", jumlah = 0.05, satuan = "kg"))
            recipeDao.insertRecipe(RecipeItemEntity(variantUkuran = "500ml", inventoryItemId = invMap["Biokul Yogurt"] ?: 11, inventoryItemNama = "Biokul Yogurt", jumlah = 0.035, satuan = "liter"))
            recipeDao.insertRecipe(RecipeItemEntity(variantUkuran = "500ml", inventoryItemId = invMap["Carnation"] ?: 12, inventoryItemNama = "Carnation", jumlah = 0.035, satuan = "kg"))
            recipeDao.insertRecipe(RecipeItemEntity(variantUkuran = "500ml", inventoryItemId = invMap["Keju"] ?: 13, inventoryItemNama = "Keju", jumlah = 0.03, satuan = "kg"))
            recipeDao.insertRecipe(RecipeItemEntity(variantUkuran = "500ml", inventoryItemId = invMap["Cup 500ml"] ?: 15, inventoryItemNama = "Cup 500ml", jumlah = 1.0, satuan = "pcs"))
            recipeDao.insertRecipe(RecipeItemEntity(variantUkuran = "500ml", inventoryItemId = invMap["Sticker"] ?: 16, inventoryItemNama = "Sticker", jumlah = 1.0, satuan = "pcs"))
            recipeDao.insertRecipe(RecipeItemEntity(variantUkuran = "500ml", inventoryItemId = invMap["Sendok"] ?: 17, inventoryItemNama = "Sendok", jumlah = 1.0, satuan = "pcs"))
            recipeDao.insertRecipe(RecipeItemEntity(variantUkuran = "500ml", inventoryItemId = invMap["Tissue"] ?: 18, inventoryItemNama = "Tissue", jumlah = 1.0, satuan = "pcs"))

            // 5. Initial Production Batches
            batchDao.insertBatch(
                ProductionBatchEntity(
                    nomorBatch = "BATCH-20260726-01",
                    tanggal = todayStr,
                    timestamp = System.currentTimeMillis() - 86400000,
                    qty300ml = 20,
                    qty500ml = 15,
                    totalBiayaBuah = 112000.0,
                    totalBiayaDressing = 68000.0,
                    totalBiayaKeju = 57750.0,
                    totalBiayaPackaging = 32500.0,
                    totalBiayaSticker = 7000.0,
                    totalBiayaProduksi = 277250.0,
                    hppPerBatch = 277250.0,
                    hpp300ml = 6150.0,
                    hpp500ml = 10280.0,
                    biayaPerMl = 20.5
                )
            )

            // 6. Initial Sales Data
            val initialSales = listOf(
                SalesTransactionEntity(tanggal = todayStr, timestamp = System.currentTimeMillis() - 3600000 * 2, produkNama = "Signature Creamy Premium Fruit Salad", ukuran = "300ml", jumlah = 3, hargaUnit = 20000.0, totalBayar = 60000.0, metodePembayaran = "QRIS", channel = "Offline", customer = "Budi"),
                SalesTransactionEntity(tanggal = todayStr, timestamp = System.currentTimeMillis() - 3600000 * 4, produkNama = "Signature Creamy Premium Fruit Salad", ukuran = "500ml", jumlah = 2, hargaUnit = 40000.0, totalBayar = 80000.0, metodePembayaran = "Tunai", channel = "Offline", customer = "Ani"),
                SalesTransactionEntity(tanggal = todayStr, timestamp = System.currentTimeMillis() - 3600000 * 5, produkNama = "Signature Creamy Premium Fruit Salad", ukuran = "500ml", jumlah = 1, hargaUnit = 67000.0, totalBayar = 67000.0, metodePembayaran = "E-Wallet", channel = "GrabFood", customer = "Grab Driver #441"),
                SalesTransactionEntity(tanggal = todayStr, timestamp = System.currentTimeMillis() - 3600000 * 6, produkNama = "Signature Creamy Premium Fruit Salad", ukuran = "300ml", jumlah = 2, hargaUnit = 33500.0, totalBayar = 67000.0, metodePembayaran = "E-Wallet", channel = "GoFood", customer = "GoFood User"),
                SalesTransactionEntity(tanggal = todayStr, timestamp = System.currentTimeMillis() - 86400000 * 1, produkNama = "Signature Creamy Premium Fruit Salad", ukuran = "500ml", jumlah = 4, hargaUnit = 40000.0, totalBayar = 160000.0, metodePembayaran = "Transfer", channel = "Offline", customer = "Siti Office"),
                SalesTransactionEntity(tanggal = todayStr, timestamp = System.currentTimeMillis() - 86400000 * 1, produkNama = "Signature Creamy Premium Fruit Salad", ukuran = "300ml", jumlah = 5, hargaUnit = 20000.0, totalBayar = 100000.0, metodePembayaran = "QRIS", channel = "Offline", customer = "Walk-in")
            )
            initialSales.forEach { salesDao.insertSale(it) }
        }
    }
}
