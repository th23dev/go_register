package com.example.myapplication.ui.viewmodel

import androidx.lifecycle.ViewModel
import com.example.myapplication.data.dao.StockMovementDao
import com.example.myapplication.data.model.StockMovement
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

@HiltViewModel
class StockMovementViewModel @Inject constructor(
    private val stockMovementDao: StockMovementDao
) : ViewModel() {
    val allMovements: Flow<List<StockMovement>> = stockMovementDao.getAllMovements()
    
    fun getMovementsForProduct(productId: Long) = stockMovementDao.getMovementsForProduct(productId)
}
