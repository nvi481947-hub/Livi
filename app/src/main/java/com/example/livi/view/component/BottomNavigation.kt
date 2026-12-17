package com.example.livi.view.component

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.livi.R
import com.example.livi.controller.AuthController

@Composable
fun BottomNavigation(
    navController: NavController,
    currentRoute: String? = null,
    modifier: Modifier = Modifier,
    authController: AuthController = AuthController()
) {
    var userRole by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(Unit) {
        userRole = authController.getCurrentUserRole()
    }

    val isAdminRoute = currentRoute in listOf("admin_home", "manage_product", "manage_orders", "report_and_statistics") || userRole == "admin"

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(Color.White)
            .navigationBarsPadding()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (isAdminRoute) {
                NavItem(
                    icon = R.drawable.management,
                    label = "Products",
                    selected = currentRoute == "manage_product",
                    onClick = { navController.navigate("manage_product") { launchSingleTop = true } }
                )
                NavItem(
                    icon = R.drawable.ic_orders,
                    label = "Orders",
                    selected = currentRoute == "manage_orders",
                    onClick = { navController.navigate("manage_orders") { launchSingleTop = true } }
                )
                NavItem(
                    icon = R.drawable.ic_profile,
                    label = "Profile",
                    selected = currentRoute == "profile",
                    onClick = { navController.navigate("profile") { launchSingleTop = true } }
                )
                NavItem(
                    icon = R.drawable.ic_home,
                    label = "Dashboard",
                    selected = currentRoute == "admin_home",
                    onClick = { navController.navigate("admin_home") {
                        popUpTo(navController.graph.startDestinationId)
                        launchSingleTop = true
                    } }
                )
            } else {
                NavItem(
                    icon = R.drawable.ic_home,
                    label = "Home",
                    selected = currentRoute == "home",
                    onClick = { navController.navigate("home") {
                        popUpTo(navController.graph.startDestinationId)
                        launchSingleTop = true
                    }}
                )
                NavItem(
                    icon = R.drawable.ic_cart,
                    label = "Cart",
                    selected = currentRoute == "cart",
                    onClick = { navController.navigate("cart") { launchSingleTop = true }}
                )
                NavItem(
                    icon = R.drawable.ic_profile,
                    label = "Profile",
                    selected = currentRoute == "profile",
                    onClick = { navController.navigate("profile") { launchSingleTop = true }}
                )
            }
        }
    }
}

@Composable
fun NavItem(
    icon: Int,
    label: String,
    selected: Boolean = false,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .width(76.dp)
            .fillMaxHeight()
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                painter = painterResource(id = icon),
                contentDescription = null,
                modifier = Modifier.size(22.dp),
                tint = if (selected) Color(0xFF3669C9) else Color(0xFF828282)
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = label,
                fontSize = 10.sp,
                color = if (selected) Color(0xFF3669C9) else Color(0xFF828282)
            )
        }
    }
}
