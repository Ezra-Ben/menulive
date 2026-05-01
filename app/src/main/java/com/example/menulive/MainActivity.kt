package com.example.menulive

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController

import com.example.menulive.ui.components.auth.AppScreen
import com.example.menulive.ui.components.auth.CreateAccountScreen
import com.example.menulive.ui.components.auth.EnableLocationScreen
import com.example.menulive.ui.components.auth.SignInScreen

import com.example.menulive.ui.components.navigation.BottomNavigationBar
import com.example.menulive.ui.components.navigation.Screen

import com.example.menulive.ui.customer.CategoryFoodScreen
import com.example.menulive.ui.customer.FoodDetailsScreen
import com.example.menulive.ui.customer.HomeScreen
import com.example.menulive.ui.customer.OrderHistoryScreen
import com.example.menulive.ui.customer.ProfileScreen
import com.example.menulive.ui.customer.RestaurantFoodsScreen
import com.example.menulive.ui.customer.SearchScreen

import com.example.menulive.ui.theme.MenuLiveTheme
import com.example.menulive.ui.customer.RestaurantDetailScreen
import androidx.navigation.NavType
import androidx.navigation.navArgument
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        setContent {
            MenuLiveTheme {

                val navController = rememberNavController()

                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val route = navBackStackEntry?.destination?.route

                val authScreens = listOf(
                    AppScreen.SignIn.name,
                    AppScreen.CreateAccount.name,
                    AppScreen.EnableLocation.name
                )

                val screensWithoutBottomBar = authScreens + listOf(
                    "food_details/{foodId}",
                    "category/{categoryName}",
                    "restaurant_foods/{restaurantId}"
                )

                val showBottomBar = route !in screensWithoutBottomBar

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
                        startDestination = AppScreen.SignIn.name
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

                        composable("category/{categoryName}") { backStackEntry ->

                            val categoryName =
                                backStackEntry.arguments
                                    ?.getString("categoryName")
                                    ?: ""

                            CategoryFoodScreen(
                                categoryName = categoryName,
                                navController = navController
                            )
                        }

                        composable("food_details/{foodId}") { backStackEntry ->

                            val foodId =
                                backStackEntry.arguments
                                    ?.getString("foodId")
                                    ?: ""

                            FoodDetailsScreen(
                                foodId = foodId,
                                navController = navController
                            )
                        }

                        composable("restaurant_foods/{restaurantId}") { backStackEntry ->

                            val restaurantId =
                                backStackEntry.arguments
                                    ?.getString("restaurantId")
                                    ?: ""

                            RestaurantFoodsScreen(
                                restaurantId = restaurantId,
                                navController = navController
                            )
                        }
                        // Restaurant Detail
                        composable(
                            route = "restaurant_foods/{restaurantId}",
                            arguments = listOf(navArgument("restaurantId") { type = NavType.StringType })
                        ) { backStackEntry ->
                            val restaurantId = backStackEntry.arguments?.getString("restaurantId") ?: "rest_001"
                            RestaurantDetailScreen(
                                navController = navController,
                                restaurantId = restaurantId,
                                onBack = { navController.popBackStack() }
                            )
                        }
                        composable(
                            route = "food_details/{foodId}",
                            arguments = listOf(navArgument("foodId") { type = NavType.IntType })
                        ) { backStackEntry ->
                            val foodId = backStackEntry.arguments?.getInt("foodId") ?: 1
                            PlaceholderScreen("Food Item Detail (ID: $foodId)")
                        }

                        }
                    }
                }
            }
        }
    }


@Composable
fun PlaceholderScreen(name: String) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Text(text = "$name Content")
    }
}