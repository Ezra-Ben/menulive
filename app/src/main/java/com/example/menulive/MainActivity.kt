package com.example.menulive

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavType
import androidx.navigation.compose.*
import androidx.navigation.navArgument
import com.example.menulive.ui.components.auth.*
import com.example.menulive.ui.components.navigation.BottomNavigationBar
import com.example.menulive.ui.components.navigation.Screen
import com.example.menulive.ui.customer.*
import com.example.menulive.ui.customer.components.home.screens.*
import com.example.menulive.ui.theme.MenuLiveTheme
import com.example.menulive.ui.vendor.VendorDashboardScreen
import com.example.menulive.ui.vendor.navigation.VendorBottomBar
import com.example.menulive.ui.vendor.navigation.VendorScreen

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

                // Detect vendor routes
                val isVendorRoute = route?.startsWith("vendor") == true

                Scaffold(
                    modifier = Modifier.fillMaxSize(),

                    bottomBar = {
                        when {
                            route in authScreens -> {}

                            isVendorRoute -> {
                                VendorBottomBar(navController)
                            }

                            else -> {
                                BottomNavigationBar(navController)
                            }
                        }
                    }

                ) { innerPadding ->

                    NavHost(
                        navController = navController,
                        startDestination = AppScreen.SignIn.name,
                        modifier = Modifier.padding(innerPadding)
                    ) {

                        // AUTH SCREENS
                        composable(AppScreen.SignIn.name) {
                            SignInScreen(
                                onSignIn = {
                                    val isVendor = true // 🔥 TEMP (change later)

                                    if (isVendor) {
                                        navController.navigate(VendorScreen.DASHBOARD)
                                    } else {
                                        navController.navigate(AppScreen.EnableLocation.name)
                                    }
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

                        // CUSTOMER FLOW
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
                            ProfileScreen(modifier = Modifier)
                        }

                        // CUSTOMER DETAILS
                        composable(
                            route = "restaurant/{restaurantId}",
                            arguments = listOf(navArgument("restaurantId") { type = NavType.StringType })
                        ) { backStackEntry ->
                            val restaurantId = backStackEntry.arguments?.getString("restaurantId") ?: ""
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

                        // VENDOR FLOW
                        composable(VendorScreen.DASHBOARD) {
                            VendorDashboardScreen()
                        }

                        composable(VendorScreen.MENU) {
                            Text("Vendor Menu Screen")
                        }

                        composable(VendorScreen.ORDERS) {
                            Text("Vendor Orders Screen")
                        }

                        composable(VendorScreen.PROFILE) {
                            Text("Vendor Profile Screen")
                        }
                    }
                }
            }
        }
    }
}