package com.example.menulive.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.Date

@Entity(tableName = "availability_updates")
data class AvailabilityUpdate(
    @PrimaryKey
    val updateId: String,
    val menuItemId: String,
    val oldStatus: AvailabilityStatus,
    val newStatus: AvailabilityStatus,
    val oldQuantity: Int,
    val newQuantity: Int,
    val updatedByUserId: String,
    val updatedAt: Date = Date()
)
