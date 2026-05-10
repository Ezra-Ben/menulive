package com.example.menulive.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.example.menulive.data.local.dao.*
import com.example.menulive.data.local.utility.Converters
import com.example.menulive.data.local.utility.DatabaseSeeder
import com.example.menulive.data.model.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [
        User::class,
        Restaurant::class,
        MenuItem::class,
        CartItem::class,
        Cart::class,
        Order::class,
        OrderItem::class,
        AvailabilityUpdate::class,
        Category::class
    ],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun restaurantDao(): RestaurantDao
    abstract fun menuItemDao(): MenuItemDao
    abstract fun categoryDao(): CategoryDao

    abstract fun orderDao(): OrderDao

    abstract fun cartDao(): CartDao

    abstract fun cartItemDao(): CartItemDao

    abstract fun orderItemDao(): OrderItemDao

    abstract fun availabilityUpdateDao(): AvailabilityUpdateDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context, scope: CoroutineScope): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "menu_live_database"
                )
                    .fallbackToDestructiveMigration()
                    .build()

                INSTANCE = instance

                scope.launch(Dispatchers.IO) {
                    DatabaseSeeder(context).seed(instance)
                }

                instance
            }
        }
    }
}
