package com.example.menulive.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.Date

@Entity(tableName = "users")
data class User(
    @PrimaryKey
    val userId: String = "",
    val fullName: String = "",
    val email: String = "",
    val phoneNumber: String = "",
    val password: String = "", // Added password field
    val role: UserRole = UserRole.CUSTOMER,
    val profilePhotoUrl: String? = null,
    val savedAddress: String? = null,
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val createdAt: Date = Date()
)

enum class UserRole {
    CUSTOMER,
    VENDOR
}
