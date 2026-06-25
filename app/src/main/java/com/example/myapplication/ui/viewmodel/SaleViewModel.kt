package com.example.myapplication.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.data.model.PaymentMethod
import com.example.myapplication.data.model.Product
import com.example.myapplication.data.model.Sale
import com.example.myapplication.data.model.SaleItem
import com.example.myapplication.data.repository.SaleRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SaleViewModel @Inject constructor(
    private val repository: SaleRepository
) : ViewModel() {

    private val _cartItems = MutableStateFlow<List<CartItem>>(emptyList())
    val cartItems: StateFlow<List<CartItem>> = _cartItems.asStateFlow()

    fun addToCart(product: Product, quantity: Double) {
        val currentList = _cartItems.value.toMutableList()
        val existingIndex = currentList.indexOfFirst { it.product.id == product.id }
        
        if (existingIndex >= 0) {
            val existingItem = currentList[existingIndex]
            val newQuantity = existingItem.quantity + quantity
            
            // Check if new quantity exceeds available stock
            if (newQuantity <= product.stockQuantity) {
                currentList[existingIndex] = existingItem.copy(quantity = newQuantity)
            }
        } else {
            // Check if quantity exceeds available stock
            if (quantity <= product.stockQuantity) {
                currentList.add(CartItem(product, quantity))
            }
        }
        _cartItems.value = currentList
    }

    fun removeFromCart(productId: Long) {
        _cartItems.value = _cartItems.value.filter { it.product.id != productId }
    }

    fun clearCart() {
        _cartItems.value = emptyList()
    }

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    fun clearError() {
        _error.value = null
    }

    fun checkout(paymentMethod: PaymentMethod, userId: Long, cashRegisterId: Long) {
        val items = _cartItems.value
        if (items.isEmpty()) return

        viewModelScope.launch {
            try {
                val total = items.sumOf { it.product.sellingPrice * it.quantity }
                val sale = Sale(
                    timestamp = System.currentTimeMillis(),
                    totalAmount = total,
                    finalAmount = total,
                    paymentMethod = paymentMethod,
                    userId = userId,
                    cashRegisterId = cashRegisterId
                )

                val saleItems = items.map { cartItem ->
                    SaleItem(
                        saleId = 0, // Handled by repository/dao transaction
                        productId = cartItem.product.id,
                        quantity = cartItem.quantity,
                        unitPrice = cartItem.product.sellingPrice,
                        subtotal = cartItem.product.sellingPrice * cartItem.quantity
                    )
                }

                repository.completeSale(sale, saleItems)
                clearCart()
            } catch (e: Exception) {
                _error.value = e.message ?: "Erro desconhecido ao finalizar venda"
            }
        }
    }
}

data class CartItem(
    val product: Product,
    val quantity: Double
)
