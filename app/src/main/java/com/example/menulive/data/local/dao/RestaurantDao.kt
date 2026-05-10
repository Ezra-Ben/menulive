package com.example.menulive.data.local.dao

import androidx.room.*
import com.example.menulive.data.model.Restaurant
import kotlinx.coroutines.flow.Flow

@Dao
interface RestaurantDao {
    @Query("SELECT * FROM restaurants")
    fun getAllRestaurants(): Flow<List<Restaurant>>

    @Query("SELECT * FROM restaurants WHERE restaurantId = :id")
    fun getRestaurantById(id: String): Flow<Restaurant?>
    @Query("SELECT * FROM restaurants WHERE ownerUserId = :ownerUserId")
    suspend fun getRestaurantByOwner(ownerUserId: String): Restaurant?
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRestaurant(restaurant: Restaurant)

    @Delete
    suspend fun deleteRestaurant(restaurant: Restaurant)
}
