package com.lucas.goregister.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.lucas.goregister.data.model.StockMovement
import kotlinx.coroutines.flow.Flow

@Dao
interface StockMovementDao {
    @Query("SELECT * FROM stock_movements WHERE productId = :productId ORDER BY timestamp DESC")
    fun getMovementsForProduct(productId: Long): Flow<List<StockMovement>>

    @Query("SELECT * FROM stock_movements ORDER BY timestamp DESC")
    fun getAllMovements(): Flow<List<StockMovement>>

    @Insert
    suspend fun insertMovement(movement: StockMovement)
}

