package com.example.menulive.navigation

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.menulive.ui.components.auth.AppScreen
import com.example.menulive.ui.components.auth.CreateAccountScreen
import com.example.menulive.ui.components.auth.EnableLocationScreen
import com.example.menulive.ui.components.auth.OnboardingScreen
import com.example.menulive.ui.components.auth.SignInScreen
import com.example.menulive.ui.components.auth.SplashScreen
import com.example.menulive.ui.components.navigation.Screen
import com.example.menulive.ui.customer.EditProfileScreen
import com.example.menulive.ui.customer.HomeScreen
import com.example.menulive.ui.customer.OrderHistoryScreen
import com.example.menulive.ui.customer.ProfileScreen
import com.example.menulive.ui.customer.SearchScreen
import com.example.menulive.ui.customer.components.home.screens.MenuItemScreen
import com.example.menulive.ui.customer.components.home.screens.RestaurantScreen

@Composable
fun AppNavGraph(
    navController: NavHostController,
    innerPadding: PaddingValues
) {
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
    }
}