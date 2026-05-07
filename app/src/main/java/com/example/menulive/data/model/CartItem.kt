package com.example.menulive.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.Date

@Entity(tableName = "cart_items")
data class CartItem(
    @PrimaryKey
    val cartItemId: String,
    val customerId: String,
    val menuItemId: String,
    val restaurantId: String,
    val quantity: Int,
    val unitPrice: Double,
    val subtotal: Double,
    val addedAt: Date = Date()
)
