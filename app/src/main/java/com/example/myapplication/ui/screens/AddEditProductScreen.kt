package com.example.myapplication.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.myapplication.data.model.Product
import com.example.myapplication.ui.viewmodel.CategoryViewModel
import com.example.myapplication.ui.viewmodel.ProductViewModel
import com.example.myapplication.ui.viewmodel.SupplierViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditProductScreen(
    productViewModel: ProductViewModel,
    categoryViewModel: CategoryViewModel,
    supplierViewModel: SupplierViewModel,
    productId: Long? = null,
    onBack: () -> Unit
) {
    val products by productViewModel.products.collectAsState()
    val categories by categoryViewModel.categories.collectAsState()
    val suppliers by supplierViewModel.suppliers.collectAsState()

    var name by remember { mutableStateOf("") }
    var barcode by remember { mutableStateOf("") }
    var costPrice by remember { mutableStateOf("") }
    var sellingPrice by remember { mutableStateOf("") }
    var stockQuantity by remember { mutableStateOf("") }
    var minStockThreshold by remember { mutableStateOf("") }
    var selectedCategoryId by remember { mutableStateOf<Long?>(null) }
    var selectedSupplierId by remember { mutableStateOf<Long?>(null) }

    LaunchedEffect(productId) {
        if (productId != null && productId != 0L) {
            val product = products.find { it.id == productId }
            product?.let {
                name = it.name
                barcode = it.barcode ?: ""
                costPrice = it.costPrice.toString()
                sellingPrice = it.sellingPrice.toString()
                stockQuantity = it.stockQuantity.toString()
                minStockThreshold = it.minStockThreshold.toString()
                selectedCategoryId = it.categoryId
                selectedSupplierId = it.supplierId
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { 
                    Text(
                        if (productId == null) "Adicionar Produto" else "Editar Produto", 
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(start = 12.dp)
                    ) 
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Voltar", tint = MaterialTheme.colorScheme.onPrimary)
                    }
                },
                windowInsets = WindowInsets(0.dp),
                actions = {
                    Button(
                        onClick = {
                            val product = Product(
                                id = productId ?: 0L,
                                name = name,
                                barcode = barcode.ifBlank { null },
                                categoryId = selectedCategoryId,
                                supplierId = selectedSupplierId,
                                costPrice = costPrice.toDoubleOrNull() ?: 0.0,
                                sellingPrice = sellingPrice.toDoubleOrNull() ?: 0.0,
                                stockQuantity = stockQuantity.toDoubleOrNull() ?: 0.0,
                                minStockThreshold = minStockThreshold.toDoubleOrNull() ?: 5.0
                            )
                            productViewModel.saveProduct(product)
                            onBack()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.onPrimary, contentColor = MaterialTheme.colorScheme.primary),
                        modifier = Modifier.padding(end = 8.dp)
                    ) {
                        Icon(Icons.Default.Check, null)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("SALVAR")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Informações Básicas", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Nome do Produto") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    
                    OutlinedTextField(
                        value = barcode,
                        onValueChange = { barcode = it },
                        label = { Text("Código de Barras (EAN)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Preços e Estoque", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = costPrice,
                            onValueChange = { if (it.count { char -> char == '.' } <= 1 && it.all { char -> char.isDigit() || char == '.' }) costPrice = it },
                            label = { Text("Preço Custo") },
                            prefix = { Text("R$ ") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = sellingPrice,
                            onValueChange = { if (it.count { char -> char == '.' } <= 1 && it.all { char -> char.isDigit() || char == '.' }) sellingPrice = it },
                            label = { Text("Preço Venda") },
                            prefix = { Text("R$ ") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.weight(1f)
                        )
                    }
                    
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = stockQuantity,
                            onValueChange = { if (it.count { char -> char == '.' } <= 1 && it.all { char -> char.isDigit() || char == '.' }) stockQuantity = it },
                            label = { Text("Qtd Atual") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = minStockThreshold,
                            onValueChange = { if (it.count { char -> char == '.' } <= 1 && it.all { char -> char.isDigit() || char == '.' }) minStockThreshold = it },
                            label = { Text("Estoque Mín") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Classificação", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Categoria", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    if (categories.isEmpty()) {
                        Text("Nenhuma categoria cadastrada", style = MaterialTheme.typography.bodySmall, color = Color.Red)
                    } else {
                        categories.forEach { category ->
                            Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                                RadioButton(selected = selectedCategoryId == category.id, onClick = { selectedCategoryId = category.id })
                                Text(category.name)
                            }
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("Fornecedor", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    if (suppliers.isEmpty()) {
                        Text("Nenhum fornecedor cadastrado", style = MaterialTheme.typography.bodySmall, color = Color.Red)
                    } else {
                        suppliers.forEach { supplier ->
                            Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                                RadioButton(selected = selectedSupplierId == supplier.id, onClick = { selectedSupplierId = supplier.id })
                                Text(supplier.name)
                            }
                        }
                    }
                }
            }
        }
    }
}
