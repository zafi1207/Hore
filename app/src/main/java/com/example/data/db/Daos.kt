package com.example.data.db

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface InventoryDao {
    @Query("SELECT * FROM inventory_items ORDER BY nama ASC")
    fun getAllInventory(): Flow<List<InventoryEntity>>

    @Query("SELECT * FROM inventory_items WHERE id = :id")
    suspend fun getInventoryById(id: Int): InventoryEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertInventory(item: InventoryEntity): Long

    @Update
    suspend fun updateInventory(item: InventoryEntity)

    @Delete
    suspend fun deleteInventory(item: InventoryEntity)

    @Query("SELECT COUNT(*) FROM inventory_items")
    suspend fun count(): Int
}

@Dao
interface ProductDao {
    @Query("SELECT * FROM products ORDER BY id ASC")
    fun getAllProducts(): Flow<List<ProductEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProduct(product: ProductEntity): Long

    @Query("SELECT * FROM product_variants ORDER BY id ASC")
    fun getAllVariants(): Flow<List<ProductVariantEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertVariant(variant: ProductVariantEntity)

    @Update
    suspend fun updateVariant(variant: ProductVariantEntity)

    @Query("SELECT COUNT(*) FROM products")
    suspend fun count(): Int
}

@Dao
interface RecipeDao {
    @Query("SELECT * FROM recipe_items WHERE variantUkuran = :ukuran")
    fun getRecipesByUkuran(ukuran: String): Flow<List<RecipeItemEntity>>

    @Query("SELECT * FROM recipe_items")
    fun getAllRecipes(): Flow<List<RecipeItemEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRecipe(item: RecipeItemEntity)

    @Query("DELETE FROM recipe_items WHERE id = :id")
    suspend fun deleteRecipe(id: Int)

    @Query("SELECT COUNT(*) FROM recipe_items")
    suspend fun count(): Int
}

@Dao
interface ProductionBatchDao {
    @Query("SELECT * FROM production_batches ORDER BY timestamp DESC")
    fun getAllBatches(): Flow<List<ProductionBatchEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBatch(batch: ProductionBatchEntity): Long

    @Query("SELECT COUNT(*) FROM production_batches")
    suspend fun count(): Int
}

@Dao
interface SalesDao {
    @Query("SELECT * FROM sales_transactions ORDER BY timestamp DESC")
    fun getAllSales(): Flow<List<SalesTransactionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSale(sale: SalesTransactionEntity): Long

    @Query("DELETE FROM sales_transactions WHERE id = :id")
    suspend fun deleteSale(id: Int)

    @Query("SELECT COUNT(*) FROM sales_transactions")
    suspend fun count(): Int
}

@Dao
interface AppSettingsDao {
    @Query("SELECT * FROM app_settings")
    fun getAllSettings(): Flow<List<AppSettingsEntity>>

    @Query("SELECT value FROM app_settings WHERE key = :key")
    suspend fun getValue(key: String): String?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun setSetting(setting: AppSettingsEntity)
}
