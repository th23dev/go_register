package com.example.myapplication.data.model

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "stock_movements",
    indices = [Index("productId")]
)
data class StockMovement(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val productId: Long = 0,
    val timestamp: Long = 0,
    val quantity: Double = 0.0, // Positive for entry, negative for exit
    val type: MovementType = MovementType.ENTRY,
    val reason: String? = null // e.g., "Sale #123", "Manual adjustment", "Supplier Purchase"
)

enum class MovementType {
    ENTRY, EXIT, ADJUSTMENT
}
