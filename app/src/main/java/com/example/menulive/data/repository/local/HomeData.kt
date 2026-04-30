package com.example.menulive.data.repository.local

import com.example.menulive.R
import com.example.menulive.data.model.AvailabilityStatus
import com.example.menulive.data.model.Category
import com.example.menulive.data.model.MenuItem
import com.example.menulive.data.model.Restaurant

object HomeData {

    val restaurants = listOf(

        Restaurant(
            restaurantId = "1",
            ownerUserId = "owner_1",
            name = "Chicken Palace",
            imageUrl = R.drawable.restaurant1.toString(),
            description = "Fast Food meals and quick service.",
            rating = 4.5,
            distance = 1.2,
            physicalAddress = "Nakasero, Kampala",
            latitude = 0.0,
            longitude = 0.0,
            openingHours = "8am - 10pm",
            contactNumber = "0700000001",
            categories = listOf("Fast Food")
        ),

        Restaurant(
            restaurantId = "2",
            ownerUserId = "owner_2",
            name = "African Delights",
            imageUrl = R.drawable.restaurant2.toString(),
            description = "Local dishes and fresh meals.",
            rating = 4.3,
            distance = 0.5,
            physicalAddress = "Wandegeya, Kampala",
            latitude = 0.0,
            longitude = 0.0,
            openingHours = "8am - 10pm",
            contactNumber = "0700000002",
            categories = listOf("Local Food")
        ),

        Restaurant(
            restaurantId = "3",
            ownerUserId = "owner_3",
            name = "City Bites",
            imageUrl = R.drawable.restaurant3.toString(),
            description = "Modern meals and snacks.",
            rating = 4.8,
            distance = 2.0,
            physicalAddress = "Kololo, Kampala",
            latitude = 0.0,
            longitude = 0.0,
            openingHours = "9am - 11pm",
            contactNumber = "0700000003",
            categories = listOf("Modern Meals")
        ),

        Restaurant(
            restaurantId = "4",
            ownerUserId = "owner_4",
            name = "Fresh Corner",
            imageUrl = R.drawable.restaurant4.toString(),
            description = "Healthy meals, juices and salads.",
            rating = 4.4,
            distance = 1.7,
            physicalAddress = "Bugolobi, Kampala",
            latitude = 0.0,
            longitude = 0.0,
            openingHours = "7am - 9pm",
            contactNumber = "0700000004",
            categories = listOf("Healthy Food")
        )
    )

    val menuItems = listOf(

        MenuItem(
            menuItemId = "1",
            restaurantId = "1",
            name = "Grilled Chicken",
            description = "Juicy grilled chicken served with chips and fresh salad.",
            category = "Main Food",
            imageUrl = R.drawable.chicken.toString(),
            price = 15000.0,
            availabilityStatus = AvailabilityStatus.AVAILABLE,
            quantityRemaining = 10,
            isActive = true
        ),

        MenuItem(
            menuItemId = "2",
            restaurantId = "2",
            name = "Rice & Beans",
            description = "Traditional rice and beans served hot with vegetables.",
            category = "Main Food",
            imageUrl = R.drawable.rice.toString(),
            price = 8000.0,
            availabilityStatus = AvailabilityStatus.AVAILABLE,
            quantityRemaining = 12,
            isActive = true
        ),

        MenuItem(
            menuItemId = "3",
            restaurantId = "2",
            name = "Chicken Stew",
            description = "Rich chicken stew cooked with spices and served with rice.",
            category = "Main Food",
            imageUrl = R.drawable.chicken_stew.toString(),
            price = 12000.0,
            availabilityStatus = AvailabilityStatus.PREPARING,
            quantityRemaining = 6,
            isActive = true
        ),

        MenuItem(
            menuItemId = "4",
            restaurantId = "1",
            name = "Mango Juice",
            description = "Fresh mango juice blended with ice.",
            category = "Drinks",
            imageUrl = R.drawable.juice.toString(),
            price = 6000.0,
            availabilityStatus = AvailabilityStatus.AVAILABLE,
            quantityRemaining = 15,
            isActive = true
        ),

        MenuItem(
            menuItemId = "5",
            restaurantId = "1",
            name = "Beef Burger",
            description = "Beef burger served with fries.",
            category = "Fast Food",
            imageUrl = R.drawable.burger.toString(),
            price = 14000.0,
            availabilityStatus = AvailabilityStatus.AVAILABLE,
            quantityRemaining = 9,
            isActive = true
        ),

        MenuItem(
            menuItemId = "6",
            restaurantId = "2",
            name = "Chapati Roll",
            description = "Rolled chapati with eggs and vegetables.",
            category = "Snacks",
            imageUrl = R.drawable.chapati.toString(),
            price = 7000.0,
            availabilityStatus = AvailabilityStatus.AVAILABLE,
            quantityRemaining = 8,
            isActive = true
        ),

        MenuItem(
            menuItemId = "7",
            restaurantId = "3",
            name = "Pilau Rice",
            description = "Spiced pilau rice with beef pieces.",
            category = "Main Food",
            imageUrl = R.drawable.pilau.toString(),
            price = 11000.0,
            availabilityStatus = AvailabilityStatus.AVAILABLE,
            quantityRemaining = 11,
            isActive = true
        ),

        MenuItem(
            menuItemId = "8",
            restaurantId = "4",
            name = "Fruit Salad",
            description = "Mixed fresh fruits served chilled.",
            category = "Healthy Food",
            imageUrl = R.drawable.salad.toString(),
            price = 9000.0,
            availabilityStatus = AvailabilityStatus.AVAILABLE,
            quantityRemaining = 7,
            isActive = true
        ),

        MenuItem(
            menuItemId = "9",
            restaurantId = "4",
            name = "Passion Juice",
            description = "Fresh passion fruit juice.",
            category = "Drinks",
            imageUrl = R.drawable.juice2.toString(),
            price = 6500.0,
            availabilityStatus = AvailabilityStatus.AVAILABLE,
            quantityRemaining = 14,
            isActive = true
        ),

        MenuItem(
            menuItemId = "10",
            restaurantId = "3",
            name = "Chicken Wings",
            description = "Spicy wings with dipping sauce.",
            category = "Fast Food",
            imageUrl = R.drawable.wings.toString(),
            price = 13000.0,
            availabilityStatus = AvailabilityStatus.PREPARING,
            quantityRemaining = 5,
            isActive = true
        ),

        MenuItem(
            menuItemId = "11",
            restaurantId = "1",
            name = "French Fries",
            description = "Crispy golden fries.",
            category = "Snacks",
            imageUrl = R.drawable.fries.toString(),
            price = 5000.0,
            availabilityStatus = AvailabilityStatus.AVAILABLE,
            quantityRemaining = 18,
            isActive = true
        ),

        MenuItem(
            menuItemId = "12",
            restaurantId = "4",
            name = "Vegetable Wrap",
            description = "Fresh vegetable wrap with sauce.",
            category = "Healthy Food",
            imageUrl = R.drawable.wrap.toString(),
            price = 10000.0,
            availabilityStatus = AvailabilityStatus.NOT_AVAILABLE,
            quantityRemaining = 0,
            isActive = true
        )
    )

    val categories = listOf(
        Category(1, "Main Food", "🍲"),
        Category(2, "Fast Food", "🍔"),
        Category(3, "Drinks", "🥤"),
        Category(4, "Snacks", "🍟")
    )
}