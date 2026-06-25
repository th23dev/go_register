package com.example.myapplication.data.repository

import com.example.myapplication.data.dao.ProductDao
import com.example.myapplication.data.dao.SaleDao
import com.example.myapplication.data.dao.StockMovementDao
import com.example.myapplication.data.model.*
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SaleRepository @Inject constructor(
    private val saleDao: SaleDao,
    private val productDao: ProductDao,
    private val stockMovementDao: StockMovementDao
) {
    suspend fun completeSale(sale: Sale, items: List<SaleItem>) {
        // 1. Insert sale and items
        saleDao.completeSale(sale, items)

        // 2. Update stock and record movement for each item
        items.forEach { item ->
            productDao.updateStock(item.productId, -item.quantity)
            stockMovementDao.insertMovement(
                StockMovement(
                    productId = item.productId,
                    timestamp = System.currentTimeMillis(),
                    quantity = -item.quantity,
                    type = MovementType.EXIT,
                    reason = "Sale"
                )
            )
        }
    }

    fun getSalesForDay(timestamp: Long): Flow<List<Sale>> = saleDao.getSalesFromTimestamp(timestamp)

    fun getRecentSales(limit: Int): Flow<List<Sale>> = saleDao.getRecentSales(limit)
}
