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

