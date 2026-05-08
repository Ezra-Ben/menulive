package com.example.menulive

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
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
import com.example.menulive.ui.components.auth.OnboardingScreen
import com.example.menulive.ui.components.auth.SignInScreen
import com.example.menulive.ui.components.auth.SplashScreen
import com.example.menulive.ui.components.navigation.BottomNavigationBar
import com.example.menulive.ui.components.navigation.Screen
import com.example.menulive.ui.customer.HomeScreen
import com.example.menulive.ui.customer.OrderHistoryScreen
import com.example.menulive.ui.customer.ProfileScreen
import com.example.menulive.ui.customer.SearchScreen
import com.example.menulive.ui.customer.components.home.screens.MenuItemScreen
import com.example.menulive.ui.customer.components.home.screens.RestaurantScreen
import com.example.menulive.ui.theme.MenuLiveTheme
import com.example.menulive.ui.vendor.VendorDashboardScreen
import com.example.menulive.ui.vendor.navigation.VendorBottomBar
import com.example.menulive.ui.vendor.navigation.VendorScreen

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            MenuLiveTheme {

                val navController = rememberNavController()
                val currentRoute by navController.currentBackStackEntryAsState()
                val route = currentRoute?.destination?.route

                val authScreens = listOf(
                    AppScreen.SplashScreen.name,
                    AppScreen.Onboarding.name,
                    AppScreen.SignIn.name,
                    AppScreen.CreateAccount.name,
                    AppScreen.EnableLocation.name
                )

                val isVendorRoute = route?.startsWith("vendor") == true

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    bottomBar = {
                        when {
                            route in authScreens -> Unit
                            isVendorRoute -> VendorBottomBar(navController)
                            else -> BottomNavigationBar(navController)
                        }
                    }
                ) { innerPadding ->

                    NavHost(
                        navController = navController,
                        startDestination = AppScreen.SplashScreen.name,
                        modifier = Modifier.padding(innerPadding)
                    ) {

                        composable(AppScreen.SplashScreen.name) {
                            SplashScreen(
                                onTimeout = {
                                    navController.navigate(AppScreen.Onboarding.name) {
                                        popUpTo(AppScreen.SplashScreen.name) { inclusive = true }
                                    }
                                }
                            )
                        }

                        composable(AppScreen.Onboarding.name) {
                            OnboardingScreen(
                                onFinished = {
                                    navController.navigate(AppScreen.SignIn.name) {
                                        popUpTo(AppScreen.Onboarding.name) { inclusive = true }
                                    }
                                }
                            )
                        }

                        composable(AppScreen.SignIn.name) {
                            SignInScreen(
                                onSignIn = {
                                    val isVendor = true // temporary test mode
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