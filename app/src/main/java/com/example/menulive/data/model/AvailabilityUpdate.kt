package com.example.menulive.data.model

import java.util.Date

data class AvailabilityUpdate(
    val updateId: String,
    val menuItemId: String,
    val oldStatus: AvailabilityStatus,
    val newStatus: AvailabilityStatus,
    val oldQuantity: Int,
    val newQuantity: Int,
    val updatedByUserId: String,
    val updatedAt: Date = Date()
)
