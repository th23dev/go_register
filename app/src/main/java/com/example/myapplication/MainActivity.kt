package com.example.myapplication

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.compose.navigation
import androidx.navigation.navArgument
import com.example.myapplication.ui.navigation.Screen
import com.example.myapplication.ui.screens.*
import com.example.myapplication.ui.theme.MyApplicationTheme
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.automirrored.filled.ArrowForwardIos
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.History
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.TextButton
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.myapplication.ui.viewmodel.AuthViewModel
import com.example.myapplication.ui.viewmodel.CategoryViewModel
import com.example.myapplication.ui.viewmodel.DashboardViewModel
import com.example.myapplication.ui.viewmodel.ProductViewModel
import com.example.myapplication.ui.viewmodel.SupplierViewModel
import com.example.myapplication.ui.viewmodel.ThemeViewModel
import dagger.hilt.android.AndroidEntryPoint
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.compose.runtime.collectAsState
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.LightMode

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Force Portuguese (Brazil) app-wide
        val locale = java.util.Locale("pt", "BR")
        java.util.Locale.setDefault(locale)
        val config = resources.configuration
        config.setLocale(locale)
        resources.updateConfiguration(config, resources.displayMetrics)

        enableEdgeToEdge()
        setContent {
            val themeViewModel: ThemeViewModel = hiltViewModel()
            val isDarkThemeSetting by themeViewModel.isDarkTheme.collectAsState()
            val darkTheme = isDarkThemeSetting ?: isSystemInDarkTheme()

            MyApplicationTheme(darkTheme = darkTheme) {
                val authViewModel: AuthViewModel = hiltViewModel()
                val currentUser by authViewModel.currentUser.collectAsState()

                if (currentUser == null) {
                    LoginScreen(
                        viewModel = authViewModel,
                        onLoginSuccess = { /* NavHost handles this via state */ }
                    )
                } else {
                    MainScreen(authViewModel, themeViewModel)
                }
            }
        }
    }
}

@Composable
fun MainScreen(authViewModel: AuthViewModel, themeViewModel: ThemeViewModel) {
    val navController = rememberNavController()
    val currentUser by authViewModel.currentUser.collectAsState()
    
    val items = mutableListOf(
        Screen.Dashboard,
        Screen.POS,
        Screen.CashControl
    )
    
    if (currentUser?.role == com.example.myapplication.data.model.UserRole.ADMIN) {
        items.add(Screen.Inventory)
        items.add(Screen.Settings)
    }

    Scaffold(
        bottomBar = {
            val navBackStackEntry by navController.currentBackStackEntryAsState()
            val currentDestination = navBackStackEntry?.destination
            
            // Only show bottom bar on main screens
            if (items.any { it.route == currentDestination?.route }) {
                NavigationBar {
                    items.forEach { screen ->
                        NavigationBarItem(
                            icon = {
                                val icon = when (screen) {
                                    Screen.Dashboard -> Icons.Filled.Home
                                    Screen.Inventory -> Icons.AutoMirrored.Filled.List
                                    Screen.POS -> Icons.Filled.ShoppingCart
                                    Screen.CashControl -> Icons.Filled.Star
                                    Screen.Settings -> Icons.Filled.Settings
                                    else -> Icons.Filled.Home
                                }
                                Icon(icon, contentDescription = null)
                            },
                            label = { Text(screen.title) },
                            selected = currentDestination?.hierarchy?.any { it.route == screen.route } == true,
                            onClick = {
                                navController.navigate(screen.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        )
                    }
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
                DashboardScreen(viewModel = hiltViewModel())
            }
            
            // Inventory Feature
            composable(Screen.Inventory.route) {
                val viewModel: ProductViewModel = hiltViewModel()
                InventoryScreen(
                    viewModel = viewModel,
                    onAddProduct = { navController.navigate(Screen.AddEditProduct.createRoute()) },
                    onEditProduct = { product -> navController.navigate(Screen.AddEditProduct.createRoute(product.id)) },
                    onManageCategories = { navController.navigate(Screen.CategoryManagement.route) },
                    onManageSuppliers = { navController.navigate(Screen.SupplierManagement.route) },
                    onViewHistory = { navController.navigate(Screen.StockHistory.route) }
                )
            }
            
            composable(Screen.CategoryManagement.route) {
                val viewModel: CategoryViewModel = hiltViewModel()
                CategoryScreen(viewModel = viewModel, onBack = { navController.popBackStack() })
            }
            
            composable(Screen.SupplierManagement.route) {
                val viewModel: SupplierViewModel = hiltViewModel()
                SupplierScreen(viewModel = viewModel, onBack = { navController.popBackStack() })
            }
            
            composable(
                route = Screen.AddEditProduct.route,
                arguments = listOf(navArgument("productId") { type = NavType.StringType; nullable = true })
            ) { backStackEntry ->
                val productId = backStackEntry.arguments?.getString("productId")?.toLongOrNull()
                AddEditProductScreen(
                    productViewModel = hiltViewModel(),
                    categoryViewModel = hiltViewModel(),
                    supplierViewModel = hiltViewModel(),
                    productId = productId,
                    onBack = { navController.popBackStack() }
                )
            }

            composable(Screen.POS.route) { 
                POSScreen(
                    saleViewModel = hiltViewModel(),
                    productViewModel = hiltViewModel(),
                    cashRegisterViewModel = hiltViewModel()
                )
            }
            
            composable(Screen.CashControl.route) { 
                CashControlScreen(viewModel = hiltViewModel())
            }
            
            composable(Screen.Settings.route) { 
                SettingsScreen(
                    onLogout = { authViewModel.logout() },
                    onNavigateToReports = { navController.navigate(Screen.Reports.route) },
                    onNavigateToCashHistory = { navController.navigate(Screen.CashHistory.route) },
                    themeViewModel = themeViewModel
                )
            }
            
            composable(Screen.Reports.route) {
                ReportsScreen(onBack = { navController.popBackStack() })
            }
            
            composable(Screen.StockHistory.route) {
                StockHistoryScreen(
                    viewModel = hiltViewModel(),
                    onBack = { navController.popBackStack() }
                )
            }

            composable(Screen.CashHistory.route) {
                CashHistoryScreen(
                    viewModel = hiltViewModel(),
                    onBack = { navController.popBackStack() }
                )
            }

        }
    }
}

@Composable
fun SettingsScreen(
    onLogout: () -> Unit, 
    onNavigateToReports: () -> Unit,
    onNavigateToCashHistory: () -> Unit,
    themeViewModel: ThemeViewModel
) {
    var showLogoutConfirm by remember { mutableStateOf(false) }
    val isDarkTheme by themeViewModel.isDarkTheme.collectAsState()

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("Configurações", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(24.dp))
        
        Text("Personalização", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
        Spacer(modifier = Modifier.height(8.dp))

        ElevatedCard(
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(16.dp).fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    if (isDarkTheme == true) Icons.Default.DarkMode else Icons.Default.LightMode, 
                    null, 
                    tint = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.width(16.dp))
                Column {
                    Text("Tema Escuro", fontWeight = FontWeight.Bold)
                    Text(
                        if (isDarkTheme == null) "Seguindo o sistema" else if (isDarkTheme == true) "Ativado" else "Desativado",
                        style = MaterialTheme.typography.bodySmall, 
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(modifier = Modifier.weight(1f))
                Switch(
                    checked = isDarkTheme ?: isSystemInDarkTheme(),
                    onCheckedChange = { themeViewModel.setTheme(it) }
                )
            }
            
            if (isDarkTheme != null) {
                TextButton(
                    onClick = { themeViewModel.setTheme(null) },
                    modifier = Modifier.padding(start = 16.dp, bottom = 8.dp)
                ) {
                    Text("Redefinir para padrão do sistema", style = MaterialTheme.typography.labelSmall)
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
        Text("Dados e Segurança", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
        Spacer(modifier = Modifier.height(8.dp))

        ElevatedCard(
            modifier = Modifier.fillMaxWidth(),
            onClick = onNavigateToReports
        ) {
            Row(
                modifier = Modifier.padding(16.dp).fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Default.Assessment, null, tint = MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.width(16.dp))
                Column {
                    Text("Relatórios e Exportação", fontWeight = FontWeight.Bold)
                    Text("PDF, Excel e Backup de dados", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Spacer(modifier = Modifier.weight(1f))
                Icon(Icons.AutoMirrored.Filled.ArrowForwardIos, null, modifier = Modifier.size(16.dp), tint = Color.LightGray)
            }
        }
        
        Spacer(modifier = Modifier.height(8.dp))

        ElevatedCard(
            modifier = Modifier.fillMaxWidth(),
            onClick = onNavigateToCashHistory
        ) {
            Row(
                modifier = Modifier.padding(16.dp).fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Default.History, null, tint = MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.width(16.dp))
                Column {
                    Text("Histórico de Caixa", fontWeight = FontWeight.Bold)
                    Text("Horários e saldos de fechamento", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Spacer(modifier = Modifier.weight(1f))
                Icon(Icons.AutoMirrored.Filled.ArrowForwardIos, null, modifier = Modifier.size(16.dp), tint = Color.LightGray)
            }
        }
        
        Spacer(modifier = Modifier.height(16.dp))
        
        OutlinedButton(
            onClick = { showLogoutConfirm = true },
            modifier = Modifier.fillMaxWidth().height(56.dp),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
            border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.error)
        ) {
            Icon(Icons.AutoMirrored.Filled.ExitToApp, null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("SAIR DO SISTEMA (LOGOUT)", fontWeight = FontWeight.Bold)
        }
    }

    if (showLogoutConfirm) {
        AlertDialog(
            onDismissRequest = { showLogoutConfirm = false },
            title = { Text("Confirmar Saída") },
            text = { Text("Deseja realmente encerrar sua sessão no sistema?") },
            confirmButton = {
                Button(
                    onClick = { 
                        showLogoutConfirm = false
                        onLogout() 
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("SAIR")
                }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutConfirm = false }) { Text("CANCELAR") }
            }
        )
    }
}


@Composable
fun PlaceholderScreen(name: String) {
    Text(
        text = "Bem-vindo à tela $name",
        modifier = Modifier.fillMaxSize()
    )
}
