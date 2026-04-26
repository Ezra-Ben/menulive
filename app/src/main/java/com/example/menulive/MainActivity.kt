package com.example.menulive
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.menulive.navigation.AppScreen
import com.example.menulive.ui.theme.BgColor
import com.example.menulive.ui.screens.*
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            AppRoot()
        }
    }
}
@Composable
fun AppRoot() {
    val navController = rememberNavController()
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BgColor)
    ) {
        NavHost(
            navController    = navController,
            startDestination = AppScreen.SignIn.name
        ) {
            composable(AppScreen.SignIn.name) {
                SignInScreen(
                    onSignIn = { navController.navigate(AppScreen.EnableLocation.name) },
                    onSignUp = { navController.navigate(AppScreen.CreateAccount.name) }
                )
            }
            composable(AppScreen.CreateAccount.name) {
                CreateAccountScreen(
                    onSignUp = { navController.navigate(AppScreen.EnableLocation.name) }
                )
            }
            composable(AppScreen.EnableLocation.name) {
                EnableLocationScreen(
                    onAllow = { },
                    onSkip  = { }
                )
            }
        }
    }
}