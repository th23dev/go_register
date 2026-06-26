package com.lucas.goregister.data.repository

import com.lucas.goregister.data.dao.ProductDao
import com.lucas.goregister.data.dao.StockMovementDao
import com.lucas.goregister.data.model.MovementType
import com.lucas.goregister.data.model.Product
import com.lucas.goregister.data.model.StockMovement
import com.lucas.goregister.data.remote.FirestoreService
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ProductRepository @Inject constructor(
    private val productDao: ProductDao,
    private val stockMovementDao: StockMovementDao,
    private val firestoreService: FirestoreService
) {
    fun getAllProducts(): Flow<List<Product>> = productDao.getAllProducts()

    fun getLowStockProducts(): Flow<List<Product>> = productDao.getLowStockProducts()

    suspend fun getProductByBarcode(barcode: String) = productDao.getProductByBarcode(barcode)

    suspend fun insertProduct(product: Product) {
        val id = productDao.insertProduct(product)
        firestoreService.saveProduct(product.copy(id = id))
    }

    suspend fun updateProduct(product: Product) {
        productDao.updateProduct(product)
        firestoreService.saveProduct(product)
    }

    suspend fun deleteProduct(product: Product) {
        productDao.deleteProduct(product)
        firestoreService.deleteProduct(product.id)
    }

    suspend fun addStock(productId: Long, quantity: Double, reason: String?) {
        productDao.updateStock(productId, quantity)
        productDao.getProductById(productId)?.let {
            firestoreService.saveProduct(it)
        }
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
        productDao.getProductById(productId)?.let {
            firestoreService.saveProduct(it)
        }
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

