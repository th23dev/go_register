package com.example.myapplication.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.myapplication.data.model.MovementType
import com.example.myapplication.ui.viewmodel.StockMovementViewModel
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StockHistoryScreen(viewModel: StockMovementViewModel, onBack: () -> Unit) {
    val movements by viewModel.allMovements.collectAsState(initial = emptyList())
    val dateFormat = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())

    Scaffold(
        topBar = {
            TopAppBar(
                title = { 
                    Text(
                        "Histórico de Estoque",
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
        LazyColumn(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
        ) {
            items(movements) { movement ->
                ListItem(
                    headlineContent = { Text("Produto ID: ${movement.productId}") },
                    supportingContent = { 
                        Text("${movement.reason} - ${dateFormat.format(Date(movement.timestamp))}") 
                    },
                    trailingContent = {
                        val color = if (movement.type == MovementType.ENTRY) 
                            MaterialTheme.colorScheme.primary 
                        else 
                            MaterialTheme.colorScheme.error
                        
                        Text(
                            text = "${if (movement.type == MovementType.ENTRY) "+" else ""}${movement.quantity}",
                            color = color,
                            style = MaterialTheme.typography.titleMedium
                        )
                    }
                )
                HorizontalDivider()
            }
        }
    }
}
