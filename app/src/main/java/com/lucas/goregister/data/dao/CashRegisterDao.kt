package com.lucas.goregister.data.dao

import androidx.room.*
import com.lucas.goregister.data.model.CashRegister
import com.lucas.goregister.data.model.FinancialEntry
import com.lucas.goregister.data.model.FinancialExit
import kotlinx.coroutines.flow.Flow

@Dao
interface CashRegisterDao {
    @Query("SELECT * FROM cash_register WHERE isOpen = 1 LIMIT 1")
    fun getOpenRegister(): Flow<CashRegister?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun openRegister(register: CashRegister): Long

    @Update
    suspend fun updateRegister(register: CashRegister)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFinancialEntry(entry: FinancialEntry): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFinancialExit(exit: FinancialExit): Long

    @Query("SELECT * FROM financial_entries WHERE cashRegisterId = :registerId")
    fun getEntriesForRegister(registerId: Long): Flow<List<FinancialEntry>>

    @Query("SELECT * FROM financial_exits WHERE cashRegisterId = :registerId")
    fun getExitsForRegister(registerId: Long): Flow<List<FinancialExit>>

    @Query("SELECT * FROM financial_entries ORDER BY timestamp DESC LIMIT :limit")
    fun getRecentEntries(limit: Int): Flow<List<FinancialEntry>>

    @Query("SELECT * FROM financial_exits ORDER BY timestamp DESC LIMIT :limit")
    fun getRecentExits(limit: Int): Flow<List<FinancialExit>>

    @Query("UPDATE financial_entries SET isCancelled = 1 WHERE id = :entryId")
    suspend fun cancelEntry(entryId: Long)

    @Query("UPDATE financial_exits SET isCancelled = 1 WHERE id = :exitId")
    suspend fun cancelExit(exitId: Long)

    @Query("SELECT * FROM financial_entries WHERE timestamp >= :timestamp")
    fun getEntriesFromTimestamp(timestamp: Long): Flow<List<FinancialEntry>>

    @Query("SELECT * FROM financial_exits WHERE timestamp >= :timestamp")
    fun getExitsFromTimestamp(timestamp: Long): Flow<List<FinancialExit>>

    @Query("SELECT * FROM cash_register ORDER BY openingTimestamp DESC")
    fun getAllRegisters(): Flow<List<CashRegister>>

    @Transaction
    @Query("""
        SELECT cr.*, 
          (SELECT SUM(finalAmount) FROM sales WHERE cashRegisterId = cr.id AND isCancelled = 0) as totalSales,
          (SELECT SUM(amount) FROM financial_entries WHERE cashRegisterId = cr.id AND isCancelled = 0) as totalEntries,
          (SELECT SUM(amount) FROM financial_exits WHERE cashRegisterId = cr.id AND isCancelled = 0) as totalExits
        FROM cash_register cr
        ORDER BY openingTimestamp DESC
    """)
    fun getAllRegistersWithReports(): Flow<List<CashRegisterReport>>
}

data class CashRegisterReport(
    @Embedded val register: CashRegister,
    val totalSales: Double?,
    val totalEntries: Double?,
    val totalExits: Double?
) {
    val totalMovement: Double get() = (totalSales ?: 0.0) + (totalEntries ?: 0.0) - (totalExits ?: 0.0)
    val expectedBalance: Double get() = register.initialBalance + totalMovement
}

