package com.example.menulive.data.repository

import com.example.menulive.data.local.dao.CartDao
import com.example.menulive.data.local.dao.CartItemDao
import com.example.menulive.data.model.Cart
import com.example.menulive.data.model.CartItem
import kotlinx.coroutines.flow.Flow
import java.util.UUID

class CartRepository(private val cartDao: CartDao, private val cartItemDao: CartItemDao) {

    suspend fun getOrCreateCart(customerId: String): Cart {
        return cartDao.getCartByCustomerId(customerId) ?: run {
            val newCart = Cart(
                cartId = UUID.randomUUID().toString(),
                customerId = customerId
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

    suspend fun getCartItem(cartId: String, menuItemId: String): CartItem? {
        return cartItemDao.getCartItem(cartId, menuItemId)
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
