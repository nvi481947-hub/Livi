package com.example.livi.view.user

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.Reviews
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.Star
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
import com.example.livi.controller.OrderController
import com.example.livi.controller.ProductController
import com.example.livi.model.Order
import com.example.livi.model.OrderStatus
import com.example.livi.model.Product
import com.example.livi.model.Review
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun MyOrdersScreen(
    navController: NavController,
    orderController: OrderController = remember { OrderController() },
    productController: ProductController = remember { ProductController() }
) {
    var orders by remember { mutableStateOf<List<Order>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var productToReview by remember { mutableStateOf<Product?>(null) }
    val currentUserId = remember { FirebaseAuth.getInstance().currentUser?.uid ?: "" }
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        orderController.getUserOrders(
            onSuccess = { list -> orders = list; isLoading = false },
            onError = { isLoading = false }
        )
    }

    productToReview?.let { product ->
        val userReview = product.reviews.find { it.userId == currentUserId }
        ReviewDialog(
            product = product,
            initialRating = userReview?.rating ?: 0f,
            initialComment = userReview?.comment ?: "",
            isEdit = userReview != null,
            onDismiss = { productToReview = null },
            onSubmit = { rating, comment ->
                scope.launch {
                    if (userReview != null) {
                        productController.updateReview(product.id, currentUserId, rating, comment)
                    } else {
                        productController.addReview(product.id, currentUserId, rating, comment)
                    }
                    productToReview = null
                }
            }
        )
    }

    LiviBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(horizontal = 20.dp)
        ) {
            Spacer(Modifier.height(20.dp))
            Text("My Profile", fontSize = 30.sp, fontWeight = FontWeight.Medium, color = LiviText)
            Spacer(Modifier.height(20.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                LiviCircleBack { navController.navigateUp() }
                Spacer(Modifier.width(28.dp))
                Text("My Orders", fontSize = 26.sp, fontWeight = FontWeight.Medium, color = LiviText)
            }
            Spacer(Modifier.height(24.dp))

            when {
                isLoading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }

                orders.isEmpty() -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("No orders found", color = LiviGray)
                }

                else -> LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(20.dp),
                    contentPadding = PaddingValues(bottom = 120.dp)
                ) {
                    itemsIndexed(orders) { index, order ->
                        Column {
                            Text(
                                "Order #${index + 1}",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.Black,
                                modifier = Modifier.padding(start = 6.dp, bottom = 8.dp)
                            )
                            OrderCard(
                                order = order,
                                onClick = { navController.navigate("order_tracking/${order.id}") },
                                onReviewClick = { product ->
                                    scope.launch {
                                        productController.getProductById(product.id) { full ->
                                            productToReview = full
                                        }
                                    }
                                }
                            )
                        }
                    }
                }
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
fun OrderCard(
    order: Order,
    onClick: () -> Unit,
    onReviewClick: (Product) -> Unit = {}
) {
    val stage = when (order.status) {
        OrderStatus.SHIPPING -> 1
        OrderStatus.DELIVERED -> 2
        OrderStatus.CANCELLED -> -1
        else -> 0
    }
    val (statusText, statusColor) = when (order.status) {
        OrderStatus.SHIPPING -> "Shipping" to LiviBlue
        OrderStatus.DELIVERED -> "Completed" to Color(0xFF00B050)
        OrderStatus.CANCELLED -> "Cancel" to Color(0xFFE53935)
        else -> "Processing" to Color(0xFF00B050)
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Color.White.copy(alpha = 0.92f))
            .clickable(onClick = onClick)
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        order.items.forEachIndexed { i, item ->
            Row(verticalAlignment = Alignment.Top) {
                Column(horizontalAlignment = Alignment.Start) {
                    Box(
                        modifier = Modifier
                            .size(96.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color.White)
                            .padding(6.dp)
                    ) {
                        AsyncImage(
                            model = item.productImage,
                            contentDescription = item.productName,
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                    if (i == 0) {
                        Spacer(Modifier.height(6.dp))
                        Text("Total:", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        Text(formatVnd(order.totalAmount.toDouble()), fontSize = 14.sp)
                    }
                }

                Spacer(Modifier.width(14.dp))

                Column(Modifier.weight(1f)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            item.productName,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Medium,
                            color = LiviText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Text(formatDate1(order.createdAt), fontSize = 13.sp, color = LiviText)
                    }
                    if (item.size.isNotBlank()) {
                        Text("Size: ${item.size}", fontSize = 14.sp, color = LiviGray)
                    }
                    if (item.color.isNotBlank()) {
                        Text("Màu: ${item.color}", fontSize = 14.sp, color = LiviGray)
                    }
                    Spacer(Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("Status :", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                            Text(statusText, fontSize = 14.sp, color = statusColor)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text("Price:", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                            Text(
                                formatVnd((item.productPrice * item.quantity).toDouble()),
                                fontSize = 14.sp
                            )
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    OrderProgress(stage)

                    if (order.status == OrderStatus.DELIVERED) {
                        Row(
                            modifier = Modifier
                                .align(Alignment.End)
                                .clickable {
                                    onReviewClick(
                                        Product(
                                            id = item.productId,
                                            name = item.productName,
                                            image = item.productImage,
                                            price = item.productPrice
                                        )
                                    )
                                }
                                .padding(top = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Filled.Reviews, null, tint = LiviBlue, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Review", fontSize = 13.sp, color = LiviBlue, fontWeight = FontWeight.Medium)
                        }
                    }
                }
            }
        }
    }
}

/** bag ───── truck ───── box ; blue up to the current stage. */
@Composable
private fun OrderProgress(stage: Int) {
    val on = LiviBlue
    val off = Color.Black
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(Icons.Filled.ShoppingBag, null, tint = if (stage >= 0) on else off, modifier = Modifier.size(24.dp))
        Box(
            Modifier
                .weight(1f)
                .height(2.dp)
                .padding(horizontal = 4.dp)
                .background(if (stage >= 1) on else off)
        )
        Icon(Icons.Filled.LocalShipping, null, tint = if (stage >= 1) on else off, modifier = Modifier.size(26.dp))
        Box(
            Modifier
                .weight(1f)
                .height(2.dp)
                .padding(horizontal = 4.dp)
                .background(if (stage >= 2) on else off)
        )
        Icon(Icons.Filled.Inventory2, null, tint = if (stage >= 2) on else off, modifier = Modifier.size(24.dp))
    }
}

@Composable
fun ReviewDialog(
    product: Product,
    initialRating: Float = 0f,
    initialComment: String = "",
    isEdit: Boolean = false,
    onDismiss: () -> Unit,
    onSubmit: (Float, String) -> Unit
) {
    var rating by remember { mutableStateOf(initialRating) }
    var comment by remember { mutableStateOf(initialComment) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Review Product") },
        text = {
            Column {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    AsyncImage(
                        model = product.image,
                        contentDescription = null,
                        modifier = Modifier
                            .size(60.dp)
                            .clip(RoundedCornerShape(8.dp))
                    )
                    Column {
                        Text(product.name, fontWeight = FontWeight.Bold)
                        Text(product.brand, color = Color.Gray)
                    }
                }
                Spacer(Modifier.height(16.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
                    for (i in 1..5) {
                        IconButton(onClick = { rating = i.toFloat() }) {
                            Icon(
                                Icons.Filled.Star,
                                contentDescription = null,
                                tint = if (i <= rating) Color(0xFFFFD700) else Color.Gray
                            )
                        }
                    }
                }
                Spacer(Modifier.height(16.dp))
                OutlinedTextField(
                    value = comment,
                    onValueChange = { comment = it },
                    label = { Text("Your Review") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 3
                )
            }
        },
        confirmButton = {
            Button(onClick = { onSubmit(rating, comment) }, enabled = rating > 0) {
                Text(if (isEdit) "Update" else "Submit")
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

private fun formatDate1(timestamp: Long): String =
    SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date(timestamp))
