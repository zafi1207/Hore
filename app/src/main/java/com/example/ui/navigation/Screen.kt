package com.example.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.ui.graphics.vector.ImageVector

sealed class Screen(
    val route: String,
    val title: String,
    val icon: ImageVector,
    val selectedIcon: ImageVector
) {
    object Dashboard : Screen("dashboard", "HORE - Dashboard", Icons.Outlined.Dashboard, Icons.Filled.Dashboard)
    object Inventory : Screen("inventory", "Inventory", Icons.Outlined.Inventory2, Icons.Filled.Inventory2)
    object Products : Screen("products", "Produk & Resep", Icons.Outlined.MenuBook, Icons.Filled.MenuBook)
    object Production : Screen("production", "Produksi", Icons.Outlined.PrecisionManufacturing, Icons.Filled.PrecisionManufacturing)
    object Packaging : Screen("packaging", "Packaging", Icons.Outlined.TakeoutDining, Icons.Filled.TakeoutDining)
    object Sales : Screen("sales", "Penjualan", Icons.Outlined.PointOfSale, Icons.Filled.PointOfSale)
    object Marketplace : Screen("marketplace", "Marketplace", Icons.Outlined.Storefront, Icons.Filled.Storefront)
    object FinancialAnalysis : Screen("financial_analysis", "Analisis Keuangan", Icons.Outlined.Analytics, Icons.Filled.Analytics)
    object AiAssistant : Screen("ai_assistant", "AI Assistant", Icons.Outlined.Psychology, Icons.Filled.Psychology)
    object Settings : Screen("settings", "Pengaturan", Icons.Outlined.Settings, Icons.Filled.Settings)

    companion object {
        val bottomNavItems by lazy {
            listOf(
                Dashboard,
                Inventory,
                Sales,
                Marketplace,
                FinancialAnalysis
            )
        }

        val drawerItems by lazy {
            listOf(
                Dashboard,
                Inventory,
                Products,
                Production,
                Packaging,
                Sales,
                Marketplace,
                FinancialAnalysis,
                Settings
            )
        }
    }
}
