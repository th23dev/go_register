package com.example.myapplication.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.myapplication.data.model.PaymentMethod
import com.example.myapplication.ui.viewmodel.DashboardTransaction
import com.example.myapplication.ui.viewmodel.DashboardViewModel
import com.example.myapplication.ui.viewmodel.TransactionType
import com.github.mikephil.charting.charts.LineChart
import com.github.mikephil.charting.data.Entry
import com.github.mikephil.charting.data.LineData
import com.github.mikephil.charting.data.LineDataSet
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun DashboardScreen(viewModel: DashboardViewModel) {
    val totalRevenue by viewModel.totalRevenueToday.collectAsState(initial = 0.0)
    val weeklyRevenue by viewModel.weeklyRevenue.collectAsState(initial = 0.0)
    val comparison by viewModel.revenueComparison.collectAsState(initial = 0.0)
    val transactionCount by viewModel.transactionCountToday.collectAsState(initial = 0)
    val lowStockProducts by viewModel.lowStockProducts.collectAsState(initial = emptyList())
    val recentTransactions by viewModel.recentTransactions.collectAsState(initial = emptyList())

    val dateFormat = SimpleDateFormat("dd 'de' MMMM", Locale("pt", "BR"))
    val timeFormat = SimpleDateFormat("HH'h'mm", Locale("pt", "BR"))

    var selectedTransaction by remember { mutableStateOf<DashboardTransaction?>(null) }
    var showPasswordDialog by remember { mutableStateOf(false) }
    var password by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val snackbarHostState = remember { SnackbarHostState() }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "Resumo Financeiro",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )
            }

            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(text = "Rendimento do Dia", style = MaterialTheme.typography.titleMedium)
                        Text(
                            text = "R$ %.2f".format(totalRevenue),
                            style = MaterialTheme.typography.headlineLarge,
                            fontWeight = FontWeight.Bold
                        )
                        
                        Spacer(modifier = Modifier.height(8.dp))
                        
                        val comparisonText = if (comparison >= 0) {
                            "↑ %.1f%% em relação a ontem".format(comparison)
                        } else {
                            "↓ %.1f%% em relação a ontem".format(Math.abs(comparison))
                        }
                        val comparisonColor = if (comparison >= 0) Color(0xFF2E7D32) else Color.Red
                        
                        Text(
                            text = comparisonText,
                            style = MaterialTheme.typography.bodyMedium,
                            color = comparisonColor,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    SummaryCard(
                        title = "Rendimento Semanal",
                        value = "R$ %.2f".format(weeklyRevenue),
                        modifier = Modifier.weight(1f),
                        containerColor = MaterialTheme.colorScheme.secondaryContainer
                    )
                    SummaryCard(
                        title = "Transações (Hoje)",
                        value = transactionCount.toString(),
                        modifier = Modifier.weight(1f),
                        containerColor = MaterialTheme.colorScheme.tertiaryContainer
                    )
                }
            }

            item {
                Text(
                    text = "Extrato Recente",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }

            // Group transactions by date
            val groupedTransactions = recentTransactions.groupBy { 
                val cal = Calendar.getInstance().apply { timeInMillis = it.timestamp }
                cal.set(Calendar.HOUR_OF_DAY, 0)
                cal.set(Calendar.MINUTE, 0)
                cal.set(Calendar.SECOND, 0)
                cal.set(Calendar.MILLISECOND, 0)
                cal.timeInMillis
            }

            groupedTransactions.forEach { (dateMillis, transactions) ->
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        Text(
                            text = dateFormat.format(Date(dateMillis)),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        val dayTotal = transactions.filter { !it.isCancelled }.sumOf { if (it.type == TransactionType.INCOME) it.amount else -it.amount }
                        Text(
                            text = "Saldo do dia R$ %.2f".format(dayTotal),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                
                items(transactions) { transaction ->
                    TransactionListItem(
                        transaction = transaction,
                        timeString = timeFormat.format(Date(transaction.timestamp)),
                        onCancelClick = {
                            selectedTransaction = transaction
                            showPasswordDialog = true
                        }
                    )
                    HorizontalDivider(modifier = Modifier.padding(start = 56.dp), thickness = 0.5.dp, color = Color.LightGray)
                }
            }

            item {
                Text(
                    text = "Produtos com Baixo Estoque",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }

            if (lowStockProducts.isEmpty()) {
                item {
                    Text("Nenhum produto com estoque baixo.", style = MaterialTheme.typography.bodyMedium)
                }
            } else {
                items(lowStockProducts) { product ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFEBEE))
                    ) {
                        Row(
                            modifier = Modifier
                                .padding(16.dp)
                                .fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(text = product.name, fontWeight = FontWeight.Bold)
                                Text(text = "EAN: ${product.barcode ?: "-"}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = "${product.stockQuantity} ${product.unit}",
                                    color = MaterialTheme.colorScheme.error,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(text = "Mín: ${product.minStockThreshold}", style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                }
            }
            
            item {
                Spacer(modifier = Modifier.height(32.dp))
            }
        }
    }

    if (showPasswordDialog) {
        AlertDialog(
            onDismissRequest = { 
                showPasswordDialog = false
                password = ""
                errorMessage = null
            },
            title = { Text("Senha do Administrador") },
            text = {
                Column {
                    val type = when {
                        selectedTransaction?.saleId != null -> "venda"
                        selectedTransaction?.entryId != null -> "entrada"
                        selectedTransaction?.exitId != null -> "saída"
                        else -> "transação"
                    }
                    Text("Digite a senha para confirmar o cancelamento da $type.")
                    Spacer(modifier = Modifier.height(16.dp))
                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it },
                        label = { Text("Senha") },
                        visualTransformation = PasswordVisualTransformation(),
                        singleLine = true,
                        isError = errorMessage != null,
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (errorMessage != null) {
                        Text(
                            text = errorMessage!!,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        selectedTransaction?.let { trans ->
                            val onSuccess = {
                                showPasswordDialog = false
                                password = ""
                                errorMessage = null
                            }
                            val onError = { msg: String -> errorMessage = msg }

                            when {
                                trans.saleId != null -> viewModel.cancelSale(trans.saleId, password, onSuccess, onError)
                                trans.entryId != null -> viewModel.cancelEntry(trans.entryId, password, onSuccess, onError)
                                trans.exitId != null -> viewModel.cancelExit(trans.exitId, password, onSuccess, onError)
                            }
                        }
                    }
                ) {
                    Text("CONFIRMAR")
                }
            },
            dismissButton = {
                TextButton(onClick = { 
                    showPasswordDialog = false 
                    password = ""
                    errorMessage = null
                }) {
                    Text("CANCELAR")
                }
            }
        )
    }
}

@Composable
fun TransactionListItem(
    transaction: DashboardTransaction, 
    timeString: String,
    onCancelClick: () -> Unit
) {
    val icon: ImageVector = when (transaction.paymentMethod) {
        PaymentMethod.PIX -> Icons.Default.QrCode
        PaymentMethod.CASH -> Icons.Default.Payments
        PaymentMethod.DEBIT_CARD, PaymentMethod.CREDIT_CREDIT -> Icons.Default.CreditCard
        else -> if (transaction.type == TransactionType.INCOME) Icons.Default.ArrowUpward else Icons.Default.ArrowDownward
    }

    val amountColor = if (transaction.isCancelled) {
        Color.Gray
    } else if (transaction.type == TransactionType.INCOME) {
        Color(0xFF2E7D32)
    } else {
        Color.Black
    }
    
    val amountPrefix = if (transaction.type == TransactionType.INCOME) "+ " else "- "

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            modifier = Modifier.size(40.dp),
            shape = androidx.compose.foundation.shape.CircleShape,
            color = if (transaction.isCancelled) Color.LightGray.copy(alpha = 0.3f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
            border = androidx.compose.foundation.BorderStroke(0.5.dp, Color.LightGray)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp),
                    tint = if (transaction.isCancelled) Color.Gray else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        
        Spacer(modifier = Modifier.width(16.dp))
        
        Column(modifier = Modifier.weight(1f)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = transaction.title, 
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Medium,
                    color = if (transaction.isCancelled) Color.Gray else Color.Unspecified,
                    modifier = Modifier.weight(1f, fill = false),
                    maxLines = 1,
                    overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                )
                if (transaction.isCancelled) {
                    Spacer(modifier = Modifier.width(8.dp))
                    Surface(
                        color = MaterialTheme.colorScheme.errorContainer,
                        shape = MaterialTheme.shapes.extraSmall
                    ) {
                        Text(
                            "CANCELADA",
                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            fontWeight = FontWeight.Bold,
                            softWrap = false
                        )
                    }
                }
            }
            Text(
                text = transaction.subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        
        Column(horizontalAlignment = Alignment.End) {
            Text(
                text = "$amountPrefix R$ %.2f".format(transaction.amount),
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Bold,
                color = amountColor,
                textDecoration = if (transaction.isCancelled) androidx.compose.ui.text.style.TextDecoration.LineThrough else null
            )
            
            val isCancellable = (transaction.saleId != null || transaction.entryId != null || transaction.exitId != null)
            
            if (isCancellable && !transaction.isCancelled) {
                IconButton(
                    onClick = onCancelClick,
                    modifier = Modifier.size(24.dp)
                ) {
                    Icon(
                        Icons.Default.Cancel, 
                        contentDescription = "Cancelar",
                        tint = MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(18.dp)
                    )
                }
            } else {
                Text(
                    text = timeString,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
fun SummaryCard(
    title: String,
    value: String,
    modifier: Modifier = Modifier,
    containerColor: Color = MaterialTheme.colorScheme.surfaceVariant
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = containerColor)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(text = title, style = MaterialTheme.typography.labelMedium)
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = value, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun SalesChart(data: List<Float>) {
    AndroidView(
        factory = { context ->
            LineChart(context).apply {
                description.isEnabled = false
                setTouchEnabled(true)
                setPinchZoom(true)
                xAxis.setDrawGridLines(false)
                axisRight.isEnabled = false
            }
        },
        update = { chart ->
            val entries = data.mapIndexed { index, value -> Entry(index.toFloat(), value) }
            val dataSet = LineDataSet(entries, "Vendas Diárias").apply {
                color = android.graphics.Color.BLUE
                setCircleColor(android.graphics.Color.BLUE)
                lineWidth = 2f
                circleRadius = 4f
                setDrawValues(false)
            }
            chart.data = LineData(dataSet)
            chart.invalidate()
        },
        modifier = Modifier
            .fillMaxSize()
            .padding(8.dp)
    )
}
