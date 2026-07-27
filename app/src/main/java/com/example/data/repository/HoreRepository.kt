package com.example.data.repository

import com.example.data.db.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlin.math.ceil

data class CalculatedHpp(
    val variantUkuran: String, // 300ml or 500ml
    val hargaOffline: Double,
    val biayaBuah: Double,
    val biayaDressing: Double,
    val biayaKeju: Double,
    val biayaPackaging: Double,
    val biayaSticker: Double,
    val totalHpp: Double,
    val marginRp: Double,
    val marginPct: Double,
    val foodCostPct: Double,
    val details: List<IngredientCostDetail>
)

data class IngredientCostDetail(
    val nama: String,
    val kategori: String,
    val jumlah: Double,
    val satuan: String,
    val hargaBeliPerSatuan: Double,
    val totalCost: Double
)

data class MarketplacePrice(
    val platform: String,
    val pctDivider: Double,
    val calculatedPrice: Double,
    val platformFeePct: Double
)

class HoreRepository(
    private val inventoryDao: InventoryDao,
    private val productDao: ProductDao,
    private val recipeDao: RecipeDao,
    private val batchDao: ProductionBatchDao,
    private val salesDao: SalesDao,
    private val settingsDao: AppSettingsDao
) {
    val allInventory: Flow<List<InventoryEntity>> = inventoryDao.getAllInventory()
    val allProducts: Flow<List<ProductEntity>> = productDao.getAllProducts()
    val allVariants: Flow<List<ProductVariantEntity>> = productDao.getAllVariants()
    val allRecipes: Flow<List<RecipeItemEntity>> = recipeDao.getAllRecipes()
    val allBatches: Flow<List<ProductionBatchEntity>> = batchDao.getAllBatches()
    val allSales: Flow<List<SalesTransactionEntity>> = salesDao.getAllSales()
    val allSettings: Flow<List<AppSettingsEntity>> = settingsDao.getAllSettings()

    // Real-time HPP calculation combining Inventory and Recipe items
    fun getCalculatedHppFlow(ukuran: String): Flow<CalculatedHpp> {
        return combine(allInventory, allRecipes, allVariants) { inventoryList, recipeList, variantList ->
            calculateHppForUkuran(ukuran, inventoryList, recipeList, variantList)
        }
    }

    fun calculateHppForUkuran(
        ukuran: String,
        inventoryList: List<InventoryEntity>,
        recipeList: List<RecipeItemEntity>,
        variantList: List<ProductVariantEntity>
    ): CalculatedHpp {
        val filteredRecipes = recipeList.filter { it.variantUkuran == ukuran }
        val invMap = inventoryList.associateBy { it.id }
        val variant = variantList.firstOrNull { it.ukuran == ukuran }
        val hargaOffline = variant?.hargaOffline ?: if (ukuran == "300ml") 20000.0 else 40000.0

        var biayaBuah = 0.0
        var biayaDressing = 0.0
        var biayaKeju = 0.0
        var biayaPackaging = 0.0
        var biayaSticker = 0.0

        val details = mutableListOf<IngredientCostDetail>()

        filteredRecipes.forEach { recipe ->
            val inv = invMap[recipe.inventoryItemId]
            val hargaBeli = inv?.hargaBeli ?: 0.0
            val cost = recipe.jumlah * hargaBeli

            val category = inv?.kategori ?: "Bahan Pendukung"
            val name = inv?.nama ?: recipe.inventoryItemNama

            when {
                name.equals("Keju", ignoreCase = true) -> biayaKeju += cost
                category.equals("Buah", ignoreCase = true) -> biayaBuah += cost
                category.equals("Bahan Dressing", ignoreCase = true) -> biayaDressing += cost
                name.equals("Sticker", ignoreCase = true) -> biayaSticker += cost
                category.equals("Packaging", ignoreCase = true) -> biayaPackaging += cost
                else -> biayaDressing += cost
            }

            details.add(
                IngredientCostDetail(
                    nama = name,
                    kategori = category,
                    jumlah = recipe.jumlah,
                    satuan = recipe.satuan,
                    hargaBeliPerSatuan = hargaBeli,
                    totalCost = cost
                )
            )
        }

        val totalHpp = biayaBuah + biayaDressing + biayaKeju + biayaPackaging + biayaSticker
        val marginRp = hargaOffline - totalHpp
        val marginPct = if (hargaOffline > 0) (marginRp / hargaOffline) * 100.0 else 0.0
        val foodCostPct = if (hargaOffline > 0) (totalHpp / hargaOffline) * 100.0 else 0.0

        return CalculatedHpp(
            variantUkuran = ukuran,
            hargaOffline = hargaOffline,
            biayaBuah = biayaBuah,
            biayaDressing = biayaDressing,
            biayaKeju = biayaKeju,
            biayaPackaging = biayaPackaging,
            biayaSticker = biayaSticker,
            totalHpp = totalHpp,
            marginRp = marginRp,
            marginPct = marginPct,
            foodCostPct = foodCostPct,
            details = details
        )
    }

    // Helper to calculate Marketplace price rounded up to nearest Rp500
    fun calculateMarketplacePrice(hargaOffline: Double, pctDivider: Double): Double {
        if (pctDivider <= 0) return hargaOffline
        val raw = hargaOffline / pctDivider
        return ceil(raw / 500.0) * 500.0
    }

    // Process production batch and deduct stock from inventory
    suspend fun processProductionBatch(
        nomorBatch: String,
        tanggal: String,
        qty300ml: Int,
        qty500ml: Int
    ): ProductionBatchEntity {
        val inventoryList = allInventory.first()
        val recipeList = allRecipes.first()
        val variantList = allVariants.first()

        val hpp300 = calculateHppForUkuran("300ml", inventoryList, recipeList, variantList)
        val hpp500 = calculateHppForUkuran("500ml", inventoryList, recipeList, variantList)

        val totalBuah = (hpp300.biayaBuah * qty300ml) + (hpp500.biayaBuah * qty500ml)
        val totalDressing = (hpp300.biayaDressing * qty300ml) + (hpp500.biayaDressing * qty500ml)
        val totalKeju = (hpp300.biayaKeju * qty300ml) + (hpp500.biayaKeju * qty500ml)
        val totalPackaging = (hpp300.biayaPackaging * qty300ml) + (hpp500.biayaPackaging * qty500ml)
        val totalSticker = (hpp300.biayaSticker * qty300ml) + (hpp500.biayaSticker * qty500ml)

        val totalBiayaProduksi = totalBuah + totalDressing + totalKeju + totalPackaging + totalSticker
        val totalVolumeMl = (300 * qty300ml) + (500 * qty500ml)
        val biayaPerMl = if (totalVolumeMl > 0) totalBiayaProduksi / totalVolumeMl else 0.0

        val batch = ProductionBatchEntity(
            nomorBatch = nomorBatch,
            tanggal = tanggal,
            timestamp = System.currentTimeMillis(),
            qty300ml = qty300ml,
            qty500ml = qty500ml,
            totalBiayaBuah = totalBuah,
            totalBiayaDressing = totalDressing,
            totalBiayaKeju = totalKeju,
            totalBiayaPackaging = totalPackaging,
            totalBiayaSticker = totalSticker,
            totalBiayaProduksi = totalBiayaProduksi,
            hppPerBatch = totalBiayaProduksi,
            hpp300ml = hpp300.totalHpp,
            hpp500ml = hpp500.totalHpp,
            biayaPerMl = biayaPerMl
        )

        batchDao.insertBatch(batch)

        // Deduct Inventory Stock according to recipe usage
        val invMap = inventoryList.associateBy { it.id }.toMutableMap()

        // Deduct 300ml recipes
        val recipe300 = recipeList.filter { it.variantUkuran == "300ml" }
        recipe300.forEach { recipe ->
            invMap[recipe.inventoryItemId]?.let { inv ->
                val used = recipe.jumlah * qty300ml
                val newSisa = (inv.sisaStok - used).coerceAtLeast(0.0)
                val newTerpakai = inv.jumlahTerpakai + used
                invMap[recipe.inventoryItemId] = inv.copy(sisaStok = newSisa, jumlahTerpakai = newTerpakai)
            }
        }

        // Deduct 500ml recipes
        val recipe500 = recipeList.filter { it.variantUkuran == "500ml" }
        recipe500.forEach { recipe ->
            invMap[recipe.inventoryItemId]?.let { inv ->
                val used = recipe.jumlah * qty500ml
                val newSisa = (inv.sisaStok - used).coerceAtLeast(0.0)
                val newTerpakai = inv.jumlahTerpakai + used
                invMap[recipe.inventoryItemId] = inv.copy(sisaStok = newSisa, jumlahTerpakai = newTerpakai)
            }
        }

        // Save updated inventory items
        invMap.values.forEach { updatedInv ->
            inventoryDao.updateInventory(updatedInv)
        }

        return batch
    }

    // Insert Inventory
    suspend fun insertInventory(item: InventoryEntity) = inventoryDao.insertInventory(item)
    suspend fun updateInventory(item: InventoryEntity) = inventoryDao.updateInventory(item)
    suspend fun deleteInventory(item: InventoryEntity) = inventoryDao.deleteInventory(item)

    // Insert Sales
    suspend fun insertSale(sale: SalesTransactionEntity) = salesDao.insertSale(sale)

    // Insert Recipe
    suspend fun insertRecipe(item: RecipeItemEntity) = recipeDao.insertRecipe(item)
    suspend fun deleteRecipe(id: Int) = recipeDao.deleteRecipe(id)

    // Settings
    suspend fun setSetting(key: String, value: String) = settingsDao.setSetting(AppSettingsEntity(key, value))
    suspend fun getSetting(key: String, default: String = ""): String = settingsDao.getValue(key) ?: default
}
