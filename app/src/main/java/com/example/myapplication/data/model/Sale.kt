package com.example.myapplication.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "sales")
data class Sale(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val timestamp: Long = 0,
    val totalAmount: Double = 0.0,
    val discount: Double = 0.0,
    val finalAmount: Double = 0.0,
    val paymentMethod: PaymentMethod = PaymentMethod.CASH,
    val userId: Long = 0, // Operator who made the sale
    val cashRegisterId: Long = 0, // ID of the open cash register session
    val isCancelled: Boolean = false
)

enum class PaymentMethod {
    CASH, PIX, DEBIT_CARD, CREDIT_CREDIT
}
