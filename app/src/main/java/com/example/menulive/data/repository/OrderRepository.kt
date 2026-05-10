package com.example.menulive.data.repository

import com.example.menulive.data.local.dao.OrderDao
import com.example.menulive.data.mapper.toFirestoreMap
import com.example.menulive.data.mapper.toOrder
import com.example.menulive.data.local.dao.OrderItemDao
import com.example.menulive.data.model.Order
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.channels.awaitClose
import com.example.menulive.data.model.OrderItem
import com.example.menulive.data.model.OrderStatus
import com.example.menulive.data.model.StatusUpdate
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

class OrderRepository(
    private val orderDao: OrderDao,
    private val firestore: FirebaseFirestore,
    private val externalScope: CoroutineScope
) {

    /**
     * Start listening to Firestore changes for a specific user.
     * Everything from mapping to saving happens on a background thread.
     */
    fun syncOrdersByUser(userId: String): Flow<Unit> = callbackFlow {
        val registration = firestore.collection("orders")
            .whereEqualTo("customerUserId", userId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }

                // Move ALL processing to background scope to keep UI responsive
                externalScope.launch {
                    snapshot?.documents?.forEach { doc ->
                        doc.data?.toOrder()?.let { order ->
                            orderDao.insertOrder(order)
                        }
                    }
                }
                trySend(Unit)
            }
        awaitClose { registration.remove() }
    }


    /**
     * Start listening to Firestore changes for a vendor (restaurant).
     */
    fun syncOrdersByVendor(restaurantId: String): Flow<Unit> = callbackFlow {
        val registration = firestore.collection("orders")
            .whereEqualTo("restaurantId", restaurantId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }

                externalScope.launch {
                    snapshot?.documents?.forEach { doc ->
                        doc.data?.toOrder()?.let { order ->
                            orderDao.insertOrder(order)
                        }
                    }
                }
                trySend(Unit)
            }
        awaitClose { registration.remove() }
    }
class OrderRepository(
    private val orderDao: OrderDao,
    private val orderItemDao: OrderItemDao
) {

    fun getOrdersByVendor(restaurantId: String): Flow<List<Order>> {
        return orderDao.getOrdersByRestaurant(restaurantId)
    }

    fun getOrdersByUser(userId: String): Flow<List<Order>> {
        return orderDao.getOrdersByUser(userId)
    }

    suspend fun placeOrder(order: Order) {
        // 1. Write to Firestore first (Source of Truth)
        firestore.collection("orders")
            .document(order.orderId)
            .set(order.toFirestoreMap())
            .await()

        // 2. Local update for immediate UI feedback

    suspend fun placeOrder(order: Order, items: List<OrderItem>) {
        orderDao.insertOrder(order)
        orderItemDao.insertOrderItems(items)
    }


    fun getOrdersByUser(customerId: String): Flow<List<Order>> {
        return orderDao.getOrdersByCustomer(customerId)
    }

    suspend fun updateOrder(order: Order) {
        firestore.collection("orders")
            .document(order.orderId)
            .update(order.toFirestoreMap())
            .await()

        orderDao.updateOrder(order)

    fun getOrderById(orderId: String): Flow<Order?> {
        return orderDao.getOrderById(orderId)
    }

    suspend fun deleteOrder(order: Order) {
        firestore.collection("orders")
            .document(order.orderId)
            .delete()
            .await()

        orderDao.deleteOrder(order)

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
