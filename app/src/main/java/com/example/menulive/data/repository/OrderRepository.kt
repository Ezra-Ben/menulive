package com.example.menulive.data.repository

import com.example.menulive.data.local.dao.OrderDao
import com.example.menulive.data.model.Order
import com.example.menulive.data.model.OrderStatus
import kotlinx.coroutines.flow.Flow

class OrderRepository(private val orderDao: OrderDao) {
    val allOrders: Flow<List<Order>> = orderDao.getAllOrders()

    fun getOrdersByUser(userId: String): Flow<List<Order>> = orderDao.getOrdersByUser(userId)

    fun getOrdersByRestaurant(restaurantId: String): Flow<List<Order>> = orderDao.getOrdersByRestaurant(restaurantId)

    fun getOrderById(id: String): Flow<Order?> = orderDao.getOrderById(id)

    suspend fun placeOrder(order: Order) = orderDao.insertOrder(order)

    suspend fun updateOrder(order: Order) = orderDao.updateOrder(order)

    suspend fun updateOrderStatus(orderId: String, status: OrderStatus) = 
        orderDao.updateOrderStatus(orderId, status)

    suspend fun deleteOrder(order: Order) = orderDao.deleteOrder(order)
}
