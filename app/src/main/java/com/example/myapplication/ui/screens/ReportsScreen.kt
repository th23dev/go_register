package com.example.myapplication.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReportsScreen(onBack: () -> Unit) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Relatórios") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Voltar")
                    }
                }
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
                title = "Exportar Vendas (PDF)",
                description = "Gera um relatório PDF com as vendas do mês.",
                onClick = { /* TODO: Implement PDF Export */ }
            )
            ReportActionCard(
                title = "Exportar Estoque (Excel)",
                description = "Gera uma planilha Excel com o inventário atual.",
                onClick = { /* TODO: Implement Excel Export */ }
            )
            ReportActionCard(
                title = "Backup de Dados",
                description = "Exporta o banco de dados completo.",
                onClick = { /* TODO: Implement Backup */ }
            )
        }
    }
}

@Composable
fun ReportActionCard(title: String, description: String, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        onClick = onClick
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(text = title, style = MaterialTheme.typography.titleMedium)
            Text(text = description, style = MaterialTheme.typography.bodySmall)
        }
    }
}
