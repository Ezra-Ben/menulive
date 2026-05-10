package com.example.menulive.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.menulive.data.repository.CartRepository
import com.example.menulive.data.repository.LocationRepository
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
import com.example.menulive.viewmodel.profile.ProfileViewModel
import com.example.menulive.viewmodel.customer.search.SearchViewModel
import com.example.menulive.viewmodel.location.LocationViewModel
import com.example.menulive.viewmodel.vendor.VendorDashboardViewModel
import com.example.menulive.viewmodel.vendor.MenuViewModel
class AppViewModelFactory(
    private val menuRepo: MenuRepository,
    private val userRepo: UserRepository,
    private val orderRepo: OrderRepository,
    private val restaurantRepo: RestaurantRepository,
    private val cartRepo: CartRepository,
    private val userId: String? = null,
    private val restaurantId: String? = null,
    private val locationRepo: LocationRepository
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return when {

            modelClass.isAssignableFrom(AuthViewModel::class.java) ->
                AuthViewModel(userRepo, restaurantRepo)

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
                    userId = userId ?: "user_1"
                )

            modelClass.isAssignableFrom(CartViewModel::class.java) ->
                CartViewModel(
                    cartRepository = cartRepo,
                    customerId = requireId(userId, "customerId")
                )

            modelClass.isAssignableFrom(OrderHistoryViewModel::class.java) ->
                OrderHistoryViewModel(
                    customerId = requireId(userId, "customerId"),
                    orderRepository = orderRepo,
                    restaurantRepository = restaurantRepo
                )

            modelClass.isAssignableFrom(RestaurantViewModel::class.java) ->
                RestaurantViewModel(
                    restaurantId = requireId(restaurantId, "restaurantId"),
                    restaurantRepository = restaurantRepo,
                    menuRepository = menuRepo
                )

            modelClass.isAssignableFrom(VendorDashboardViewModel::class.java) ->
                VendorDashboardViewModel(
                    orderRepository = orderRepo,
                    menuRepository = menuRepo
                )

            modelClass.isAssignableFrom(LocationViewModel::class.java) ->
                LocationViewModel(
                    locationRepository = locationRepo,
                    userRepository = userRepo
                )
            modelClass.isAssignableFrom(MenuViewModel::class.java) -> MenuViewModel(
                menuRepository = menuRepo,
                restaurantId   = requireId(restaurantId, "restaurantId")
            )
            else -> throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        } as T
    }

    private fun requireId(value: String?, name: String): String {
        return value ?: throw IllegalArgumentException("Missing required $name")
    }
}