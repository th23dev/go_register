package com.example.myapplication.data.repository

import com.example.myapplication.data.dao.ProductDao
import com.example.myapplication.data.dao.SaleDao
import com.example.myapplication.data.dao.StockMovementDao
import com.example.myapplication.data.model.*
import com.example.myapplication.data.remote.FirestoreService
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SaleRepository @Inject constructor(
    private val saleDao: SaleDao,
    private val productDao: ProductDao,
    private val stockMovementDao: StockMovementDao,
    private val firestoreService: FirestoreService
) {
    suspend fun completeSale(sale: Sale, items: List<SaleItem>) {
        // 1. Check stock for all items first
        items.forEach { item ->
            val product = productDao.getProductById(item.productId)
            if (product == null || product.stockQuantity < item.quantity) {
                throw IllegalStateException("Estoque insuficiente para ${product?.name ?: "Produto #${item.productId}"}")
            }
        }

        // 2. Insert sale locally and get generated ID
        val saleId = saleDao.insertSale(sale)
        val itemsWithId = items.map { it.copy(saleId = saleId) }
        saleDao.insertSaleItems(itemsWithId)
        
        val finalSale = sale.copy(id = saleId)

        // 3. Push to Firestore
        firestoreService.saveSale(finalSale, itemsWithId)

        // 4. Update stock and record movement for each item
        items.forEach { item ->
            val rows = productDao.updateStock(item.productId, -item.quantity)
            if (rows == 0) {
                throw IllegalStateException("Falha ao atualizar estoque. Estoque insuficiente para o item ${item.productId}")
            }
            
            // Push updated product to Firestore
            productDao.getProductById(item.productId)?.let {
                firestoreService.saveProduct(it)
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
        // 1. Mark sale as cancelled locally
        saleDao.cancelSale(saleId)
        
        // 2. Update Firestore
        firestoreService.updateSaleStatus(saleId, true)

        // 3. Revert stock
        val items = saleDao.getItemsForSale(saleId)
        items.forEach { item ->
            productDao.updateStock(item.productId, item.quantity)
            
            // Push updated product to Firestore
            productDao.getProductById(item.productId)?.let {
                firestoreService.saveProduct(it)
            }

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
