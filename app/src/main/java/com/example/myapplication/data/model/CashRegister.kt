package com.example.myapplication.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "cash_register")
data class CashRegister(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val openingTimestamp: Long,
    val closingTimestamp: Long? = null,
    val initialBalance: Double,
    val closingBalance: Double? = null,
    val userId: Long, // Operator who opened
    val isOpen: Boolean = true
)
