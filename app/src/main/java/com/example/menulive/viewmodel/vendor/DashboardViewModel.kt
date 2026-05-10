package com.example.menulive.viewmodel.vendor

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.menulive.data.model.MenuItem
import com.example.menulive.data.repository.MenuRepository
import com.example.menulive.data.repository.OrderRepository
import kotlinx.coroutines.flow.*
import java.util.Calendar

class VendorDashboardViewModel(
    private val orderRepository: OrderRepository,
    private val menuRepository: MenuRepository
) : ViewModel() {

    data class UiState(
        val todayOrdersCount: Int = 0,
        val lowStockItems: List<MenuItem> = emptyList(),
        val popularItems: List<MenuItem> = emptyList()
    )

    private val vendorId = "res_1"

    private fun isSameDay(timestampMillis: Long, calendar: Calendar): Boolean {
        val orderCal = Calendar.getInstance().apply { timeInMillis = timestampMillis }
        return orderCal.get(Calendar.YEAR) == calendar.get(Calendar.YEAR) &&
                orderCal.get(Calendar.DAY_OF_YEAR) == calendar.get(Calendar.DAY_OF_YEAR)
    }

    val uiState: StateFlow<UiState> = combine(
        menuRepository.getMenuItemsByRestaurant(vendorId),
        orderRepository.getOrdersByRestaurant(vendorId),
        orderRepository.getOrderItemsByRestaurant(vendorId)
    ) { menuItems, orders ,orderItems->

        val today = Calendar.getInstance()

        val todayOrders = orders.count {
            isSameDay(it.placedAt.time, today)
        }

        val popular = orderItems
            .groupBy { it.menuItemId }
            .mapValues { entry ->
                entry.value.sumOf { it.quantity }
            }
            .toList()
            .sortedByDescending { (_, count) -> count }
            .take(3)
            .mapNotNull { (id, _) ->
                menuItems.find { it.menuItemId == id }
            }

        val lowStock = menuItems.filter { it.quantityRemaining <= 5 }

        UiState(
            todayOrdersCount = todayOrders,
            lowStockItems = lowStock,
            popularItems = popular
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = UiState()
    )
}