package com.example.menulive.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.menulive.viewmodel.FoodDetailsViewModel
import androidx.compose.material.icons.automirrored.filled.ArrowBack

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FoodDetailsScreen(
    foodId: Int,
    navController: NavController,
    viewModel: FoodDetailsViewModel = viewModel()
) {

    LaunchedEffect(foodId) {
        viewModel.loadFood(foodId)
    }

    val uiState by viewModel.uiState.collectAsState()
    val food = uiState.food ?: return

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        contentWindowInsets = WindowInsets(0, 0, 0, 0),

        topBar = {
            TopAppBar(
                title = { Text("") },
                navigationIcon = {
                    TextButton(
                        onClick = { navController.popBackStack() }
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Back")
                    }
                }
            )
        },

        bottomBar = {
            Surface(shadowElevation = 8.dp) {
                Button(
                    onClick = { },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                        .height(56.dp),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text(
                        "Add To Cart",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

    ) { innerPadding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp)
                .verticalScroll(rememberScrollState())
        ) {

            Image(
                painter = painterResource(food.image),
                contentDescription = food.name,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(260.dp)
                    .clip(RoundedCornerShape(20.dp)),
                contentScale = ContentScale.Crop
            )

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = food.name,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {

                Text(
                    text = "★★★★☆",
                    color = Color(0xFFFFB300)
                )

                Spacer(modifier = Modifier.width(8.dp))

                Text(
                    text = "Chicken Palace",
                    color = Color.Gray
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = "UGX ${food.price}",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = Color(0xFFE67E22)
            )

            Spacer(modifier = Modifier.height(22.dp))

            Text(
                text = "Chicken served with:",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(10.dp))

            Text("• Chips")
            Text("• Fresh salad")
            Text("• Sauce")

            Spacer(modifier = Modifier.height(28.dp))

            Text(
                text = "Quantity:",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(18.dp)
            ) {

                IconButton(
                    onClick = { viewModel.decreaseQuantity() },
                    modifier = Modifier
                        .size(44.dp)
                        .background(
                            Color(0xFFF2F2F2),
                            CircleShape
                        )
                ) {
                    Text("-")
                }

                Text(
                    text = "${uiState.quantity}",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )

                IconButton(
                    onClick = { viewModel.increaseQuantity() },
                    modifier = Modifier
                        .size(44.dp)
                        .background(
                            Color(0xFFF2F2F2),
                            CircleShape
                        )
                ) {
                    Text("+")
                }
            }

            Spacer(modifier = Modifier.height(90.dp))
        }
    }
}