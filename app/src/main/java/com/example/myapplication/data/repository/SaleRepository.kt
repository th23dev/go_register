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
        // 1. Check stock for all items first
        items.forEach { item ->
            val product = productDao.getProductById(item.productId)
            if (product == null || product.stockQuantity < item.quantity) {
                throw IllegalStateException("Estoque insuficiente para ${product?.name ?: "Produto #${item.productId}"}")
            }
        }

        // 2. Insert sale and items
        saleDao.completeSale(sale, items)

        // 3. Update stock and record movement for each item
        items.forEach { item ->
            val rows = productDao.updateStock(item.productId, -item.quantity)
            if (rows == 0) {
                throw IllegalStateException("Falha ao atualizar estoque. Estoque insuficiente para o item ${item.productId}")
            }
            
            stockMovementDao.insertMovement(
                StockMovement(
                    productId = item.productId,
                    timestamp = System.currentTimeMillis(),
                    quantity = -item.quantity,
                    type = MovementType.EXIT,
                    reason = "Venda"
                )
            )
        }
    }

    fun getSalesForDay(timestamp: Long): Flow<List<Sale>> = saleDao.getSalesFromTimestamp(timestamp)

    fun getRecentSales(limit: Int): Flow<List<Sale>> = saleDao.getRecentSales(limit)

    fun getRecentSalesWithProductNames(limit: Int): Flow<List<com.example.myapplication.data.dao.SaleWithProductNames>> = 
        saleDao.getRecentSalesWithProductNames(limit)

    suspend fun getSalesInRangeWithProducts(startTime: Long, endTime: Long): List<com.example.myapplication.data.dao.SaleWithProductNames> =
        saleDao.getSalesInRangeWithProducts(startTime, endTime)

    suspend fun cancelSale(saleId: Long) {
        // 1. Mark sale as cancelled
        saleDao.cancelSale(saleId)

        // 2. Revert stock
        val items = saleDao.getItemsForSale(saleId)
        items.forEach { item ->
            productDao.updateStock(item.productId, item.quantity)
            stockMovementDao.insertMovement(
                StockMovement(
                    productId = item.productId,
                    timestamp = System.currentTimeMillis(),
                    quantity = item.quantity,
                    type = MovementType.ENTRY,
                    reason = "Sale Cancelled (#$saleId)"
                )
            )
        }
    }
}
