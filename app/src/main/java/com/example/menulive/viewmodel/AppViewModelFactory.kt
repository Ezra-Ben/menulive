package com.example.menulive.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.menulive.data.repository.CartRepository
import com.example.menulive.data.repository.MenuRepository
import com.example.menulive.data.repository.OrderRepository
import com.example.menulive.data.repository.RestaurantRepository
import com.example.menulive.data.repository.UserRepository
import com.example.menulive.viewmodel.auth.AuthViewModel
import com.example.menulive.viewmodel.customer.cart.CartViewModel
import com.example.menulive.viewmodel.customer.home.HomeViewModel
import com.example.menulive.viewmodel.customer.home.MenuItemViewModel
import com.example.menulive.viewmodel.customer.home.RestaurantViewModel
import com.example.menulive.viewmodel.customer.orders.OrderHistoryViewModel
import com.example.menulive.viewmodel.customer.profile.ProfileViewModel
import com.example.menulive.viewmodel.customer.search.SearchViewModel
import com.example.menulive.viewmodel.vendor.VendorDashboardViewModel

class AppViewModelFactory(
    private val menuRepo: MenuRepository,
    private val userRepo: UserRepository,
    private val orderRepo: OrderRepository,
    private val restaurantRepo: RestaurantRepository,
    private val cartRepo: CartRepository,
    private val customerId: String? = null,
    private val restaurantId: String? = null
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return when {

            modelClass.isAssignableFrom(AuthViewModel::class.java) ->
                AuthViewModel(userRepo)

            modelClass.isAssignableFrom(HomeViewModel::class.java) ->
                HomeViewModel(
                    restaurantRepository = restaurantRepo,
                    menuRepository = menuRepo
                )

            modelClass.isAssignableFrom(MenuItemViewModel::class.java) ->
                MenuItemViewModel(menuRepo)

            modelClass.isAssignableFrom(SearchViewModel::class.java) ->
                SearchViewModel(menuRepo, restaurantRepo)

            modelClass.isAssignableFrom(ProfileViewModel::class.java) ->
                ProfileViewModel(
                    userRepository = userRepo,
                    userId = customerId ?: "user_1"
                )

            modelClass.isAssignableFrom(CartViewModel::class.java) ->
                CartViewModel(
                    cartRepository = cartRepo,
                    customerId = requireId(customerId, "customerId")
                )

            modelClass.isAssignableFrom(OrderHistoryViewModel::class.java) ->
                OrderHistoryViewModel(
                    customerId = requireId(customerId, "customerId"),
                    orderRepository = orderRepo,
                    restaurantRepository = restaurantRepo
                )

            modelClass.isAssignableFrom(RestaurantViewModel::class.java) ->
                RestaurantViewModel(
                    restaurantId = requireId(restaurantId, "restaurantId"),
                    restaurantRepository = restaurantRepo,
                    menuRepository = menuRepo
                )

            //(Vendor Dashboard)
            modelClass.isAssignableFrom(VendorDashboardViewModel::class.java) ->
                VendorDashboardViewModel(
                    orderRepository = orderRepo,
                    menuRepository = menuRepo
                )

            else -> throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        } as T
    }

    private fun requireId(value: String?, name: String): String {
        return value ?: throw IllegalArgumentException("Missing required $name")
    }
}