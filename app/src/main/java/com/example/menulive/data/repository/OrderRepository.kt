package com.example.menulive.data.repository

import com.example.menulive.data.local.dao.OrderDao
import com.example.menulive.data.local.dao.OrderItemDao
import com.example.menulive.data.model.Order
import com.example.menulive.data.model.OrderItem
import com.example.menulive.data.model.OrderStatus
import com.example.menulive.data.model.StatusUpdate
import kotlinx.coroutines.flow.Flow
import java.util.Date

class OrderRepository(
    private val orderDao: OrderDao,
    private val orderItemDao: OrderItemDao
) {




    suspend fun placeOrder(order: Order, items: List<OrderItem>) {
        orderDao.insertOrder(order)
        orderItemDao.insertOrderItems(items)
    }


    fun getOrdersByUser(customerId: String): Flow<List<Order>> {
        return orderDao.getOrdersByCustomer(customerId)
    }


    fun getOrderById(orderId: String): Flow<Order?> {
        return orderDao.getOrderById(orderId)
    }


    fun getOrderItems(orderId: String): Flow<List<OrderItem>> {
        return orderItemDao.getOrderItems(orderId)
    }


    suspend fun updateOrderStatus(
        orderId: String,
        newStatus: OrderStatus,
        currentHistory: List<StatusUpdate>
    ) {
        val updatedHistory = currentHistory + StatusUpdate(newStatus, Date())
        orderDao.updateOrderStatus(orderId, newStatus, updatedHistory)
    }


    suspend fun updateDeliveryPerson(
        orderId: String,
        deliveryPersonId: String,
        deliveryPersonName: String,
        deliveryPersonPhone: String
    ) {
        orderDao.updateDeliveryPerson(
            orderId,
            deliveryPersonId,
            deliveryPersonName,
            deliveryPersonPhone
        )
    }


    suspend fun completeOrder(orderId: String, currentHistory: List<StatusUpdate>) {
        val updatedHistory = currentHistory + StatusUpdate(OrderStatus.COMPLETED, Date())
        orderDao.completeOrder(orderId, OrderStatus.COMPLETED, Date(), updatedHistory)
    }


    suspend fun rejectOrder(orderId: String, currentHistory: List<StatusUpdate>) {
        val updatedHistory = currentHistory + StatusUpdate(OrderStatus.REJECTED, Date())
        orderDao.updateOrderStatus(orderId, OrderStatus.REJECTED, updatedHistory)
    }

    fun getOrdersByRestaurant(restaurantId: String): Flow<List<Order>> {
        return orderDao.getOrdersByRestaurant(restaurantId)
    }

    fun getOrderItemsByRestaurant(restaurantId: String): Flow<List<OrderItem>> {
        return orderItemDao.getOrderItemsByRestaurant(restaurantId)
    }
}