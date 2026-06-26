package com.example.myapplication.ui.screens

import android.content.res.Configuration
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.FilterListOff
import androidx.compose.material.icons.filled.History
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.myapplication.ui.viewmodel.CashRegisterViewModel
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CashHistoryScreen(
    viewModel: CashRegisterViewModel,
    onBack: () -> Unit
) {
    val reports by viewModel.allRegisterReports.collectAsState()
    val locale = Locale("pt", "BR")
    val dateFormat = remember { SimpleDateFormat("dd/MM/yyyy HH:mm", locale) }
    val filterFormat = remember { SimpleDateFormat("dd/MM/yyyy", locale) }

    var showDatePicker by remember { mutableStateOf(false) }
    var selectedDateMillis by remember { mutableStateOf<Long?>(null) }

    val filteredReports = remember(reports, selectedDateMillis) {
        if (selectedDateMillis == null) {
            reports
        } else {
            val filterCal = Calendar.getInstance(locale).apply {
                timeInMillis = selectedDateMillis!!
            }
            val filterStr = filterFormat.format(filterCal.time)
            
            reports.filter { 
                filterFormat.format(Date(it.register.openingTimestamp)) == filterStr
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { 
                    Column {
                        Text(
                            "Histórico de Caixa", 
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(start = 12.dp)
                        )
                        if (selectedDateMillis != null) {
                            val cal = Calendar.getInstance(locale).apply { timeInMillis = selectedDateMillis!! }
                            Text(
                                text = "Filtrando: ${filterFormat.format(cal.time)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.8f),
                                modifier = Modifier.padding(start = 12.dp)
                            )
                        }
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Voltar", tint = MaterialTheme.colorScheme.onPrimary)
                    }
                },
                actions = {
                    if (selectedDateMillis != null) {
                        IconButton(onClick = { selectedDateMillis = null }) {
                            Icon(Icons.Default.FilterListOff, contentDescription = "Limpar Filtro", tint = MaterialTheme.colorScheme.onPrimary)
                        }
                    }
                    IconButton(onClick = { showDatePicker = true }) {
                        Icon(Icons.Default.CalendarMonth, contentDescription = "Filtrar por data", tint = MaterialTheme.colorScheme.onPrimary)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary
                ),
                windowInsets = WindowInsets(0.dp)
            )
        }
    ) { padding ->
        if (filteredReports.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = if (selectedDateMillis == null) Icons.Default.History else Icons.Default.CalendarMonth, 
                        contentDescription = null, 
                        modifier = Modifier.size(64.dp), 
                        tint = Color.LightGray
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = if (selectedDateMillis == null) "Nenhum histórico encontrado" else "Nenhum fechamento nesta data", 
                        color = Color.Gray
                    )
                    if (selectedDateMillis != null) {
                        TextButton(onClick = { selectedDateMillis = null }) {
                            Text("Ver todo o histórico")
                        }
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(filteredReports) { report ->
                    val register = report.register
                    ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    color = if (register.isOpen) Color(0xFFE8F5E9) else MaterialTheme.colorScheme.surfaceVariant,
                                    shape = MaterialTheme.shapes.extraSmall
                                ) {
                                    Text(
                                        text = if (register.isOpen) "ABERTO" else "FECHADO",
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = if (register.isOpen) Color(0xFF2E7D32) else Color.Gray
                                    )
                                }
                                Text(
                                    text = "ID: #${register.id}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            
                            Spacer(modifier = Modifier.height(12.dp))
                            
                            InfoRow(label = "Abertura:", value = dateFormat.format(Date(register.openingTimestamp)))
                            
                            if (register.closingTimestamp != null) {
                                InfoRow(label = "Fechamento:", value = dateFormat.format(Date(register.closingTimestamp)))
                            }
                            
                            HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), thickness = 0.5.dp, color = Color.LightGray.copy(alpha = 0.5f))
                            
                            // Detailed Breakdown
                            Text("Detalhamento do Período", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                            Spacer(modifier = Modifier.height(8.dp))
                            
                            InfoRow(label = "Saldo Inicial (Tinha no Caixa):", value = "R$ %.2f".format(register.initialBalance))
                            InfoRow(label = "Vendas Realizadas (+):", value = "R$ %.2f".format(report.totalSales ?: 0.0))
                            InfoRow(label = "Entradas Manuais (+):", value = "R$ %.2f".format(report.totalEntries ?: 0.0))
                            InfoRow(label = "Saídas/Sangrias (-):", value = "R$ %.2f".format(report.totalExits ?: 0.0))
                            
                            Spacer(modifier = Modifier.height(8.dp))
                            
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                shape = MaterialTheme.shapes.small
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("Saldo Esperado:", fontWeight = FontWeight.Bold)
                                    Text("R$ %.2f".format(report.expectedBalance), fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.primary)
                                }
                            }
                            
                            if (!register.isOpen && register.closingBalance != null) {
                                Spacer(modifier = Modifier.height(8.dp))
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp).fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("Saldo Informado pela Funcionária:", style = MaterialTheme.typography.bodySmall)
                                    Text("R$ %.2f".format(register.closingBalance), style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                                }
                                
                                val difference = register.closingBalance - report.expectedBalance
                                if (Math.abs(difference) > 0.01) {
                                    Text(
                                        text = if (difference > 0) "Sobra de: R$ %.2f".format(difference) else "Falta de: R$ %.2f".format(Math.abs(difference)),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (difference > 0) Color(0xFF2E7D32) else Color.Red,
                                        modifier = Modifier.padding(horizontal = 12.dp),
                                        fontWeight = FontWeight.Bold
                                    )
                                } else {
                                    Text(
                                        text = "Caixa bateu 100%!",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color(0xFF2E7D32),
                                        modifier = Modifier.padding(horizontal = 12.dp),
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showDatePicker) {
        val config = Configuration(LocalConfiguration.current).apply {
            setLocale(locale)
        }
        
        CompositionLocalProvider(
            LocalConfiguration provides config
        ) {
            val datePickerState = rememberDatePickerState()
            
            DatePickerDialog(
                onDismissRequest = { showDatePicker = false },
                confirmButton = {
                    TextButton(
                        onClick = {
                            selectedDateMillis = datePickerState.selectedDateMillis
                            showDatePicker = false
                        }
                    ) {
                        Text("FILTRAR")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showDatePicker = false }) {
                        Text("CANCELAR")
                    }
                }
            ) {
                DatePicker(
                    state = datePickerState,
                    title = { 
                        Text(
                            "Selecione a data", 
                            modifier = Modifier.padding(start = 24.dp, end = 12.dp, top = 16.dp)
                        ) 
                    },
                    headline = { 
                        val selectedDate = datePickerState.selectedDateMillis
                        val text = if (selectedDate != null) {
                            val cal = Calendar.getInstance(locale).apply { timeInMillis = selectedDate }
                            val sdf = SimpleDateFormat("E, d 'de' MMMM", locale)
                            sdf.format(cal.time).replaceFirstChar { it.uppercase() }
                        } else {
                            "Selecione uma data"
                        }
                        Text(
                            text, 
                            modifier = Modifier.padding(start = 24.dp, end = 12.dp, bottom = 12.dp)
                        )
                    }
                )
            }
        }
    }
}
