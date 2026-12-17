package com.example.livi.view.user

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.example.livi.controller.CartController
import com.example.livi.controller.ProductController
import com.example.livi.model.Product

@Composable
fun CategoryScreen(
    categoryName: String,
    navController: NavController,
    productController: ProductController = remember { ProductController() },
    cartController: CartController = remember { CartController() }
) {
    var errorMessage by remember { mutableStateOf<String?>(null) }
    val cartItems = cartController.cartItems.collectAsState().value

    LaunchedEffect(Unit) {
        cartController.listenToUserCart()
        productController.listenToProducts(
            onSuccess = { },
            onError = { errorMessage = it.message }
        )
    }

    val filteredProducts = productController.products.filter { product ->
        val resolvedCategory = ProductCategory.resolve(product.category, product.name)
        resolvedCategory.label.equals(categoryName, ignoreCase = true) ||
                product.category.equals(categoryName, ignoreCase = true) ||
                product.name.contains(categoryName, ignoreCase = true)
    }

    val byBrand = filteredProducts.groupBy { it.brand }

    LiviBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .statusBarsPadding()
                .padding(horizontal = 16.dp)
        ) {
            Spacer(Modifier.height(12.dp))
            LiviTopBar(
                cartCount = cartItems.size,
                onSearchClick = { navController.navigate("search") },
                onCartClick = { navController.navigate("cart") }
            )

            Spacer(Modifier.height(20.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                LiviCircleBack { navController.navigateUp() }
                Spacer(Modifier.width(28.dp))
                Text(categoryName, fontSize = 28.sp, fontWeight = FontWeight.Medium, color = LiviText)
            }

            Spacer(Modifier.height(24.dp))

            if (productController.products.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(240.dp),
                    contentAlignment = Alignment.Center
                ) {
                    if (errorMessage != null) {
                        Text(errorMessage!!, color = MaterialTheme.colorScheme.error)
                    } else {
                        CircularProgressIndicator()
                    }
                }
            } else if (filteredProducts.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(240.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Không có sản phẩm nào trong danh mục này", color = LiviGray, fontSize = 16.sp)
                }
            } else {
                byBrand.forEach { (brand, items) ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(brand, fontSize = 26.sp, fontWeight = FontWeight.Medium, color = LiviText)
                    }
                    Spacer(Modifier.height(12.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(20.dp))
                            .background(Color.White)
                    ) {
                        val shown = items.take(3)
                        shown.forEach { product ->
                            BrandProductCard(
                                product = product,
                                modifier = Modifier.weight(1f),
                                onClick = { navController.navigate("product_detail/${product.id}") }
                            )
                        }
                        repeat(3 - shown.size) { Spacer(Modifier.weight(1f)) }
                    }
                    Spacer(Modifier.height(28.dp))
                }
            }

            Spacer(Modifier.height(100.dp))
        }

        LiviBottomBar(
            navController = navController,
            selected = "home",
            modifier = Modifier.align(Alignment.BottomCenter)
        )
    }
}

@Composable
private fun BrandProductCard(
    product: Product,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Column(
        modifier = modifier
            .clickable { onClick() }
            .padding(horizontal = 6.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            product.name,
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium,
            color = LiviText,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )
        Text(
            product.description,
            fontSize = 8.sp,
            color = LiviGray,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(Modifier.height(4.dp))
        Text(
            "Từ ${formatVnd(product.price.toDouble())}",
            fontSize = 10.sp,
            color = LiviText,
            maxLines = 1
        )
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                "Mua ngay",
                fontSize = 8.sp,
                color = Color.White,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(Color.Black)
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            )
            Text(
                "Tìm hiểu thêm",
                fontSize = 8.sp,
                color = LiviText,
                modifier = Modifier
                    .border(0.8.dp, Color.Gray, RoundedCornerShape(50))
                    .padding(horizontal = 6.dp, vertical = 4.dp),
                maxLines = 1
            )
        }
        Spacer(Modifier.height(10.dp))
        AsyncImage(
            model = product.image,
            contentDescription = product.name,
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .fillMaxWidth()
                .height(100.dp)
        )
    }
}
