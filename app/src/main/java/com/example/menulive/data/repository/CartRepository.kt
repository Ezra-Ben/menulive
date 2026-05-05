package com.example.menulive.data.repository

import com.example.menulive.data.local.dao.CartItemDao
import com.example.menulive.data.model.CartItem
import kotlinx.coroutines.flow.Flow

class CartRepository(private val cartItemDao: CartItemDao) {
    fun getCartItems(customerId: String): Flow<List<CartItem>> = cartItemDao.getCartItemsByCustomer(customerId)
    suspend fun addToCart(cartItem: CartItem) = cartItemDao.insertCartItem(cartItem)
    suspend fun updateCartItem(cartItem: CartItem) = cartItemDao.updateCartItem(cartItem)
    suspend fun removeFromCart(cartItem: CartItem) = cartItemDao.deleteCartItem(cartItem)
    suspend fun clearCart(customerId: String) = cartItemDao.clearCart(customerId)
}
