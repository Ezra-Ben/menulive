package com.example.menulive.viewmodel.customer.order

import androidx.compose.runtime.*
import androidx.lifecycle.ViewModel
import com.example.menulive.data.model.DeliveryPerson
import com.example.menulive.data.model.Order
import com.example.menulive.data.model.OrderStatus
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class OrderViewModel : ViewModel() {

    var orders by mutableStateOf<List<Order>>(emptyList())
        private set

    var selectedOrderId by mutableStateOf<Int?>(null)
        private set

    val selectedOrder: Order?
        get() = orders.find { it.orderId == selectedOrderId }

    fun loadInitialOrders(initialOrders: List<Order>) {
        orders = initialOrders
    }

    fun selectOrder(orderId: Int) {
        selectedOrderId = orderId
    }

    fun updateOrderStatus(orderId: Int, newStatus: OrderStatus) {
        orders = orders.map { order ->
            if (order.orderId == orderId) {
                order.copy(orderStatus = newStatus)
            } else order
        }
    }

    fun dispatchOrder(
        orderId: Int,
        deliveryPerson: DeliveryPerson
    ) {
        orders = orders.map { order ->
            if (order.orderId == orderId) {
                order.copy(
                    orderStatus = OrderStatus.DISPATCHED,
                    deliveryPerson = deliveryPerson
                )
            } else order
        }
    }

    fun markAsReceived(orderId: Int) {
        orders = orders.map { order ->
            if (order.orderId == orderId) {
                order.copy(
                    orderStatus = OrderStatus.COMPLETED,
                    completedAt = currentTime()
                )
            } else order
        }
    }

    fun rejectOrder(orderId: Int) {
        updateOrderStatus(orderId, OrderStatus.REJECTED)
    }

    fun moveToNextStatus(orderId: Int) {
        orders = orders.map { order ->
            if (order.orderId == orderId) {
                val nextStatus = when (order.orderStatus) {
                    OrderStatus.PENDING -> OrderStatus.CONFIRMED
                    OrderStatus.CONFIRMED -> OrderStatus.PREPARING
                    OrderStatus.PREPARING -> OrderStatus.READY
                    OrderStatus.READY -> OrderStatus.DISPATCHED
                    OrderStatus.DISPATCHED -> OrderStatus.COMPLETED
                    else -> order.orderStatus
                }

                order.copy(orderStatus = nextStatus)
            } else order
        }
    }

    private fun currentTime(): String {
        return SimpleDateFormat(
            "MMM dd, yyyy h:mm a",
            Locale.getDefault()
        ).format(Date())
    }
}