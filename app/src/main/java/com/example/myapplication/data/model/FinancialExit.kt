package com.example.myapplication.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "financial_exits")
data class FinancialExit(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val timestamp: Long = 0,
    val description: String = "",
    val amount: Double = 0.0,
    val paymentMethod: PaymentMethod = PaymentMethod.CASH,
    val category: String? = null, // Expense category (Rent, Salary, Inventory Purchase, etc.)
    val cashRegisterId: Long = 0,
    val isCancelled: Boolean = false
)
