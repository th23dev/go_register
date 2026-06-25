package com.example.myapplication.data.repository

import com.example.myapplication.data.dao.ProductDao
import com.example.myapplication.data.dao.StockMovementDao
import com.example.myapplication.data.model.MovementType
import com.example.myapplication.data.model.Product
import com.example.myapplication.data.model.StockMovement
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ProductRepository @Inject constructor(
    private val productDao: ProductDao,
    private val stockMovementDao: StockMovementDao
) {
    fun getAllProducts(): Flow<List<Product>> = productDao.getAllProducts()

    fun getLowStockProducts(): Flow<List<Product>> = productDao.getLowStockProducts()

    suspend fun getProductByBarcode(barcode: String) = productDao.getProductByBarcode(barcode)

    suspend fun insertProduct(product: Product) = productDao.insertProduct(product)

    suspend fun updateProduct(product: Product) = productDao.updateProduct(product)

    suspend fun deleteProduct(product: Product) = productDao.deleteProduct(product)

    suspend fun addStock(productId: Long, quantity: Double, reason: String?) {
        productDao.updateStock(productId, quantity)
        stockMovementDao.insertMovement(
            StockMovement(
                productId = productId,
                timestamp = System.currentTimeMillis(),
                quantity = quantity,
                type = MovementType.ENTRY,
                reason = reason
            )
        )
    }

    suspend fun removeStock(productId: Long, quantity: Double, reason: String?) {
        productDao.updateStock(productId, -quantity)
        stockMovementDao.insertMovement(
            StockMovement(
                productId = productId,
                timestamp = System.currentTimeMillis(),
                quantity = -quantity,
                type = MovementType.EXIT,
                reason = reason
            )
        )
    }
}
