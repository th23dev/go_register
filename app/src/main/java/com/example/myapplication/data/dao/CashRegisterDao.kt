package com.example.myapplication.data.dao

import androidx.room.*
import com.example.myapplication.data.model.CashRegister
import com.example.myapplication.data.model.FinancialEntry
import com.example.myapplication.data.model.FinancialExit
import kotlinx.coroutines.flow.Flow

@Dao
interface CashRegisterDao {
    @Query("SELECT * FROM cash_register WHERE isOpen = 1 LIMIT 1")
    suspend fun getOpenRegister(): CashRegister?

    @Insert
    suspend fun openRegister(register: CashRegister)

    @Update
    suspend fun updateRegister(register: CashRegister)

    @Insert
    suspend fun insertFinancialEntry(entry: FinancialEntry)

    @Insert
    suspend fun insertFinancialExit(exit: FinancialExit)

    @Query("SELECT * FROM financial_entries WHERE cashRegisterId = :registerId")
    fun getEntriesForRegister(registerId: Long): Flow<List<FinancialEntry>>

    @Query("SELECT * FROM financial_exits WHERE cashRegisterId = :registerId")
    fun getExitsForRegister(registerId: Long): Flow<List<FinancialExit>>

    @Query("SELECT * FROM financial_entries ORDER BY timestamp DESC LIMIT :limit")
    fun getRecentEntries(limit: Int): Flow<List<FinancialEntry>>

    @Query("SELECT * FROM financial_exits ORDER BY timestamp DESC LIMIT :limit")
    fun getRecentExits(limit: Int): Flow<List<FinancialExit>>
}
