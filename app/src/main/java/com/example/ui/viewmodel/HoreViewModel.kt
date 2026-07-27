package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ai.AiBusinessAssistant
import com.example.data.db.*
import com.example.data.repository.CalculatedHpp
import com.example.data.repository.HoreRepository
import com.example.util.Formatters
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.*

class HoreViewModel(application: Application) : AndroidViewModel(application) {

    private val db = HoreDatabase.getDatabase(application, viewModelScope)
    private val repository = HoreRepository(
        inventoryDao = db.inventoryDao(),
        productDao = db.productDao(),
        recipeDao = db.recipeDao(),
        batchDao = db.productionBatchDao(),
        salesDao = db.salesDao(),
        settingsDao = db.appSettingsDao()
    )

    private val aiAssistant = AiBusinessAssistant()

    val inventoryList: StateFlow<List<InventoryEntity>> = repository.allInventory
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val recipeList: StateFlow<List<RecipeItemEntity>> = repository.allRecipes
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val variantList: StateFlow<List<ProductVariantEntity>> = repository.allVariants
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val salesList: StateFlow<List<SalesTransactionEntity>> = repository.allSales
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val batchesList: StateFlow<List<ProductionBatchEntity>> = repository.allBatches
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val settingsList: StateFlow<List<AppSettingsEntity>> = repository.allSettings
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val settingsMap: StateFlow<Map<String, String>> = repository.allSettings
        .map { list -> list.associate { it.key to it.value } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyMap())

    val hpp300: StateFlow<CalculatedHpp> = repository.getCalculatedHppFlow("300ml")
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            CalculatedHpp("300ml", 20000.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, emptyList())
        )

    val hpp500: StateFlow<CalculatedHpp> = repository.getCalculatedHppFlow("500ml")
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            CalculatedHpp("500ml", 40000.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, emptyList())
        )

    private val _aiInsight = MutableStateFlow<String>("")
    val aiInsight: StateFlow<String> = _aiInsight.asStateFlow()

    private val _isAiLoading = MutableStateFlow(false)
    val isAiLoading: StateFlow<Boolean> = _isAiLoading.asStateFlow()

    val activeRole: StateFlow<String> = settingsMap
        .map { it["active_role"] ?: "Owner" }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "Owner")

    init {
        // Trigger initial AI insight loading
        viewModelScope.launch {
            runAiAnalysis()
        }
    }

    // Role Switching
    fun setRole(role: String) {
        viewModelScope.launch {
            repository.setSetting("active_role", role)
        }
    }

    // Inventory Actions
    fun saveInventoryItem(
        id: Int = 0,
        nama: String,
        kategori: String,
        supplier: String,
        hargaBeli: Double,
        satuan: String,
        jumlahDibeli: Double,
        sisaStok: Double,
        minStock: Double,
        tglExpired: String,
        catatan: String
    ) {
        viewModelScope.launch(Dispatchers.IO) {
            val entity = InventoryEntity(
                id = id,
                nama = nama,
                kategori = kategori,
                supplier = supplier,
                tglPembelian = Formatters.getTodayString(),
                hargaBeli = hargaBeli,
                satuan = satuan,
                jumlahDibeli = jumlahDibeli,
                jumlahTerpakai = (jumlahDibeli - sisaStok).coerceAtLeast(0.0),
                sisaStok = sisaStok,
                minStock = minStock,
                tglExpired = tglExpired,
                catatan = catatan
            )
            if (id == 0) {
                repository.insertInventory(entity)
            } else {
                repository.updateInventory(entity)
            }
        }
    }

    fun deleteInventoryItem(item: InventoryEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.deleteInventory(item)
        }
    }

    // Production Actions
    fun processBatchProduction(qty300: Int, qty500: Int, onComplete: (Boolean, String) -> Unit) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val batchNo = "BATCH-${SimpleDateFormat("yyyyMMdd-HHmm", Locale.getDefault()).format(Date())}"
                val todayStr = Formatters.getTodayString()
                repository.processProductionBatch(
                    nomorBatch = batchNo,
                    tanggal = todayStr,
                    qty300ml = qty300,
                    qty500ml = qty500
                )
                withContext(Dispatchers.Main) {
                    onComplete(true, "Produksi batch $batchNo berhasil disimpan & stok terpotong otomatis!")
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    onComplete(false, "Gagal memproses produksi: ${e.message}")
                }
            }
        }
    }

    // Sales Actions
    fun addSaleTransaction(
        ukuran: String,
        jumlah: Int,
        hargaUnit: Double,
        diskon: Double,
        voucher: Double,
        metodePembayaran: String,
        channel: String,
        customer: String,
        catatan: String,
        onComplete: () -> Unit
    ) {
        viewModelScope.launch(Dispatchers.IO) {
            val totalBeforeDiscount = (hargaUnit * jumlah) - diskon - voucher
            val totalBayar = totalBeforeDiscount.coerceAtLeast(0.0)

            val sale = SalesTransactionEntity(
                tanggal = Formatters.getTodayString(),
                timestamp = System.currentTimeMillis(),
                produkNama = "Signature Creamy Premium Fruit Salad",
                ukuran = ukuran,
                jumlah = jumlah,
                hargaUnit = hargaUnit,
                diskon = diskon,
                voucher = voucher,
                totalBayar = totalBayar,
                metodePembayaran = metodePembayaran,
                channel = channel,
                customer = customer.ifBlank { "-" },
                catatan = catatan
            )

            repository.insertSale(sale)

            // Auto deduct inventory stock for direct POS sales if needed
            withContext(Dispatchers.Main) {
                onComplete()
            }
        }
    }

    // Settings Update
    fun updateSetting(key: String, value: String) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.setSetting(key, value)
        }
    }

    fun calculateMarketplacePrice(hargaOffline: Double, pctDivider: Double): Double {
        return repository.calculateMarketplacePrice(hargaOffline, pctDivider)
    }

    // AI Analysis Trigger
    fun runAiAnalysis() {
        viewModelScope.launch(Dispatchers.IO) {
            _isAiLoading.value = true
            val todayStr = Formatters.getTodayString()
            val sales = salesList.value
            val todaySales = sales.filter { it.tanggal == todayStr }

            val todaySalesTotal = todaySales.sumOf { it.totalBayar }
            val todaySalesCount = todaySales.sumOf { it.jumlah }

            // Estimate profit using current HPP
            val h300 = hpp300.value
            val h500 = hpp500.value

            val todayCost = todaySales.sumOf { sale ->
                val hpp = if (sale.ukuran == "300ml") h300.totalHpp else h500.totalHpp
                hpp * sale.jumlah
            }
            val todayProfit = (todaySalesTotal - todayCost).coerceAtLeast(0.0)

            val monthSalesTotal = sales.sumOf { it.totalBayar }
            val monthCost = sales.sumOf { sale ->
                val hpp = if (sale.ukuran == "300ml") h300.totalHpp else h500.totalHpp
                hpp * sale.jumlah
            }
            val monthProfit = (monthSalesTotal - monthCost).coerceAtLeast(0.0)

            val insight = aiAssistant.analyzeBusiness(
                todaySalesTotal = todaySalesTotal,
                todayProfit = todayProfit,
                monthSalesTotal = monthSalesTotal,
                monthProfit = monthProfit,
                inventoryList = inventoryList.value,
                hpp300 = h300,
                hpp500 = h500,
                todaySalesCount = todaySalesCount
            )

            _aiInsight.value = insight
            _isAiLoading.value = false
        }
    }
}
