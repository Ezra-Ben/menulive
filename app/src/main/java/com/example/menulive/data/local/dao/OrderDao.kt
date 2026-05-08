package com.example.menulive.data.local.dao

import androidx.room.*
import com.example.menulive.data.model.*
import com.example.menulive.data.model.OrderStatus
import com.example.menulive.data.model.StatusUpdate
import kotlinx.coroutines.flow.Flow
import java.util.Date

@Dao
interface OrderDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrder(order: Order)

    @Query("SELECT * FROM orders WHERE customerId = :customerId ORDER BY placedAt DESC")
    fun getOrdersByCustomer(customerId: String): Flow<List<Order>>

    @Query("SELECT * FROM orders WHERE orderId = :orderId")
    fun getOrderById(orderId: String): Flow<Order?>

    @Query("UPDATE orders SET orderStatus = :status, statusHistory = :history WHERE orderId = :orderId")
    suspend fun updateOrderStatus(orderId: String, status: OrderStatus, history: List<StatusUpdate>)

    @Query("UPDATE orders SET dp_id = :id, dp_name = :name, dp_phoneNumber = :phone WHERE orderId = :orderId")
    suspend fun updateDeliveryPerson(orderId: String, id: String, name: String, phone: String)

    @Query("UPDATE orders SET orderStatus = :status, completedAt = :completedAt, statusHistory = :history WHERE orderId = :orderId")
    suspend fun completeOrder(orderId: String, status: OrderStatus, completedAt: Date, history: List<StatusUpdate>)

    @Query("SELECT * FROM orders WHERE restaurantId = :restaurantId ORDER BY placedAt DESC")
    fun getOrdersByRestaurant(restaurantId: String): Flow<List<Order>>
}
