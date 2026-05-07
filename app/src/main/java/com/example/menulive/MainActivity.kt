package com.example.menulive

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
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
import com.example.menulive.navigation.AppNavGraph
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

                val showBottomBar = route !in authScreens

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    bottomBar = {
                        if (showBottomBar) {
                            BottomNavigationBar(navController)
                        }
                    }
                ) { innerPadding ->
                    AppNavGraph(navController = navController, innerPadding = innerPadding)

                }
            }
        }
    }
}