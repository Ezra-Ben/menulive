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
            image = R.drawable.restaurant1
        ),

        Restaurant(
            id = 2,
            name = "African Delights",
            category = "Local Food",
            distance = 0.5,
            rating = 4.3,
            image = R.drawable.restaurant2
        ),

        Restaurant(
            id = 3,
            name = "City Bites",
            category = "Modern Meals",
            distance = 2.0,
            rating = 4.8,
            image = R.drawable.restaurant3
        ),

        Restaurant(
            id = 4,
            name = "Fresh Corner",
            category = "Healthy Food",
            distance = 1.7,
            rating = 4.4,
            image = R.drawable.restaurant4
        )
    )

    val foods = listOf(

        Food(
            id = 1,
            name = "Grilled Chicken",
            price = 15000,
            restaurantId = 1,
            image = R.drawable.chicken,
            status = FoodStatus.AVAILABLE,
            category = "Main Food",
            description = "Juicy grilled chicken served with chips and fresh salad.",
            rating = 4.7
        ),

        Food(
            id = 2,
            name = "Rice & Beans",
            price = 8000,
            restaurantId = 2,
            image = R.drawable.rice,
            status = FoodStatus.AVAILABLE,
            category = "Main Food",
            description = "Traditional rice and beans served hot with vegetables.",
            rating = 4.3
        ),

        Food(
            id = 3,
            name = "Chicken Stew",
            price = 12000,
            restaurantId = 2,
            image = R.drawable.chicken_stew,
            status = FoodStatus.PREPARING,
            category = "Main Food",
            description = "Rich chicken stew cooked with spices and served with rice.",
            rating = 4.5
        ),

        Food(
            id = 4,
            name = "Mango Juice",
            price = 6000,
            restaurantId = 1,
            image = R.drawable.juice,
            status = FoodStatus.AVAILABLE,
            category = "Drinks",
            description = "Fresh mango juice blended with ice.",
            rating = 5.0
        ),

        Food(
            id = 5,
            name = "Beef Burger",
            price = 14000,
            restaurantId = 1,
            image = R.drawable.burger,
            status = FoodStatus.AVAILABLE,
            category = "Fast Food",
            description = "Beef burger served with fries.",
            rating = 4.4
        ),

        Food(
            id = 6,
            name = "Chapati Roll",
            price = 7000,
            restaurantId = 2,
            image = R.drawable.chapati,
            status = FoodStatus.AVAILABLE,
            category = "Snacks",
            description = "Rolled chapati with eggs and vegetables.",
            rating = 4.2
        ),

        Food(
            id = 7,
            name = "Pilau Rice",
            price = 11000,
            restaurantId = 3,
            image = R.drawable.pilau,
            status = FoodStatus.AVAILABLE,
            category = "Main Food",
            description = "Spiced pilau rice with beef pieces.",
            rating = 4.6
        ),

        Food(
            id = 8,
            name = "Fruit Salad",
            price = 9000,
            restaurantId = 4,
            image = R.drawable.salad,
            status = FoodStatus.AVAILABLE,
            category = "Healthy Food",
            description = "Mixed fresh fruits served chilled.",
            rating = 4.5
        ),

        Food(
            id = 9,
            name = "Passion Juice",
            price = 6500,
            restaurantId = 4,
            image = R.drawable.juice2,
            status = FoodStatus.AVAILABLE,
            category = "Drinks",
            description = "Fresh passion fruit juice.",
            rating = 4.7
        ),

        Food(
            id = 10,
            name = "Chicken Wings",
            price = 13000,
            restaurantId = 3,
            image = R.drawable.wings,
            status = FoodStatus.PREPARING,
            category = "Fast Food",
            description = "Spicy wings with dipping sauce.",
            rating = 4.6
        ),

        Food(
            id = 11,
            name = "French Fries",
            price = 5000,
            restaurantId = 1,
            image = R.drawable.fries,
            status = FoodStatus.AVAILABLE,
            category = "Snacks",
            description = "Crispy golden fries.",
            rating = 4.1
        ),

        Food(
            id = 12,
            name = "Vegetable Wrap",
            price = 10000,
            restaurantId = 4,
            image = R.drawable.wrap,
            status = FoodStatus.NOT_AVAILABLE,
            category = "Healthy Food",
            description = "Fresh vegetable wrap with sauce.",
            rating = 4.3
        )
    )

    val categories = listOf(
        Category(1, "Main Food", "🍲"),
        Category(2, "Fast Food", "🍔"),
        Category(3, "Drinks", "🥤"),
        Category(4, "Snacks", "🍟")
    )
}