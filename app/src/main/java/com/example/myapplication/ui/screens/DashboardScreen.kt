package com.example.myapplication.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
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

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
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
                    val dayTotal = transactions.sumOf { if (it.type == TransactionType.INCOME) it.amount else -it.amount }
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
                    timeString = timeFormat.format(Date(transaction.timestamp))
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
    }
}

@Composable
fun TransactionListItem(transaction: DashboardTransaction, timeString: String) {
    val icon: ImageVector = when (transaction.paymentMethod) {
        PaymentMethod.PIX -> Icons.Default.QrCode
        PaymentMethod.CASH -> Icons.Default.Payments
        PaymentMethod.DEBIT_CARD, PaymentMethod.CREDIT_CREDIT -> Icons.Default.CreditCard
        else -> if (transaction.type == TransactionType.INCOME) Icons.Default.ArrowUpward else Icons.Default.ArrowDownward
    }

    val amountColor = if (transaction.type == TransactionType.INCOME) Color(0xFF2E7D32) else Color.Black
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
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
            border = androidx.compose.foundation.BorderStroke(0.5.dp, Color.LightGray)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        
        Spacer(modifier = Modifier.width(16.dp))
        
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = transaction.title, 
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium
            )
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
                color = amountColor
            )
            Text(
                text = timeString,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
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
