package com.example.menulive.viewmodel.vendor

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.menulive.data.repository.MenuRepository
import com.example.menulive.data.repository.OrderRepository
import com.example.menulive.data.repository.RestaurantRepository

class VendorDashboardViewModelFactory(
    private val vendorUserId: String,
    private val orderRepository: OrderRepository,
    private val menuRepository: MenuRepository,
    private val restaurantRepository: RestaurantRepository
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(VendorDashboardViewModel::class.java)) {
            return VendorDashboardViewModel(
                vendorUserId = vendorUserId,
                orderRepository = orderRepository,
                menuRepository = menuRepository,
                restaurantRepository = restaurantRepository
            ) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}