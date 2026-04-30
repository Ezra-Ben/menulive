package com.example.menulive.data.repository.local

import com.example.menulive.data.model.Order
import com.example.menulive.data.model.OrderStatus
import java.util.Date

var orders = mutableListOf<Order>(
    Order(
        orderId = "#12345",
        customerUserId = "user_1",
        restaurantId = "res_1", // Cafe Javas
        items = emptyList(),
        totalAmount = 25000.0,
        pickupTime = null,
        paymentMethod = "Mobile Money",
        paymentStatus = "PAID",
        orderStatus = OrderStatus.PREPARING,
        createdAt = Date()
    ),
    Order(
        orderId = "#12346",
        customerUserId = "user_1",
        restaurantId = "res_2", // KFC
        items = emptyList(),
        totalAmount = 32000.0,
        pickupTime = null,
        paymentMethod = "Cash",
        paymentStatus = "PENDING",
        orderStatus = OrderStatus.READY,
        createdAt = Date()
    ),
    Order(
        orderId = "#12347",
        customerUserId = "user_1",
        restaurantId = "res_1",
        items = emptyList(),
        totalAmount = 39900.0,
        pickupTime = null,
        paymentMethod = "Card",
        paymentStatus = "PAID",
        orderStatus = OrderStatus.CONFIRMED,
        createdAt = Date()
    ),
    Order(
        orderId = "#12348",
        customerUserId = "user_1",
        restaurantId = "res_2",
        items = emptyList(),
        totalAmount = 15000.0,
        pickupTime = null,
        paymentMethod = "Mobile Money",
        paymentStatus = "PAID",
        orderStatus = OrderStatus.DISPATCHED,
        createdAt = Date()
    )
)
