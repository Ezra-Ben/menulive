package com.example.menulive

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.menulive.navigation.AppScreen
import com.example.menulive.ui.components.navigation.BottomNavigationBar
import com.example.menulive.ui.navigation.Screen
import com.example.menulive.ui.screens.CategoryFoodsScreen
import com.example.menulive.ui.screens.CreateAccountScreen
import com.example.menulive.ui.screens.EnableLocationScreen
import com.example.menulive.ui.screens.FoodDetailsScreen
import com.example.menulive.ui.screens.HomeScreen
import com.example.menulive.ui.screens.OrderHistoryScreen
import com.example.menulive.ui.screens.ProfileScreen
import com.example.menulive.ui.screens.RestaurantFoodsScreen
import com.example.menulive.ui.screens.SearchScreen
import com.example.menulive.ui.screens.SignInScreen
import com.example.menulive.ui.theme.MenuLiveTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        setContent {
            MenuLiveTheme {

                val navController = rememberNavController()

                val currentRoute by navController.currentBackStackEntryAsState()
                val route = currentRoute?.destination?.route

                val authScreens = listOf(
                    AppScreen.SignIn.name,
                    AppScreen.CreateAccount.name,
                    AppScreen.EnableLocation.name,
                    "food_details/{foodId}",
                    "category/{categoryName}",
                    "restaurant_foods/{restaurantId}"
                )

                val showBottomBar = route !in authScreens

                Scaffold(
                    modifier = Modifier.fillMaxSize(),

                    bottomBar = {
                        if (showBottomBar) {
                            BottomNavigationBar(navController)
                        }
                    }

                ) { innerPadding ->

                    NavHost(
                        navController = navController,
                        startDestination = AppScreen.SignIn.name,
                        modifier = Modifier.fillMaxSize()
                    ) {

                        composable(AppScreen.SignIn.name) {
                            SignInScreen(
                                onSignIn = {
                                    navController.navigate(AppScreen.EnableLocation.name)
                                },
                                onSignUp = {
                                    navController.navigate(AppScreen.CreateAccount.name)
                                }
                            )
                        }

                        composable(AppScreen.CreateAccount.name) {
                            CreateAccountScreen(
                                onSignUp = {
                                    navController.navigate(AppScreen.EnableLocation.name)
                                }
                            )
                        }

                        composable(AppScreen.EnableLocation.name) {
                            EnableLocationScreen(
                                onAllow = {
                                    navController.navigate(Screen.Home.route)
                                },
                                onSkip = {
                                    navController.navigate(Screen.Home.route)
                                }
                            )
                        }

                        composable(Screen.Home.route) {
                            HomeScreen(
                                navController = navController,
                                paddingValues = innerPadding
                            )
                        }

                        composable(Screen.Search.route) {
                            SearchScreen()
                        }

                        composable(Screen.Orders.route) {
                            OrderHistoryScreen()
                        }

                        composable(Screen.Profile.route) {
                            ProfileScreen()
                        }

                        composable("food_details/{foodId}") { backStackEntry ->

                            val foodId =
                                backStackEntry.arguments
                                    ?.getString("foodId")
                                    ?.toIntOrNull() ?: 0

                            FoodDetailsScreen(
                                foodId = foodId,
                                navController = navController
                            )
                        }

                        composable("category/{categoryName}") { backStackEntry ->

                            val categoryName =
                                backStackEntry.arguments
                                    ?.getString("categoryName") ?: ""

                            CategoryFoodsScreen(
                                categoryName = categoryName,
                                navController = navController
                            )
                        }

                        composable("restaurant_foods/{restaurantId}") { backStackEntry ->

                            val restaurantId =
                                backStackEntry.arguments
                                    ?.getString("restaurantId")
                                    ?.toIntOrNull() ?: 0

                            RestaurantFoodsScreen(
                                restaurantId = restaurantId,
                                navController = navController
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PlaceholderScreen(
    name: String,
    paddingValues: PaddingValues
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(paddingValues),
        contentAlignment = Alignment.Center
    ) {
        Text(text = "$name Content")
    }
}