package com.example.myapplication.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.data.model.CashRegister
import com.example.myapplication.data.model.FinancialEntry
import com.example.myapplication.data.model.FinancialExit
import com.example.myapplication.data.repository.CashRegisterRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CashRegisterViewModel @Inject constructor(
    private val repository: CashRegisterRepository
) : ViewModel() {

    private val _openRegister = MutableStateFlow<CashRegister?>(null)
    val openRegister: StateFlow<CashRegister?> = _openRegister.asStateFlow()

    init {
        refreshOpenRegister()
    }

    fun refreshOpenRegister() {
        viewModelScope.launch {
            _openRegister.value = repository.getOpenRegister()
        }
    }

    fun openRegister(initialBalance: Double, userId: Long) {
        viewModelScope.launch {
            repository.openRegister(initialBalance, userId)
            refreshOpenRegister()
        }
    }

    fun closeRegister(register: CashRegister, closingBalance: Double) {
        viewModelScope.launch {
            repository.closeRegister(register, closingBalance)
            refreshOpenRegister()
        }
    }

    fun addEntry(amount: Double, description: String, category: String?, registerId: Long) {
        viewModelScope.launch {
            repository.addEntry(FinancialEntry(
                timestamp = System.currentTimeMillis(),
                description = description,
                amount = amount,
                category = category,
                cashRegisterId = registerId
            ))
        }
    }

    fun addExit(amount: Double, description: String, category: String?, registerId: Long) {
        viewModelScope.launch {
            repository.addExit(FinancialExit(
                timestamp = System.currentTimeMillis(),
                description = description,
                amount = amount,
                category = category,
                cashRegisterId = registerId
            ))
        }
    }
}
