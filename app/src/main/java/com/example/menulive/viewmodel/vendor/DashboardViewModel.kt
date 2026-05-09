package com.example.menulive.viewmodel.vendor

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.menulive.data.model.MenuItem
import com.example.menulive.data.repository.MenuRepository
import com.example.menulive.data.repository.OrderRepository
import com.example.menulive.data.repository.RestaurantRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.Calendar

class VendorDashboardViewModel(
    private val restaurantId: String,
    private val orderRepository: OrderRepository,
    private val menuRepository: MenuRepository,
    private val restaurantRepository: RestaurantRepository
) : ViewModel() {

    data class UiState(
        val todayOrdersCount: Int = 0,
        val lowStockItems: List<MenuItem> = emptyList(),
        val popularItems: List<MenuItem> = emptyList(),
        val isLoading: Boolean = false
    )

    init {
        // Start real-time sync for data relevant to the Vendor Dashboard
        startVendorSync()
    }

    private fun startVendorSync() {
        // 1. Sync orders for this specific restaurant
        viewModelScope.launch {
            orderRepository.syncOrdersByVendor(restaurantId).collect()
        }

        // 2. Sync menu items for this specific restaurant (to monitor stock levels)
        viewModelScope.launch {
            menuRepository.syncMenuItemsByRestaurant(restaurantId).collect()
        }
    }

    private fun isSameDay(timestampMillis: Long, calendar: Calendar): Boolean {
        val orderCal = Calendar.getInstance().apply { timeInMillis = timestampMillis }
        return orderCal.get(Calendar.YEAR) == calendar.get(Calendar.YEAR) &&
                orderCal.get(Calendar.DAY_OF_YEAR) == calendar.get(Calendar.DAY_OF_YEAR)
    }

    val uiState: StateFlow<UiState> = combine(
        menuRepository.getMenuItemsByRestaurant(restaurantId),
        orderRepository.getOrdersByVendor(restaurantId)
    ) { menuItems, orders ->

        val today = Calendar.getInstance()
        val todayOrders = orders.count { isSameDay(it.createdAt.time, today) }

        val popular = orders
            .flatMap { it.items }
            .groupBy { it.menuItemId }
            .mapValues { entry -> entry.value.sumOf { it.quantity } }
            .toList()
            .sortedByDescending { it.second }
            .take(3)
            .mapNotNull { (id, _) -> menuItems.find { it.menuItemId == id } }

        val lowStock = menuItems.filter { it.quantityRemaining <= 5 }

        UiState(
            todayOrdersCount = todayOrders,
            lowStockItems = lowStock,
            popularItems = popular,
            isLoading = false
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = UiState(isLoading = true)
    )
}
