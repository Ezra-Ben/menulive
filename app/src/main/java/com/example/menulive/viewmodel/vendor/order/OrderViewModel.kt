package com.example.menulive.viewmodel.vendor.order

import androidx.compose.runtime.*
import androidx.lifecycle.ViewModel
import com.example.menulive.data.repository.local.*
import com.example.menulive.data.model.*

class VendorViewModel : ViewModel() {

    val vendorRestaurantId = 1


    val incomingOrders: List<Order>
        get() = OrderData.orders.filter {
            it.restaurantId == vendorRestaurantId &&
                    it.orderStatus == OrderStatus.PENDING
        }

    val activeOrders: List<Order>
        get() = OrderData.orders.filter {
            it.restaurantId == vendorRestaurantId &&
                    it.orderStatus != OrderStatus.PENDING &&
                    it.orderStatus != OrderStatus.REJECTED &&
                    it.orderStatus != OrderStatus.COMPLETED
        }

    val completedOrders: List<Order>
        get() = OrderData.orders.filter {
            it.restaurantId == vendorRestaurantId &&
                    (it.orderStatus == OrderStatus.COMPLETED || it.orderStatus == OrderStatus.REJECTED)
        }


    var selectedOrderId by mutableStateOf<Int?>(null)
        private set

    val selectedOrder: Order?
        get() = OrderData.orders.find { it.orderId == selectedOrderId }

    fun selectOrder(orderId: Int) {
        selectedOrderId = orderId
    }


    fun acceptOrder(orderId: Int) {
        updateOrder(orderId) { order ->
            order.copy(
                orderStatus = OrderStatus.CONFIRMED,
                statusHistory = order.statusHistory + StatusUpdate(OrderStatus.CONFIRMED, currentTime())
            )
        }
    }

    fun rejectOrder(orderId: String) {
        updateOrder(orderId) { order ->
            order.copy(
                orderStatus = OrderStatus.REJECTED,
                statusHistory = order.statusHistory + StatusUpdate(OrderStatus.REJECTED, currentTime())
            )
        }
    }

    // ── Active order: move to next status ─────────────────────

    fun moveToNextStatus(orderId: String) {
        updateOrder(orderId) { order ->
            val nextStatus = nextStatus(order.orderStatus) ?: return@updateOrder order
            order.copy(
                orderStatus = nextStatus,
                statusHistory = order.statusHistory + StatusUpdate(nextStatus, currentTime())
            )
        }
    }

    // ── Dispatch with delivery person details ─────────────────

    fun dispatchOrder(orderId: String, deliveryPersonName: String, deliveryPersonPhone: String) {
        updateOrder(orderId) { order ->
            order.copy(
                orderStatus = OrderStatus.DISPATCHED,
                deliveryPerson = DeliveryPerson(
                    name = deliveryPersonName,
                    phoneNumber = deliveryPersonPhone
                ),
                statusHistory = order.statusHistory + StatusUpdate(OrderStatus.DISPATCHED, currentTime())
            )
        }
    }

    // ── Helpers ───────────────────────────────────────────────

    // Returns the next logical status for vendor actions
    // PENDING and REJECTED are not handled here (use acceptOrder/rejectOrder)
    // DISPATCHED and COMPLETED are terminal on vendor side
    fun nextStatus(current: OrderStatus): OrderStatus? = when (current) {
        OrderStatus.CONFIRMED  -> OrderStatus.PREPARING
        OrderStatus.PREPARING  -> OrderStatus.READY
        // READY -> DISPATCHED is handled separately via dispatchOrder (needs delivery form)
        else -> null
    }

    // Label for the move-up button based on current status
    fun nextStatusLabel(current: OrderStatus): String? = when (current) {
        OrderStatus.CONFIRMED -> "Start Preparing"
        OrderStatus.PREPARING -> "Mark as Ready"
        // READY shows dispatch form instead of this button
        else -> null
    }

    // Whether to show the dispatch form
    fun showDispatchForm(status: OrderStatus) = status == OrderStatus.READY

    private fun updateOrder(orderId: Int, transform: (Order) -> Order) {
        val index = OrderData.orders.indexOfFirst { it.orderId == orderId }
        if (index != -1) {
            OrderData.orders[index] = transform(OrderData.orders[index])
        }
    }

    private fun currentTime(): String {
        val now = java.util.Calendar.getInstance()
        val hour = now.get(java.util.Calendar.HOUR_OF_DAY)
        val minute = now.get(java.util.Calendar.MINUTE)
        return "%02d:%02d".format(hour, minute)
    }
}
