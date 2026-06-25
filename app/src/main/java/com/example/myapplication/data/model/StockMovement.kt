package com.example.myapplication.data.model

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "stock_movements",
    foreignKeys = [
        ForeignKey(
            entity = Product::class,
            parentColumns = ["id"],
            childColumns = ["productId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("productId")]
)
data class StockMovement(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val productId: Long,
    val timestamp: Long,
    val quantity: Double, // Positive for entry, negative for exit
    val type: MovementType,
    val reason: String? = null // e.g., "Sale #123", "Manual adjustment", "Supplier Purchase"
)

enum class MovementType {
    ENTRY, EXIT, ADJUSTMENT
}
