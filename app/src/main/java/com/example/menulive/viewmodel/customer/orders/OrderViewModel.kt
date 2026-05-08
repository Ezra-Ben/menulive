package com.example.menulive.viewmodel.customer.orders

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.menulive.data.model.*
import com.example.menulive.data.repository.OrderRepository
import com.example.menulive.data.repository.RestaurantRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.Date


data class OrderHistoryUiState(
    val orders: List<Order> = emptyList(),
    val restaurantsById: Map<String, Restaurant> = emptyMap(),
    val itemsByOrderId: Map<String, List<OrderItem>> = emptyMap(),
    val totalByOrderId: Map<String, Double> = emptyMap()
)

data class OrderDetailUiState(
    val order: Order? = null,
    val items: List<OrderItem> = emptyList(),
    val total: Double = 0.0
)


class OrderViewModel(
    private val customerId: String,
    private val orderRepository: OrderRepository,
    private val restaurantRepository: RestaurantRepository
) : ViewModel() {



    val historyUiState: StateFlow<OrderHistoryUiState> =
        orderRepository.getOrdersByUser(customerId)
            .flatMapLatest { orders ->
                if (orders.isEmpty()) flowOf(OrderHistoryUiState())
                else {
                    val restaurantIds = orders.map { it.restaurantId }.toSet().toList()


                    val itemFlows = orders.map { order ->
                        orderRepository.getOrderItems(order.orderId)
                            .map { items -> order.orderId to items }
                    }

                    combine(
                        restaurantRepository.getRestaurantsByIds(restaurantIds),
                        combine(itemFlows) { it.toMap() }
                    ) { restaurants, itemsByOrderId ->
                        OrderHistoryUiState(
                            orders = orders,
                            restaurantsById = restaurants.associateBy { it.restaurantId },
                            itemsByOrderId = itemsByOrderId,
                            totalByOrderId = itemsByOrderId.mapValues { (_, items) ->
                                items.sumOf { it.subtotal }
                            }
                        )
                    }
                }
            }.stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = OrderHistoryUiState()
            )

    private val _selectedOrderId = MutableStateFlow<String?>(null)

    val detailUiState: StateFlow<OrderDetailUiState> = _selectedOrderId
        .flatMapLatest { orderId ->
            if (orderId == null) flowOf(OrderDetailUiState())
            else combine(
                orderRepository.getOrderById(orderId),
                orderRepository.getOrderItems(orderId)
            ) { order, items ->
                OrderDetailUiState(
                    order = order,
                    items = items,
                    total = items.sumOf { it.subtotal }
                )
            }
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = OrderDetailUiState()
        )

    fun selectOrder(orderId: String) {
        _selectedOrderId.value = orderId
    }



    fun updateOrderStatus(orderId: String, newStatus: OrderStatus) {
        viewModelScope.launch {
            val currentHistory = detailUiState.value.order?.statusHistory ?: emptyList()
            orderRepository.updateOrderStatus(orderId, newStatus, currentHistory)
        }
    }

    fun moveToNextStatus(orderId: String) {
        val currentOrder = detailUiState.value.order ?: return
        val nextStatus = when (currentOrder.orderStatus) {
            OrderStatus.PENDING -> OrderStatus.CONFIRMED
            OrderStatus.CONFIRMED -> OrderStatus.PREPARING
            OrderStatus.PREPARING -> OrderStatus.READY
            OrderStatus.READY -> OrderStatus.DISPATCHED
            OrderStatus.DISPATCHED -> OrderStatus.COMPLETED
            else -> return  // COMPLETED and REJECTED don't move
        }
        updateOrderStatus(orderId, nextStatus)
    }

    fun dispatchOrder(orderId: String, deliveryPerson: DeliveryPerson) {
        viewModelScope.launch {
            orderRepository.updateDeliveryPerson(
                orderId = orderId,
                deliveryPersonId = deliveryPerson.id,
                deliveryPersonName = deliveryPerson.name,
                deliveryPersonPhone = deliveryPerson.phoneNumber
            )
            updateOrderStatus(orderId, OrderStatus.DISPATCHED)
        }
    }

    fun markAsReceived(orderId: String) {
        viewModelScope.launch {
            val currentHistory = detailUiState.value.order?.statusHistory ?: emptyList()
            orderRepository.completeOrder(orderId, currentHistory)
        }
    }

    fun rejectOrder(orderId: String) {
        viewModelScope.launch {
            val currentHistory = detailUiState.value.order?.statusHistory ?: emptyList()
            orderRepository.rejectOrder(orderId, currentHistory)
        }
    }
}



class OrderViewModelFactory(
    private val customerId: String,
    private val orderRepository: OrderRepository,
    private val restaurantRepository: RestaurantRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(OrderViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return OrderViewModel(customerId, orderRepository, restaurantRepository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}