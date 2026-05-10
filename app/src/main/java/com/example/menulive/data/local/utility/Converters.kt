package com.example.menulive.data.local.utility

import androidx.room.TypeConverter
import com.example.menulive.data.model.AvailabilityStatus
import com.example.menulive.data.model.CartItem
import com.example.menulive.data.model.OrderStatus
import com.example.menulive.data.model.UserRole
import com.example.menulive.data.model.OrderItem
import com.example.menulive.data.model.OrderType
import com.example.menulive.data.model.StatusUpdate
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
    fun fromOrderType(type: OrderType): String = type.name

    @TypeConverter
    fun toOrderType(value: String): OrderType = OrderType.valueOf(value)

    @TypeConverter
    fun fromOrderItemList(list: List<OrderItem>?): String? = Gson().toJson(list)

    @TypeConverter
    fun toOrderItemList(value: String?): List<OrderItem>? {
        val type = object : TypeToken<List<OrderItem>>() {}.type
        return Gson().fromJson(value, type)
    }

    @TypeConverter
    fun fromStatusUpdateList(list: List<StatusUpdate>?): String? = Gson().toJson(list)

    @TypeConverter
    fun toStatusUpdateList(value: String?): List<StatusUpdate>? {
        val type = object : TypeToken<List<StatusUpdate>>() {}.type
        return Gson().fromJson(value, type)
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