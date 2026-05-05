package com.example.menulive.viewmodel.customer.cart

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.menulive.data.model.CartItem
import com.example.menulive.data.repository.CartRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class CartUiState(
    val items: List<CartItem> = emptyList(),
    val totalAmount: Double = 0.0
)

class CartViewModel(
    private val cartRepository: CartRepository,
    private val customerId: String
) : ViewModel() {

    val uiState: StateFlow<CartUiState> = cartRepository.getCartItems(customerId)
        .map { items ->
            CartUiState(
                items = items,
                totalAmount = items.sumOf { it.subtotal }
            )
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = CartUiState()
        )

    fun addToCart(cartItem: CartItem) {
        viewModelScope.launch {
            cartRepository.addToCart(cartItem)
        }
    }

    fun updateQuantity(cartItem: CartItem, newQuantity: Int) {
        if (newQuantity <= 0) {
            removeFromCart(cartItem)
        } else {
            viewModelScope.launch {
                val updatedItem = cartItem.copy(
                    quantity = newQuantity,
                    subtotal = cartItem.unitPrice * newQuantity
                )
                cartRepository.updateCartItem(updatedItem)
            }
        }
    }

    fun removeFromCart(cartItem: CartItem) {
        viewModelScope.launch {
            cartRepository.removeFromCart(cartItem)
        }
    }

    fun clearCart() {
        viewModelScope.launch {
            cartRepository.clearCart(customerId)
        }
    }
}

class CartViewModelFactory(
    private val cartRepository: CartRepository,
    private val customerId: String
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(CartViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return CartViewModel(cartRepository, customerId) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
