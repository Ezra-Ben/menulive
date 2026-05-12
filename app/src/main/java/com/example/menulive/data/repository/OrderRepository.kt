package com.example.menulive.data.repository

import com.example.menulive.data.local.dao.OrderDao
import com.example.menulive.data.local.dao.OrderItemDao
import com.example.menulive.data.mapper.toFirestoreMap
import com.example.menulive.data.mapper.toOrder
import com.example.menulive.data.mapper.toOrderItem
import com.example.menulive.data.model.Order
import com.example.menulive.data.model.OrderItem
import com.example.menulive.data.model.OrderStatus
import com.example.menulive.data.model.StatusUpdate
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import java.util.Date

class OrderRepository(
    private val orderDao: OrderDao,
    private val orderItemDao: OrderItemDao,
    private val firestore: FirebaseFirestore,
    private val externalScope: CoroutineScope
) {

    private suspend fun syncOrderItems(orderId: String) {
        val itemSnapshot = firestore.collection("orders")
            .document(orderId)
            .collection("items")
            .get()
            .await()
        val items = itemSnapshot.documents
            .mapNotNull { it.data?.toOrderItem() }
        if (items.isNotEmpty()) {
            orderItemDao.insertOrderItems(items)
        }
    }

    /**
     * Start listening to Firestore changes for a specific user.
     */
    fun syncOrdersByUser(userId: String): Flow<Unit> = callbackFlow {
        val registration = firestore.collection("orders")
            .whereEqualTo("customerId", userId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }

                externalScope.launch {
                    snapshot?.documents?.forEach { doc ->
                        doc.data?.toOrder()?.let { order ->
                            orderDao.insertOrder(order)
                            syncOrderItems(order.orderId)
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
                            syncOrderItems(order.orderId)
                        }
                    }
                }
                trySend(Unit)
            }
        awaitClose { registration.remove() }
    }

    fun getOrdersByUser(userId: String): Flow<List<Order>> {
        return orderDao.getOrdersByCustomer(userId)
    }

    fun getOrdersByVendor(restaurantId: String): Flow<List<Order>> {
        return orderDao.getOrdersByRestaurant(restaurantId)
    }

    fun getOrderById(orderId: String): Flow<Order?> {
        return orderDao.getOrderById(orderId)
    }

    fun getOrderItems(orderId: String): Flow<List<OrderItem>> {
        return orderItemDao.getOrderItems(orderId)
    }

    suspend fun placeOrder(order: Order, items: List<OrderItem>) {
        // 1. Write to Firestore first (Source of Truth)
        firestore.collection("orders")
            .document(order.orderId)
            .set(order.toFirestoreMap())
            .await()

        val itemsCollection = firestore.collection("orders")
            .document(order.orderId)
            .collection("items")

        items.forEach { item ->
            itemsCollection
                .document(item.orderItemId)
                .set(item.toFirestoreMap())
                .await()
        }

        // 2. Local update
        orderDao.insertOrder(order)
        orderItemDao.insertOrderItems(items)
    }

    suspend fun updateOrderStatus(
        orderId: String,
        newStatus: OrderStatus,
        currentHistory: List<StatusUpdate>
    ) {
        val updatedHistory = currentHistory + StatusUpdate(newStatus, Date())
        val historyPayload = updatedHistory.map {
            mapOf(
                "status" to it.status.name,
                "time" to it.time
            )
        }

        // Update Firestore
        firestore.collection("orders").document(orderId)
            .update("orderStatus", newStatus.name, "statusHistory", historyPayload)
            .await()

        // Update Local
        orderDao.updateOrderStatus(orderId, newStatus, updatedHistory)
    }

    suspend fun updateDeliveryPerson(
        orderId: String,
        deliveryPersonId: String,
        deliveryPersonName: String,
        deliveryPersonPhone: String
    ) {
        firestore.collection("orders")
            .document(orderId)
            .update(
                "deliveryPerson",
                mapOf(
                    "id" to deliveryPersonId,
                    "name" to deliveryPersonName,
                    "phoneNumber" to deliveryPersonPhone
                )
            )
            .await()

        orderDao.updateDeliveryPerson(
            orderId,
            deliveryPersonId,
            deliveryPersonName,
            deliveryPersonPhone
        )
    }

    suspend fun completeOrder(orderId: String, currentHistory: List<StatusUpdate>) {
        val updatedHistory = currentHistory + StatusUpdate(OrderStatus.COMPLETED, Date())
        val historyPayload = updatedHistory.map {
            mapOf(
                "status" to it.status.name,
                "time" to it.time
            )
        }
        firestore.collection("orders").document(orderId)
            .update(
                "orderStatus", OrderStatus.COMPLETED.name,
                "completedAt", Date(),
                "statusHistory", historyPayload
            )
            .await()
        orderDao.completeOrder(orderId, OrderStatus.COMPLETED, Date(), updatedHistory)
    }

    suspend fun rejectOrder(orderId: String, currentHistory: List<StatusUpdate>) {
        val updatedHistory = currentHistory + StatusUpdate(OrderStatus.REJECTED, Date())
        val historyPayload = updatedHistory.map {
            mapOf(
                "status" to it.status.name,
                "time" to it.time
            )
        }
        firestore.collection("orders").document(orderId)
            .update(
                "orderStatus", OrderStatus.REJECTED.name,
                "statusHistory", historyPayload
            )
            .await()
        orderDao.updateOrderStatus(orderId, OrderStatus.REJECTED, updatedHistory)
    }

    fun getOrderItemsByRestaurant(restaurantId: String): Flow<List<OrderItem>> {
        return orderItemDao.getOrderItemsByRestaurant(restaurantId)
    }
}
