package com.example.livi.view.user

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.ShoppingCart
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.livi.view.component.BottomNavigation
import com.example.livi.view.component.SearchBar
import java.text.DecimalFormat

val LiviBlue = Color(0xFF3669C9)
val LiviText = Color(0xFF0C1A30)
val LiviGray = Color(0xFF828282)

fun formatVnd(amount: Double, spaced: Boolean = true): String {
    val formatter = DecimalFormat("#,###")
    val formatted = formatter.format(amount)
    return if (spaced) "$formatted đ" else "${formatted}đ"
}

@Composable
fun LiviBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFF8F9FA))
    ) {
        content()
    }
}

@Composable
fun LiviBottomBar(
    navController: NavController,
    selected: String,
    modifier: Modifier = Modifier
) {
    BottomNavigation(
        navController = navController,
        currentRoute = selected,
        modifier = modifier
    )
}

@Composable
fun LiviTopBar(
    cartCount: Int,
    onSearchClick: () -> Unit,
    onCartClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(modifier = Modifier.weight(1f)) {
            SearchBar(
                onClick = onSearchClick,
                placeholder = "Search product..."
            )
        }
        Box(
            modifier = Modifier
                .size(44.dp)
                .shadow(2.dp, CircleShape)
                .clip(CircleShape)
                .background(Color.White)
                .clickable(onClick = onCartClick),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                Icons.Outlined.ShoppingCart,
                contentDescription = "Cart",
                tint = LiviText
            )
            if (cartCount > 0) {
                Badge(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .offset(x = (-4).dp, y = 4.dp)
                ) {
                    Text("$cartCount", fontSize = 10.sp)
                }
            }
        }
    }
}

@Composable
fun LiviCircleBack(
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(40.dp)
            .shadow(3.dp, CircleShape)
            .clip(CircleShape)
            .background(Color.White)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            Icons.AutoMirrored.Filled.ArrowBack,
            contentDescription = "Back",
            tint = LiviText,
            modifier = Modifier.size(20.dp)
        )
    }
}

@Composable
fun LiviField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    keyboardType: KeyboardType = KeyboardType.Text,
    isPassword: Boolean = false
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        placeholder = { Text(placeholder, color = LiviGray) },
        singleLine = true,
        visualTransformation = if (isPassword) PasswordVisualTransformation() else VisualTransformation.None,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = Color.White,
            unfocusedContainerColor = Color.White,
            disabledContainerColor = Color.White,
            focusedBorderColor = LiviBlue,
            unfocusedBorderColor = Color(0xFFE0E0E0)
        )
    )
}

@Composable
fun LiviQuantity(
    quantity: Int,
    onMinus: () -> Unit,
    onPlus: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(Color(0xFFF0F2F5))
            .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(24.dp)
                .clip(CircleShape)
                .background(Color.White)
                .clickable(onClick = onMinus),
            contentAlignment = Alignment.Center
        ) {
            Text("-", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = LiviText)
        }
        Text("$quantity", fontSize = 16.sp, fontWeight = FontWeight.Medium, color = LiviText)
        Box(
            modifier = Modifier
                .size(24.dp)
                .clip(CircleShape)
                .background(Color.White)
                .clickable(onClick = onPlus),
            contentAlignment = Alignment.Center
        ) {
            Text("+", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = LiviText)
        }
    }
}
