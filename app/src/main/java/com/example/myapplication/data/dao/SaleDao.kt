package com.example.myapplication.data.dao

import androidx.room.*
import com.example.myapplication.data.model.Sale
import com.example.myapplication.data.model.SaleItem
import kotlinx.coroutines.flow.Flow

@Dao
interface SaleDao {
    @Insert
    suspend fun insertSale(sale: Sale): Long

    @Insert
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
}
