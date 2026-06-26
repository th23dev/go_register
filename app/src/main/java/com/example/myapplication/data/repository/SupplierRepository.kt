package com.example.myapplication.data.repository

import com.example.myapplication.data.dao.SupplierDao
import com.example.myapplication.data.model.Supplier
import com.example.myapplication.data.remote.FirestoreService
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SupplierRepository @Inject constructor(
    private val supplierDao: SupplierDao,
    private val firestoreService: FirestoreService
) {
    fun getAllSuppliers(): Flow<List<Supplier>> = supplierDao.getAllSuppliers()

    suspend fun insertSupplier(supplier: Supplier) {
        val id = supplierDao.insertSupplier(supplier)
        firestoreService.saveSupplier(supplier.copy(id = id))
    }

    suspend fun deleteSupplier(supplier: Supplier) {
        supplierDao.deleteSupplier(supplier)
        firestoreService.deleteSupplier(supplier.id)
    }
}
