package com.example.myapplication.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.QrCode
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.myapplication.data.model.PaymentMethod
import com.example.myapplication.data.model.Product
import com.example.myapplication.ui.viewmodel.CashRegisterViewModel
import com.example.myapplication.ui.viewmodel.ProductViewModel
import com.example.myapplication.ui.viewmodel.SaleViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun POSScreen(
    saleViewModel: SaleViewModel,
    productViewModel: ProductViewModel,
    cashRegisterViewModel: CashRegisterViewModel
) {
    val products by productViewModel.products.collectAsState()
    val cartItems by saleViewModel.cartItems.collectAsState()
    val openRegister by cashRegisterViewModel.openRegister.collectAsState()
    val saleError by saleViewModel.error.collectAsState()

    var searchQuery by remember { mutableStateOf("") }
    var showCheckoutDialog by remember { mutableStateOf(false) }
    var showConfirmClearCart by remember { mutableStateOf(false) }

    if (saleError != null) {
        AlertDialog(
            onDismissRequest = { saleViewModel.clearError() },
            title = { Text("Erro na Venda") },
            text = { Text(saleError!!) },
            confirmButton = {
                Button(onClick = { saleViewModel.clearError() }) {
                    Text("OK")
                }
            }
        )
    }

    val filteredProducts = products.filter { 
        it.name.contains(searchQuery, ignoreCase = true) || 
        it.barcode?.contains(searchQuery) == true 
    }

    Scaffold(
        topBar = { 
            TopAppBar(
                title = { 
                    Text(
                        "Ponto de Venda (PDV)", 
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(start = 12.dp)
                    ) 
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary
                ),
                windowInsets = WindowInsets(0.dp),
                actions = {
                    if (cartItems.isNotEmpty()) {
                        IconButton(onClick = { showConfirmClearCart = true }) {
                            Icon(Icons.Default.Delete, contentDescription = "Limpar Carrinho", tint = MaterialTheme.colorScheme.onPrimary)
                        }
                    }
                }
            ) 
        }
    ) { padding ->
        if (openRegister == null) {
            Box(modifier = Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Default.ShoppingCart, null, modifier = Modifier.size(64.dp), tint = Color.LightGray)
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("Por favor, ABRA o caixa primeiro!", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        } else {
            Row(modifier = Modifier.padding(padding).fillMaxSize()) {
                // Product List Area
                Column(modifier = Modifier.weight(1.2f).fillMaxHeight().padding(12.dp)) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text("Pesquisar por nome ou código...") },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                        shape = MaterialTheme.shapes.medium
                    )
                    
                    Spacer(modifier = Modifier.height(12.dp))
                    
                    Text("Produtos Disponíveis", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
                    
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(filteredProducts) { product ->
                            val isOutOfStock = product.stockQuantity <= 0
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                onClick = { if (!isOutOfStock) saleViewModel.addToCart(product, 1.0) },
                                colors = CardDefaults.cardColors(
                                    containerColor = if (isOutOfStock) 
                                        MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.3f) 
                                    else 
                                        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                                )
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            product.name, 
                                            fontWeight = FontWeight.Bold, 
                                            style = MaterialTheme.typography.bodyLarge,
                                            color = if (isOutOfStock) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface
                                        )
                                        Row {
                                            Text("R$ %.2f / %s".format(product.sellingPrice, product.unit), style = MaterialTheme.typography.bodySmall)
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text(
                                                "Estoque: ${product.stockQuantity.toInt()}", 
                                                style = MaterialTheme.typography.bodySmall,
                                                fontWeight = FontWeight.Bold,
                                                color = if (isOutOfStock) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
                                            )
                                        }
                                        if (isOutOfStock) {
                                            Text("PRODUTO ESGOTADO", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.Black)
                                        }
                                    }
                                    if (!isOutOfStock) {
                                        Icon(Icons.Default.Add, null, tint = MaterialTheme.colorScheme.primary)
                                    }
                                }
                            }
                        }
                    }
                }

                // Cart Area
                VerticalDivider(thickness = 1.dp, color = Color.LightGray.copy(alpha = 0.5f))
                
                Column(modifier = Modifier.weight(0.8f).fillMaxHeight().background(MaterialTheme.colorScheme.surface)) {
                    Box(modifier = Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.secondaryContainer).padding(12.dp)) {
                        Text("Resumo do Pedido", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    }
                    
                    LazyColumn(modifier = Modifier.weight(1f).padding(8.dp)) {
                        items(cartItems) { item ->
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(item.product.name, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                                    Text("${item.quantity.toInt()} x R$ %.2f".format(item.product.sellingPrice), style = MaterialTheme.typography.labelSmall)
                                }
                                IconButton(onClick = { saleViewModel.removeFromCart(item.product.id) }) {
                                    Icon(Icons.Default.Delete, contentDescription = null, modifier = Modifier.size(20.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                            HorizontalDivider(thickness = 0.5.dp, color = Color.LightGray.copy(alpha = 0.3f))
                        }
                    }
                    
                    val total = cartItems.sumOf { it.product.sellingPrice * it.quantity }
                    
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shadowElevation = 8.dp,
                        color = MaterialTheme.colorScheme.surface
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Total", style = MaterialTheme.typography.titleLarge)
                                Text("R$ %.2f".format(total), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.primary)
                            }
                            
                            Spacer(modifier = Modifier.height(16.dp))
                            
                            Button(
                                onClick = { showCheckoutDialog = true },
                                modifier = Modifier.fillMaxWidth().height(56.dp),
                                enabled = cartItems.isNotEmpty(),
                                shape = MaterialTheme.shapes.medium
                            ) {
                                Text("FINALIZAR VENDA", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }

        // Checkout Dialog
        if (showCheckoutDialog) {
            AlertDialog(
                onDismissRequest = { showCheckoutDialog = false },
                title = { Text("Forma de Pagamento", fontWeight = FontWeight.Bold) },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        PaymentMethod.entries.forEach { method ->
                            val label: String
                            val icon: ImageVector
                            
                            when(method) {
                                PaymentMethod.PIX -> {
                                    label = "Pix"
                                    icon = Icons.Default.QrCode
                                }
                                PaymentMethod.CASH -> {
                                    label = "Dinheiro"
                                    icon = Icons.Default.Payments
                                }
                                PaymentMethod.DEBIT_CARD -> {
                                    label = "Cartão de Débito"
                                    icon = Icons.Default.CreditCard
                                }
                                PaymentMethod.CREDIT_CREDIT -> {
                                    label = "Cartão de Crédito"
                                    icon = Icons.Default.CreditCard
                                }
                            }
                            
                            OutlinedButton(
                                onClick = {
                                    saleViewModel.checkout(method, 1L, openRegister!!.id)
                                    showCheckoutDialog = false
                                },
                                modifier = Modifier.fillMaxWidth().height(56.dp),
                                shape = MaterialTheme.shapes.medium
                            ) {
                                Icon(icon, null)
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(label, fontWeight = FontWeight.Medium)
                            }
                        }
                    }
                },
                confirmButton = {},
                dismissButton = {
                    TextButton(onClick = { showCheckoutDialog = false }) { Text("CANCELAR") }
                }
            )
        }

        // Clear Cart Confirmation
        if (showConfirmClearCart) {
            AlertDialog(
                onDismissRequest = { showConfirmClearCart = false },
                title = { Text("Limpar Carrinho") },
                text = { Text("Deseja remover todos os itens do carrinho?") },
                confirmButton = {
                    Button(
                        onClick = { 
                            cartItems.forEach { saleViewModel.removeFromCart(it.product.id) }
                            showConfirmClearCart = false 
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                    ) {
                        Text("LIMPAR")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showConfirmClearCart = false }) { Text("CANCELAR") }
                }
            )
        }
    }
}
