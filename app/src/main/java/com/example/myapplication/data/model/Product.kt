package com.example.myapplication.data.model

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "products",
    indices = [Index("categoryId"), Index("supplierId"), Index("barcode")]
)
data class Product(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String = "",
    val barcode: String? = null,
    val categoryId: Long? = null,
    val supplierId: Long? = null,
    val costPrice: Double = 0.0,
    val sellingPrice: Double = 0.0,
    val stockQuantity: Double = 0.0,
    val minStockThreshold: Double = 5.0,
    val unit: String = "UN" // UN, KG, etc.
)
