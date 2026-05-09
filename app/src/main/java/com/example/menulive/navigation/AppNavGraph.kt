package com.example.menulive.navigation

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.menulive.data.AppContainer
import com.example.menulive.ui.components.auth.AppScreen
import com.example.menulive.ui.components.auth.CreateAccountScreen
import com.example.menulive.ui.components.auth.EnableLocationScreen
import com.example.menulive.ui.components.auth.SignInScreen
import com.example.menulive.ui.components.navigation.Screen
import com.example.menulive.ui.customer.EditProfileScreen
import com.example.menulive.ui.customer.HomeScreen
import com.example.menulive.ui.customer.OrderHistoryScreen
import com.example.menulive.ui.customer.ProfileScreen
import com.example.menulive.ui.customer.SearchScreen
import com.example.menulive.ui.customer.components.home.screens.MenuItemScreen
import com.example.menulive.ui.customer.components.home.screens.RestaurantScreen
import com.example.menulive.ui.customer.components.orders.OrderDetailsScreen
import com.example.menulive.ui.customer.components.restaurant.screens.CartScreen
import com.example.menulive.viewmodel.customer.cart.CartViewModel
import com.example.menulive.viewmodel.customer.cart.CartViewModelFactory
import com.example.menulive.viewmodel.customer.orders.OrderViewModel
import com.example.menulive.viewmodel.customer.orders.OrderViewModelFactory
import com.example.menulive.viewmodel.customer.search.SearchViewModel
import com.example.menulive.viewmodel.customer.search.SearchViewModelFactory

@Composable
fun AppNavGraph(
    navController: NavHostController,
    innerPadding: PaddingValues,
    appContainer: AppContainer
) {
    val context = androidx.compose.ui.platform.LocalContext.current

    // ── hardcoded for testing, swap when auth is ready ──
    val customerId = "user_1"


    val searchViewModel: SearchViewModel = viewModel(
        factory = SearchViewModelFactory(
            menuRepository = appContainer.getMenuRepository(context),
            restaurantRepository = appContainer.getRestaurantRepository(context)
        )
    )

    val orderViewModel: OrderViewModel = viewModel(
        factory = OrderViewModelFactory(
            customerId = customerId,
            orderRepository = appContainer.getOrderRepository(context),
            restaurantRepository = appContainer.getRestaurantRepository(context)
        )
    )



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
                    navController.navigate("restaurant/$restaurantId")
                },
                onMenuItemClick = { menuItemId ->
                    navController.navigate("menu_item/$menuItemId")
                }
            )
        }

        composable(Screen.Search.route) {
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

        composable(Screen.Orders.route) {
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
            route = "cart/{restaurantId}",
            arguments = listOf(navArgument("restaurantId") { type = NavType.StringType })
        ) { backStackEntry ->
            val restaurantId = backStackEntry.arguments?.getString("restaurantId") ?: ""
            val cartViewModel: CartViewModel = viewModel(
                factory = CartViewModelFactory(
                    cartRepository = appContainer.getCartRepository(context),
                    orderRepository = appContainer.getOrderRepository(context),
                    restaurantId = restaurantId,
                    customerId = customerId
                )
            )
            CartScreen(
                viewModel = cartViewModel,
                onOrderPlaced = { navController.popBackStack() }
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