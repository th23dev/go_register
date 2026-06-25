package com.example.myapplication.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "financial_exits")
data class FinancialExit(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val timestamp: Long,
    val description: String,
    val amount: Double,
    val paymentMethod: PaymentMethod = PaymentMethod.CASH,
    val category: String? = null, // Expense category (Rent, Salary, Inventory Purchase, etc.)
    val cashRegisterId: Long,
    val isCancelled: Boolean = false
)
