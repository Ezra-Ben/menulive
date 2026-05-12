package com.example.menulive.ui.customer

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.menulive.ui.customer.components.home.CategoryCard
import com.example.menulive.ui.customer.components.home.HomeHeader
import com.example.menulive.ui.customer.components.home.HomeSearchBar
import com.example.menulive.ui.customer.components.home.MenuItemCard
import com.example.menulive.ui.customer.components.home.RestaurantCard
import com.example.menulive.viewmodel.customer.home.HomeViewModel
import com.example.menulive.viewmodel.rememberAppViewModelFactory

@Composable
fun HomeScreen(
    onRestaurantClick: (String) -> Unit,
    onMenuItemClick: (String) -> Unit,
    onCartClick: () -> Unit,
    paddingValues: PaddingValues,
    viewModel: HomeViewModel = run {
        val appFactory = rememberAppViewModelFactory()
        viewModel(factory = appFactory)
    }
) {
    val uiState by viewModel.uiState.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(top = paddingValues.calculateTopPadding())
            .padding(horizontal = 16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Spacer(modifier = Modifier.height(16.dp))
        HomeHeader(onCartClick = onCartClick)

        Spacer(modifier = Modifier.height(16.dp))
        HomeSearchBar(
            query = uiState.searchQuery,
            onQueryChange = { viewModel.onSearchQueryChange(it) }
        )

        Spacer(modifier = Modifier.height(24.dp))
        Text(
            text = "Categories",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(12.dp))
        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.horizontalScroll(rememberScrollState())
        ) {
            uiState.categories.forEach { category ->
                val isSelected = uiState.selectedCategoryId == category.id
                CategoryCard(
                    icon = category.icon,
                    title = category.name,
                    isSelected = isSelected,
                    onClick = { viewModel.onCategorySelect(category.id) }
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
        Text(
            text = if (uiState.selectedCategoryId != null) "Filtered Items" else "Popular Items",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(12.dp))
        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.horizontalScroll(rememberScrollState())
        ) {
            if (uiState.filteredFoods.isEmpty()) {
                Text(
                    text = "No items found in this category",
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(vertical = 20.dp)
                )
            } else {
                uiState.filteredFoods.forEach { menuItem ->
                    val restaurant = uiState.restaurants.find {
                        it.restaurantId == menuItem.restaurantId
                    }
                    MenuItemCard(
                        menuItem = menuItem,
                        restaurantName = restaurant?.name ?: "Unknown",
                        modifier = Modifier.width(180.dp),
                        onClick = { onMenuItemClick(menuItem.menuItemId) }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
        Text(
            text = "Nearby Restaurants",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(12.dp))
        uiState.restaurants.forEach { restaurant ->
            RestaurantCard(
                name = restaurant.name,
                type = restaurant.categories.joinToString(", "),
                distance = "${restaurant.distance} km",
                imageUrl = restaurant.imageUrl,
                onClick = { onRestaurantClick(restaurant.restaurantId) }
            )
            Spacer(modifier = Modifier.height(12.dp))
        }

        // Use the padding values from Scaffold to add proper bottom spacing
        Spacer(modifier = Modifier.height(paddingValues.calculateBottomPadding() + 16.dp))
    }
}
