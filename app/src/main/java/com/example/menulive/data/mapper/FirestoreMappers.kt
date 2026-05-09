package com.example.menulive.data.mapper

import com.example.menulive.data.model.*
import com.google.firebase.Timestamp
import java.util.*

/**
 * Mappers to convert Room Entities to Firestore Maps
 */

fun User.toFirestoreMap(): Map<String, Any?> {
    return mapOf(
        "userId" to userId,
        "fullName" to fullName,
        "email" to email,
        "phoneNumber" to phoneNumber,
        "role" to role.name,
        "profilePhotoUrl" to profilePhotoUrl,
        "savedAddress" to savedAddress,
        "latitude" to latitude,
        "longitude" to longitude,
        "createdAt" to Timestamp(createdAt)
    )
}

fun Order.toFirestoreMap(): Map<String, Any?> {
    return mapOf(
        "orderId" to orderId,
        "customerUserId" to customerUserId,
        "restaurantId" to restaurantId,
        "items" to items.map { it.toFirestoreMap() },
        "totalAmount" to totalAmount,
        "pickupTime" to pickupTime?.let { Timestamp(it) },
        "paymentMethod" to paymentMethod,
        "paymentStatus" to paymentStatus,
        "orderStatus" to orderStatus.name,
        "createdAt" to Timestamp(createdAt)
    )
}

fun CartItem.toFirestoreMap(): Map<String, Any?> {
    return mapOf(
        "cartItemId" to cartItemId,
        "menuItemId" to menuItemId,
        "restaurantId" to restaurantId,
        "quantity" to quantity,
        "unitPrice" to unitPrice,
        "subtotal" to subtotal
    )
}

fun MenuItem.toFirestoreMap(): Map<String, Any?> {
    return mapOf(
        "menuItemId" to menuItemId,
        "restaurantId" to restaurantId,
        "name" to name,
        "description" to description,
        "categoryId" to categoryId,
        "imageUrl" to imageUrl,
        "price" to price,
        "availabilityStatus" to availabilityStatus.name,
        "quantityRemaining" to quantityRemaining,
        "isActive" to isActive
    )
}

fun Restaurant.toFirestoreMap(): Map<String, Any?> {
    return mapOf(
        "restaurantId" to restaurantId,
        "ownerUserId" to ownerUserId,
        "name" to name,
        "imageUrl" to imageUrl,
        "description" to description,
        "rating" to rating,
        "physicalAddress" to physicalAddress,
        "latitude" to latitude,
        "longitude" to longitude,
        "openingHours" to openingHours,
        "contactNumber" to contactNumber,
        "categories" to categories
    )
}

fun Category.toFirestoreMap(): Map<String, Any?> {
    return mapOf(
        "id" to id,
        "name" to name,
        "icon" to icon
    )
}

fun AvailabilityUpdate.toFirestoreMap(): Map<String, Any?> {
    return mapOf(
        "updateId" to updateId,
        "menuItemId" to menuItemId,
        "oldStatus" to oldStatus.name,
        "newStatus" to newStatus.name,
        "oldQuantity" to oldQuantity,
        "newQuantity" to newQuantity,
        "updatedByUserId" to updatedByUserId,
        "updatedAt" to Timestamp(updatedAt)
    )
}

/**
 * Mappers to convert Firestore Documents back to Room Entities
 */

@Suppress("UNCHECKED_CAST")
fun Map<String, Any?>.toUser(): User {
    return User(
        userId = this["userId"] as? String ?: "",
        fullName = this["fullName"] as? String ?: "",
        email = this["email"] as? String ?: "",
        phoneNumber = this["phoneNumber"] as? String ?: "",
        role = UserRole.valueOf(this["role"] as? String ?: UserRole.CUSTOMER.name),
        profilePhotoUrl = this["profilePhotoUrl"] as? String,
        savedAddress = this["savedAddress"] as? String,
        latitude = (this["latitude"] as? Number)?.toDouble() ?: 0.0,
        longitude = (this["longitude"] as? Number)?.toDouble() ?: 0.0,
        createdAt = (this["createdAt"] as? Timestamp)?.toDate() ?: Date()
    )
}

@Suppress("UNCHECKED_CAST")
fun Map<String, Any?>.toOrder(): Order {
    val itemsMap = this["items"] as? List<Map<String, Any?>> ?: emptyList()
    return Order(
        orderId = this["orderId"] as? String ?: "",
        customerUserId = this["customerUserId"] as? String ?: "",
        restaurantId = this["restaurantId"] as? String ?: "",
        items = itemsMap.map { it.toCartItem() },
        totalAmount = (this["totalAmount"] as? Number)?.toDouble() ?: 0.0,
        pickupTime = (this["pickupTime"] as? Timestamp)?.toDate(),
        paymentMethod = this["paymentMethod"] as? String ?: "",
        paymentStatus = this["paymentStatus"] as? String ?: "",
        orderStatus = OrderStatus.valueOf(this["orderStatus"] as? String ?: OrderStatus.PENDING.name),
        createdAt = (this["createdAt"] as? Timestamp)?.toDate() ?: Date()
    )
}

fun Map<String, Any?>.toCartItem(): CartItem {
    return CartItem(
        cartItemId = this["cartItemId"] as? String ?: "",
        customerId = "", 
        menuItemId = this["menuItemId"] as? String ?: "",
        restaurantId = this["restaurantId"] as? String ?: "",
        quantity = (this["quantity"] as? Number)?.toInt() ?: 0,
        unitPrice = (this["unitPrice"] as? Number)?.toDouble() ?: 0.0,
        subtotal = (this["subtotal"] as? Number)?.toDouble() ?: 0.0
    )
}

fun Map<String, Any?>.toMenuItem(): MenuItem {
    return MenuItem(
        menuItemId = this["menuItemId"] as? String ?: "",
        restaurantId = this["restaurantId"] as? String ?: "",
        name = this["name"] as? String ?: "",
        description = this["description"] as? String ?: "",
        categoryId = (this["categoryId"] as? Number)?.toInt() ?: 0,
        imageUrl = this["imageUrl"] as? String ?: "",
        price = (this["price"] as? Number)?.toInt() ?: 0,
        availabilityStatus = AvailabilityStatus.valueOf(this["availabilityStatus"] as? String ?: AvailabilityStatus.AVAILABLE.name),
        quantityRemaining = (this["quantityRemaining"] as? Number)?.toInt() ?: 0,
        isActive = this["isActive"] as? Boolean ?: true
    )
}

@Suppress("UNCHECKED_CAST")
fun Map<String, Any?>.toRestaurant(): Restaurant {
    return Restaurant(
        restaurantId = this["restaurantId"] as? String ?: "",
        ownerUserId = this["ownerUserId"] as? String ?: "",
        name = this["name"] as? String ?: "",
        imageUrl = this["imageUrl"] as? String ?: "",
        description = this["description"] as? String ?: "",
        rating = (this["rating"] as? Number)?.toDouble() ?: 0.0,
        physicalAddress = this["physicalAddress"] as? String ?: "",
        latitude = (this["latitude"] as? Number)?.toDouble() ?: 0.0,
        longitude = (this["longitude"] as? Number)?.toDouble() ?: 0.0,
        openingHours = this["openingHours"] as? String ?: "",
        contactNumber = this["contactNumber"] as? String ?: "",
        categories = this["categories"] as? List<String> ?: emptyList()
    )
}

fun Map<String, Any?>.toCategory(): Category {
    return Category(
        id = (this["id"] as? Number)?.toInt() ?: 0,
        name = this["name"] as? String ?: "",
        icon = this["icon"] as? String ?: ""
    )
}

fun Map<String, Any?>.toAvailabilityUpdate(): AvailabilityUpdate {
    return AvailabilityUpdate(
        updateId = this["updateId"] as? String ?: "",
        menuItemId = this["menuItemId"] as? String ?: "",
        oldStatus = AvailabilityStatus.valueOf(this["oldStatus"] as? String ?: AvailabilityStatus.AVAILABLE.name),
        newStatus = AvailabilityStatus.valueOf(this["newStatus"] as? String ?: AvailabilityStatus.AVAILABLE.name),
        oldQuantity = (this["oldQuantity"] as? Number)?.toInt() ?: 0,
        newQuantity = (this["newQuantity"] as? Number)?.toInt() ?: 0,
        updatedByUserId = this["updatedByUserId"] as? String ?: "",
        updatedAt = (this["updatedAt"] as? Timestamp)?.toDate() ?: Date()
    )
}
