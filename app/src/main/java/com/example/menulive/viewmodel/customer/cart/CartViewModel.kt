package com.example.menulive.viewmodel.customer.cart

import androidx.compose.runtime.*
import androidx.lifecycle.ViewModel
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
    val totalAmount: Int = 0,
    val canCheckout: Boolean = false
)

class CartViewModel(
    private val cartRepository: CartRepository,
    private val orderRepository: OrderRepository,
    private val userRepository: UserRepository,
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
            userRepository.syncUser(customerId).collect()
        }
        viewModelScope.launch {
            val cart = cartRepository.getOrCreateCart(customerId)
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
        }
        viewModelScope.launch {
            userRepository.getUser(customerId)
                .filterNotNull()
                .collect { user ->
                    _savedAddress.value = user.savedAddress ?: ""
                }
        }
    }

    fun addItem(menuItem: MenuItem, quantity: Int = 1) {
        val cart = currentCart ?: return
        viewModelScope.launch {
            // Check DB directly for existing item
            val existing = cartRepository.getCartItem(cart.cartId, menuItem.menuItemId)

            if (existing != null) {
                cartRepository.updateCartItem(
                    existing.copy(quantity = existing.quantity + quantity)
                )
            } else {
                cartRepository.addToCart(
                    CartItem(
                        cartId = cart.cartId,
                        menuItemId = menuItem.menuItemId,
                        restaurantId = menuItem.restaurantId,
                        name = menuItem.name,
                        unitPrice = menuItem.price,
                        quantity = quantity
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

    fun placeOrder() {
        val cart = currentCart ?: return
        val currentItems = uiState.value.items
        if (currentItems.isEmpty()) return

        viewModelScope.launch {
            val itemsByRestaurant = currentItems.groupBy { it.restaurantId }

            itemsByRestaurant.forEach { (restaurantId, items) ->
                val orderId = UUID.randomUUID().toString()

                val order = Order(
                    orderId = orderId,
                    restaurantId = restaurantId,
                    customerId = customerId,
                    orderStatus = OrderStatus.PENDING,
                    orderType = orderType,
                    placedAt = Date(),
                    statusHistory = listOf(StatusUpdate(OrderStatus.PENDING, Date()))
                )

                val orderItems = items.map { cartItem ->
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
            }

            cartRepository.clearCart(cart.cartId)
        }
    }
}
