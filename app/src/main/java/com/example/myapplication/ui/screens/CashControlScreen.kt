package com.example.myapplication.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.myapplication.data.model.PaymentMethod
import com.example.myapplication.ui.viewmodel.CashRegisterViewModel
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CashControlScreen(viewModel: CashRegisterViewModel) {
    val openRegister by viewModel.openRegister.collectAsState()
    var initialBalance by remember { mutableStateOf("") }
    var amount by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var selectedPaymentMethod by remember { mutableStateOf(PaymentMethod.CASH) }
    var closingBalance by remember { mutableStateOf("") }

    // Dialog states
    var showPaymentMethodDialog by remember { mutableStateOf<TransactionType?>(null) }
    var showCloseConfirm by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { 
                    Text(
                        "Controle de Caixa", 
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(start = 12.dp)
                    ) 
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary
                ),
                windowInsets = WindowInsets(0.dp)
            )
        }
    ) { padding ->
        val scrollState = rememberScrollState()
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            val register = openRegister
            
            if (register == null) {
                // Closed State UI
                ElevatedCard(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Default.Lock,
                            contentDescription = null,
                            modifier = Modifier.size(64.dp),
                            tint = MaterialTheme.colorScheme.secondary
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            "O Caixa está Fechado",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            "Abra o caixa para iniciar as operações do dia",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                        
                        Spacer(modifier = Modifier.height(24.dp))
                        
                        OutlinedTextField(
                            value = initialBalance,
                            onValueChange = { if (it.count { char -> char == '.' } <= 1 && it.all { char -> char.isDigit() || char == '.' }) initialBalance = it },
                            label = { Text("Saldo Inicial de Abertura") },
                            placeholder = { Text("0.00") },
                            prefix = { Text("R$ ") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.fillMaxWidth(),
                            leadingIcon = { Icon(Icons.Default.AccountBalanceWallet, null) }
                        )
                        
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        Button(
                            onClick = { viewModel.openRegister(initialBalance.toDoubleOrNull() ?: 0.0, 1L) },
                            modifier = Modifier.fillMaxWidth().height(56.dp),
                            shape = MaterialTheme.shapes.medium
                        ) {
                            Icon(Icons.Default.PlayArrow, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("ABRIR NOVO CAIXA", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            } else {
                // Open State UI - Info Card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.CheckCircle, null, tint = Color(0xFF2E7D32))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Caixa Aberto", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                        }
                        HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.2f))
                        
                        val dateFormat = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
                        InfoRow(label = "Aberto em:", value = dateFormat.format(Date(register.openingTimestamp)))
                        InfoRow(label = "Saldo Inicial:", value = "R$ %.2f".format(register.initialBalance))
                        InfoRow(label = "Operador:", value = "Administrador")
                    }
                }

                // Operations Card
                ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            "Movimentação Manual",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            "Lance entradas (reforço) ou saídas (sangria) extras",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        OutlinedTextField(
                            value = amount,
                            onValueChange = { if (it.count { char -> char == '.' } <= 1 && it.all { char -> char.isDigit() || char == '.' }) amount = it },
                            label = { Text("Valor do Lançamento") },
                            prefix = { Text("R$ ") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.fillMaxWidth()
                        )
                        
                        Spacer(modifier = Modifier.height(8.dp))
                        
                        OutlinedTextField(
                            value = description,
                            onValueChange = { description = it },
                            label = { Text("Descrição / Motivo") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            val isInputValid = amount.isNotBlank() && description.isNotBlank()
                            Button(
                                onClick = { if (isInputValid) showPaymentMethodDialog = TransactionType.ENTRY },
                                modifier = Modifier.weight(1f).height(50.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32)),
                                enabled = isInputValid
                            ) {
                                Icon(Icons.Default.Add, null)
                                Text("ENTRADA")
                            }
                            Button(
                                onClick = { if (isInputValid) showPaymentMethodDialog = TransactionType.EXIT },
                                modifier = Modifier.weight(1f).height(50.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                                enabled = isInputValid
                            ) {
                                Icon(Icons.Default.Remove, null)
                                Text("SAÍDA")
                            }
                        }
                        if (amount.isNotBlank() && description.isBlank()) {
                            Text(
                                "A descrição é obrigatória para realizar o lançamento.",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.error,
                                modifier = Modifier.padding(top = 4.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(32.dp))
                
                // Close Register Action
                OutlinedButton(
                    onClick = { showCloseConfirm = true },
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                    border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.error)
                ) {
                    Icon(Icons.Default.PowerSettingsNew, null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("ENCERRAR E FECHAR CAIXA", fontWeight = FontWeight.Bold)
                }
            }
        }
    }

    // Payment Method Selection Dialog
    if (showPaymentMethodDialog != null) {
        AlertDialog(
            onDismissRequest = { showPaymentMethodDialog = null },
            title = { Text("Forma de Pagamento / Origem", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    PaymentMethod.entries.forEach { method ->
                        val label: String
                        val icon: ImageVector
                        
                        when(method) {
                            PaymentMethod.PIX -> { label = "Pix"; icon = Icons.Default.QrCode }
                            PaymentMethod.CASH -> { label = "Dinheiro"; icon = Icons.Default.Payments }
                            PaymentMethod.DEBIT_CARD -> { label = "Cartão de Débito"; icon = Icons.Default.CreditCard }
                            PaymentMethod.CREDIT_CREDIT -> { label = "Cartão de Crédito"; icon = Icons.Default.CreditCard }
                        }
                        
                        OutlinedButton(
                            onClick = {
                                val valAmount = amount.toDoubleOrNull() ?: 0.0
                                openRegister?.let {
                                    if (showPaymentMethodDialog == TransactionType.ENTRY) {
                                        viewModel.addEntry(valAmount, description, "Manual", it.id, method)
                                    } else {
                                        viewModel.addExit(valAmount, description, "Manual", it.id, method)
                                    }
                                }
                                amount = ""; description = ""; showPaymentMethodDialog = null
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
                TextButton(onClick = { showPaymentMethodDialog = null }) { Text("CANCELAR") }
            }
        )
    }

    if (showCloseConfirm) {
        AlertDialog(
            onDismissRequest = { showCloseConfirm = false },
            title = { Text("Fechar Caixa", fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    Text("Confirme o valor total em dinheiro presente no caixa para encerrar o expediente.")
                    Spacer(modifier = Modifier.height(16.dp))
                    OutlinedTextField(
                        value = closingBalance,
                        onValueChange = { if (it.count { char -> char == '.' } <= 1 && it.all { char -> char.isDigit() || char == '.' }) closingBalance = it },
                        label = { Text("Saldo Final de Fechamento") },
                        prefix = { Text("R$ ") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        openRegister?.let { viewModel.closeRegister(it, closingBalance.toDoubleOrNull() ?: 0.0) }
                        closingBalance = ""
                        showCloseConfirm = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("FECHAR CAIXA")
                }
            },
            dismissButton = {
                TextButton(onClick = { 
                    showCloseConfirm = false 
                    closingBalance = ""
                }) {
                    Text("CANCELAR")
                }
            }
        )
    }
}

enum class TransactionType {
    ENTRY, EXIT
}

@Composable
fun InfoRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f))
        Text(text = value, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun ConfirmationDialog(
    title: String,
    message: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    confirmText: String = "CONFIRMAR",
    isDanger: Boolean = false
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title, fontWeight = FontWeight.Bold) },
        text = { Text(message) },
        confirmButton = {
            Button(
                onClick = onConfirm,
                colors = if (isDanger) ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error) else ButtonDefaults.buttonColors()
            ) {
                Text(confirmText)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("CANCELAR")
            }
        }
    )
}
