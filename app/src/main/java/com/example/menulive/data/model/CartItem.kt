package com.example.menulive.data.model

import java.util.Date

data class Cart(
    val cartId:Int,
    val customerId: Int,
    val items: List<CartItem> = emptyList()
)
data class CartItem(
    val cartItemId: Int,
    val menuItemId: Int,
    val restaurantId: Int,
    val name: String,
    val unitPrice: Double,
    val quantity: Int,
    val addedAt: String
) {
    val subtotal: Double get() = unitPrice * quantity

    fun cartItemToOrderItem(): OrderItem {
        return OrderItem(
            menuItemId = menuItemId,
            name = name,
            unitPrice = unitPrice,
            quantity = quantity
        )
    }



}

