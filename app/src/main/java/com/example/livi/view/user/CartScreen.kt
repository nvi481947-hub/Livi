package com.example.livi.view.user

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.ShoppingCart
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.example.livi.controller.CartController
import com.example.livi.model.CartItem

private const val SHIPPING_AND_TAX = 50_000.0

@Composable
fun CartScreen(
    navController: NavController,
    cartController: CartController = remember { CartController() }
) {
    val cartItems = cartController.cartItems.collectAsState().value
    val isLoading = cartController.isLoading.collectAsState().value

    // Every item starts ticked; we only remember the ones the user un-ticked.
    var unticked by remember { mutableStateOf(setOf<String>()) }
    val selected = cartItems.filter { it.id.toString() !in unticked }
    val subTotal = selected.sumOf { it.productPrice * it.quantity }
    val shipping = if (selected.isEmpty()) 0.0 else SHIPPING_AND_TAX
    val total = subTotal + shipping

    LaunchedEffect(Unit) { cartController.listenToUserCart() }

    LiviBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(horizontal = 16.dp)
        ) {
            Spacer(Modifier.height(12.dp))
            Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                Box(Modifier.align(Alignment.CenterStart)) {
                    LiviCircleBack { navController.navigateUp() }
                }
                Text("Cart", fontSize = 18.sp, fontWeight = FontWeight.Medium, color = LiviText)
            }
            Spacer(Modifier.height(16.dp))

            when {
                isLoading && cartItems.isEmpty() -> Box(
                    Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) { CircularProgressIndicator() }

                cartItems.isEmpty() -> EmptyCartMessage(
                    navController = navController,
                    modifier = Modifier.weight(1f)
                )

                else -> {
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                        contentPadding = PaddingValues(bottom = 12.dp)
                    ) {
                        items(cartItems, key = { it.id.toString() }) { item ->
                            val key = item.id.toString()
                            CartItemCard(
                                cartItem = item,
                                checked = key !in unticked,
                                onCheckedChange = { checked ->
                                    unticked = if (checked) unticked - key else unticked + key
                                },
                                onQuantityChange = { q ->
                                    cartController.updateCartItemQuantity(item.id, q)
                                },
                                onRemove = { cartController.removeCartItem(item.id) }
                            )
                        }
                    }

                    CartSummary(
                        subTotal = subTotal,
                        shipping = shipping,
                        total = total,
                        enabled = selected.isNotEmpty(),
                        onCheckoutClick = { navController.navigate("checkout") }
                    )
                }
            }

            Spacer(Modifier.height(100.dp))
        }

        LiviBottomBar(
            navController = navController,
            selected = "cart",
            modifier = Modifier.align(Alignment.BottomCenter)
        )
    }
}

@Composable
fun CartItemCard(
    cartItem: CartItem,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    onQuantityChange: (Int) -> Unit,
    onRemove: () -> Unit
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Checkbox(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = CheckboxDefaults.colors(checkedColor = LiviBlue)
        )
        Row(
            modifier = Modifier
                .weight(1f)
                .clip(RoundedCornerShape(20.dp))
                .background(Color.White.copy(alpha = 0.85f))
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AsyncImage(
                model = cartItem.productImage,
                contentDescription = cartItem.productName,
                contentScale = ContentScale.Fit,
                modifier = Modifier.size(88.dp)
            )
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    cartItem.productName,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Medium,
                    color = LiviText,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(cartItem.productBrand, fontSize = 14.sp, color = LiviBlue)
                Spacer(Modifier.height(4.dp))
                if (cartItem.size.isNotBlank()) {
                    Text("Size: ${cartItem.size}", fontSize = 13.sp, color = LiviGray)
                }
                if (cartItem.color.isNotBlank()) {
                    Text("Màu: ${cartItem.color}", fontSize = 13.sp, color = LiviGray)
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    formatVnd(cartItem.productPrice.toDouble(), spaced = false),
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = LiviText
                )
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    LiviQuantity(
                        quantity = cartItem.quantity,
                        onMinus = { if (cartItem.quantity > 1) onQuantityChange(cartItem.quantity - 1) },
                        onPlus = { onQuantityChange(cartItem.quantity + 1) }
                    )
                    IconButton(onClick = onRemove) {
                        Icon(Icons.Outlined.DeleteOutline, contentDescription = "Remove", tint = LiviGray)
                    }
                }
            }
        }
    }
}

@Composable
fun EmptyCartMessage(navController: NavController, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            Icons.Outlined.ShoppingCart,
            contentDescription = null,
            modifier = Modifier.size(110.dp),
            tint = Color.LightGray
        )
        Spacer(Modifier.height(16.dp))
        Text("Your cart is empty", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = LiviText)
        Spacer(Modifier.height(8.dp))
        Text("Start shopping to add items to your cart", color = LiviGray)
        Spacer(Modifier.height(24.dp))
        Button(
            onClick = { navController.navigate("home") },
            shape = RoundedCornerShape(50),
            colors = ButtonDefaults.buttonColors(containerColor = LiviBlue)
        ) { Text("Browse Products") }
    }
}

@Composable
fun CartSummary(
    subTotal: Double,
    shipping: Double,
    total: Double,
    enabled: Boolean,
    onCheckoutClick: () -> Unit
) {
    Column(Modifier.fillMaxWidth()) {
        SummaryLine("Sub Total", formatVnd(subTotal, spaced = false))
        Spacer(Modifier.height(14.dp))
        SummaryLine("Shipping & Tax", formatVnd(shipping, spaced = false))
        Spacer(Modifier.height(14.dp))
        SummaryLine("Total", formatVnd(total, spaced = false))
        Spacer(Modifier.height(20.dp))
        Button(
            onClick = onCheckoutClick,
            enabled = enabled,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            shape = RoundedCornerShape(50),
            colors = ButtonDefaults.buttonColors(containerColor = LiviBlue)
        ) {
            Text("Checkout", color = Color.White, fontSize = 19.sp, fontWeight = FontWeight.Medium)
        }
    }
}

@Composable
private fun SummaryLine(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, fontSize = 17.sp, color = Color(0xFF444444))
        Text(value, fontSize = 18.sp, color = Color.Black)
    }
}
