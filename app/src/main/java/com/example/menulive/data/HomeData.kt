package com.example.menulive.data

import com.example.menulive.R
import com.example.menulive.model.Category
import com.example.menulive.model.Food
import com.example.menulive.model.FoodStatus
import com.example.menulive.model.Restaurant

object HomeData {

    val restaurants = listOf(
        Restaurant(
            id = 1,
            name = "Chicken Palace",
            category = "Fast Food",
            distance = 1.2,
            rating = 4.5,
            image = R.drawable.restaurant2
        ),
        Restaurant(
            id = 2,
            name = "African Delights",
            category = "Local Food",
            distance = 0.5,
            rating = 4.3,
            image = R.drawable.restaurant1
        )
    )

    val foods = listOf(
        Food(
            id = 1,
            name = "Grilled Chicken",
            price = 15000,
            restaurantId = 1,
            image = R.drawable.chicken,
            status = FoodStatus.AVAILABLE
        ),
        Food(
            id = 2,
            name = "Rice & Beans",
            price = 8000,
            restaurantId = 2,
            image = R.drawable.rice,
            status = FoodStatus.AVAILABLE
        ),
        Food(
            id = 3,
            name = "Chicken Stew",
            price = 12000,
            restaurantId = 2,
            image = R.drawable.chicken,
            status = FoodStatus.PREPARING
        )
    )

    val categories = listOf(
        Category(1, "Main Food", "🍲"),
        Category(2, "Fast Food", "🍔"),
        Category(3, "Drinks", "🥤"),
        Category(4, "Snacks", "🍟")
    )
}