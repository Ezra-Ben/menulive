package com.example.menulive.viewmodel.customer.cart

import androidx.compose.runtime.*
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.menulive.data.model.*
import com.example.menulive.data.repository.CartRepository
import com.example.menulive.data.repository.OrderRepository
import com.example.menulive.data.repository.UserRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.Date
import java.util.UUID

data class CartUiState(
    val items: List<CartItem> = emptyList(),
    val totalAmount: Double = 0.0,
    val canCheckout: Boolean = false
)

class CartViewModel(
    private val cartRepository: CartRepository,
    private val orderRepository: OrderRepository,
    private val userRepository: UserRepository,
    private val restaurantId: String,
    private val customerId: String
) : ViewModel() {

    var orderType by mutableStateOf(OrderType.PICKUP)
        private set

    var deliveryAddress by mutableStateOf("")
        private set


    private var currentCart: Cart? = null


    private val _uiState = MutableStateFlow(CartUiState())
    val uiState: StateFlow<CartUiState> = _uiState.asStateFlow()

    private val _savedAddress = MutableStateFlow("")
    val savedAddress: StateFlow<String> = _savedAddress.asStateFlow()

    init {
        viewModelScope.launch {

            val cart = cartRepository.getOrCreateCart(customerId,restaurantId)
            currentCart = cart


            cartRepository.getCartItems(cart.cartId)
                .map { items ->
                    CartUiState(
                        items = items,
                        totalAmount = items.sumOf { it.subtotal },
                        canCheckout = items.isNotEmpty()
                    )
                }
                .collect { state ->
                    _uiState.value = state
                }
            viewModelScope.launch {
                userRepository.getUser(customerId)
                    .filterNotNull()
                    .collect { user ->
                        _savedAddress.value = user.savedAddress ?: ""
                    }
            }
        }
    }

    fun addItem(menuItem: MenuItem) {
        val cart = currentCart ?: return
        viewModelScope.launch {
            val existing = uiState.value.items
                .find { it.menuItemId == menuItem.menuItemId }

            if (existing != null) {
                cartRepository.updateCartItem(
                    existing.copy(quantity = existing.quantity + 1)
                )
            } else {
                cartRepository.addToCart(
                    CartItem(
                        cartItemId = UUID.randomUUID().toString(),
                        cartId = cart.cartId,
                        menuItemId = menuItem.menuItemId,
                        name = menuItem.name,
                        unitPrice = menuItem.price,
                        quantity = 1
                    )
                )
            }
        }
    }

    fun incrementQuantity(cartItem: CartItem) {
        viewModelScope.launch {
            cartRepository.updateCartItem(
                cartItem.copy(quantity = cartItem.quantity + 1)
            )
        }
    }

    fun decrementQuantity(cartItem: CartItem) {
        viewModelScope.launch {
            if (cartItem.quantity <= 1) {
                cartRepository.removeFromCart(cartItem)
            } else {
                cartRepository.updateCartItem(
                    cartItem.copy(quantity = cartItem.quantity - 1)
                )
            }
        }
    }

    fun removeFromCart(cartItem: CartItem) {
        viewModelScope.launch {
            cartRepository.removeFromCart(cartItem)
        }
    }

    fun updateOrderType(type: OrderType) {
        orderType = type
    }

    fun updateAddress(newAddress: String) {
        deliveryAddress = newAddress
    }

    fun placeOrder() {
        val cart = currentCart ?: return
        val currentItems = uiState.value.items
        if (currentItems.isEmpty()) return

        viewModelScope.launch {
            val orderId = UUID.randomUUID().toString()

            val order = Order(
                orderId = orderId,
                restaurantId = cart.restaurantId,
                customerId = customerId,
                orderStatus = OrderStatus.PENDING,
                orderType = orderType,
                placedAt = Date(),
                statusHistory = listOf(StatusUpdate(OrderStatus.PENDING, Date()))
            )

            val orderItems = currentItems.map { cartItem ->
                OrderItem(
                    orderItemId = UUID.randomUUID().toString(),
                    orderId = orderId,
                    menuItemId = cartItem.menuItemId,
                    name = cartItem.name,
                    unitPrice = cartItem.unitPrice,
                    quantity = cartItem.quantity
                )
            }

            orderRepository.placeOrder(order, orderItems)
            cartRepository.clearCart(cart.cartId)
        }
    }
}

class CartViewModelFactory(
    private val cartRepository: CartRepository,
    private val orderRepository: OrderRepository,
    private val userRepository: UserRepository,
    private val restaurantId: String,
    private val customerId: String
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(CartViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return CartViewModel(cartRepository, orderRepository,userRepository,restaurantId, customerId   ) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}