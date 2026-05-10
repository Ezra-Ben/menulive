package com.example.menulive.data.local.utility

import android.content.Context
import com.example.menulive.data.local.AppDatabase
import com.example.menulive.data.model.Category
import com.example.menulive.data.model.MenuItem
import com.example.menulive.data.model.Order
import com.example.menulive.data.model.OrderItem
import com.example.menulive.data.model.Restaurant
import com.example.menulive.data.model.User
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.io.InputStreamReader

class DatabaseSeeder(private val context: Context) {

    data class SeedData(
        val users: List<User>,
        val categories: List<Category>,
        val restaurants: List<Restaurant>,
        val menuItems: List<MenuItem>,
        val orders: List<Order>,
        val orderItems: List<OrderItem> = emptyList()
    )

    suspend fun seed(database: AppDatabase) {
        val categoryDao = database.categoryDao()

        // Guard: Check if already seeded
        if (categoryDao.count() > 0) return

        val inputStream = try {
            context.assets.open("seed_data.json")
        } catch (e: Exception) {
            e.printStackTrace()
            return
        }

        val reader = InputStreamReader(inputStream)
        val seedData: SeedData = Gson().fromJson(reader, object : TypeToken<SeedData>() {}.type)

        // Seed Users
        seedData.users.forEach {
            database.userDao().insertUser(it)
        }

        // Seed Categories
        categoryDao.insertCategories(seedData.categories)

        // Seed Restaurants
        seedData.restaurants.forEach {
            database.restaurantDao().insertRestaurant(it)
        }

        // Seed Menu Items
        seedData.menuItems.forEach {
            database.menuItemDao().insertMenuItem(it)
        }

        // Seed Orders
        seedData.orders.forEach {
            database.orderDao().insertOrder(it)
        }
        if (seedData.orderItems.isNotEmpty()) {
            database.orderItemDao().insertOrderItems(seedData.orderItems)
    }
}}