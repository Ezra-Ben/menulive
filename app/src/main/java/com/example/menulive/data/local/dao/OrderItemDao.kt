package com.example.menulive.data.local.dao

import androidx.room.*
import com.example.menulive.data.model.OrderItem
import kotlinx.coroutines.flow.Flow

@Dao
interface OrderItemDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrderItems(items: List<OrderItem>)

    @Query("SELECT * FROM order_items WHERE orderId = :orderId")
    fun getOrderItems(orderId: String): Flow<List<OrderItem>>

    @Query("DELETE FROM order_items WHERE orderId = :orderId")
    suspend fun deleteOrderItems(orderId: String)

    @Query("""
    SELECT oi.* FROM order_items oi 
    INNER JOIN orders o ON oi.orderId = o.orderId 
    WHERE o.restaurantId = :restaurantId
""")
    fun getOrderItemsByRestaurant(restaurantId: String): Flow<List<OrderItem>>
}