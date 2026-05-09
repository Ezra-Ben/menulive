package com.example.menulive.data

import android.content.Context
import com.example.menulive.BuildConfig
import com.example.menulive.data.local.AppDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import com.example.menulive.data.repository.CartRepository
import com.example.menulive.data.repository.MenuRepository
import com.example.menulive.data.repository.OrderRepository
import com.example.menulive.data.repository.RestaurantRepository
import com.example.menulive.data.repository.UserRepository
import com.example.menulive.data.repository.UpdateRepository
import com.example.menulive.data.repository.LocationRepository


object AppContainer {
    @Volatile
    private var database: AppDatabase? = null

    @Volatile
    private var userRepository: UserRepository? = null
    @Volatile
    private var restaurantRepository: RestaurantRepository? = null
    @Volatile
    private var menuRepository: MenuRepository? = null
    @Volatile
    private var cartRepository: CartRepository? = null
    @Volatile
    private var orderRepository: OrderRepository? = null
    @Volatile
    private var updateRepository: UpdateRepository? = null
    @Volatile
    private var locationRepository: LocationRepository? = null

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private fun getDatabase(context: Context): AppDatabase {
        return database ?: synchronized(this) {
            database ?: AppDatabase.getDatabase(context.applicationContext, scope).also {
                database = it
            }
        }
    }

    fun getUserRepository(context: Context): UserRepository {
        return userRepository ?: synchronized(this) {
            userRepository ?: UserRepository(getDatabase(context).userDao()).also {
                userRepository = it
            }
        }
    }

    fun getRestaurantRepository(context: Context): RestaurantRepository {
        return restaurantRepository ?: synchronized(this) {
            restaurantRepository ?: run {
                val db = getDatabase(context)
                RestaurantRepository(db.restaurantDao(), db.categoryDao())
            }.also { restaurantRepository = it }
        }
    }

    fun getMenuRepository(context: Context): MenuRepository {
        return menuRepository ?: synchronized(this) {
            menuRepository ?: MenuRepository(getDatabase(context).menuItemDao()).also {
                menuRepository = it
            }
        }
    }

    fun getCartRepository(context: Context): CartRepository {
        return cartRepository ?: synchronized(this) {
            cartRepository ?: CartRepository(getDatabase(context).cartDao(),getDatabase(context).cartItemDao()).also {
                cartRepository = it
            }
        }
    }

    fun getOrderRepository(context: Context): OrderRepository {
        return orderRepository ?: synchronized(this) {
            orderRepository ?: OrderRepository(getDatabase(context).orderDao(),getDatabase(context).orderItemDao()).also {
                orderRepository = it
            }
        }
    }

    fun getUpdateRepository(context: Context): UpdateRepository {
        return updateRepository ?: synchronized(this) {
            updateRepository ?: UpdateRepository(getDatabase(context).availabilityUpdateDao()).also {
                updateRepository = it
            }
        }
    }

    fun getLocationRepository(context: Context): LocationRepository {
        return locationRepository ?: synchronized(this) {
            locationRepository ?: LocationRepository(
                context = context.applicationContext,
                apiKey = BuildConfig.MAPS_API_KEY
            ).also { locationRepository = it }
        }
    }
}