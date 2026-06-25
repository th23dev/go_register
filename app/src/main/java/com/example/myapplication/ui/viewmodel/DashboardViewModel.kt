package com.example.myapplication.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.data.model.PaymentMethod
import com.example.myapplication.data.model.Product
import com.example.myapplication.data.model.Sale
import com.example.myapplication.data.repository.CashRegisterRepository
import com.example.myapplication.data.repository.ProductRepository
import com.example.myapplication.data.repository.SaleRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.*
import javax.inject.Inject

@HiltViewModel
class DashboardViewModel @Inject constructor(
    private val saleRepository: SaleRepository,
    private val productRepository: ProductRepository,
    private val cashRegisterRepository: CashRegisterRepository
) : ViewModel() {

    private val calendar = Calendar.getInstance().apply {
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }

    val todaySales: Flow<List<Sale>> = saleRepository.getSalesForDay(calendar.timeInMillis)
    val todayEntries: Flow<List<com.example.myapplication.data.model.FinancialEntry>> = cashRegisterRepository.getEntriesForDay(calendar.timeInMillis)
    val todayExits: Flow<List<com.example.myapplication.data.model.FinancialExit>> = cashRegisterRepository.getExitsForDay(calendar.timeInMillis)

    val totalRevenueToday: Flow<Double> = combine(todaySales, todayEntries, todayExits) { sales, entries, exits ->
        val salesSum = sales.filter { !it.isCancelled }.sumOf { it.finalAmount }
        val entriesSum = entries.filter { !it.isCancelled }.sumOf { it.amount }
        val exitsSum = exits.filter { !it.isCancelled }.sumOf { it.amount }
        salesSum + entriesSum - exitsSum
    }

    val transactionCountToday: Flow<Int> = combine(todaySales, todayEntries, todayExits) { sales, entries, exits ->
        sales.filter { !it.isCancelled }.size + entries.filter { !it.isCancelled }.size + exits.filter { !it.isCancelled }.size
    }

    val lowStockProducts: Flow<List<Product>> = productRepository.getLowStockProducts()

    private fun getRevenueForTimestamp(timestamp: Long): Flow<Double> {
        return combine(
            saleRepository.getSalesForDay(timestamp),
            cashRegisterRepository.getEntriesForDay(timestamp),
            cashRegisterRepository.getExitsForDay(timestamp)
        ) { sales, entries, exits ->
            val salesSum = sales.filter { !it.isCancelled }.sumOf { it.finalAmount }
            val entriesSum = entries.filter { !it.isCancelled }.sumOf { it.amount }
            val exitsSum = exits.filter { !it.isCancelled }.sumOf { it.amount }
            salesSum + entriesSum - exitsSum
        }
    }

    val yesterdayRevenue: Flow<Double> = flow {
        val yesterday = Calendar.getInstance().apply {
            add(Calendar.DAY_OF_YEAR, -1)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        getRevenueForTimestamp(yesterday.timeInMillis).collect { emit(it) }
    }

    val weeklyRevenue: Flow<Double> = flow {
        val lastWeek = Calendar.getInstance().apply {
            add(Calendar.DAY_OF_YEAR, -7)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        getRevenueForTimestamp(lastWeek.timeInMillis).collect { emit(it) }
    }

    val revenueComparison: Flow<Double> = combine(totalRevenueToday, yesterdayRevenue) { today, yesterday ->
        if (yesterday == 0.0) {
            if (today > 0.0) 100.0 else 0.0
        } else {
            ((today - yesterday) / yesterday) * 100.0
        }
    }

    val recentTransactions: Flow<List<DashboardTransaction>> = combine(
        saleRepository.getRecentSalesWithProductNames(20),
        cashRegisterRepository.getRecentEntries(20),
        cashRegisterRepository.getRecentExits(20)
    ) { salesWithProducts, entries, exits ->
        val transactions = mutableListOf<DashboardTransaction>()
        
        salesWithProducts.forEach { item ->
            val sale = item.sale
            transactions.add(
                DashboardTransaction(
                    id = "sale_${sale.id}",
                    title = when(sale.paymentMethod) {
                        PaymentMethod.PIX -> "Pix recebido"
                        PaymentMethod.CASH -> "Recebimento em Dinheiro"
                        PaymentMethod.DEBIT_CARD -> "Cartão de Débito"
                        PaymentMethod.CREDIT_CREDIT -> "Cartão de Crédito"
                    },
                    subtitle = "Venda #${sale.id} - ${item.productNames ?: "Produtos"}",
                    amount = sale.finalAmount,
                    timestamp = sale.timestamp,
                    type = TransactionType.INCOME,
                    paymentMethod = sale.paymentMethod,
                    saleId = sale.id,
                    isCancelled = sale.isCancelled
                )
            )
        }
        
        entries.forEach { entry ->
            transactions.add(
                DashboardTransaction(
                    id = "entry_${entry.id}",
                    title = "Entrada Manual",
                    subtitle = entry.description,
                    amount = entry.amount,
                    timestamp = entry.timestamp,
                    type = TransactionType.INCOME,
                    entryId = entry.id,
                    isCancelled = entry.isCancelled,
                    paymentMethod = entry.paymentMethod
                )
            )
        }
        
        exits.forEach { exit ->
            transactions.add(
                DashboardTransaction(
                    id = "exit_${exit.id}",
                    title = "Pagamento / Saída",
                    subtitle = exit.description,
                    amount = exit.amount,
                    timestamp = exit.timestamp,
                    type = TransactionType.EXPENSE,
                    exitId = exit.id,
                    isCancelled = exit.isCancelled,
                    paymentMethod = exit.paymentMethod
                )
            )
        }
        
        transactions.sortedByDescending { it.timestamp }
    }

    fun cancelSale(saleId: Long, password: String, onSuccess: () -> Unit, onError: (String) -> Unit) {
        if (password == "1234") {
            viewModelScope.launch {
                try {
                    saleRepository.cancelSale(saleId)
                    onSuccess()
                } catch (e: Exception) {
                    onError("Erro ao cancelar: ${e.localizedMessage}")
                }
            }
        } else {
            onError("Senha de administrador incorreta!")
        }
    }

    fun cancelEntry(entryId: Long, password: String, onSuccess: () -> Unit, onError: (String) -> Unit) {
        if (password == "1234") {
            viewModelScope.launch {
                try {
                    cashRegisterRepository.cancelEntry(entryId)
                    onSuccess()
                } catch (e: Exception) {
                    onError("Erro ao cancelar entrada: ${e.localizedMessage}")
                }
            }
        } else {
            onError("Senha de administrador incorreta!")
        }
    }

    fun cancelExit(exitId: Long, password: String, onSuccess: () -> Unit, onError: (String) -> Unit) {
        if (password == "1234") {
            viewModelScope.launch {
                try {
                    cashRegisterRepository.cancelExit(exitId)
                    onSuccess()
                } catch (e: Exception) {
                    onError("Erro ao cancelar saída: ${e.localizedMessage}")
                }
            }
        } else {
            onError("Senha de administrador incorreta!")
        }
    }

    val weeklySalesData: Flow<Map<String, Double>> = flow {
        val data = mutableMapOf<String, Double>()
        emit(data)
    }
}

data class DashboardTransaction(
    val id: String,
    val title: String,
    val subtitle: String,
    val amount: Double,
    val timestamp: Long,
    val type: TransactionType,
    val paymentMethod: PaymentMethod? = null,
    val saleId: Long? = null,
    val entryId: Long? = null,
    val exitId: Long? = null,
    val isCancelled: Boolean = false
)

enum class TransactionType {
    INCOME, EXPENSE
}
