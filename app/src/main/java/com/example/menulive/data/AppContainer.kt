package com.example.menulive.data

import android.content.Context
import com.example.menulive.BuildConfig
import com.example.menulive.data.local.AppDatabase
import com.example.menulive.data.repository.*
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.storage.FirebaseStorage
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob

object AppContainer {
    @Volatile
    private var database: AppDatabase? = null

    private val firestore: FirebaseFirestore by lazy { FirebaseFirestore.getInstance() }
    private val auth: FirebaseAuth by lazy { FirebaseAuth.getInstance() }
    private val storage: FirebaseStorage by lazy { FirebaseStorage.getInstance() }

    @Volatile
    private var userRepository: UserRepository? = null
    @Volatile
    private var authRepository: AuthRepository? = null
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
    @Volatile
    private var preferenceRepository: PreferenceRepository? = null

    // Dedicated scope for long-running background sync listeners
    private val externalScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private fun getDatabase(context: Context): AppDatabase {
        return database ?: synchronized(this) {
            database ?: AppDatabase.getDatabase(context.applicationContext, externalScope).also {
                database = it
            }
        }
    }

    fun getUserRepository(context: Context): UserRepository {
        return userRepository ?: synchronized(this) {
            userRepository ?: UserRepository(
                userDao = getDatabase(context).userDao(),
                firestore = firestore,
                externalScope = externalScope
            ).also { userRepository = it }
        }
    }

    fun getAuthRepository(context: Context): AuthRepository {
        return authRepository ?: synchronized(this) {
            authRepository ?: AuthRepository(
                auth = auth,
                firestore = firestore,
                userDao = getDatabase(context).userDao(),
                externalScope = externalScope
            ).also { authRepository = it }
        }
    }

    fun getRestaurantRepository(context: Context): RestaurantRepository {
        return restaurantRepository ?: synchronized(this) {
            restaurantRepository ?: run {
                val db = getDatabase(context)
                RestaurantRepository(
                    restaurantDao = db.restaurantDao(),
                    categoryDao = db.categoryDao(),
                    firestore = firestore,
                    storage = storage,
                    externalScope = externalScope
                )
            }.also { restaurantRepository = it }
        }
    }

    fun getMenuRepository(context: Context): MenuRepository {
        return menuRepository ?: synchronized(this) {
            menuRepository ?: MenuRepository(
                menuItemDao = getDatabase(context).menuItemDao(),
                firestore = firestore,
                storage = storage,
                externalScope = externalScope
            ).also { menuRepository = it }
        }
    }

    fun getCartRepository(context: Context): CartRepository {
        return cartRepository ?: synchronized(this) {
            val db = getDatabase(context)
            cartRepository ?: CartRepository(
                cartDao = db.cartDao(),
                cartItemDao = db.cartItemDao()
            ).also { cartRepository = it }
        }
    }

    fun getOrderRepository(context: Context): OrderRepository {
        return orderRepository ?: synchronized(this) {
            val db = getDatabase(context)
            orderRepository ?: OrderRepository(
                orderDao = db.orderDao(),
                orderItemDao = db.orderItemDao(),
                firestore = firestore,
                externalScope = externalScope
            ).also { orderRepository = it }
        }
    }

    fun getUpdateRepository(context: Context): UpdateRepository {
        return updateRepository ?: synchronized(this) {
            updateRepository ?: UpdateRepository(
                availabilityUpdateDao = getDatabase(context).availabilityUpdateDao(),
                firestore = firestore,
                externalScope = externalScope
            ).also { updateRepository = it }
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

    fun getPreferenceRepository(context: Context): PreferenceRepository {
        return preferenceRepository ?: synchronized(this) {
            preferenceRepository ?: PreferenceRepository(context.applicationContext).also {
                preferenceRepository = it
            }
        }
    }
}
