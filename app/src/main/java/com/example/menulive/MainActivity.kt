package com.example.menulive

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.menulive.ui.components.auth.AppScreen
import com.example.menulive.ui.components.auth.CreateAccountScreen
import com.example.menulive.ui.components.auth.EnableLocationScreen
import com.example.menulive.ui.components.auth.SignInScreen
import com.example.menulive.ui.components.navigation.BottomNavigationBar
import com.example.menulive.ui.components.navigation.Screen
import com.example.menulive.ui.customer.EditProfileScreen
import com.example.menulive.ui.customer.HomeScreen
import com.example.menulive.ui.customer.OrderHistoryScreen
import com.example.menulive.ui.customer.ProfileScreen
import com.example.menulive.ui.customer.components.home.screens.RestaurantScreen
import com.example.menulive.ui.customer.SearchScreen
import com.example.menulive.ui.customer.components.home.screens.MenuItemScreen
import com.example.menulive.ui.theme.MenuLiveTheme
import com.example.menulive.ui.vendor.MenuScreen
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
                        startDestination =AppScreen.SignIn.name,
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
                                    navController.navigate("restaurant/$restaurantId")
                                },
                                onMenuItemClick = { menuItemId ->
                                    navController.navigate("menu_item/$menuItemId")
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
                            ProfileScreen(
                                modifier = Modifier,
                                onEditProfile = {
                                    navController.navigate("edit_profile/user_1")
                                }
                            )
                        }

                        composable(
                            route = "restaurant/{restaurantId}",
                            arguments = listOf(navArgument("restaurantId") {
                                type = NavType.StringType
                            })
                        ) { backStackEntry ->
                            val restaurantId =
                                backStackEntry.arguments?.getString("restaurantId") ?: ""
                            RestaurantScreen(
                                restaurantId = restaurantId,
                                modifier = Modifier,
                                onBack = { navController.popBackStack() },
                                onMenuItemClick = { itemId ->
                                    navController.navigate("menu_item/$itemId")
                                }
                            )
                        }

                        composable(
                            route = "menu_item/{itemId}",
                            arguments = listOf(navArgument("itemId") { type = NavType.StringType })
                        ) { backStackEntry ->
                            val itemId = backStackEntry.arguments?.getString("itemId") ?: ""
                            MenuItemScreen(
                                itemId = itemId,
                                navController = navController,
                                modifier = Modifier
                            )
                        }

                        composable(
                            route = "edit_profile/{userId}",
                            arguments = listOf(navArgument("userId") { type = NavType.StringType })
                        ) { backStackEntry ->
                            val userId = backStackEntry.arguments?.getString("userId") ?: "user_1"
                            EditProfileScreen(
                                navController = navController,
                                userId = userId
                            )
                        }
                        // Route to MenuScreen - connects to vendor menu management
                        composable(route = "vendor_menu") {
                            MenuScreen(restaurantId = "res_1")
                        }
                    }
                }
            }
        }
    }
}