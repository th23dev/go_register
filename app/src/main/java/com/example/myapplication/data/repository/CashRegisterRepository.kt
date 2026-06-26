package com.example.myapplication.data.repository

import com.example.myapplication.data.dao.CashRegisterDao
import com.example.myapplication.data.model.CashRegister
import com.example.myapplication.data.model.FinancialEntry
import com.example.myapplication.data.model.FinancialExit
import com.example.myapplication.data.remote.FirestoreService
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CashRegisterRepository @Inject constructor(
    private val cashRegisterDao: CashRegisterDao,
    private val firestoreService: FirestoreService
) {
    fun getOpenRegister(): Flow<CashRegister?> = cashRegisterDao.getOpenRegister()

    suspend fun openRegister(initialBalance: Double, userId: Long) {
        val register = CashRegister(
            openingTimestamp = System.currentTimeMillis(),
            initialBalance = initialBalance,
            userId = userId,
            isOpen = true
        )
        val generatedId = cashRegisterDao.openRegister(register)
        firestoreService.saveRegister(register.copy(id = generatedId))
    }

    suspend fun closeRegister(register: CashRegister, closingBalance: Double) {
        val closedRegister = register.copy(
            closingTimestamp = System.currentTimeMillis(),
            closingBalance = closingBalance,
            isOpen = false
        )
        cashRegisterDao.updateRegister(closedRegister)
        firestoreService.saveRegister(closedRegister)
    }

    suspend fun addEntry(entry: FinancialEntry) {
        val id = cashRegisterDao.insertFinancialEntry(entry)
        firestoreService.saveEntry(entry.copy(id = id))
    }

    suspend fun addExit(exit: FinancialExit) {
        val id = cashRegisterDao.insertFinancialExit(exit)
        firestoreService.saveExit(exit.copy(id = id))
    }

    fun getEntries(registerId: Long): Flow<List<FinancialEntry>> = cashRegisterDao.getEntriesForRegister(registerId)

    fun getExits(registerId: Long): Flow<List<FinancialExit>> = cashRegisterDao.getExitsForRegister(registerId)

    fun getRecentEntries(limit: Int): Flow<List<FinancialEntry>> = cashRegisterDao.getRecentEntries(limit)

    fun getRecentExits(limit: Int): Flow<List<FinancialExit>> = cashRegisterDao.getRecentExits(limit)

    suspend fun cancelEntry(entryId: Long) {
        cashRegisterDao.cancelEntry(entryId)
        firestoreService.updateEntryStatus(entryId, true)
    }

    suspend fun cancelExit(exitId: Long) {
        cashRegisterDao.cancelExit(exitId)
        firestoreService.updateExitStatus(exitId, true)
    }

    fun getEntriesForDay(timestamp: Long): Flow<List<FinancialEntry>> = cashRegisterDao.getEntriesFromTimestamp(timestamp)

    fun getExitsForDay(timestamp: Long): Flow<List<FinancialExit>> = cashRegisterDao.getExitsFromTimestamp(timestamp)

    fun getAllRegisters(): Flow<List<CashRegister>> = cashRegisterDao.getAllRegisters()

    fun getAllRegistersWithReports(): Flow<List<com.example.myapplication.data.dao.CashRegisterReport>> = 
        cashRegisterDao.getAllRegistersWithReports()
}
