package com.example.menulive.data.repository

import com.example.menulive.data.model.Order
import com.example.menulive.data.model.CartItem
import com.example.menulive.data.model.OrderStatus
import java.util.Date

class OrderRepository {

    fun getOrdersByVendor(vendorId: String): List<Order> {
        return listOf(
            Order(
                orderId = "1",
                customerUserId = "c1",
                restaurantId = vendorId,
                items = listOf(
                    CartItem(
                        cartItemId = "item1",
                        menuItemId = "m1",
                        restaurantId = vendorId,
                        quantity = 2,
                        unitPrice = 5000.0,
                        subtotal = 10000.0
                    ),
                    CartItem(
                        cartItemId = "item2",
                        menuItemId = "m2",
                        restaurantId = vendorId,
                        quantity = 1,
                        unitPrice = 8000.0,
                        subtotal = 8000.0
                    )
                ),
                totalAmount = 18000.0,
                pickupTime = null, // Expects Date?, was "12:00"
                paymentMethod = "MOMO",
                paymentStatus = "PAID",
                orderStatus = OrderStatus.CONFIRMED, // Expects OrderStatus enum, was "confirmed"
                createdAt = Date() // LocalDateTime requires API 26, min is 24. Order.kt expects Date.
            ),
            Order(
                orderId = "2",
                customerUserId = "c2",
                restaurantId = vendorId,
                items = listOf(
                    CartItem(
                        cartItemId = "item3",
                        menuItemId = "m1",
                        restaurantId = vendorId,
                        quantity = 1,
                        unitPrice = 5000.0,
                        subtotal = 5000.0
                    )
                ),
                totalAmount = 5000.0,
                pickupTime = null,
                paymentMethod = "MOMO",
                paymentStatus = "PAID",
                orderStatus = OrderStatus.PENDING,
                createdAt = Date()
            )
        )
    }
}
