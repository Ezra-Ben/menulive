package com.example.menulive.viewmodel

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import com.example.menulive.data.AppContainer

@Composable
fun rememberAppViewModelFactory(
    userId: String? = null,
    restaurantId: String? = null
): AppViewModelFactory {
    val context = LocalContext.current
    val menuRepository = remember(context) { AppContainer.getMenuRepository(context) }
    val userRepository = remember(context) { AppContainer.getUserRepository(context) }
    val authRepository = remember(context) { AppContainer.getAuthRepository(context) }
    val orderRepository = remember(context) { AppContainer.getOrderRepository(context) }
    val restaurantRepository = remember(context) { AppContainer.getRestaurantRepository(context) }
    val cartRepository = remember(context) { AppContainer.getCartRepository(context) }
    val locationRepository = remember(context) { AppContainer.getLocationRepository(context) }
    val preferenceRepository = remember(context) { AppContainer.getPreferenceRepository(context) }

    return remember(userId, restaurantId) {
        AppViewModelFactory(
            menuRepo = menuRepository,
            userRepo = userRepository,
            authRepo = authRepository,
            orderRepo = orderRepository,
            restaurantRepo = restaurantRepository,
            cartRepo = cartRepository,
            userId = userId,
            restaurantId = restaurantId,
            locationRepo = locationRepository,
            preferenceRepo = preferenceRepository
        )
    }
}
