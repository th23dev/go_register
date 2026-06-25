package com.example.myapplication.di

import android.content.Context
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.myapplication.data.local.AppDatabase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton


@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideAppDatabase(@ApplicationContext context: Context): AppDatabase {
        return Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            "cash_inventory_db"
        ).fallbackToDestructiveMigration()
        .addCallback(object : RoomDatabase.Callback() {
            override fun onCreate(db: SupportSQLiteDatabase) {
                super.onCreate(db)
                // Insert default admin user
                db.execSQL("INSERT INTO users (username, passwordHash, role, isActive) VALUES ('admin', 'admin', 'ADMIN', 1)")
            }
        }).build()
    }



    @Provides
    fun provideUserDao(db: AppDatabase) = db.userDao()

    @Provides
    fun provideProductDao(db: AppDatabase) = db.productDao()

    @Provides
    fun provideCategoryDao(db: AppDatabase) = db.categoryDao()

    @Provides
    fun provideSupplierDao(db: AppDatabase) = db.supplierDao()

    @Provides
    fun provideSaleDao(db: AppDatabase) = db.saleDao()

    @Provides
    fun provideCashRegisterDao(db: AppDatabase) = db.cashRegisterDao()

    @Provides
    fun provideStockMovementDao(db: AppDatabase) = db.stockMovementDao()
}
