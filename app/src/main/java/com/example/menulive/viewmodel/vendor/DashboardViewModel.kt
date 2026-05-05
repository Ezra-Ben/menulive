package com.example.menulive.viewmodel.vendor

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.menulive.data.model.MenuItem
import com.example.menulive.data.repository.MenuRepository
import com.example.menulive.data.repository.OrderRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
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

    private val _uiState = MutableStateFlow(UiState())
    val uiState: StateFlow<UiState> = _uiState

    init {
        loadDashboard()
    }

    private fun isSameDay(timestampMillis: Long, calendar: Calendar): Boolean {
        val orderCal = Calendar.getInstance().apply { timeInMillis = timestampMillis }
        return orderCal.get(Calendar.YEAR) == calendar.get(Calendar.YEAR) &&
                orderCal.get(Calendar.DAY_OF_YEAR) == calendar.get(Calendar.DAY_OF_YEAR)
    }

    private fun loadDashboard() {
        viewModelScope.launch {

            val vendorId = "res_1"
            menuRepository.getMenuItemsByRestaurant(vendorId)
                .collect { menuItems ->

                    orderRepository.getOrdersByVendor(vendorId)
                        .collect { orders ->

                            val today = Calendar.getInstance()

                            val todayOrders = orders.count {
                                isSameDay(it.createdAt.time, today)
                            }

                            val popular = orders
                                .flatMap { it.items }
                                .groupBy { it.menuItemId }
                                .mapValues { entry ->
                                    entry.value.sumOf { it.quantity }
                                }
                                .toList()
                                .sortedByDescending { it.second }
                                .take(3)
                                .mapNotNull { (id, _) ->
                                    menuItems.find { it.menuItemId == id }
                                }

                            val lowStock = menuItems.filter {
                                it.quantityRemaining <= 5
                            }

                            _uiState.value = UiState(
                                todayOrdersCount = todayOrders,
                                lowStockItems = lowStock,
                                popularItems = popular
                            )
                        }
                }
        }
    }
}