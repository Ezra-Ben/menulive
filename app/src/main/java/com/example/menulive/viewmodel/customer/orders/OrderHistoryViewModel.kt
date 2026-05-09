package com.example.menulive.viewmodel.customer.orders

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.menulive.data.model.Order
import com.example.menulive.data.model.Restaurant
import com.example.menulive.data.repository.OrderRepository
import com.example.menulive.data.repository.RestaurantRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class OrderHistoryUiState(
    val orders: List<Order> = emptyList(),
    val restaurantsById: Map<String, Restaurant> = emptyMap(),
    val isLoading: Boolean = false
)

class OrderHistoryViewModel(
    private val customerId: String,
    private val orderRepository: OrderRepository,
    private val restaurantRepository: RestaurantRepository
) : ViewModel() {

    init {
        // Start real-time sync for this customer's orders
        viewModelScope.launch {
            orderRepository.syncOrdersByUser(customerId).collect()
        }
        
        // Ensure we have the latest restaurant info for display (names/logos)
        viewModelScope.launch {
            restaurantRepository.syncRestaurants().collect()
        }
    }

    val uiState: StateFlow<OrderHistoryUiState> = combine(
        orderRepository.getOrdersByUser(customerId),
        restaurantRepository.allRestaurants
    ) { orders, restaurants ->
        OrderHistoryUiState(
            orders = orders,
            restaurantsById = restaurants.associateBy { it.restaurantId },
            isLoading = false
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = OrderHistoryUiState(isLoading = true)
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
