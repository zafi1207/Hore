package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.ui.navigation.Screen
import com.example.ui.screens.*
import com.example.ui.theme.HoreTheme
import com.example.ui.theme.SagePrimary
import com.example.ui.viewmodel.HoreViewModel
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    private val viewModel: HoreViewModel by viewModels()

    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            HoreTheme {
                val navController = rememberNavController()
                val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
                val scope = rememberCoroutineScope()

                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val currentRoute = navBackStackEntry?.destination?.route ?: Screen.Dashboard.route
                val activeRole by viewModel.activeRole.collectAsState()

                ModalNavigationDrawer(
                    drawerState = drawerState,
                    drawerContent = {
                        ModalDrawerSheet {
                            Spacer(modifier = Modifier.height(16.dp))
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(
                                    text = "HORE Fruit Salad",
                                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                    color = SagePrimary
                                )
                                Text(
                                    text = "Mode Role: $activeRole",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.outline
                                )
                            }
                            HorizontalDivider()
                            Spacer(modifier = Modifier.height(8.dp))

                            Screen.drawerItems.forEach { screen ->
                                NavigationDrawerItem(
                                    label = { Text(screen.title) },
                                    icon = {
                                        Icon(
                                            imageVector = if (currentRoute == screen.route) screen.selectedIcon else screen.icon,
                                            contentDescription = screen.title
                                        )
                                    },
                                    selected = currentRoute == screen.route,
                                    onClick = {
                                        scope.launch { drawerState.close() }
                                        if (currentRoute != screen.route) {
                                            navController.navigate(screen.route) {
                                                popUpTo(Screen.Dashboard.route)
                                                launchSingleTop = true
                                            }
                                        }
                                    },
                                    modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
                                )
                            }
                        }
                    }
                ) {
                    Scaffold(
                        topBar = {
                            val allScreens = listOf(
                                Screen.Dashboard, Screen.Inventory, Screen.Products,
                                Screen.Production, Screen.Packaging, Screen.Sales,
                                Screen.Marketplace, Screen.FinancialAnalysis,
                                Screen.AiAssistant, Screen.Settings
                            )
                            CenterAlignedTopAppBar(
                                title = {
                                    Text(
                                        text = allScreens.find { it.route == currentRoute }?.title ?: "HORE",
                                        fontWeight = FontWeight.Bold
                                    )
                                },
                                navigationIcon = {
                                    IconButton(onClick = { scope.launch { drawerState.open() } }) {
                                        Icon(Icons.Default.Menu, contentDescription = "Menu Drawer")
                                    }
                                }
                            )
                        },
                        bottomBar = {
                            NavigationBar {
                                Screen.bottomNavItems.forEach { screen ->
                                    val selected = currentRoute == screen.route
                                    NavigationBarItem(
                                        selected = selected,
                                        onClick = {
                                            if (currentRoute != screen.route) {
                                                navController.navigate(screen.route) {
                                                    popUpTo(Screen.Dashboard.route)
                                                    launchSingleTop = true
                                                }
                                            }
                                        },
                                        icon = {
                                            Icon(
                                                imageVector = if (selected) screen.selectedIcon else screen.icon,
                                                contentDescription = screen.title
                                            )
                                        }
                                    )
                                }
                            }
                        }
                    ) { innerPadding ->
                        NavHost(
                            navController = navController,
                            startDestination = Screen.Dashboard.route,
                            modifier = Modifier.padding(innerPadding)
                        ) {
                            composable(Screen.Dashboard.route) {
                                DashboardScreen(
                                    viewModel = viewModel,
                                    onNavigateToProduction = { navController.navigate(Screen.Production.route) },
                                    onNavigateToSales = { navController.navigate(Screen.Sales.route) },
                                    onNavigateToInventory = { navController.navigate(Screen.Inventory.route) },
                                    onNavigateToAi = { navController.navigate(Screen.AiAssistant.route) }
                                )
                            }
                            composable(Screen.Inventory.route) {
                                InventoryScreen(viewModel = viewModel)
                            }
                            composable(Screen.Products.route) {
                                ProductsScreen(viewModel = viewModel)
                            }
                            composable(Screen.Production.route) {
                                ProductionScreen(viewModel = viewModel)
                            }
                            composable(Screen.Packaging.route) {
                                PackagingScreen(viewModel = viewModel)
                            }
                            composable(Screen.Sales.route) {
                                SalesScreen(viewModel = viewModel)
                            }
                            composable(Screen.Marketplace.route) {
                                MarketplaceScreen(viewModel = viewModel)
                            }
                            composable(Screen.FinancialAnalysis.route) {
                                FinancialAnalysisScreen(viewModel = viewModel)
                            }
                            composable(Screen.AiAssistant.route) {
                                AiAssistantScreen(viewModel = viewModel)
                            }
                            composable(Screen.Settings.route) {
                                SettingsScreen(viewModel = viewModel)
                            }
                        }
                    }
                }
            }
        }
    }
}
