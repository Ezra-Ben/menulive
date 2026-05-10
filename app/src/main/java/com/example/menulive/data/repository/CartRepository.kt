package com.example.menulive.data.repository

import com.example.menulive.data.local.dao.CartDao
import com.example.menulive.data.local.dao.CartItemDao
import com.example.menulive.data.model.Cart
import com.example.menulive.data.model.CartItem
import kotlinx.coroutines.flow.Flow
import java.util.UUID

class CartRepository(private val cartDao: CartDao,    private val cartItemDao: CartItemDao) {



    suspend fun getOrCreateCart(customerId: String, restaurantId: String): Cart {
        return cartDao.getCartByCustomerAndRestaurant(customerId, restaurantId) ?: run {
            val newCart = Cart(
                cartId = UUID.randomUUID().toString(),
                customerId = customerId,
                restaurantId = restaurantId
            )
            cartDao.insertCart(newCart)
            newCart
        }
    }

    suspend fun deleteCart(cart: Cart) {
        cartDao.deleteCart(cart)
    }



    fun getCartItems(cartId: String): Flow<List<CartItem>> {
        return cartDao.getCartItems(cartId)
    }

    suspend fun addToCart(cartItem: CartItem) {
        cartItemDao.insertCartItem(cartItem)
    }

    suspend fun updateCartItem(cartItem: CartItem) {
        cartItemDao.updateCartItem(cartItem)
    }

    suspend fun removeFromCart(cartItem: CartItem) {
        cartItemDao.deleteCartItem(cartItem)
    }

    suspend fun clearCart(cartId: String) {
        cartDao.clearCart(cartId)
    }
}