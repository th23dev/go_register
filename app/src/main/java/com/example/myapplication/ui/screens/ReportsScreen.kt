package com.example.myapplication.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.myapplication.ui.viewmodel.ReportViewModel
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReportsScreen(onBack: () -> Unit, viewModel: ReportViewModel = hiltViewModel()) {
    val context = LocalContext.current
    var showReportTypeDialog by remember { mutableStateOf(false) }
    var showMonthPickerDialog by remember { mutableStateOf(false) }
    
    var startTime by remember { mutableLongStateOf(0L) }
    var endTime by remember { mutableLongStateOf(0L) }
    var reportTitle by remember { mutableStateOf("") }

    val createDocumentLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/pdf")
    ) { uri: Uri? ->
        uri?.let {
            val outputStream = context.contentResolver.openOutputStream(it)
            if (outputStream != null) {
                viewModel.generateSalesReportPdf(
                    outputStream = outputStream,
                    startTime = startTime,
                    endTime = endTime,
                    reportTitle = reportTitle,
                    onComplete = {
                        // Success
                    },
                    onError = { _ ->
                        // Error handling
                    }
                )
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { 
                    Text(
                        "Relatórios e Exportação",
                        modifier = Modifier.padding(start = 12.dp)
                    ) 
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Voltar")
                    }
                },
                windowInsets = WindowInsets(0.dp)
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            ReportActionCard(
                title = "Exportar Relatório de Vendas",
                description = "Gera um documento PDF detalhado de suas vendas.",
                icon = Icons.Default.PictureAsPdf,
                onClick = { showReportTypeDialog = true }
            )
            
            Text("Outras Opções", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
            
            OutlinedCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Exportar Inventário (Excel)", style = MaterialTheme.typography.titleMedium)
                    Text("Em breve...", style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    }

    if (showReportTypeDialog) {
        AlertDialog(
            onDismissRequest = { showReportTypeDialog = false },
            title = { Text("Selecione o Período") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = {
                            val cal = Calendar.getInstance()
                            cal.set(Calendar.HOUR_OF_DAY, 0)
                            cal.set(Calendar.MINUTE, 0)
                            cal.set(Calendar.SECOND, 0)
                            startTime = cal.timeInMillis
                            cal.set(Calendar.HOUR_OF_DAY, 23)
                            cal.set(Calendar.MINUTE, 59)
                            endTime = cal.timeInMillis
                            reportTitle = "Relatório de Vendas - Diário"
                            showReportTypeDialog = false
                            createDocumentLauncher.launch("relatorio_vendas_diario.pdf")
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("Relatório Diário (Hoje)") }

                    Button(
                        onClick = {
                            val cal = Calendar.getInstance()
                            cal.set(Calendar.HOUR_OF_DAY, 0)
                            cal.set(Calendar.MINUTE, 0)
                            cal.set(Calendar.SECOND, 0)
                            endTime = Calendar.getInstance().timeInMillis
                            cal.add(Calendar.DAY_OF_YEAR, -7)
                            startTime = cal.timeInMillis
                            reportTitle = "Relatório de Vendas - Semanal"
                            showReportTypeDialog = false
                            createDocumentLauncher.launch("relatorio_vendas_semanal.pdf")
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("Relatório Semanal (Últimos 7 dias)") }

                    Button(
                        onClick = {
                            showReportTypeDialog = false
                            showMonthPickerDialog = true
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("Relatório Mensal") }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { showReportTypeDialog = false }) { Text("CANCELAR") }
            }
        )
    }

    if (showMonthPickerDialog) {
        val months = listOf(
            "Janeiro", "Fevereiro", "Março", "Abril", "Maio", "Junho",
            "Julho", "Agosto", "Setembro", "Outubro", "Novembro", "Dezembro"
        )
        
        AlertDialog(
            onDismissRequest = { showMonthPickerDialog = false },
            title = { Text("Escolha o Mês") },
            text = {
                Box(modifier = Modifier.height(300.dp)) {
                    val cal = Calendar.getInstance()
                    val currentYear = cal.get(Calendar.YEAR)
                    
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Text("Ano: $currentYear", fontWeight = FontWeight.Bold, modifier = Modifier.padding(bottom = 8.dp))
                        
                        androidx.compose.foundation.lazy.grid.LazyVerticalGrid(
                            columns = androidx.compose.foundation.lazy.grid.GridCells.Fixed(2),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(months.size) { index ->
                                OutlinedButton(
                                    onClick = {
                                        val calStart = Calendar.getInstance()
                                        calStart.set(Calendar.YEAR, currentYear)
                                        calStart.set(Calendar.MONTH, index)
                                        calStart.set(Calendar.DAY_OF_MONTH, 1)
                                        calStart.set(Calendar.HOUR_OF_DAY, 0)
                                        calStart.set(Calendar.MINUTE, 0)
                                        startTime = calStart.timeInMillis

                                        val calEnd = Calendar.getInstance()
                                        calEnd.set(Calendar.YEAR, currentYear)
                                        calEnd.set(Calendar.MONTH, index)
                                        calEnd.set(Calendar.DAY_OF_MONTH, calEnd.getActualMaximum(Calendar.DAY_OF_MONTH))
                                        calEnd.set(Calendar.HOUR_OF_DAY, 23)
                                        calEnd.set(Calendar.MINUTE, 59)
                                        endTime = calEnd.timeInMillis

                                        reportTitle = "Relatório de Vendas - ${months[index]} $currentYear"
                                        showMonthPickerDialog = false
                                        createDocumentLauncher.launch("relatorio_vendas_${months[index].lowercase()}.pdf")
                                    },
                                    modifier = Modifier.fillMaxWidth()
                                ) { Text(months[index]) }
                            }
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { showMonthPickerDialog = false }) { Text("VOLTAR") }
            }
        )
    }
}

@Composable
fun ReportActionCard(title: String, description: String, icon: androidx.compose.ui.graphics.vector.ImageVector, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        onClick = onClick
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(32.dp))
            Spacer(modifier = Modifier.width(16.dp))
            Column {
                Text(text = title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text(text = description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}
