
package com.example.livi.view.admin

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.livi.controller.AdminController
import com.example.livi.controller.BestSellingProduct
import com.example.livi.view.component.BottomNavigation
import java.text.NumberFormat
import java.util.Locale

@Composable
fun AdminDashboardScreen(navController: NavController) {

    val scrollState = rememberScrollState()

    // Khởi tạo Controller
    val adminController = remember { AdminController() }

    // ==============================
    // CÁC BIẾN LƯU TRỮ THỐNG KÊ
    // ==============================

    val totalUsers = remember { mutableStateOf(0L) }
    val totalProducts = remember { mutableStateOf(0L) }
    val totalOrders = remember { mutableStateOf(0L) }
    val totalRevenue = remember { mutableStateOf(0.0) }

    val bestSellingProduct = remember {
        mutableStateOf(BestSellingProduct())
    }

    val todayRevenue = remember { mutableStateOf(0.0) }
    val pendingOrders = remember { mutableStateOf(0L) }
    val lowStockProducts = remember { mutableStateOf(0L) }

    val isLoading = remember { mutableStateOf(true) }
    val errorMessage = remember { mutableStateOf<String?>(null) }

    // Định dạng tiền Việt Nam
    val currencyFormatter = remember {
        NumberFormat.getCurrencyInstance(Locale("vi", "VN"))
    }

    // ==============================
    // LẤY DỮ LIỆU TỪ FIRESTORE
    // ==============================

    LaunchedEffect(Unit) {

        isLoading.value = true
        errorMessage.value = null

        try {

            totalRevenue.value =
                adminController.getTotalRevenue()

            totalUsers.value =
                adminController.getTotalUsers()

            totalProducts.value =
                adminController.getTotalProducts()

            totalOrders.value =
                adminController.getTotalOrders()

            bestSellingProduct.value =
                adminController.getBestSellingProduct()

            todayRevenue.value =
                adminController.getTodayRevenue()

            pendingOrders.value =
                adminController.getPendingOrders()

            lowStockProducts.value =
                adminController.getLowStockProducts()

        } catch (e: Exception) {

            errorMessage.value =
                e.message ?: "Không thể tải dữ liệu thống kê"

        } finally {

            isLoading.value = false
        }
    }

    // ==============================
    // GIAO DIỆN DASHBOARD
    // ==============================

    Scaffold(

        bottomBar = {
            BottomNavigation(
                navController = navController,
                currentRoute = navController.currentDestination?.route
            )
        }

    ) { innerPadding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFFF5F5F5))
                .padding(innerPadding)
                .padding(16.dp)
                .verticalScroll(scrollState),

            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            // Tiêu đề
            Text(
                text = "Admin Dashboard",
                style = TextStyle(
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold
                )
            )

            // Trạng thái tải dữ liệu
            if (isLoading.value) {

                LinearProgressIndicator(
                    modifier = Modifier.fillMaxWidth()
                )

                Text(
                    text = "Đang tải dữ liệu...",
                    color = Color.Gray,
                    fontSize = 13.sp
                )
            }

            // Thông báo lỗi
            errorMessage.value?.let { message ->

                Text(
                    text = "Lỗi: $message",
                    color = Color.Red,
                    fontSize = 13.sp
                )
            }

            // ==============================
            // TỔNG DOANH THU VÀ ĐƠN HÀNG
            // ==============================

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {

                StatCard(
                    title = "Tổng doanh thu",
                    value = currencyFormatter.format(totalRevenue.value),
                    icon = Icons.Outlined.AttachMoney,
                    modifier = Modifier.weight(1f),
                    color = Color(0xFF4CAF50)
                )

                StatCard(
                    title = "Đơn hàng",
                    value = "${totalOrders.value}",
                    icon = Icons.Outlined.ShoppingCart,
                    modifier = Modifier.weight(1f),
                    color = Color(0xFF2196F3)
                )
            }

            // ==============================
            // TỔNG SẢN PHẨM VÀ NGƯỜI DÙNG
            // ==============================

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {

                StatCard(
                    title = "Sản phẩm",
                    value = "${totalProducts.value}",
                    icon = Icons.Outlined.Inventory2,
                    modifier = Modifier.weight(1f),
                    color = Color(0xFFFFA000)
                )

                StatCard(
                    title = "Khách hàng",
                    value = "${totalUsers.value}",
                    icon = Icons.Filled.Person,
                    modifier = Modifier.weight(1f),
                    color = Color(0xFF9C27B0)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // ==============================
            // THỐNG KÊ HIỆU SUẤT
            // ==============================

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color.White
                )
            ) {

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {

                    Text(
                        text = "Thống kê hiệu suất",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        text = "Tình hình kinh doanh",
                        fontSize = 13.sp,
                        color = Color.Gray,
                        modifier = Modifier.padding(top = 4.dp, bottom = 12.dp)
                    )

                    HorizontalDivider(
                        color = Color(0xFFEEEEEE)
                    )

                    // Sản phẩm bán chạy nhất
                    PerformanceMetric(
                        title = "Sản phẩm bán chạy nhất",
                        value = if (bestSellingProduct.value.quantity > 0) {
                            "${bestSellingProduct.value.name} " +
                                    "(${bestSellingProduct.value.quantity} sản phẩm)"
                        } else {
                            "Chưa có dữ liệu"
                        }
                    )

                    HorizontalDivider(
                        color = Color(0xFFEEEEEE)
                    )

                    // Doanh thu hôm nay
                    PerformanceMetric(
                        title = "Doanh thu hôm nay",
                        value = currencyFormatter.format(todayRevenue.value)
                    )

                    HorizontalDivider(
                        color = Color(0xFFEEEEEE)
                    )

                    // Đơn hàng chờ xác nhận
                    PerformanceMetric(
                        title = "Đơn hàng chờ xác nhận",
                        value = "${pendingOrders.value} đơn"
                    )

                    HorizontalDivider(
                        color = Color(0xFFEEEEEE)
                    )

                    // Sản phẩm sắp hết hàng
                    PerformanceMetric(
                        title = "Sản phẩm sắp hết hàng",
                        value = "${lowStockProducts.value} sản phẩm"
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // ==============================
            // CÁC CHỨC NĂNG QUẢN LÝ
            // ==============================

            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {

                Text(
                    text = "Quản lý",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(vertical = 8.dp)
                )

                // Quản lý sản phẩm
                Button(
                    onClick = {
                        navController.navigate("manage_product")
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF4CAF50)
                    )
                ) {

                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {

                        Icon(
                            imageVector = Icons.Outlined.Inventory,
                            contentDescription = null,
                            modifier = Modifier.padding(end = 8.dp)
                        )

                        Text("Quản lý sản phẩm")
                    }
                }

                // Quản lý đơn hàng
                Button(
                    onClick = {
                        navController.navigate("manage_orders")
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF2196F3)
                    )
                ) {

                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {

                        Icon(
                            imageVector = Icons.Outlined.ShoppingCart,
                            contentDescription = null,
                            modifier = Modifier.padding(end = 8.dp)
                        )

                        Text("Quản lý đơn hàng")
                    }
                }

                // Báo cáo và thống kê
                Button(
                    onClick = {
                        navController.navigate("report_and_statistics")
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFFFA000)
                    )
                ) {

                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {

                        Icon(
                            imageVector = Icons.Outlined.Assessment,
                            contentDescription = null,
                            modifier = Modifier.padding(end = 8.dp)
                        )

                        Text("Báo cáo và thống kê")
                    }
                }
            }
        }
    }
}

// ==============================
// COMPONENT THẺ THỐNG KÊ
// ==============================

@Composable
fun StatCard(
    title: String,
    value: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.primary
) {

    Card(
        shape = RoundedCornerShape(16.dp),
        modifier = modifier.height(120.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        )
    ) {

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),

            horizontalAlignment = Alignment.Start,
            verticalArrangement = Arrangement.SpaceBetween
        ) {

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {

                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = color,
                    modifier = Modifier.size(28.dp)
                )

                Text(
                    text = title,
                    fontSize = 13.sp,
                    color = Color.Gray,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Text(
                text = value,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

// ==============================
// COMPONENT CHỈ SỐ HIỆU SUẤT
// ==============================

@Composable
fun PerformanceMetric(
    title: String,
    value: String
) {

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp),

        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {

        Text(
            text = title,
            fontSize = 14.sp,
            color = Color.Gray,
            modifier = Modifier.weight(1f)
        )

        Spacer(modifier = Modifier.width(12.dp))

        Text(
            text = value,
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.weight(1f),
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}
