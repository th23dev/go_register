package com.example.myapplication.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "cash_register")
data class CashRegister(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val openingTimestamp: Long = 0,
    val closingTimestamp: Long? = null,
    val initialBalance: Double = 0.0,
    val closingBalance: Double? = null,
    val userId: Long = 0, // Operator who opened
    val isOpen: Boolean = true
)
