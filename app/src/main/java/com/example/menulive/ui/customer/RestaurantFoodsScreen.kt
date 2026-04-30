package com.example.menulive.ui.customer

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController

import com.example.menulive.data.repository.local.HomeData
import com.example.menulive.ui.customer.components.home.FoodCard
import com.example.menulive.viewmodel.customer.RestaurantFoodsViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RestaurantFoodsScreen(
    restaurantId: String,
    navController: NavController,
    viewModel: RestaurantFoodsViewModel = viewModel()
) {

    LaunchedEffect(restaurantId) {
        viewModel.loadFoods(restaurantId)
    }

    val uiState by viewModel.uiState.collectAsState()

    val restaurant =
        HomeData.restaurants.find {
            it.restaurantId == restaurantId
        }

    val restaurantName =
        restaurant?.name ?: "Restaurant"

    Scaffold(
        modifier = Modifier.fillMaxSize(),

        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = restaurantName,
                        fontWeight = FontWeight.Bold
                    )
                },

                navigationIcon = {
                    IconButton(
                        onClick = {
                            navController.popBackStack()
                        }
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                }
            )
        }

    ) { innerPadding ->

        LazyVerticalGrid(
            columns = GridCells.Fixed(2),

            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 12.dp),

            verticalArrangement = Arrangement.spacedBy(14.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),

            contentPadding = PaddingValues(
                top = 12.dp,
                bottom = 20.dp
            )
        ) {

            items(uiState.menuItems) { item ->

                FoodCard(
                    title = item.name,
                    price = "UGX ${item.price.toInt()}",
                    restaurant = restaurantName,
                    image = item.imageUrl.toInt(),

                    onClick = {
                        navController.navigate(
                            "food_details/${item.menuItemId}"
                        )
                    }
                )
            }
        }
    }
}