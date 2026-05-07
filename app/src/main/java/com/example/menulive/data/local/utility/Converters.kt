package com.example.menulive.data.local.utility

import androidx.room.TypeConverter
import com.example.menulive.data.model.AvailabilityStatus
import com.example.menulive.data.model.CartItem
import com.example.menulive.data.model.OrderStatus
import com.example.menulive.data.model.UserRole
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.util.Date

class Converters {
    @TypeConverter
    fun fromTimestamp(value: Long?): Date? {
        return value?.let { Date(it) }
    }

    @TypeConverter
    fun dateToTimestamp(date: Date?): Long? {
        return date?.time
    }

    @TypeConverter
    fun fromStringList(value: String?): List<String>? {
        val listType = object : TypeToken<List<String>>() {}.type
        return Gson().fromJson(value, listType)
    }

    @TypeConverter
    fun fromListString(list: List<String>?): String? {
        return Gson().toJson(list)
    }

    @TypeConverter
    fun fromCartItemList(value: String?): List<CartItem>? {
        val listType = object : TypeToken<List<CartItem>>() {}.type
        return Gson().fromJson(value, listType)
    }

    @TypeConverter
    fun fromListCartItem(list: List<CartItem>?): String? {
        return Gson().toJson(list)
    }

    @TypeConverter
    fun fromUserRole(role: UserRole): String {
        return role.name
    }

    @TypeConverter
    fun toUserRole(role: String): UserRole {
        return UserRole.valueOf(role)
    }

    @TypeConverter
    fun fromAvailabilityStatus(status: AvailabilityStatus): String {
        return status.name
    }

    @TypeConverter
    fun toAvailabilityStatus(status: String): AvailabilityStatus {
        return AvailabilityStatus.valueOf(status)
    }

    @TypeConverter
    fun fromOrderStatus(status: OrderStatus): String {
        return status.name
    }

    @TypeConverter
    fun toOrderStatus(status: String): OrderStatus {
        return OrderStatus.valueOf(status)
    }
}