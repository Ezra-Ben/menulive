package com.example.menulive.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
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
    version = 3,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun restaurantDao(): RestaurantDao
    abstract fun menuItemDao(): MenuItemDao
    abstract fun categoryDao(): CategoryDao
    abstract fun cartItemDao(): CartItemDao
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
                ).fallbackToDestructiveMigration().addMigrations(MIGRATION_1_2).build()
                INSTANCE = instance

                scope.launch(Dispatchers.IO) {
                    DatabaseSeeder(context).seed(instance)
                }

                instance
            }
        }

        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL("""
            CREATE TABLE IF NOT EXISTS cart (
                cartId TEXT NOT NULL PRIMARY KEY,
                customerId TEXT NOT NULL,
                createdAt INTEGER NOT NULL
            )
        """)
                database.execSQL("""
            CREATE TABLE IF NOT EXISTS cart_items (
                cartItemId TEXT NOT NULL PRIMARY KEY,
                cartId TEXT NOT NULL,
                menuItemId TEXT NOT NULL,
                restaurantId TEXT NOT NULL,
                name TEXT NOT NULL,
                quantity INTEGER NOT NULL,
                unitPrice REAL NOT NULL,
                addedAt INTEGER NOT NULL
            )
        """)
                database.execSQL("""
            CREATE TABLE IF NOT EXISTS order_items (
                orderItemId TEXT NOT NULL PRIMARY KEY,
                orderId TEXT NOT NULL,
                menuItemId TEXT NOT NULL,
                name TEXT NOT NULL,
                unitPrice REAL NOT NULL,
                quantity INTEGER NOT NULL
            )
        """)
            }
        }
        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL("ALTER TABLE cart ADD COLUMN restaurantId TEXT NOT NULL DEFAULT ''")
            }
        }
    }
}
