package com.example.menulive.ui.screens

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.menulive.ui.components.CategoryCard
import com.example.menulive.ui.components.FoodCard
import com.example.menulive.ui.components.HomeHeader
import com.example.menulive.ui.components.HomeSearchBar
import com.example.menulive.ui.components.RestaurantCard
import com.example.menulive.viewmodel.HomeViewModel

@Composable
fun HomeScreen(
    navController: NavController,
    paddingValues: PaddingValues = PaddingValues(0.dp),
    viewModel: HomeViewModel = viewModel()
) {

    val uiState by viewModel.uiState.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(paddingValues)
            .padding(horizontal = 16.dp)
            .verticalScroll(rememberScrollState())
    ) {

        Spacer(modifier = Modifier.height(16.dp))

        HomeHeader()

        Spacer(modifier = Modifier.height(16.dp))

        HomeSearchBar(
            query = uiState.searchQuery,
            onQueryChange = {
                viewModel.onSearchQueryChange(it)
            }
        )

        Spacer(modifier = Modifier.height(20.dp))

        Text("Categories")

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState())
        ) {
            uiState.categories.forEach { category ->

                CategoryCard(
                    icon = category.icon,
                    title = category.name,
                    onClick = {
                        navController.navigate(
                            "category/${category.name}"
                        )
                    }
                )

                Spacer(modifier = Modifier.width(12.dp))
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Text("Popular Foods")

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState())
        ) {
            uiState.filteredFoods.forEach { food ->

                val restaurant = uiState.restaurants.find {
                    it.id == food.restaurantId
                }

                FoodCard(
                    title = food.name,
                    price = "${food.price} UGX",
                    restaurant = restaurant?.name ?: "",
                    image = food.image,
                    onClick = {
                        navController.navigate(
                            "food_details/${food.id}"
                        )
                    }
                )

                Spacer(modifier = Modifier.width(12.dp))
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Text("Nearby Restaurants")

        Spacer(modifier = Modifier.height(10.dp))

        uiState.restaurants.forEach { restaurant ->

            RestaurantCard(
                name = restaurant.name,
                type = restaurant.category,
                distance = "${restaurant.distance} km",
                image = restaurant.image,
                onClick = {
                    navController.navigate(
                        "restaurant/${restaurant.id}"
                    )
                }
            )

            Spacer(modifier = Modifier.height(10.dp))
        }

        Spacer(modifier = Modifier.height(16.dp))
    }
}