package com.example.myapplication.ui.navigation

sealed class Screen(val route: String, val title: String) {
    object Dashboard : Screen("dashboard", "Painel")
    object Inventory : Screen("inventory", "Estoque")
    object CategoryManagement : Screen("category_management", "Categorias")
    object SupplierManagement : Screen("supplier_management", "Fornecedores")
    object AddEditProduct : Screen("add_edit_product?productId={productId}", "Produto") {
        fun createRoute(productId: Long? = null) = "add_edit_product?productId=$productId"
    }
    object POS : Screen("pos", "Vendas")
    object CashControl : Screen("cash_control", "Caixa")
    object Settings : Screen("settings", "Ajustes")
    object Login : Screen("login", "Login")
    object Reports : Screen("reports", "Relatórios")
    object StockHistory : Screen("stock_history", "Histórico")
    object CashHistory : Screen("cash_history", "Histórico de Caixa")
    object UserManagement : Screen("user_management", "Gerenciar Usuários")
}
