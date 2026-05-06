package com.example.menulive.viewmodel.vendor.order

import androidx.compose.runtime.*
import androidx.lifecycle.ViewModel
import com.example.menulive.data.repository.local.*
import com.example.menulive.data.model.*
import java.util.Calendar
import java.util.Date

class OrderViewModel : ViewModel() {

    var deliveryName by  mutableStateOf("")
        private set
    var deliveryPhone by  mutableStateOf("")
        private set

    fun onDeliveryNameChange(value: String) { deliveryName = value }
    fun onDeliveryPhoneChange(value: String) { deliveryPhone = value }

    var selectedTab by mutableStateOf(0)
        private set

    fun onTabSelected(index: Int) {
        selectedTab = index
    }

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

    fun rejectOrder(orderId: Int) {
        updateOrder(orderId) { order ->
            order.copy(
                orderStatus = OrderStatus.REJECTED,
                statusHistory = order.statusHistory + StatusUpdate(OrderStatus.REJECTED, currentTime())
            )
        }
    }


    fun moveToNextStatus(orderId: Int) {
        updateOrder(orderId) { order ->
            val nextStatus = nextStatus(order.orderStatus) ?: return@updateOrder order
            order.copy(
                orderStatus = nextStatus,
                statusHistory = order.statusHistory + StatusUpdate(nextStatus, currentTime())
            )
        }
    }


    fun dispatchOrder(orderId: Int, deliveryPersonName: String, deliveryPersonPhone: String) {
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


    fun nextStatus(current: OrderStatus): OrderStatus? = when (current) {
        OrderStatus.CONFIRMED  -> OrderStatus.PREPARING
        OrderStatus.PREPARING  -> OrderStatus.READY
        else -> null
    }


    fun nextStatusLabel(current: OrderStatus): String? = when (current) {
        OrderStatus.CONFIRMED -> "Start Preparing"
        OrderStatus.PREPARING -> "Mark as Ready"

        else -> null
    }


    fun showDispatchForm(status: OrderStatus) = status == OrderStatus.READY

    private fun updateOrder(orderId: Int, transform: (Order) -> Order) {
        val index = OrderData.orders.indexOfFirst { it.orderId == orderId }
        if (index != -1) {
            OrderData.orders[index] = transform(OrderData.orders[index])
        }
    }

    private fun currentTime(): Date {
        return  Calendar.getInstance().time

    }}
