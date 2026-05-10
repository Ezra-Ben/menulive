package com.example.menulive.viewmodel.vendor

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.menulive.data.model.MenuItem
import com.example.menulive.data.model.Restaurant
import com.example.menulive.data.repository.MenuRepository
import com.example.menulive.data.repository.OrderRepository
import com.example.menulive.data.repository.RestaurantRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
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
        val lowStockItems: List<MenuItem> = emptyList(),
        val popularItems: List<MenuItem> = emptyList()
    )

    private fun isSameDay(timestampMillis: Long, calendar: Calendar): Boolean {
        val orderCal = Calendar.getInstance().apply { timeInMillis = timestampMillis }
        return orderCal.get(Calendar.YEAR) == calendar.get(Calendar.YEAR) &&
                orderCal.get(Calendar.DAY_OF_YEAR) == calendar.get(Calendar.DAY_OF_YEAR)
    }

    val uiState: StateFlow<UiState> =
        restaurantRepository
            .getRestaurantByOwner(vendorUserId)
            .flatMapLatest { restaurant ->
                if (restaurant == null) {
                    flowOf(UiState(restaurant = null))
                } else {
                    combine(
                        menuRepository.getMenuItemsByRestaurant(restaurant.restaurantId),
                        orderRepository.getOrdersByVendor(restaurant.restaurantId)
                    ) { menuItems, orders ->

                        val today = Calendar.getInstance()

                        val todayOrders = orders.count { order ->
                            isSameDay(order.createdAt.time, today)
                        }

                        val popular = orders
                            .flatMap { it.items }
                            .groupBy { it.menuItemId }
                            .mapValues { entry -> entry.value.sumOf { it.quantity } }
                            .toList()
                            .sortedByDescending { it.second }
                            .take(3)
                            .mapNotNull { (menuItemId, _) ->
                                menuItems.find { it.menuItemId == menuItemId }
                            }

                        val lowStock = menuItems.filter { it.quantityRemaining <= 5 }

                        UiState(
                            restaurant = restaurant,
                            todayOrdersCount = todayOrders,
                            lowStockItems = lowStock,
                            popularItems = popular
                        )
                    }
                }
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = UiState())
}