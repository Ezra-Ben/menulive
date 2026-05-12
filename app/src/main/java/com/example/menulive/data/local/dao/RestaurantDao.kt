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

    @Query("SELECT * FROM restaurants WHERE ownerUserId = :ownerUserId LIMIT 1")
    fun getRestaurantByOwnerUserId(ownerUserId: String): Flow<Restaurant?>
    
    @Query("SELECT * FROM restaurants WHERE restaurantId IN (:ids)")
    fun getRestaurantsByIds(ids: List<String>): Flow<List<Restaurant>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRestaurant(restaurant: Restaurant)

    @Update
    suspend fun updateRestaurant(restaurant: Restaurant)

    @Delete
    suspend fun deleteRestaurant(restaurant: Restaurant)
}
