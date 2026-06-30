package com.tuapp.ordernow.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.tuapp.ordernow.data.AppContainer
import com.tuapp.ordernow.ui.auth.LoginScreen
import com.tuapp.ordernow.ui.auth.RegisterScreen
import com.tuapp.ordernow.ui.client.cart.CartScreen
import com.tuapp.ordernow.ui.client.checkout.CheckoutScreen
import com.tuapp.ordernow.ui.client.home.HomeClienteScreen
import com.tuapp.ordernow.ui.client.product.ProductDetailScreen
import com.tuapp.ordernow.ui.client.profile.ProfileScreen
import com.tuapp.ordernow.ui.client.review.ReviewScreen
import com.tuapp.ordernow.ui.client.stats.EcoStatsScreen
import com.tuapp.ordernow.ui.client.tracking.OrderTrackingScreen
import com.tuapp.ordernow.ui.courier.HomeRepartidorScreen
import com.tuapp.ordernow.ui.merchant.HomeComercioScreen
import com.tuapp.ordernow.util.UserRole

@Composable
fun OrderNowNavGraph(navController: NavHostController, container: AppContainer) {
    NavHost(navController = navController, startDestination = Routes.LOGIN) {

        composable(Routes.LOGIN) {
            LoginScreen(
                container = container,
                onLoginSuccess = { role ->
                    val destination = when (role) {
                        UserRole.CLIENTE -> Routes.HOME_CLIENTE
                        UserRole.COMERCIO -> Routes.HOME_COMERCIO
                        UserRole.REPARTIDOR -> Routes.HOME_REPARTIDOR
                    }
                    navController.navigate(destination) {
                        popUpTo(Routes.LOGIN) { inclusive = true }
                    }
                },
                onNavigateToRegister = { navController.navigate(Routes.REGISTER) }
            )
        }

        composable(Routes.REGISTER) {
            RegisterScreen(
                container = container,
                onRegisterSuccess = { navController.popBackStack() }
            )
        }

        composable(Routes.HOME_CLIENTE) {
            HomeClienteScreen(
                container = container,
                onProductClick = { productId -> navController.navigate(Routes.productDetail(productId)) },
                onCartClick = { navController.navigate(Routes.CART) },
                onStatsClick = { navController.navigate(Routes.ECO_STATS) },
                onProfileClick = { navController.navigate(Routes.PROFILE) },
                onLogout = { navController.navigate(Routes.LOGIN) { popUpTo(0) } }
            )
        }

        composable(
            Routes.PRODUCT_DETAIL,
            arguments = listOf(navArgument("productId") { type = NavType.LongType })
        ) { backStackEntry ->
            val productId = backStackEntry.arguments?.getLong("productId") ?: 0L
            ProductDetailScreen(
                container = container,
                productId = productId,
                onBack = { navController.popBackStack() },
                onAddedToCart = { navController.navigate(Routes.CART) }
            )
        }

        composable(Routes.CART) {
            CartScreen(
                container = container,
                onBack = { navController.popBackStack() },
                onCheckout = { navController.navigate(Routes.CHECKOUT) }
            )
        }

        composable(Routes.CHECKOUT) {
            CheckoutScreen(
                container = container,
                onBack = { navController.popBackStack() },
                onOrderPlaced = { orderId ->
                    navController.navigate(Routes.orderTracking(orderId)) {
                        popUpTo(Routes.HOME_CLIENTE)
                    }
                }
            )
        }

        composable(
            Routes.ORDER_TRACKING,
            arguments = listOf(navArgument("orderId") { type = NavType.LongType })
        ) { backStackEntry ->
            val orderId = backStackEntry.arguments?.getLong("orderId") ?: 0L
            OrderTrackingScreen(
                container = container,
                orderId = orderId,
                onDelivered = {
                    navController.navigate(Routes.review(orderId)) {
                        popUpTo(Routes.HOME_CLIENTE)
                    }
                },
                onBackToHome = { navController.navigate(Routes.HOME_CLIENTE) { popUpTo(0) } }
            )
        }

        composable(
            Routes.REVIEW,
            arguments = listOf(navArgument("orderId") { type = NavType.LongType })
        ) { backStackEntry ->
            val orderId = backStackEntry.arguments?.getLong("orderId") ?: 0L
            ReviewScreen(
                container = container,
                orderId = orderId,
                onFinished = { navController.navigate(Routes.HOME_CLIENTE) { popUpTo(0) } }
            )
        }

        composable(Routes.ECO_STATS) {
            EcoStatsScreen(container = container, onBack = { navController.popBackStack() })
        }

        composable(Routes.PROFILE) {
            ProfileScreen(
                container = container,
                onBack = { navController.popBackStack() },
                onLogout = { navController.navigate(Routes.LOGIN) { popUpTo(0) } }
            )
        }

        composable(Routes.HOME_COMERCIO) {
            HomeComercioScreen(container = container, onLogout = { navController.navigate(Routes.LOGIN) { popUpTo(0) } })
        }

        composable(Routes.HOME_REPARTIDOR) {
            HomeRepartidorScreen(container = container, onLogout = { navController.navigate(Routes.LOGIN) { popUpTo(0) } })
        }
    }
}