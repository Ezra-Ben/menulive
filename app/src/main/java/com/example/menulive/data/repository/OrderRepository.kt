package com.example.menulive.data.repository

import com.example.menulive.data.local.dao.OrderDao
import com.example.menulive.data.model.Order
import kotlinx.coroutines.flow.Flow

class OrderRepository(private val orderDao: OrderDao) {

    fun getOrdersByVendor(restaurantId: String): Flow<List<Order>> {
        return orderDao.getOrdersByRestaurant(restaurantId)
    }

    fun getOrdersByUser(userId: String): Flow<List<Order>> {
        return orderDao.getOrdersByUser(userId)
    }

    suspend fun insertOrder(order: Order) {
        orderDao.insertOrder(order)
    }

    suspend fun updateOrder(order: Order) {
        orderDao.updateOrder(order)
    }

    suspend fun deleteOrder(order: Order) {
        orderDao.deleteOrder(order)
    }
}