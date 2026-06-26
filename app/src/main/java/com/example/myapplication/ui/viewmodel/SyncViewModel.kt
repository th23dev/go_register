package com.example.myapplication.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.data.dao.*
import com.example.myapplication.data.remote.FirestoreService
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SyncViewModel @Inject constructor(
    private val firestoreService: FirestoreService,
    private val productDao: ProductDao,
    private val categoryDao: CategoryDao,
    private val supplierDao: SupplierDao,
    private val cashRegisterDao: CashRegisterDao,
    private val saleDao: SaleDao
) : ViewModel() {

    private val _syncState = MutableStateFlow<SyncState>(SyncState.Idle)
    val syncState: StateFlow<SyncState> = _syncState

    init {
        startRealtimeSync()
    }

    private fun startRealtimeSync() {
        viewModelScope.launch {
            // Observe Products (Stock updates, price changes, new items)
            launch {
                firestoreService.observeProducts().collectLatest { products ->
                    products.forEach { 
                        try {
                            productDao.insertProduct(it) 
                        } catch (e: Exception) {
                            // Skip products with missing categories/suppliers for now
                            android.util.Log.e("Sync", "Failed to sync product ${it.name}: ${e.message}")
                        }
                    }
                }
            }

            // Observe Categories
            launch {
                firestoreService.observeCategories().collectLatest { categories ->
                    categories.forEach { categoryDao.insertCategory(it) }
                }
            }

            // Observe Cash Registers
            launch {
                firestoreService.observeRegisters().collectLatest { registers ->
                    registers.forEach { 
                        try {
                            cashRegisterDao.openRegister(it) 
                        } catch (e: Exception) {
                            android.util.Log.e("Sync", "Failed to sync register: ${e.message}")
                        }
                    }
                }
            }
            
            // Observe Entries
            launch {
                firestoreService.observeEntries().collectLatest { entries ->
                    entries.forEach { 
                        try {
                            cashRegisterDao.insertFinancialEntry(it) 
                        } catch (e: Exception) {
                            android.util.Log.e("Sync", "Failed to sync entry: ${e.message}")
                        }
                    }
                }
            }

            // Observe Exits
            launch {
                firestoreService.observeExits().collectLatest { exits ->
                    exits.forEach { 
                        try {
                            cashRegisterDao.insertFinancialExit(it) 
                        } catch (e: Exception) {
                            android.util.Log.e("Sync", "Failed to sync exit: ${e.message}")
                        }
                    }
                }
            }

            // Observe Sales (New!)
            launch {
                firestoreService.observeSales().collectLatest { firestoreSales ->
                    firestoreSales.forEach { fs ->
                        try {
                            val saleId = fs.sale.id
                            // 1. Insert/Update the sale itself
                            saleDao.insertSale(fs.sale)
                            // 2. Insert/Update the items for this sale
                            saleDao.insertSaleItems(fs.items.map { it.copy(saleId = saleId) })
                        } catch (e: Exception) {
                            android.util.Log.e("Sync", "Failed to sync sale: ${e.message}")
                        }
                    }
                }
            }
        }
    }

    fun syncFromCloud() {
        viewModelScope.launch {
            _syncState.value = SyncState.Loading
            try {
                // Manual pull for everything
                val categories = firestoreService.getAllCategories()
                categories.forEach { try { categoryDao.insertCategory(it) } catch (e: Exception) {} }

                val suppliers = firestoreService.getAllSuppliers()
                suppliers.forEach { try { supplierDao.insertSupplier(it) } catch (e: Exception) {} }

                val products = firestoreService.getAllProducts()
                products.forEach { try { productDao.insertProduct(it) } catch (e: Exception) {} }

                firestoreService.getAllRegisters().forEach { try { cashRegisterDao.openRegister(it) } catch (e: Exception) {} }
                firestoreService.getAllEntries().forEach { try { cashRegisterDao.insertFinancialEntry(it) } catch (e: Exception) {} }
                firestoreService.getAllExits().forEach { try { cashRegisterDao.insertFinancialExit(it) } catch (e: Exception) {} }

                // 6. Sync All Sales manually
                firestoreService.getAllSales().forEach { fs ->
                    try {
                        saleDao.insertSale(fs.sale)
                        saleDao.insertSaleItems(fs.items.map { it.copy(saleId = fs.sale.id) })
                    } catch (e: Exception) {}
                }

                _syncState.value = SyncState.Success
            } catch (e: Exception) {
                _syncState.value = SyncState.Error(e.localizedMessage ?: "Erro desconhecido")
            }
        }
    }

    fun clearState() {
        _syncState.value = SyncState.Idle
    }

    fun pushAllToCloud() {
        viewModelScope.launch {
            _syncState.value = SyncState.Loading
            try {
                categoryDao.getAllCategories().first().forEach { firestoreService.saveCategory(it) }
                supplierDao.getAllSuppliers().first().forEach { firestoreService.saveSupplier(it) }
                productDao.getAllProducts().first().forEach { firestoreService.saveProduct(it) }
                
                _syncState.value = SyncState.Success
            } catch (e: Exception) {
                _syncState.value = SyncState.Error(e.localizedMessage ?: "Erro no upload")
            }
        }
    }
}

sealed class SyncState {
    object Idle : SyncState()
    object Loading : SyncState()
    object Success : SyncState()
    data class Error(val message: String) : SyncState()
}
