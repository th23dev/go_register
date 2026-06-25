package com.example.myapplication.data.repository

import com.example.myapplication.data.dao.SupplierDao
import com.example.myapplication.data.model.Supplier
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SupplierRepository @Inject constructor(
    private val supplierDao: SupplierDao
) {
    fun getAllSuppliers(): Flow<List<Supplier>> = supplierDao.getAllSuppliers()

    suspend fun insertSupplier(supplier: Supplier) = supplierDao.insertSupplier(supplier)

    suspend fun deleteSupplier(supplier: Supplier) = supplierDao.deleteSupplier(supplier)
}
