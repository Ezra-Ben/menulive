package com.example.menulive.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.Date

@Entity(tableName="cart")
data class Cart(
    @PrimaryKey
    val cartId:String,
    val customerId: String,
    val restaurantId: String,
    val createdAt: Date = Date()
)


@Entity(tableName = "cart_items")
data class CartItem(
    @PrimaryKey
    val cartItemId: String,
    val cartId: String,
    val menuItemId: String,
    val name: String,
    val quantity: Int,
    val unitPrice: Double,
    val addedAt: Date = Date()
){
    val subtotal: Double get() = unitPrice * quantity

    }



