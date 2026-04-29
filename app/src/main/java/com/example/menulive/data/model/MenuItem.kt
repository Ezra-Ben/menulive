package com.example.menulive.data.model

data class MenuItem(
    val menuItemId: String,
    val restaurantId: String,
    val name: String,
    val description: String,
    val category: String,
    val imageUrl: String,
    val price: Double,
    val availabilityStatus: AvailabilityStatus,
    val quantityRemaining: Int,
    val isActive: Boolean
)

enum class AvailabilityStatus {
    AVAILABLE,
    NOT_AVAILABLE,
    PREPARING
}
val restaurantMenuItems = listOf(
    MenuItem(
        menuItemId = "1",
        restaurantId = "rest_001",
        name = "Grilled Chicken",
        description = "Tender grilled chicken with spices",
        category = "Main Dishes",
        imageUrl = "https://images.unsplash.com/photo-1598515214211-89d3c73ae83b?w=600",
        price = 15000.0,
        availabilityStatus = AvailabilityStatus.AVAILABLE,
        quantityRemaining = 20,
        isActive = true
    ),
    MenuItem(
        menuItemId = "2",
        restaurantId = "rest_001",
        name = "Rice & Beans",
        description = "Classic rice and beans combo",
        category = "Main Dishes",
        imageUrl = "https://images.unsplash.com/photo-1615865417491-9941019fbc00?w=600",
        price = 8000.0,
        availabilityStatus = AvailabilityStatus.AVAILABLE,
        quantityRemaining = 30,
        isActive = true
    ),
    MenuItem(
        menuItemId = "3",
        restaurantId = "rest_001",
        name = "Fresh Juice",
        description = "Fresh blended fruit juice",
        category = "Drinks",
        imageUrl = "https://images.unsplash.com/photo-1603569283847-aa295f0d016a?w=600",
        price = 5000.0,
        availabilityStatus = AvailabilityStatus.AVAILABLE,
        quantityRemaining = 15,
        isActive = true
    ),
    MenuItem(
        menuItemId = "4",
        restaurantId = "rest_001",
        name = "Samosas",
        description = "Crispy golden samosas with filling",
        category = "Sides",
        imageUrl = "https://images.unsplash.com/photo-1601050690597-df0568f70950?w=600",
        price = 5000.0,
        availabilityStatus = AvailabilityStatus.NOT_AVAILABLE,
        quantityRemaining = 0,
        isActive = true
    ),
    MenuItem(
        menuItemId = "5",
        restaurantId = "rest_001",
        name = "Chocolate Cake",
        description = "Rich moist chocolate cake slice",
        category = "Desserts",
        imageUrl = "https://images.unsplash.com/photo-1606890737304-57a1ca8a5b62?w=600",
        price = 10000.0,
        availabilityStatus = AvailabilityStatus.AVAILABLE,
        quantityRemaining = 10,
        isActive = true
    ),
    MenuItem(
        menuItemId = "6",
        restaurantId = "rest_001",
        name = "Mineral Water",
        description = "500ml chilled mineral water",
        category = "Drinks",
        imageUrl = "https://images.unsplash.com/photo-1553564552-02656d6a2390?w=600",
        price = 2000.0,
        availabilityStatus = AvailabilityStatus.AVAILABLE,
        quantityRemaining = 50,
        isActive = true
    )
)

// Categories for filtering
val foodCategories = listOf("All", "Main Dishes", "Sides", "Drinks", "Desserts")