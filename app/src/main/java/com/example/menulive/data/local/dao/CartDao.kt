package com.example.menulive.data.local.dao


import androidx.room.*
import com.example.menulive.data.model.Cart
import com.example.menulive.data.model.CartItem
import kotlinx.coroutines.flow.Flow

@Dao
interface CartDao {


    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCart(cart: Cart)

    @Query("SELECT * FROM cart WHERE customerId = :customerId LIMIT 1")
    suspend fun getCartByCustomerId(customerId: String): Cart?

    @Delete
    suspend fun deleteCart(cart: Cart)

    @Query("SELECT * FROM cart_items WHERE cartId = :cartId")
    fun getCartItems(cartId: String): Flow<List<CartItem>>

    @Query("DELETE FROM cart_items WHERE cartId = :cartId")
    suspend fun clearCart(cartId: String)

    @Query("SELECT * FROM cart WHERE customerId = :customerId AND restaurantId = :restaurantId LIMIT 1")
    suspend fun getCartByCustomerAndRestaurant(customerId: String, restaurantId: String): Cart?
}