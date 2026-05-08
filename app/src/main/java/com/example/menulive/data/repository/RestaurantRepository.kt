package com.example.menulive.data.repository

import com.example.menulive.data.local.dao.CategoryDao
import com.example.menulive.data.local.dao.RestaurantDao
import com.example.menulive.data.model.Category
import com.example.menulive.data.model.Restaurant
import kotlinx.coroutines.flow.Flow

class RestaurantRepository(
    private val restaurantDao: RestaurantDao,
    private val categoryDao: CategoryDao
) {
    val allRestaurants: Flow<List<Restaurant>> = restaurantDao.getAllRestaurants()
    val allCategories: Flow<List<Category>> = categoryDao.getAllCategories()

    fun getRestaurantById(id: String): Flow<Restaurant?> = restaurantDao.getRestaurantById(id)

    suspend fun insertRestaurant(restaurant: Restaurant) = restaurantDao.insertRestaurant(restaurant)

    suspend fun deleteRestaurant(restaurant: Restaurant) = restaurantDao.deleteRestaurant(restaurant)

    suspend fun insertCategories(categories: List<Category>) = categoryDao.insertCategories(categories)

    fun getRestaurantsByIds(ids: List<String>): Flow<List<Restaurant>> {
        return restaurantDao.getRestaurantsByIds(ids)
    }

    fun getRestaurantByOwnerUserId(ownerUserId: String): Flow<Restaurant?> {
        return restaurantDao.getRestaurantByOwnerUserId(ownerUserId)
    }

    suspend fun updateRestaurant(restaurant: Restaurant) {
        restaurantDao.updateRestaurant(restaurant)
    }
}
