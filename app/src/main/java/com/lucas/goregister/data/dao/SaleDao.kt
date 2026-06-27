package com.lucas.goregister.data.dao

import androidx.room.*
import com.lucas.goregister.data.model.Sale
import com.lucas.goregister.data.model.SaleItem
import kotlinx.coroutines.flow.Flow

@Dao
interface SaleDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSale(sale: Sale): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSaleItems(items: List<SaleItem>)

    @Transaction
    suspend fun completeSale(sale: Sale, items: List<SaleItem>) {
        val saleId = insertSale(sale)
        val itemsWithId = items.map { it.copy(saleId = saleId) }
        insertSaleItems(itemsWithId)
    }

    @Query("SELECT * FROM sales WHERE timestamp >= :startOfDay")
    fun getSalesFromTimestamp(startOfDay: Long): Flow<List<Sale>>

    @Query("SELECT * FROM sales ORDER BY timestamp DESC LIMIT :limit")
    fun getRecentSales(limit: Int): Flow<List<Sale>>

    @Query("SELECT * FROM sales WHERE timestamp >= :startTime AND timestamp <= :endTime")
    suspend fun getSalesInRange(startTime: Long, endTime: Long): List<Sale>

    @Query("""
        SELECT s.*, GROUP_CONCAT(CAST(si.quantity AS INTEGER) || 'x ' || p.name, ', ') as productNames
        FROM sales s 
        LEFT JOIN sale_items si ON s.id = si.saleId 
        LEFT JOIN products p ON si.productId = p.id 
        WHERE s.timestamp >= :startTime AND s.timestamp <= :endTime
        GROUP BY s.id 
        ORDER BY s.timestamp ASC
    """)
    suspend fun getSalesInRangeWithProducts(startTime: Long, endTime: Long): List<SaleWithProductNames>

    @Query("UPDATE sales SET isCancelled = 1 WHERE id = :saleId")
    suspend fun cancelSale(saleId: Long)

    @Query("SELECT * FROM sale_items WHERE saleId = :saleId")
    suspend fun getItemsForSale(saleId: Long): List<SaleItem>

    @Query("""
        SELECT s.*, GROUP_CONCAT(CAST(si.quantity AS INTEGER) || 'x ' || p.name, ', ') as productNames
        FROM sales s 
        LEFT JOIN sale_items si ON s.id = si.saleId 
        LEFT JOIN products p ON si.productId = p.id 
        GROUP BY s.id 
        ORDER BY s.timestamp DESC 
        LIMIT :limit
    """)
    fun getRecentSalesWithProductNames(limit: Int): Flow<List<SaleWithProductNames>>
}

data class SaleWithProductNames(
    @Embedded val sale: Sale,
    val productNames: String?
)

