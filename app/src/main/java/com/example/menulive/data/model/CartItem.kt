package com.example.menulive.data.model

import java.util.Date

data class CartItem(
    val cartItemId: String,
    val menuItemId: String,
    val restaurantId: String,
    val quantity: Int,
    val unitPrice: Double,
    val subtotal: Double,
    val addedAt: Date = Date()
)
