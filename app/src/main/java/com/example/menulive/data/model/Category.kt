package com.example.menulive.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "categories")
data class Category(
    @PrimaryKey
    val id: Int = 0,
    val name: String = "",
    val icon: String = ""
)
