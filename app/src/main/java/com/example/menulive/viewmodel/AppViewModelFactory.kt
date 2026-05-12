package com.example.menulive.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.menulive.data.repository.*
import com.example.menulive.viewmodel.auth.AuthViewModel
import com.example.menulive.viewmodel.customer.cart.CartViewModel
import com.example.menulive.viewmodel.customer.home.HomeViewModel
import com.example.menulive.viewmodel.customer.home.MenuItemViewModel
import com.example.menulive.viewmodel.customer.home.RestaurantViewModel
import com.example.menulive.viewmodel.customer.orders.OrderViewModel
import com.example.menulive.viewmodel.profile.ProfileViewModel
import com.example.menulive.viewmodel.customer.search.SearchViewModel
import com.example.menulive.viewmodel.location.LocationViewModel
import com.example.menulive.viewmodel.vendor.menu.MenuViewModel
import com.example.menulive.viewmodel.vendor.dashboard.VendorDashboardViewModel
import com.example.menulive.viewmodel.vendor.orders.VendorOrderViewModel

class AppViewModelFactory(
    private val menuRepo: MenuRepository,
    private val userRepo: UserRepository,
    private val authRepo: AuthRepository,
    private val orderRepo: OrderRepository,
    private val restaurantRepo: RestaurantRepository,
    private val cartRepo: CartRepository,
    private val locationRepo: LocationRepository,
    private val preferenceRepo: PreferenceRepository,
    private val userId: String? = null,
    private val restaurantId: String? = null
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return when {
            modelClass.isAssignableFrom(AuthViewModel::class.java) ->
                AuthViewModel(authRepo, userRepo, preferenceRepo)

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
                    orderRepository = orderRepo,
                    userRepository = userRepo,
                    customerId = requireId(userId, "customerId")
                )

            modelClass.isAssignableFrom(OrderViewModel::class.java) ->
                OrderViewModel(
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
                    vendorUserId = requireId(userId, "vendorUserId"),
                    orderRepository = orderRepo,
                    menuRepository = menuRepo,
                    restaurantRepository = restaurantRepo
                )

            modelClass.isAssignableFrom(MenuViewModel::class.java) ->
                MenuViewModel(
                    menuRepository = menuRepo,
                    restaurantRepository = restaurantRepo,
                    vendorUserId = requireId(userId, "vendorUserId")
                )

            modelClass.isAssignableFrom(VendorOrderViewModel::class.java) ->
                VendorOrderViewModel(
                    orderRepository = orderRepo,
                    restaurantRepository = restaurantRepo,
                    userRepository = userRepo,
                    vendorUserId = requireId(userId, "vendorUserId")
                )

            modelClass.isAssignableFrom(LocationViewModel::class.java) ->
                LocationViewModel(
                    locationRepository = locationRepo,
                    userRepository = userRepo
                )

            else -> throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        } as T
    }

    private fun requireId(value: String?, name: String): String {
        return value ?: throw IllegalArgumentException("Missing required $name")
    }
}
