package com.example.menulive

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.menulive.data.AppContainer
import com.example.menulive.ui.components.auth.AppScreen
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.example.menulive.ui.components.auth.EnableLocationScreen
import com.example.menulive.ui.components.auth.SignIn
import com.example.menulive.ui.components.auth.SignUp
import com.example.menulive.ui.components.navigation.*
import com.example.menulive.ui.customer.HomeScreen
import com.example.menulive.ui.customer.OrderHistoryScreen
import com.example.menulive.ui.customer.ProfileScreen as CustomerProfileScreen
import com.example.menulive.ui.customer.SearchScreen
import com.example.menulive.ui.customer.components.home.screens.MenuItemScreen
import com.example.menulive.ui.customer.components.home.screens.RestaurantScreen
import com.example.menulive.ui.customer.components.profile.EditProfileScreen as CustomerEditProfileScreen
import com.example.menulive.ui.components.location.LocationSelectionScreen
import com.example.menulive.ui.components.splash.OnboardingScreen
import com.example.menulive.ui.components.splash.SplashScreen
import com.example.menulive.ui.customer.components.orders.OrderDetailsScreen
import com.example.menulive.ui.customer.components.cart.CartScreen
import com.example.menulive.ui.theme.MenuLiveTheme
import com.example.menulive.ui.vendor.VendorDashboardScreen
import com.example.menulive.ui.vendor.ProfileScreen as VendorProfileScreen
import com.example.menulive.ui.vendor.components.profile.EditProfileScreen as VendorEditProfileScreen
import com.example.menulive.viewmodel.auth.AuthNavEvent
import com.example.menulive.viewmodel.auth.AuthViewModel
import com.example.menulive.viewmodel.customer.cart.CartViewModel
import com.example.menulive.viewmodel.customer.cart.CartViewModelFactory
import com.example.menulive.viewmodel.customer.orders.OrderViewModel
import com.example.menulive.viewmodel.customer.orders.OrderViewModelFactory
import com.example.menulive.viewmodel.customer.search.SearchViewModel
import com.example.menulive.viewmodel.customer.search.SearchViewModelFactory
import com.example.menulive.viewmodel.rememberAppViewModelFactory

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            MenuLiveTheme {
                val navController = rememberNavController()
                val currentBackStackEntry by navController.currentBackStackEntryAsState()
                val route = currentBackStackEntry?.destination?.route
                val appFactory = rememberAppViewModelFactory()
                val authViewModel: AuthViewModel = viewModel(factory = appFactory)

                val authState by authViewModel.uiState.collectAsState()
                val currentUserId = authState.currentUser?.userId.orEmpty()


                val searchViewModel: SearchViewModel = viewModel(
                    factory = SearchViewModelFactory(
                        menuRepository = AppContainer.getMenuRepository(this),
                        restaurantRepository = AppContainer.getRestaurantRepository(this)
                    )
                )

                val orderViewModel: OrderViewModel = viewModel(
                    factory = OrderViewModelFactory(
                        customerId = currentUserId,
                        orderRepository = AppContainer.getOrderRepository(this),
                        restaurantRepository = AppContainer.getRestaurantRepository(this)
                    )
                )

                val authScreens = listOf(
                    AppScreen.SplashScreen.name,
                    AppScreen.Onboarding.name,
                    AppScreen.SignIn.name,
                    AppScreen.CreateAccount.name,
                    AppScreen.EnableLocation.name
                )

                fun resolveAuthRoute(event: AuthNavEvent): String {
                    return when (event) {
                        AuthNavEvent.HOME -> Customer.Home.route
                        AuthNavEvent.VENDOR_DASHBOARD -> Vendor.Dashboard.route
                        AuthNavEvent.ENABLE_LOCATION -> AppScreen.EnableLocation.name
                    }
                }

                // Determine start destination: splash if not onboarded, else sign in
                val startDestination = if (authState.isOnboardingCompleted) {
                    AppScreen.SignIn.name
                } else {
                    AppScreen.SplashScreen.name
                }

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    bottomBar = {
                        if (route != null && route !in authScreens) {
                            val navItems = authViewModel.getNavItems()
                            BottomNavigationBar(navController, navItems)
                        }
                    }
                ) { innerPadding ->
                    NavHost(
                        navController = navController,
                        startDestination = startDestination,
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
                                    authViewModel.completeOnboarding()
                                    navController.navigate(AppScreen.SignIn.name) {
                                        popUpTo(AppScreen.Onboarding.name) { inclusive = true }
                                    }
                                }
                            )
                        }

                        composable(AppScreen.SignIn.name) {
                            SignIn(
                                authViewModel = authViewModel,
                                onSignIn = { role ->
                                    val event = authViewModel.getPostSignInEvent(role)
                                    navController.navigate(resolveAuthRoute(event)) {
                                        popUpTo(AppScreen.SignIn.name) { inclusive = true }
                                    }
                                },
                                onSignUp = {
                                    navController.navigate(AppScreen.CreateAccount.name)
                                }
                            )
                        }

                        composable(AppScreen.CreateAccount.name) {
                            SignUp(
                                authViewModel = authViewModel,
                                onSignUp = { _ ->
                                    val event = authViewModel.getPostSignUpEvent()
                                    navController.navigate(resolveAuthRoute(event)) {
                                        popUpTo(AppScreen.CreateAccount.name) { inclusive = true }
                                    }
                                }
                            )
                        }

                        composable(AppScreen.EnableLocation.name) {
                            EnableLocationScreen(
                                userId = currentUserId,
                                onLocationSaved = {
                                    val event = authViewModel.getPostLocationEvent()
                                    navController.navigate(resolveAuthRoute(event)) {
                                        popUpTo(AppScreen.EnableLocation.name) { inclusive = true }
                                    }
                                },
                                onSkip = {
                                    val event = authViewModel.getPostLocationEvent()
                                    navController.navigate(resolveAuthRoute(event)) {
                                        popUpTo(AppScreen.EnableLocation.name) { inclusive = true }
                                    }
                                }
                            )
                        }

                        composable("location_picker/{userId}") { backStackEntry ->
                            val userId = backStackEntry.arguments?.getString("userId") ?: ""
                            LocationSelectionScreen(
                                userId = userId,
                                onLocationConfirmed = {
                                    navController.popBackStack()
                                }
                            )
                        }

                        // Customer Screens
                        composable(Customer.Home.route) {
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

                        composable(
                            route = "cart/{restaurantId}",
                            arguments = listOf(navArgument("restaurantId") { type = NavType.StringType })
                        ) { backStackEntry ->
                            val restaurantId = backStackEntry.arguments?.getString("restaurantId") ?: ""

                            val cartViewModel: CartViewModel = viewModel(
                                factory = CartViewModelFactory(
                                    cartRepository = AppContainer.getCartRepository(this@MainActivity),
                                    orderRepository = AppContainer.getOrderRepository(this@MainActivity),
                                    userRepository = AppContainer.getUserRepository(this@MainActivity),
                                    restaurantId = restaurantId,
                                    customerId = currentUserId
                                )
                            )
                            CartScreen(
                                viewModel = cartViewModel,
                                onOrderPlaced = { navController.popBackStack() },
                                onChangeAddress = {

                                    navController.navigate("location_picker/$currentUserId")
                                }
                            )
                        }


                        composable(Customer.Search.route) {
                            SearchScreen(
                                viewModel = searchViewModel,
                                onRestaurantClick = { restaurantId ->
                                    navController.navigate("restaurant/$restaurantId")
                                },
                                onMenuItemClick = { menuItemId ->
                                    navController.navigate("menu_item/$menuItemId")
                                }
                            )
                        }

                        composable(Customer.Orders.route) {
                            OrderHistoryScreen(
                                viewModel = orderViewModel,
                                onOrderClick = { orderId ->
                                    navController.navigate("order_detail/$orderId")
                                }
                            )
                        }

                        composable(
                            route = "order_detail/{orderId}",
                            arguments = listOf(navArgument("orderId") { type = NavType.StringType })
                        ) {
                            OrderDetailsScreen(
                                viewModel = orderViewModel,
                                onBackClick = { navController.popBackStack() }
                            )
                        }

                        composable(Customer.Profile.route) {
                            CustomerProfileScreen(
                                modifier = Modifier,
                                customerId = currentUserId,
                                onEditProfile = {
                                    navController.navigate("edit_profile/$currentUserId")
                                },
                                onSavedAddressesClick = {
                                    navController.navigate("location_picker/$currentUserId")
                                },
                                onLogout = {
                                    authViewModel.logout()
                                    navController.navigate(AppScreen.SignIn.name) {
                                        popUpTo(navController.graph.id) { inclusive = true }
                                        launchSingleTop = true
                                    }
                                }
                            )
                        }

                        composable(
                            route = Customer.Restaurant.route,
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
                            route = Customer.MenuItem.route,
                            arguments = listOf(navArgument("itemId") { type = NavType.StringType })
                        ) { backStackEntry ->
                            val itemId = backStackEntry.arguments?.getString("itemId") ?: ""
                            MenuItemScreen(
                                itemId = itemId,
                                navController = navController,
                                modifier = Modifier
                            )
                        }

                        // Vendor Screens
                        composable(Vendor.Dashboard.route) {
                            VendorDashboardScreen()
                        }

                        composable(Vendor.Menu.route) {
                            Text("Vendor Menu Screen")
                        }

                        composable(Vendor.Orders.route) {
                            Text("Vendor Orders Screen")
                        }

                        composable(Vendor.Profile.route) {
                            VendorProfileScreen(
                                vendorId = currentUserId,
                                onEditProfile = {
                                    navController.navigate("vendor_edit_profile/$currentUserId")
                                },
                                onSavedAddressesClick = {
                                    navController.navigate("location_picker/$currentUserId")
                                },
                                onLogout = {
                                    authViewModel.logout()
                                    navController.navigate(AppScreen.SignIn.name) {
                                        popUpTo(navController.graph.id) { inclusive = true }
                                        launchSingleTop = true
                                    }
                                }
                            )
                        }


                        composable(
                            route = Customer.EditProfile.route,
                            arguments = listOf(navArgument("customerId") { type = NavType.StringType })
                        ) { backStackEntry ->
                            val id = backStackEntry.arguments?.getString("customerId") ?: ""
                            CustomerEditProfileScreen(
                                navController = navController,
                                customerId = id
                            )
                        }

                        composable(
                            route = Vendor.EditProfile.route,
                            arguments = listOf(navArgument("vendorId") { type = NavType.StringType })
                        ) { backStackEntry ->
                            val id = backStackEntry.arguments?.getString("vendorId") ?: ""
                            VendorEditProfileScreen(
                                navController = navController,
                                vendorId = id
                            )
                        }
                    }
                }
            }
        }
    }
}