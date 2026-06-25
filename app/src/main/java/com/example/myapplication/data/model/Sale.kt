package com.example.myapplication.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "sales")
data class Sale(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val timestamp: Long,
    val totalAmount: Double,
    val discount: Double = 0.0,
    val finalAmount: Double,
    val paymentMethod: PaymentMethod,
    val userId: Long, // Operator who made the sale
    val cashRegisterId: Long, // ID of the open cash register session
    val isCancelled: Boolean = false
)

enum class PaymentMethod {
    CASH, PIX, DEBIT_CARD, CREDIT_CREDIT
}
