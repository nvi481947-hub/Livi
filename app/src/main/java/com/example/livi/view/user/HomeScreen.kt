package com.example.livi.view.user


import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.example.livi.R
import com.example.livi.controller.CartController
import com.example.livi.controller.ProductController
import com.example.livi.model.Product
import kotlinx.coroutines.delay

private data class HomeCategory(val name: String, val imageUrl: String)

// TODO: replace these URLs with your own drawables / Firestore categories.
private val homeCategories = listOf(
    HomeCategory("Mobile", "https://images.pexels.com/photos/788946/pexels-photo-788946.jpeg"),
    HomeCategory("Headphone", "https://images.pexels.com/photos/3394650/pexels-photo-3394650.jpeg"),
    HomeCategory("Tablets", "https://images.pexels.com/photos/1334597/pexels-photo-1334597.jpeg"),
    HomeCategory("Laptop", "https://images.pexels.com/photos/18105/pexels-photo.jpg"),
    HomeCategory("Keyboard", "https://images.pexels.com/photos/1772123/pexels-photo-1772123.jpeg"),
)

@Composable
fun HomeScreen(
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
            HomeBanner()

            Spacer(Modifier.height(24.dp))
            HomeSectionTitle("Categories")
            Spacer(Modifier.height(12.dp))
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                homeCategories.chunked(3).forEach { rowItems ->
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        rowItems.forEach { item ->
                            HomeCategoryCard(
                                item = item,
                                modifier = Modifier.weight(1f),
                                onClick = { navController.navigate("category/${item.name}") }
                            )
                        }
                        repeat(3 - rowItems.size) { Spacer(Modifier.weight(1f)) }
                    }
                }
            }

            Spacer(Modifier.height(24.dp))
            HomeSectionTitle(title = "Flash Deals for You")
            Spacer(Modifier.height(12.dp))

            if (productController.products.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(160.dp),
                    contentAlignment = Alignment.Center
                ) {
                    if (errorMessage != null) {
                        Text(errorMessage!!, color = MaterialTheme.colorScheme.error)
                    } else {
                        CircularProgressIndicator()
                    }
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    productController.products.take(12).chunked(2).forEach { rowItems ->
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            rowItems.forEach { product ->
                                FlashDealCard(
                                    product = product,
                                    modifier = Modifier.weight(1f),
                                    onClick = { navController.navigate("product_detail/${product.id}") }
                                )
                            }
                            if (rowItems.size < 2) Spacer(Modifier.weight(1f))
                        }
                    }
                }
            }

            Spacer(Modifier.height(120.dp))
        }

        LiviBottomBar(
            navController = navController,
            selected = "home",
            modifier = Modifier.align(Alignment.BottomCenter)
        )
    }
}

// ---------------------------------------------------------------------
@Composable
private fun HomeBanner(
    images: List<Int> = listOf(R.drawable.img1, R.drawable.img2, R.drawable.img3)
) {
    val pagerState = rememberPagerState(pageCount = { images.size })

    LaunchedEffect(pagerState.currentPage) {
        delay(3000)
        pagerState.animateScrollToPage((pagerState.currentPage + 1) % images.size)
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(152.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(
                Brush.horizontalGradient(
                    listOf(Color(0xFF2A3F9E), Color(0xFF5C6BC0), Color(0xFF7E8CE0))
                )
            )
    ) {
        HorizontalPager(state = pagerState, modifier = Modifier.fillMaxSize()) { page ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(start = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        "iPhone 16 Pro",
                        color = Color.White,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "Extraordinary Visual\n& Exceptional Power",
                        color = Color.White,
                        fontSize = 13.sp,
                        lineHeight = 17.sp
                    )
                    Spacer(Modifier.height(12.dp))
                    Surface(shape = RoundedCornerShape(6.dp), color = Color.White) {
                        Text(
                            "Shop Now",
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                            color = LiviText,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
                Image(
                    painter = painterResource(id = images[page]),
                    contentDescription = "Banner",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                )
            }
        }

        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            repeat(images.size) { index ->
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(
                            if (index == pagerState.currentPage) Color.White
                            else Color.White.copy(alpha = 0.4f)
                        )
                )
            }
        }
    }
}

@Composable
private fun HomeSectionTitle(
    title: String,
    actionText: String? = null,
    onActionClick: () -> Unit = {}
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(title, fontSize = 20.sp, fontWeight = FontWeight.Medium, color = LiviText)
        if (actionText != null) {
            Text(
                actionText,
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
                color = LiviBlue,
                modifier = Modifier.clickable { onActionClick() }
            )
        }
    }
}

@Composable
private fun HomeCategoryCard(
    item: HomeCategory,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Column(
        modifier = modifier
            .aspectRatio(1f)
            .clip(RoundedCornerShape(18.dp))
            .background(Color.White.copy(alpha = 0.85f))
            .clickable { onClick() }
            .padding(10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        AsyncImage(
            model = item.imageUrl,
            contentDescription = item.name,
            contentScale = ContentScale.Fit,
            modifier = Modifier.size(56.dp)
        )
        Spacer(Modifier.height(10.dp))
        Text(item.name, fontSize = 14.sp, color = LiviText, maxLines = 1)
    }
}

@Composable
fun FlashDealCard(
    product: Product,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(Color.White)
            .clickable { onClick() }
            .padding(12.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(120.dp)
        ) {
            AsyncImage(
                model = product.image,
                contentDescription = product.name,
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .align(Alignment.Center)
                    .fillMaxHeight()
                    .fillMaxWidth(0.7f)
            )
            Icon(
                Icons.Outlined.FavoriteBorder,
                contentDescription = "Favorite",
                tint = LiviText,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .size(24.dp)
            )
        }
        Spacer(Modifier.height(8.dp))
        Text(
            product.name,
            fontSize = 14.sp,
            color = LiviText,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(Modifier.height(4.dp))
        Text(
            formatVnd(product.price.toDouble()),
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            color = LiviBlue
        )
    }
}






