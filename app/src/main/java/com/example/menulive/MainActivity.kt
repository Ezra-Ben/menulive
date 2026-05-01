package com.example.menulive

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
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
import com.example.menulive.ui.components.auth.AppScreen
import com.example.menulive.ui.components.navigation.BottomNavigationBar
import com.example.menulive.ui.components.navigation.Screen
import com.example.menulive.ui.components.auth.CreateAccountScreen
import com.example.menulive.ui.components.auth.EnableLocationScreen
import com.example.menulive.ui.customer.HomeScreen
import com.example.menulive.ui.customer.OrderHistoryScreen
import com.example.menulive.ui.customer.ProfileScreen
import com.example.menulive.ui.customer.SearchScreen
import com.example.menulive.ui.components.auth.SignInScreen
import com.example.menulive.ui.theme.MenuLiveTheme
import com.example.menulive.ui.customer.RestaurantScreen
import androidx.navigation.NavType
import androidx.navigation.navArgument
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
                    AppScreen.EnableLocation.name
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
                        modifier = Modifier.padding(innerPadding)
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
                                paddingValues = innerPadding,
                                onRestaurantClick = { restaurantId ->
                                    navController.navigate("restaurant_foods/$restaurantId")
                                }
                            )
                        }

                        composable(Screen.Search.route) {
                            SearchScreen()
                        }

                        composable(Screen.Orders.route) {
                            OrderHistoryScreen()
                        }

                        composable(Screen.Profile.route) {
                            ProfileScreen(modifier = Modifier)
                        }
                        // Restaurant Detail
                        composable(
                            route = "restaurant_foods/{restaurantId}",
                            arguments = listOf(navArgument("restaurantId") { type = NavType.StringType })
                        ) { backStackEntry ->
                            val restaurantId = backStackEntry.arguments?.getString("restaurantId") ?: "rest_001"
                            RestaurantScreen(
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