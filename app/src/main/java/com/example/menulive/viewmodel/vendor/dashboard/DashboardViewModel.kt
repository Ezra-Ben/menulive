package com.example.menulive.viewmodel.vendor.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.menulive.data.model.MenuItem
import com.example.menulive.data.model.Restaurant
import com.example.menulive.data.repository.MenuRepository
import com.example.menulive.data.repository.OrderRepository
import com.example.menulive.data.repository.RestaurantRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import java.util.Calendar

@OptIn(ExperimentalCoroutinesApi::class)
class VendorDashboardViewModel(
    private val vendorUserId: String,
    private val orderRepository: OrderRepository,
    private val menuRepository: MenuRepository,
    private val restaurantRepository: RestaurantRepository
) : ViewModel() {

    data class UiState(
        val restaurant: Restaurant? = null,
        val todayOrdersCount: Int = 0,
        val todayRevenue: Int = 0,
        val lowStockItems: List<MenuItem> = emptyList(),
        val popularItems: List<MenuItem> = emptyList(),
        val isLoading: Boolean = false
    )

    private val _uiState = MutableStateFlow(UiState(isLoading = true))
    val uiState: StateFlow<UiState> = _uiState.asStateFlow()

    init {
        loadDashboardData()
    }

    private fun loadDashboardData() {
        restaurantRepository.getRestaurantByOwnerUserId(vendorUserId)
            .flatMapLatest { restaurant ->
                if (restaurant == null) {
                    flowOf(UiState(restaurant = null, isLoading = false))
                } else {
                    val restaurantId = restaurant.restaurantId
                    combine(
                        menuRepository.getMenuItemsByRestaurant(restaurantId),
                        orderRepository.getOrdersByVendor(restaurantId),
                        orderRepository.getOrderItemsByRestaurant(restaurantId)
                    ) { menuItems, orders, orderItems ->
                        val today = Calendar.getInstance()
                        val todayOrdersList = orders.filter { isSameDay(it.placedAt.time, today) }
                        val todayOrderIds = todayOrdersList.map { it.orderId }.toSet()
                        
                        val revenue = orderItems
                            .filter { it.orderId in todayOrderIds }
                            .sumOf { it.subtotal }
                        
                        val popular = orderItems
                            .groupBy { it.menuItemId }
                            .mapValues { entry -> entry.value.sumOf { it.quantity } }
                            .toList()
                            .sortedByDescending { it.second }
                            .take(3)
                            .mapNotNull { (id, _) -> menuItems.find { it.menuItemId == id } }

                        val lowStock = menuItems.filter { it.quantityRemaining <= 5 }

                        UiState(
                            restaurant = restaurant,
                            todayOrdersCount = todayOrdersList.size,
                            todayRevenue = revenue,
                            lowStockItems = lowStock,
                            popularItems = popular,
                            isLoading = false
                        )
                    }
                }
            }
            .onEach { state -> _uiState.value = state }
            .launchIn(viewModelScope)
    }

    private fun isSameDay(timestampMillis: Long, calendar: Calendar): Boolean {
        val orderCal = Calendar.getInstance().apply { timeInMillis = timestampMillis }
        return orderCal.get(Calendar.YEAR) == calendar.get(Calendar.YEAR) &&
                orderCal.get(Calendar.DAY_OF_YEAR) == calendar.get(Calendar.DAY_OF_YEAR)
    }
}
