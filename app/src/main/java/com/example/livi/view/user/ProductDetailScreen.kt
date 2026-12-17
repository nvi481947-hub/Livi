
package com.example.livi.view.user

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.ShoppingCart
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.example.livi.controller.CartController
import com.example.livi.controller.ProductController
import com.example.livi.controller.UserController
import com.example.livi.model.Product
import com.example.livi.model.Review
import com.example.livi.model.User
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun ProductDetailScreen(
    navController: NavController,
    productId: String,
    productController: ProductController = remember { ProductController() },
    cartController: CartController = remember { CartController() }
) {
    var product by remember { mutableStateOf<Product?>(null) }
    var selectedSize by remember { mutableStateOf<String?>(null) }
    var selectedColor by remember { mutableStateOf<String?>(null) }
    var selectedImage by remember { mutableIntStateOf(0) }
    var quantity by remember { mutableIntStateOf(1) }
    var showError by remember { mutableStateOf<String?>(null) }

    // Lắng nghe giỏ hàng của người dùng
    LaunchedEffect(Unit) {
        cartController.listenToUserCart()
    }

    // Lấy thông tin sản phẩm từ Firestore
    LaunchedEffect(productId) {
        productController.listenToProducts(
            onSuccess = {
                val foundProduct =
                    productController.products.find { it.id == productId }

                product = foundProduct

                if (selectedSize == null) {
                    selectedSize = foundProduct?.size?.firstOrNull()
                }
                if (selectedColor == null) {
                    selectedColor = foundProduct?.colors?.firstOrNull() ?: foundProduct?.color
                }
            },
            onError = { error ->
                showError = error.message ?: "Không thể tải sản phẩm"
            }
        )
    }

    // Hiển thị lỗi
    if (showError != null) {
        AlertDialog(
            onDismissRequest = { showError = null },
            title = { Text("Thông báo") },
            text = { Text(showError ?: "Đã xảy ra lỗi") },
            confirmButton = {
                Button(onClick = { showError = null }) {
                    Text("Đóng")
                }
            }
        )
    }

    // Hàm thêm sản phẩm vào giỏ hàng
    fun addToCart(goCheckout: Boolean, prod: Product) {
        cartController.addToCart(
            product = prod,
            quantity = quantity,
            size = selectedSize ?: "",
            color = selectedColor ?: prod.color,
            onSuccess = {
                navController.navigate(
                    if (goCheckout) "checkout" else "cart"
                )
            },
            onError = { error ->
                showError = error
            }
        )
    }

    LiviBackground {
        val prod = product

        if (prod == null) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        } else {

            // Xác định danh mục từ dữ liệu sản phẩm
            val category = remember(
                prod.id,
                prod.category,
                prod.categoryId
            ) {
                ProductCategory.resolve(
                    prod.category,
                    prod.name
                )
            }

            // Lấy mô tả sản phẩm
            // Lấy mô tả sản phẩm trực tiếp từ Firestore
            val description = remember(prod.id, prod.description) {
                prod.description
                    .lines()
                    .map { it.trim() }
                    .filter { it.isNotBlank() }
            }

            // Lấy toàn bộ danh sách ảnh
            val gallery = remember(prod.id, prod.images) {
                prod.images.filter { it.isNotBlank() }
            }

            val inStock = prod.quantity > 0

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .statusBarsPadding()
                    .padding(horizontal = 20.dp)
            ) {

                Spacer(Modifier.height(12.dp))

                // =========================
                // THANH ĐIỀU HƯỚNG
                // =========================

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    LiviCircleBack {
                        navController.navigateUp()
                    }

                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .shadow(3.dp, CircleShape)
                            .clip(CircleShape)
                            .background(Color.White)
                            .clickable {
                                navController.navigate("cart")
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Outlined.ShoppingCart,
                            contentDescription = "Cart"
                        )
                    }
                }

                // =========================
                // ẢNH SẢN PHẨM
                // =========================

                if (gallery.isNotEmpty()) {

                    AsyncImage(
                        model = gallery.getOrElse(selectedImage) {
                            gallery.first()
                        },
                        contentDescription = prod.name,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(category.imageHeight)
                            .padding(vertical = 8.dp)
                    )

                    // Danh sách ảnh nhỏ
                    if (gallery.size > 1) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(
                                12.dp,
                                Alignment.CenterHorizontally
                            )
                        ) {
                            gallery.forEachIndexed { index, url ->

                                val selected = index == selectedImage

                                Box(
                                    modifier = Modifier
                                        .size(
                                            width = 72.dp,
                                            height = 68.dp
                                        )
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(Color.White)
                                        .border(
                                            width = if (selected) 1.5.dp else 1.dp,
                                            color = if (selected) {
                                                LiviBlue
                                            } else {
                                                Color(0xFFE0E0E0)
                                            },
                                            shape = RoundedCornerShape(12.dp)
                                        )
                                        .clickable {
                                            selectedImage = index
                                        }
                                        .padding(6.dp)
                                ) {
                                    AsyncImage(
                                        model = url,
                                        contentDescription = null,
                                        contentScale = ContentScale.Fit,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                }
                            }
                        }
                    }

                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(category.imageHeight),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Chưa có hình ảnh sản phẩm",
                            color = LiviGray
                        )
                    }
                }

                Spacer(Modifier.height(24.dp))

                // =========================
                // THÔNG TIN SẢN PHẨM
                // =========================

                CategoryBadge(category.label)

                Spacer(Modifier.height(8.dp))

                Text(
                    text = prod.name,
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Medium,
                    color = LiviText
                )

                Spacer(Modifier.height(4.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "Thương hiệu",
                        fontSize = 14.sp,
                        color = LiviGray
                    )

                    Spacer(Modifier.width(10.dp))

                    Text(
                        text = prod.brand,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = LiviBlue
                    )

                    Spacer(Modifier.width(16.dp))

                    Icon(
                        Icons.Filled.Star,
                        contentDescription = null,
                        tint = Color(0xFFF5C518),
                        modifier = Modifier.size(20.dp)
                    )

                    Text(
                        text = "${prod.rating} (${prod.reviews.size})",
                        fontSize = 14.sp,
                        color = LiviGray
                    )
                }

                Spacer(Modifier.height(8.dp))

                Spacer(Modifier.height(16.dp))

                // =========================
                // LỰA CHỌN MÀU SẮC
                // =========================

                if (prod.colors.isNotEmpty()) {

                    Text(
                        text = "Màu sắc",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Medium,
                        color = LiviText
                    )

                    Spacer(Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.horizontalScroll(
                            rememberScrollState()
                        ),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        prod.colors.forEach { colorOption ->

                            ColorChip(
                                color = colorOption,
                                selected = selectedColor == colorOption,
                                onSelect = {
                                    selectedColor = colorOption
                                }
                            )
                        }
                    }
                }

                Spacer(Modifier.height(16.dp))

                // =========================
                // GIÁ VÀ SỐ LƯỢNG
                // =========================

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = formatVnd(prod.price),
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Medium,
                        color = LiviText
                    )

                    LiviQuantity(
                        quantity = quantity,
                        onMinus = {
                            if (quantity > 1) quantity--
                        },
                        onPlus = {
                            if (quantity < prod.quantity) quantity++
                        }
                    )
                }

                Spacer(Modifier.height(4.dp))

                Text(
                    text = if (inStock) {
                        "Còn hàng: ${prod.quantity}"
                    } else {
                        "Hết hàng"
                    },
                    fontSize = 13.sp,
                    color = if (inStock) {
                        LiviGray
                    } else {
                        Color(0xFFD32F2F)
                    }
                )

                // =========================
                // LỰA CHỌN PHIÊN BẢN
                // =========================

                if (prod.size.size > 1) {

                    Spacer(Modifier.height(16.dp))

                    Text(
                        text = category.optionLabel,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Medium,
                        color = LiviText
                    )

                    Spacer(Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.horizontalScroll(
                            rememberScrollState()
                        ),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        prod.size.forEach { size ->

                            SizeChip(
                                size = size,
                                selected = selectedSize == size,
                                onSelect = {
                                    selectedSize = size
                                }
                            )
                        }
                    }
                }

                // =========================
                // NÚT MUA HÀNG
                // =========================

                Spacer(Modifier.height(32.dp))

                Row(
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {

                    Button(
                        onClick = {
                            addToCart(
                                goCheckout = true,
                                prod = prod
                            )
                        },
                        enabled = inStock,
                        modifier = Modifier
                            .weight(1f)
                            .height(54.dp),
                        shape = RoundedCornerShape(50),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFFBDBDBD),
                            disabledContainerColor = Color(0xFFE0E0E0)
                        )
                    ) {
                        Text(
                            "Mua ngay",
                            color = Color.White,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }

                    Button(
                        onClick = {
                            addToCart(
                                goCheckout = false,
                                prod = prod
                            )
                        },
                        enabled = inStock,
                        modifier = Modifier
                            .weight(1f)
                            .height(54.dp),
                        shape = RoundedCornerShape(50),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = LiviBlue,
                            disabledContainerColor = Color(0xFFB0BEC5)
                        )
                    ) {
                        Text(
                            "Thêm giỏ hàng",
                            color = Color.White,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }

                // =========================
                // MÔ TẢ SẢN PHẨM
                // =========================

                // =========================
// MÔ TẢ SẢN PHẨM
// =========================

                Spacer(Modifier.height(28.dp))

                if (description.isNotEmpty()) {
                    ProductDescriptionSection(
                        title = "Mô tả sản phẩm",
                        lines = description
                    )
                } else {
                    Column(
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Mô tả sản phẩm",
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Medium,
                            color = LiviText
                        )

                        Spacer(Modifier.height(8.dp))

                        Text(
                            text = "Sản phẩm chưa có thông tin mô tả.",
                            fontSize = 14.sp,
                            color = LiviGray
                        )
                    }
                }

                // =========================
                // THÔNG SỐ KỸ THUẬT
                // =========================

                Spacer(Modifier.height(28.dp))

                ProductSpecificationsSection(
                    product = prod
                )

                // =========================
                // BẢO HÀNH
                // =========================

                Spacer(Modifier.height(20.dp))

                Text(
                    text = "Chính sách bảo hành",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Medium,
                    color = LiviText
                )

                Spacer(Modifier.height(8.dp))

                Text(
                    text = prod.warranty,
                    fontSize = 15.sp,
                    color = LiviGray
                )

                // =========================
                // ĐÁNH GIÁ SẢN PHẨM
                // =========================

                Spacer(Modifier.height(28.dp))

                Text(
                    text = "Reviews",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Medium,
                    color = LiviText
                )

                Spacer(Modifier.height(8.dp))

                ReviewsSection(
                    reviews = prod.reviews
                )

                Spacer(Modifier.height(40.dp))
            }
        }
    }
}

// =====================================================
// NHÃN DANH MỤC
// =====================================================

@Composable
fun CategoryBadge(label: String) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(LiviBlue.copy(alpha = 0.12f))
            .padding(
                horizontal = 12.dp,
                vertical = 4.dp
            )
    ) {
        Text(
            label,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            color = LiviBlue
        )
    }
}

// =====================================================
// MÔ TẢ SẢN PHẨM
// =====================================================

@Composable
fun ProductDescriptionSection(
    title: String,
    lines: List<String>
) {
    Column(
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            title,
            fontSize = 24.sp,
            fontWeight = FontWeight.Medium,
            color = LiviText
        )

        Spacer(Modifier.height(10.dp))

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(Color.White.copy(alpha = 0.7f))
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            lines.forEach { line ->

                Row(
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(
                        Icons.Filled.Check,
                        contentDescription = null,
                        tint = LiviBlue,
                        modifier = Modifier
                            .padding(top = 2.dp)
                            .size(18.dp)
                    )

                    Spacer(Modifier.width(10.dp))

                    Text(
                        text = line,
                        fontSize = 14.sp,
                        lineHeight = 21.sp,
                        color = LiviText
                    )
                }
            }
        }
    }
}

// =====================================================
// THÔNG SỐ KỸ THUẬT THEO DANH MỤC
// =====================================================

@Composable
fun ProductSpecificationsSection(
    product: Product
) {
    val specificationLabels = mapOf(
        // Điện thoại
        "screen" to "Màn hình",
        "chip" to "Chip xử lý",
        "ram" to "RAM",
        "storage" to "Bộ nhớ trong",
        "camera" to "Camera",
        "battery" to "Dung lượng pin",
        "os" to "Hệ điều hành",

        // Tai nghe
        "connection" to "Kết nối",
        "noiseCancelling" to "Chống ồn",
        "weight" to "Trọng lượng",

        // Laptop
        "cpu" to "Bộ xử lý",
        "gpu" to "Card đồ họa",
        "refreshRate" to "Tần số quét",
        "resolution" to "Độ phân giải",

        // Bàn phím
        "keyboardType" to "Loại bàn phím",
        "switchType" to "Loại switch",
        "layout" to "Layout",
        "backlight" to "Đèn nền",

        // Thông tin chung
        "material" to "Chất liệu",
        "color" to "Màu sắc",
        "compatibility" to "Tương thích"
    )

    val preferredOrder = when (product.categoryId) {

        "mobile" -> listOf(
            "screen",
            "chip",
            "ram",
            "storage",
            "camera",
            "battery",
            "os"
        )

        "headphone" -> listOf(
            "connection",
            "battery",
            "noiseCancelling",
            "weight"
        )

        "tablet" -> listOf(
            "screen",
            "chip",
            "ram",
            "storage",
            "camera",
            "battery",
            "os"
        )

        "laptop" -> listOf(
            "screen",
            "cpu",
            "gpu",
            "ram",
            "storage",
            "battery",
            "os",
            "weight"
        )

        "keyboard" -> listOf(
            "keyboardType",
            "connection",
            "switchType",
            "layout",
            "backlight",
            "weight"
        )

        else -> product.specifications.keys.toList()
    }

    // Lọc thông số có dữ liệu và sắp xếp theo danh mục
    val entries = buildList {
        preferredOrder.forEach { key ->
            val value = product.specifications[key]

            if (!value.isNullOrBlank()) {
                add(key to value)
            }
        }

        // Hiển thị thêm các thông số khác chưa nằm trong danh sách
        product.specifications.forEach { (key, value) ->
            if (
                key !in preferredOrder &&
                value.isNotBlank()
            ) {
                add(key to value)
            }
        }
    }

    Column(
        modifier = Modifier.fillMaxWidth()
    ) {

        Text(
            text = "Thông số kỹ thuật",
            fontSize = 24.sp,
            fontWeight = FontWeight.Medium,
            color = LiviText
        )

        Spacer(Modifier.height(12.dp))

        if (entries.isEmpty()) {

            Text(
                text = "Chưa có thông số kỹ thuật cho sản phẩm này.",
                fontSize = 14.sp,
                color = LiviGray
            )

        } else {

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color.White)
                    .padding(16.dp)
            ) {

                entries.forEachIndexed { index, entry ->

                    val (key, value) = entry

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 10.dp),
                        verticalAlignment = Alignment.Top
                    ) {

                        Text(
                            text = specificationLabels[key] ?: key,
                            modifier = Modifier.weight(1f),
                            fontSize = 14.sp,
                            color = LiviGray
                        )

                        Spacer(Modifier.width(12.dp))

                        Text(
                            text = value,
                            modifier = Modifier.weight(1.2f),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium,
                            color = LiviText,
                            textAlign = TextAlign.End
                        )
                    }

                    if (index < entries.lastIndex) {
                        HorizontalDivider(
                            color = Color(0xFFEAEAEA)
                        )
                    }
                }
            }
        }
    }
}

// =====================================================
// CHIP LỰA CHỌN PHIÊN BẢN
// =====================================================

@Composable
fun SizeChip(
    size: String,
    selected: Boolean,
    onSelect: () -> Unit
) {
    Surface(
        modifier = Modifier.defaultMinSize(
            minWidth = 48.dp,
            minHeight = 48.dp
        ),
        shape = RoundedCornerShape(10.dp),
        color = if (selected) LiviBlue else Color.White,
        border = if (selected) {
            null
        } else {
            androidx.compose.foundation.BorderStroke(
                1.dp,
                Color(0xFFE0E0E0)
            )
        },
        onClick = onSelect
    ) {
        Box(
            Modifier
                .defaultMinSize(
                    minWidth = 48.dp,
                    minHeight = 48.dp
                )
                .padding(horizontal = 14.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = size,
                color = if (selected) Color.White else Color.Black,
                textAlign = TextAlign.Center,
                maxLines = 1
            )
        }
    }
}

// =====================================================
// CHIP LỰA CHỌN MÀU SẮC
// =====================================================

@Composable
fun ColorChip(
    color: String,
    selected: Boolean,
    onSelect: () -> Unit
) {
    Surface(
        modifier = Modifier.defaultMinSize(
            minWidth = 48.dp,
            minHeight = 48.dp
        ),
        shape = RoundedCornerShape(10.dp),
        color = if (selected) LiviBlue else Color.White,
        border = if (selected) {
            null
        } else {
            androidx.compose.foundation.BorderStroke(
                1.dp,
                Color(0xFFE0E0E0)
            )
        },
        onClick = onSelect
    ) {
        Box(
            Modifier
                .defaultMinSize(
                    minWidth = 48.dp,
                    minHeight = 48.dp
                )
                .padding(horizontal = 14.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = color,
                color = if (selected) Color.White else Color.Black,
                textAlign = TextAlign.Center,
                maxLines = 1
            )
        }
    }
}

// =====================================================
// DANH SÁCH ĐÁNH GIÁ
// =====================================================

@Composable
fun ReviewsSection(
    reviews: List<Review>
) {
    val userProfiles = remember {
        mutableStateMapOf<String, User?>()
    }

    val userController = remember {
        UserController()
    }

    LaunchedEffect(reviews) {
        reviews.forEach { review ->

            if (!userProfiles.containsKey(review.userId)) {

                userController.getUserById(review.userId) { user ->
                    userProfiles[review.userId] = user
                }
            }
        }
    }

    Column(
        modifier = Modifier.fillMaxWidth()
    ) {

        if (reviews.isEmpty()) {

            Text(
                "Chưa có đánh giá nào",
                fontSize = 15.sp,
                color = LiviGray
            )

        } else {

            reviews
                .sortedByDescending { it.timestamp }
                .forEach { review ->

                    ReviewItem(
                        review = review,
                        user = userProfiles[review.userId]
                    )

                    HorizontalDivider(
                        modifier = Modifier.padding(vertical = 8.dp),
                        color = Color(0x22000000)
                    )
                }
        }
    }
}

// =====================================================
// MỘT ĐÁNH GIÁ
// =====================================================

@Composable
fun ReviewItem(
    review: Review,
    user: User? = null
) {
    Column(
        modifier = Modifier.fillMaxWidth()
    ) {

        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {

            AsyncImage(
                model = user?.photoUrl,
                contentDescription = "User profile",
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFE5E7EB)),
                contentScale = ContentScale.Crop
            )

            Spacer(Modifier.width(10.dp))

            Text(
                text = user?.name ?: "Người dùng ẩn danh",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(Modifier.height(4.dp))

        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {

            RatingBar(
                rating = review.rating
            )

            Spacer(Modifier.width(8.dp))

            Text(
                formatTimestamp(review.timestamp),
                fontSize = 12.sp,
                color = LiviGray
            )
        }

        Spacer(Modifier.height(4.dp))

        Text(
            review.comment,
            fontSize = 14.sp,
            modifier = Modifier.padding(vertical = 4.dp)
        )
    }
}

// =====================================================
// HIỂN THỊ SAO ĐÁNH GIÁ
// =====================================================

@Composable
fun RatingBar(
    rating: Float,
    maxStars: Int = 5
) {
    Row {
        for (i in 1..maxStars) {

            Icon(
                imageVector = Icons.Filled.Star,
                contentDescription = null,
                tint = if (i <= rating) {
                    Color(0xFFFFD700)
                } else {
                    Color.LightGray
                },
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

// =====================================================
// ĐỊNH DẠNG NGÀY ĐÁNH GIÁ
// =====================================================

fun formatTimestamp(timestamp: Long): String {
    return SimpleDateFormat(
        "dd/MM/yyyy",
        Locale.getDefault()
    ).format(Date(timestamp))
}
