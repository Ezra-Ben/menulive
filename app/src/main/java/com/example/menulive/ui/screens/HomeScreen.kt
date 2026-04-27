package com.example.menulive.ui.screens

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.menulive.ui.components.home.CategoryCard
import com.example.menulive.ui.components.home.FoodCard
import com.example.menulive.ui.components.home.HomeHeader
import com.example.menulive.ui.components.home.HomeSearchBar
import com.example.menulive.ui.components.home.RestaurantCard
import com.example.menulive.viewmodel.HomeViewModel

@Composable
fun HomeScreen(paddingValues: PaddingValues, viewModel: HomeViewModel = viewModel()) {

    val uiState by viewModel.uiState.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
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

        androidx.compose.material3.Text("Categories")

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.horizontalScroll(rememberScrollState())
        ) {
            uiState.categories.forEach { category ->

                CategoryCard(
                    icon = category.icon,
                    title = category.name
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        androidx.compose.material3.Text("Popular Foods")

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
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
                    image = food.image
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        androidx.compose.material3.Text("Nearby Restaurants")

        Spacer(modifier = Modifier.height(10.dp))

        uiState.restaurants.forEach { restaurant ->

            RestaurantCard(
                name = restaurant.name,
                type = restaurant.category,
                distance = "${restaurant.distance} km",
                image = restaurant.image
            )

            Spacer(modifier = Modifier.height(10.dp))
        }

        // Added a final spacer to ensure content isn't cramped at the very bottom
        Spacer(modifier = Modifier.height(16.dp))
    }
}
