package com.example.livi

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.livi.controller.AuthController
import com.example.livi.view.user.ForgotPasswordScreen
import com.example.livi.view.user.HomeScreen
import com.example.livi.view.user.LoginScreen
import com.example.livi.view.user.ProductDetailScreen
import com.example.livi.view.user.ProfileScreen
import com.example.livi.view.user.EditProfileScreen
import com.example.livi.view.user.SignupScreen
import com.example.livi.view.admin.AdminDashboardScreen
import com.example.livi.view.admin.ManageOrderScreen
import com.example.livi.view.admin.ManageProductScreen
import com.example.livi.view.admin.ReportsAndStatisticsScreen
import com.example.livi.view.user.CartScreen
import com.example.livi.view.user.CheckoutScreen
import com.example.livi.view.user.MyOrdersScreen
import com.example.livi.view.user.OrderTrackingScreen
import com.example.livi.view.user.SearchScreen
import com.example.livi.view.user.CategoryScreen
import com.google.android.gms.auth.api.signin.GoogleSignInClient

@Composable
fun AppNavGraph(navController: NavHostController, authController: AuthController, googleSignInClient: GoogleSignInClient, signIn: () -> Unit) {
    NavHost(navController = navController, startDestination = "login") {
        composable("login") {
            LoginScreen(
                navController = navController,
                authController = authController,
                signIn = signIn
            )
        }
        composable("signup") {
            SignupScreen(
                navController = navController,
                authController = authController,
                signIn = signIn
            )
        }
        composable("forgot_password") { ForgotPasswordScreen(navController) }
        composable("report_and_statistics") { ReportsAndStatisticsScreen(navController) }
        composable("home") { HomeScreen(navController) }
        composable("admin_home") { AdminDashboardScreen(navController) }
        composable("manage_product") { ManageProductScreen(navController) }
        composable("profile") { ProfileScreen(navController) }
        composable("edit_profile") { EditProfileScreen(navController) }
        composable("search") { SearchScreen(navController) }
        composable(
            "category/{name}",
            arguments = listOf(navArgument("name") { type = NavType.StringType })
        ) { backStackEntry ->
            val name = backStackEntry.arguments?.getString("name") ?: "Category"
            CategoryScreen(categoryName = name, navController = navController)
        }
        composable("cart") { CartScreen(navController) }
        composable("my_orders") { MyOrdersScreen(navController) }
        composable("checkout") {
            CheckoutScreen(
                onBackClick = { navController.popBackStack() },
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.White),
                navController = navController
            )
        }
        composable(
            "product_detail/{productId}",
            arguments = listOf(navArgument("productId") { type = NavType.StringType })
        ) { backStackEntry ->
            val productId = backStackEntry.arguments?.getString("productId")
            ProductDetailScreen(navController = navController, productId = productId.toString())
        }
        composable(
            "order_tracking/{orderId}",
            arguments = listOf(navArgument("orderId") { type = NavType.StringType })
        ) { backStackEntry ->
            val orderId = backStackEntry.arguments?.getString("orderId") ?: return@composable
            OrderTrackingScreen(
                orderId = orderId,
                onBackClick = { navController.popBackStack() }
            )
        }
        composable("manage_orders") {
            ManageOrderScreen(navController)
        }
    }
}
