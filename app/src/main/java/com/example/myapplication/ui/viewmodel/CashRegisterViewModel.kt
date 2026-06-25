package com.example.myapplication.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.data.model.CashRegister
import com.example.myapplication.data.model.FinancialEntry
import com.example.myapplication.data.model.FinancialExit
import com.example.myapplication.data.repository.CashRegisterRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CashRegisterViewModel @Inject constructor(
    private val repository: CashRegisterRepository
) : ViewModel() {

    val openRegister: StateFlow<CashRegister?> = repository.getOpenRegister()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = null
        )

    val allRegisters: StateFlow<List<CashRegister>> = repository.getAllRegisters()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val allRegisterReports: StateFlow<List<com.example.myapplication.data.dao.CashRegisterReport>> = repository.getAllRegistersWithReports()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun openRegister(initialBalance: Double, userId: Long) {
        viewModelScope.launch {
            repository.openRegister(initialBalance, userId)
        }
    }

    fun closeRegister(register: CashRegister, closingBalance: Double) {
        viewModelScope.launch {
            repository.closeRegister(register, closingBalance)
        }
    }

    fun addEntry(amount: Double, description: String, category: String?, registerId: Long, paymentMethod: com.example.myapplication.data.model.PaymentMethod) {
        viewModelScope.launch {
            repository.addEntry(FinancialEntry(
                timestamp = System.currentTimeMillis(),
                description = description,
                amount = amount,
                category = category,
                cashRegisterId = registerId,
                paymentMethod = paymentMethod
            ))
        }
    }

    fun addExit(amount: Double, description: String, category: String?, registerId: Long, paymentMethod: com.example.myapplication.data.model.PaymentMethod) {
        viewModelScope.launch {
            repository.addExit(FinancialExit(
                timestamp = System.currentTimeMillis(),
                description = description,
                amount = amount,
                category = category,
                cashRegisterId = registerId,
                paymentMethod = paymentMethod
            ))
        }
    }
}
