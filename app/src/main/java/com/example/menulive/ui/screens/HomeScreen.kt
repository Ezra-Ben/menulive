package com.example.menulive.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.menulive.viewmodel.HomeViewModel

@Composable
fun HomeScreen(
    paddingValues: PaddingValues,
    viewModel: HomeViewModel = viewModel()
) {

    val uiState by viewModel.uiState.collectAsState()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(paddingValues)
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {

        item {
            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Find Your Food",
                style = MaterialTheme.typography.headlineSmall
            )
        }

        item {
            OutlinedTextField(
                value = uiState.searchQuery,
                onValueChange = {
                    viewModel.onSearchQueryChange(it)
                },
                modifier = Modifier.fillMaxSize(),
                label = { Text("Search food or restaurant") }
            )
        }

        item {
            Text(
                text = "Categories",
                style = MaterialTheme.typography.titleMedium
            )
        }

        items(uiState.categories) { category ->
            Text(text = "${category.icon} ${category.name}")
        }

        item {
            Text(
                text = "Popular Foods",
                style = MaterialTheme.typography.titleMedium
            )
        }

        items(uiState.filteredFoods) { food ->
            Text(text = "${food.name} - ${food.price} UGX")
        }

        item {
            Text(
                text = "Nearby Restaurants",
                style = MaterialTheme.typography.titleMedium
            )
        }

        items(uiState.restaurants) { restaurant ->
            Text(
                text = "${restaurant.name} • ${restaurant.distance} km"
            )
        }

        item {
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}