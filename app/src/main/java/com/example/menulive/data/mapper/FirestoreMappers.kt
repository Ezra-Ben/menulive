package com.example.menulive.data.mapper

import com.example.menulive.data.model.*
import com.google.firebase.Timestamp
import java.util.*

/**
 * Helper to safely parse numbers from Firestore (which can be Long or Double)
 */
fun Any?.toIntSafe(): Int = when (this) {
    is Number -> this.toInt()
    is String -> this.toIntOrNull() ?: 0
    else -> 0
}

fun Any?.toDoubleSafe(): Double = when (this) {
    is Number -> this.toDouble()
    is String -> this.toDoubleOrNull() ?: 0.0
    else -> 0.0
}

/**
 * Mappers to convert Room Entities to Firestore Maps (DTOs)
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

fun Restaurant.toFirestoreMap(): Map<String, Any?> {
    return mapOf(
        "restaurantId" to restaurantId,
        "ownerUserId" to ownerUserId,
        "name" to name,
        "imageUrl" to imageUrl,
        "description" to description,
        "rating" to rating,
        "distance" to distance,
        "physicalAddress" to physicalAddress,
        "latitude" to latitude,
        "longitude" to longitude,
        "openingHours" to openingHours,
        "contactNumber" to contactNumber,
        "categories" to categories,
        "createdAt" to Timestamp(createdAt)
    )
}

fun MenuItem.toFirestoreMap(): Map<String, Any?> {
    return mapOf(
        "menuItemId" to menuItemId,
        "restaurantId" to restaurantId,
        "name" to name,
        "description" to description,
        "categoryId" to categoryId,
        "category" to category,
        "imageUrl" to imageUrl,
        "price" to price,
        "availabilityStatus" to availabilityStatus.name,
        "quantityRemaining" to quantityRemaining,
        "isActive" to isActive,
        "updatedAt" to Timestamp(updatedAt)
    )
}

fun Order.toFirestoreMap(): Map<String, Any?> {
    return mapOf(
        "orderId" to orderId,
        "restaurantId" to restaurantId,
        "customerId" to customerId,
        "orderStatus" to orderStatus.name,
        "orderType" to orderType.name,
        "placedAt" to Timestamp(placedAt),
        "estimatedPickupTime" to estimatedPickupTime?.let { Timestamp(it) },
        "estimatedDeliveryTime" to estimatedDeliveryTime?.let { Timestamp(it) },
        "deliveryPerson" to deliveryPerson?.let {
            mapOf(
                "id" to it.id,
                "name" to it.name,
                "phoneNumber" to it.phoneNumber
            )
        },
        "completedAt" to completedAt?.let { Timestamp(it) },
        "statusHistory" to statusHistory.map {
            mapOf(
                "status" to it.status.name,
                "time" to Timestamp(it.time)
            )
        }
    )
}

fun OrderItem.toFirestoreMap(): Map<String, Any?> {
    return mapOf(
        "orderItemId" to orderItemId,
        "orderId" to orderId,
        "menuItemId" to menuItemId,
        "name" to name,
        "unitPrice" to unitPrice,
        "quantity" to quantity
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
 * Mappers to convert Firestore Documents (Maps) back to Room Entities
 */

fun Map<String, Any?>.toUser(): User {
    return User(
        userId = this["userId"] as? String ?: "",
        fullName = this["fullName"] as? String ?: "",
        email = this["email"] as? String ?: "",
        phoneNumber = this["phoneNumber"] as? String ?: "",
        role = UserRole.valueOf(this["role"] as? String ?: UserRole.CUSTOMER.name),
        profilePhotoUrl = this["profilePhotoUrl"] as? String,
        savedAddress = this["savedAddress"] as? String,
        latitude = this["latitude"].toDoubleSafe(),
        longitude = this["longitude"].toDoubleSafe(),
        createdAt = (this["createdAt"] as? Timestamp)?.toDate() ?: Date()
    )
}

fun Map<String, Any?>.toRestaurant(): Restaurant {
    return Restaurant(
        restaurantId = this["restaurantId"] as? String ?: "",
        ownerUserId = this["ownerUserId"] as? String ?: "",
        name = this["name"] as? String ?: "",
        imageUrl = this["imageUrl"] as? String ?: "",
        description = this["description"] as? String ?: "",
        rating = this["rating"].toDoubleSafe(),
        distance = this["distance"].toDoubleSafe(),
        physicalAddress = this["physicalAddress"] as? String ?: "",
        latitude = this["latitude"].toDoubleSafe(),
        longitude = this["longitude"].toDoubleSafe(),
        openingHours = this["openingHours"] as? String ?: "",
        contactNumber = this["contactNumber"] as? String ?: "",
        categories = (this["categories"] as? List<*>)?.filterIsInstance<String>() ?: emptyList(),
        createdAt = (this["createdAt"] as? Timestamp)?.toDate() ?: Date()
    )
}

fun Map<String, Any?>.toMenuItem(): MenuItem {
    return MenuItem(
        menuItemId = this["menuItemId"] as? String ?: "",
        restaurantId = this["restaurantId"] as? String ?: "",
        name = this["name"] as? String ?: "",
        description = this["description"] as? String ?: "",
        categoryId = this["categoryId"].toIntSafe(),
        category = this["category"] as? String ?: "",
        imageUrl = this["imageUrl"] as? String ?: "",
        price = this["price"].toIntSafe(),
        availabilityStatus = AvailabilityStatus.valueOf(this["availabilityStatus"] as? String ?: AvailabilityStatus.AVAILABLE.name),
        quantityRemaining = this["quantityRemaining"].toIntSafe(),
        isActive = this["isActive"] as? Boolean ?: true,
        updatedAt = (this["updatedAt"] as? Timestamp)?.toDate() ?: Date()
    )
}

fun Map<String, Any?>.toCategory(): Category {
    return Category(
        id = this["id"].toIntSafe(),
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
        oldQuantity = this["oldQuantity"].toIntSafe(),
        newQuantity = this["newQuantity"].toIntSafe(),
        updatedByUserId = this["updatedByUserId"] as? String ?: "",
        updatedAt = (this["updatedAt"] as? Timestamp)?.toDate() ?: Date()
    )
}

@Suppress("UNCHECKED_CAST")
fun Map<String, Any?>.toOrder(): Order {
    val dpMap = this["deliveryPerson"] as? Map<String, Any?>
    val deliveryPerson = dpMap?.let {
        DeliveryPerson(
            id = it["id"] as? String ?: "",
            name = it["name"] as? String ?: "",
            phoneNumber = it["phoneNumber"] as? String ?: ""
        )
    }

    val historyList = this["statusHistory"] as? List<Map<String, Any?>> ?: emptyList()
    val statusHistory = historyList.map {
        StatusUpdate(
            status = OrderStatus.valueOf(it["status"] as? String ?: OrderStatus.PENDING.name),
            time = (it["time"] as? Timestamp)?.toDate() ?: Date()
        )
    }

    return Order(
        orderId = this["orderId"] as? String ?: "",
        restaurantId = this["restaurantId"] as? String ?: "",
        customerId = this["customerId"] as? String ?: "",
        orderStatus = OrderStatus.valueOf(this["orderStatus"] as? String ?: OrderStatus.PENDING.name),
        orderType = OrderType.valueOf(this["orderType"] as? String ?: OrderType.PICKUP.name),
        placedAt = (this["placedAt"] as? Timestamp)?.toDate() ?: Date(),
        estimatedPickupTime = (this["estimatedPickupTime"] as? Timestamp)?.toDate(),
        estimatedDeliveryTime = (this["estimatedDeliveryTime"] as? Timestamp)?.toDate(),
        deliveryPerson = deliveryPerson,
        completedAt = (this["completedAt"] as? Timestamp)?.toDate(),
        statusHistory = statusHistory
    )
}

fun Map<String, Any?>.toOrderItem(): OrderItem {
    return OrderItem(
        orderItemId = this["orderItemId"] as? String ?: "",
        orderId = this["orderId"] as? String ?: "",
        menuItemId = this["menuItemId"] as? String ?: "",
        name = this["name"] as? String ?: "",
        unitPrice = this["unitPrice"].toIntSafe(),
        quantity = this["quantity"].toIntSafe()
    )
}
