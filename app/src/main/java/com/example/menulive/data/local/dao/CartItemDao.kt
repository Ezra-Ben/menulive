package com.example.menulive.data.local.dao

import androidx.room.*
import com.example.menulive.data.model.CartItem
import kotlinx.coroutines.flow.Flow

@Dao
interface CartItemDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCartItem(cartItem: CartItem)

    @Update
    suspend fun updateCartItem(cartItem: CartItem)

    @Delete
    suspend fun deleteCartItem(cartItem: CartItem)

    @Query("SELECT * FROM cart_items WHERE cartId = :cartId AND menuItemId = :menuItemId LIMIT 1")
    suspend fun getCartItem(cartId: String, menuItemId: String): CartItem?
}
