package com.example.menulive.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.Date

@Entity(tableName="cart")
data class Cart(
    @PrimaryKey
    val cartId:String,
    val customerId: String,
    val createdAt: Date = Date()
)


@Entity(tableName = "cart_items", primaryKeys = ["cartId", "menuItemId"])
data class CartItem(
    val cartId: String,
    val menuItemId: String,
    val restaurantId: String,
    val name: String,
    val quantity: Int,
    val unitPrice: Int,
    val addedAt: Date = Date()
){
    val subtotal: Int get() = unitPrice * quantity
}
