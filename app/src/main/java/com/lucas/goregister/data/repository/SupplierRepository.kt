package com.lucas.goregister.data.repository

import com.lucas.goregister.data.dao.SupplierDao
import com.lucas.goregister.data.model.Supplier
import com.lucas.goregister.data.remote.FirestoreService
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

