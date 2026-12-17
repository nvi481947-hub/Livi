package com.example.livi.view.user

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.example.livi.controller.UserController
import com.example.livi.model.User
import kotlinx.coroutines.launch

@Composable
fun ProfileScreen(
    navController: NavController,
    userController: UserController = UserController(),
    modifier: Modifier = Modifier
) {
    val scope = rememberCoroutineScope()
    var user by remember { mutableStateOf(User("", "Nguyen User", "", "", "", "", "user")) }
    var isLoading by remember { mutableStateOf(true) }

    LaunchedEffect(Unit) {
        isLoading = true
        try {
            userController.getCurrentUser()?.let { user = it }
        } catch (_: Exception) {
        } finally {
            isLoading = false
        }
    }

    LiviBackground(modifier) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .statusBarsPadding()
                .padding(horizontal = 20.dp)
        ) {
            Spacer(Modifier.height(20.dp))
            Text("My Profile", fontSize = 30.sp, fontWeight = FontWeight.Medium, color = LiviText)
            Spacer(Modifier.height(24.dp))

            if (isLoading) {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .height(200.dp),
                    contentAlignment = Alignment.Center
                ) { CircularProgressIndicator() }
            } else {
                // Avatar card
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(Color.White.copy(alpha = 0.9f))
                        .padding(horizontal = 24.dp, vertical = 20.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (user.photoUrl.isNotBlank()) {
                        AsyncImage(
                            model = user.photoUrl,
                            contentDescription = "Avatar",
                            modifier = Modifier
                                .size(100.dp)
                                .clip(CircleShape),
                            contentScale = ContentScale.Crop
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .size(100.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFA0A0A0)),
                            contentAlignment = Alignment.BottomCenter
                        ) {
                            Icon(
                                Icons.Filled.Person,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(84.dp)
                            )
                        }
                    }
                    Spacer(Modifier.width(32.dp))
                    Column {
                        Text(
                            if (user.name.isNotBlank()) user.name else "Nguyen User",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color.Black
                        )
                        Spacer(Modifier.height(6.dp))
                       // Row {
                           // Text("Type:", fontSize = 14.sp, color = LiviText)
                           // Spacer(Modifier.width(16.dp))
                           // Text("Silver", fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = LiviBlue)
                        // }
                    }
                }
            //    Spacer(Modifier.height(28.dp))
            //    ProfileRow("My Orders", "View") { navController.navigate("my_orders") }
             //   Spacer(Modifier.height(20.dp))
              //  ProfileRow("My Account", "Edit") { navController.navigate("edit_profile") }
                Spacer(Modifier.height(28.dp))

// Chỉ hiển thị My Orders cho khách hàng
                if (user.role == "user") {
                    ProfileRow("My Orders", "View") {
                        navController.navigate("my_orders")
                    }

                    Spacer(Modifier.height(20.dp))
                }

// My Account vẫn hiển thị cho cả User và Admin
                ProfileRow("My Account", "Edit") {
                    navController.navigate("edit_profile")
                }

                Spacer(Modifier.height(260.dp))

                Button(
                    onClick = {
                        scope.launch {
                            userController.logout()
                            navController.navigate("login") {
                                popUpTo("login") { inclusive = true }
                            }
                        }
                    },
                    modifier = Modifier
                        .align(Alignment.End)
                        .width(140.dp)
                        .height(46.dp),
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(containerColor = LiviBlue)
                ) {
                    Text("Log out", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Medium)
                }
                Spacer(Modifier.height(120.dp))
            }
        }

        LiviBottomBar(
            navController = navController,
            selected = "profile",
            modifier = Modifier.align(Alignment.BottomCenter)
        )
    }
}

@Composable
private fun ProfileRow(title: String, action: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(horizontal = 4.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(title, fontSize = 24.sp, fontWeight = FontWeight.Medium, color = LiviText)
        Text(action, fontSize = 20.sp, fontWeight = FontWeight.Medium, color = LiviBlue)
    }
}
