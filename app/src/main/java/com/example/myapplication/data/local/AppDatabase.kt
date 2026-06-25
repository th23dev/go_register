package com.example.myapplication.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.example.myapplication.data.dao.*
import com.example.myapplication.data.model.*

@Database(
    entities = [
        User::class,
        Product::class,
        Category::class,
        Supplier::class,
        Sale::class,
        SaleItem::class,
        StockMovement::class,
        CashRegister::class,
        FinancialEntry::class,
        FinancialExit::class
    ],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {

    abstract fun userDao(): UserDao
    abstract fun productDao(): ProductDao
    abstract fun categoryDao(): CategoryDao
    abstract fun supplierDao(): SupplierDao
    abstract fun saleDao(): SaleDao
    abstract fun cashRegisterDao(): CashRegisterDao
    abstract fun stockMovementDao(): StockMovementDao
}
