package com.example.menulive.data.model

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import java.util.Date

@Entity(tableName = "menu_items",
    foreignKeys = [
        ForeignKey(
            entity = Category::class,
            parentColumns = ["id"],
            childColumns = ["categoryId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = Restaurant::class,
            parentColumns = ["restaurantId"],
            childColumns = ["restaurantId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("categoryId"), Index("restaurantId")]
)
data class MenuItem(
    @PrimaryKey
    val menuItemId: String = "",
    val restaurantId: String = "",
    val name: String = "",
    val description: String = "",
    val categoryId: Int = 0,
    val category: String = "", // Added category name for Firestore compatibility
    val imageUrl: String = "",
    val price: Double = 0.0,
    val availabilityStatus: AvailabilityStatus = AvailabilityStatus.AVAILABLE,
    val quantityRemaining: Int = 0,
    val isActive: Boolean = true,
    val updatedAt: Date = Date() // Added updatedAt
)

enum class AvailabilityStatus {
    AVAILABLE,
    NOT_AVAILABLE,
    PREPARING
}
