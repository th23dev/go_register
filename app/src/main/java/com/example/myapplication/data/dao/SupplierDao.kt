package com.example.myapplication.data.dao

import androidx.room.*
import com.example.myapplication.data.model.Supplier
import kotlinx.coroutines.flow.Flow

@Dao
interface SupplierDao {
    @Query("SELECT * FROM suppliers")
    fun getAllSuppliers(): Flow<List<Supplier>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSupplier(supplier: Supplier): Long

    @Delete
    suspend fun deleteSupplier(supplier: Supplier)
}
