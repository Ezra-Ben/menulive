package com.example.menulive.data.model

import java.util.Date

data class User(
    val userId: String,
    val fullName: String,
    val email: String,
    val phoneNumber: String,
    val role: UserRole,
    val profilePhotoUrl: String? = null,
    val savedAddresses: List<String>? = null,
    val createdAt: Date = Date()
)

enum class UserRole {
    CUSTOMER,
    VENDOR
}
