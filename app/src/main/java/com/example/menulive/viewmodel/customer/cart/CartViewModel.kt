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

package com.example.menulive.viewmodel.customer.restaurant

import androidx.compose.runtime.*
import androidx.lifecycle.ViewModel
import com.example.menulive.data.model.Cart
import com.example.menulive.data.model.CartItem
import com.example.menulive.data.model.MenuItem
import com.example.menulive.data.model.Order
import com.example.menulive.data.model.OrderItem
import com.example.menulive.data.model.OrderStatus
import com.example.menulive.data.model.OrderType
import com.example.menulive.data.repository.local.OrderData
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class CartViewModel : ViewModel() {

    var cart by mutableStateOf(Cart(cartId = 1, customerId = 1))
        private set

    var orderType by mutableStateOf(OrderType.PICKUP)
        private set

    var deliveryAddress by mutableStateOf("Kampala Road, Nakasero")
        private set

    val cartTotal:Double get() = cart.items.sumOf { it.subtotal }

    val canCheckout: Boolean get() = cart.items.isNotEmpty()

    fun addItem(menuItem: MenuItem) {
        val currentItems = cart.items.toMutableList()
        val existingIndex = currentItems.indexOfFirst { it.menuItemId == menuItem.menuItemId }

        if (existingIndex != -1) {
            val item = currentItems[existingIndex]
            currentItems[existingIndex] = item.copy(quantity = item.quantity + 1)
        } else {
            currentItems.add(
                CartItem(
                    cartItemId = System.currentTimeMillis().toInt(),
                    menuItemId = menuItem.menuItemId,
                    restaurantId = menuItem.restaurantId,
                    name = menuItem.name,
                    unitPrice = menuItem.price,
                    quantity = 1,
                    addedAt = currentTime()

                )
            )
        }

        cart = cart.copy(items = currentItems)
    }

    fun incrementQuantity(cartItemId: Int) {
        val currentItems = cart.items.toMutableList()
        val index = currentItems.indexOfFirst { it.cartItemId == cartItemId }
        if (index != -1) {
            currentItems[index] = currentItems[index].copy(quantity = currentItems[index].quantity + 1)
            cart = cart.copy(items = currentItems)
        }
    }

    fun decrementQuantity(cartItemId: Int) {
        val currentItems = cart.items.toMutableList()
        val index = currentItems.indexOfFirst { it.cartItemId == cartItemId }
        if (index != -1 && currentItems[index].quantity > 1) {
            currentItems[index] = currentItems[index].copy(quantity = currentItems[index].quantity - 1)
            cart = cart.copy(items = currentItems)
        }
    }

    fun removeItem(cartItemId: Int) {
        val currentItems = cart.items.toMutableList()
        currentItems.removeAll { it.cartItemId == cartItemId }
        cart = cart.copy(items = currentItems)
    }

    fun updateOrderType(type: OrderType) {
        orderType = type
    }

    fun updateAddress(newAddress: String) {
        deliveryAddress = newAddress
    }

    fun placeOrder() {
        if (!canCheckout) return
        val orderitems=mutableListOf<OrderItem>()
        for(item in cart.items){
            val newOrderItem= item.cartItemToOrderItem()
            orderitems.add(newOrderItem)

        }
        val newOrder = Order(
            orderId = System.currentTimeMillis().toInt(),
            restaurantId = cart.items.first().restaurantId,
            customerId = cart.customerId,
            orderStatus = OrderStatus.PENDING,
            orderType = orderType,
            items = orderitems,
            placedAt = currentTime()

        )

        OrderData.orders.add(0, newOrder)
        cart = cart.copy(items = emptyList())

    }
    private fun currentTime(): String {
        return SimpleDateFormat(
            "MMM dd, yyyy h:mm a",
            Locale.getDefault()
        ).format(Date())
    }
}
