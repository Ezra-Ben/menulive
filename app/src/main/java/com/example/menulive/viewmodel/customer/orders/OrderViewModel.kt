package com.example.menulive.viewmodel.customer.orders

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.menulive.data.model.Order
import com.example.menulive.data.model.Restaurant
import com.example.menulive.data.repository.OrderRepository
import com.example.menulive.data.repository.RestaurantRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

data class OrderHistoryUiState(
    val orders: List<Order> = emptyList(),
    val restaurantsById: Map<String, Restaurant> = emptyMap()
)

class OrderHistoryViewModel(
    private val customerId: String,
    private val orderRepository: OrderRepository,
    private val restaurantRepository: RestaurantRepository
) : ViewModel() {

    val uiState: StateFlow<OrderHistoryUiState> = combine(
        orderRepository.getOrdersByUser(customerId),
        restaurantRepository.allRestaurants
    ) { orders, restaurants ->
        OrderHistoryUiState(
            orders = orders,
            restaurantsById = restaurants.associateBy { it.restaurantId }
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = OrderHistoryUiState()
    )
}

class OrderHistoryViewModelFactory(
    private val customerId: String,
    private val orderRepository: OrderRepository,
    private val restaurantRepository: RestaurantRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(OrderHistoryViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return OrderHistoryViewModel(customerId, orderRepository, restaurantRepository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
class OrderViewModel : ViewModel() {

    var orders by mutableStateOf<List<Order>>(emptyList())
        private set

    var selectedOrderId by mutableStateOf<Int?>(null)
        private set

    val selectedOrder: Order?
        get() = orders.find { it.orderId == selectedOrderId }

    fun loadInitialOrders(initialOrders: List<Order>) {
        orders = initialOrders
    }

    fun selectOrder(orderId: Int) {
        selectedOrderId = orderId
    }

    fun updateOrderStatus(orderId: Int, newStatus: OrderStatus) {
        orders = orders.map { order ->
            if (order.orderId == orderId) {
                order.copy(orderStatus = newStatus)
            } else order
        }
    }

    fun dispatchOrder(
        orderId: Int,
        deliveryPerson: DeliveryPerson
    ) {
        orders = orders.map { order ->
            if (order.orderId == orderId) {
                order.copy(
                    orderStatus = OrderStatus.DISPATCHED,
                    deliveryPerson = deliveryPerson
                )
            } else order
        }
    }

    fun markAsReceived(orderId: Int) {
        orders = orders.map { order ->
            if (order.orderId == orderId) {
                order.copy(
                    orderStatus = OrderStatus.COMPLETED,
                    completedAt = currentTime()
                )
            } else order
        }
    }

    fun rejectOrder(orderId: Int) {
        updateOrderStatus(orderId, OrderStatus.REJECTED)
    }

    fun moveToNextStatus(orderId: Int) {
        orders = orders.map { order ->
            if (order.orderId == orderId) {
                val nextStatus = when (order.orderStatus) {
                    OrderStatus.PENDING -> OrderStatus.CONFIRMED
                    OrderStatus.CONFIRMED -> OrderStatus.PREPARING
                    OrderStatus.PREPARING -> OrderStatus.READY
                    OrderStatus.READY -> OrderStatus.DISPATCHED
                    OrderStatus.DISPATCHED -> OrderStatus.COMPLETED
                    else -> order.orderStatus
                }

                order.copy(orderStatus = nextStatus)
            } else order
        }
    }

    private fun currentTime(): String {
        return SimpleDateFormat(
            "MMM dd, yyyy h:mm a",
            Locale.getDefault()
        ).format(Date())
    }
}
