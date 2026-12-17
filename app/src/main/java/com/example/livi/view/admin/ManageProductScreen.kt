package com.example.livi.view.admin

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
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
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.example.livi.controller.CloudinaryHelp
import com.example.livi.controller.ProductController
import com.example.livi.model.Product
import kotlinx.coroutines.launch

// ----------------------------------------------------
// 1. DANH MỤC SẢN PHẨM
// ----------------------------------------------------

data class ProductCategoryOption(
    val id: String,
    val name: String
)

private val productCategories = listOf(
    ProductCategoryOption("mobile", "Điện thoại"),
    ProductCategoryOption("headphone", "Tai nghe"),
    ProductCategoryOption("tablet", "Máy tính bảng"),
    ProductCategoryOption("laptop", "Laptop"),
    ProductCategoryOption("keyboard", "Bàn phím")
)

// ----------------------------------------------------
// 2. THƯƠNG HIỆU THEO TỪNG DANH MỤC
// ----------------------------------------------------

private val brandsByCategory = mapOf(
    "mobile" to listOf(
        "Apple",
        "Samsung",
        "Xiaomi",
        "OPPO",
        "Vivo",
        "Realme"
    ),

    "laptop" to listOf(
        "Apple",
        "Dell",
        "HP",
        "ASUS",
        "Lenovo",
        "Acer",
        "MSI"
    ),

    "tablet" to listOf(
        "Apple",
        "Samsung",
        "Xiaomi",
        "Lenovo"
    ),

    "headphone" to listOf(
        "Sony",
        "JBL",
        "Apple",
        "Samsung",
        "Anker"
    ),

    "keyboard" to listOf(
        "Logitech",
        "Razer",
        "Keychron",
        "Apple",
        "Corsair"
    )
)

// ----------------------------------------------------
// 3. THÔNG SỐ KỸ THUẬT THEO DANH MỤC
// ----------------------------------------------------

private val categorySpecFields = mapOf(
    "mobile" to listOf(
        "screen" to "Màn hình",
        "chip" to "Chip xử lý",
        "ram" to "RAM",
        "storage" to "Bộ nhớ trong",
        "camera" to "Camera",
        "battery" to "Dung lượng pin",
        "os" to "Hệ điều hành"
    ),

    "headphone" to listOf(
        "connection" to "Kết nối",
        "battery" to "Thời lượng pin",
        "noiseCancelling" to "Chống ồn",
        "weight" to "Trọng lượng"
    ),

    "tablet" to listOf(
        "screen" to "Màn hình",
        "chip" to "Chip xử lý",
        "ram" to "RAM",
        "storage" to "Bộ nhớ trong",
        "camera" to "Camera",
        "battery" to "Dung lượng pin",
        "os" to "Hệ điều hành"
    ),

    "laptop" to listOf(
        "screen" to "Màn hình",
        "cpu" to "CPU",
        "ram" to "RAM",
        "storage" to "Ổ cứng",
        "gpu" to "Card đồ họa",
        "battery" to "Dung lượng pin",
        "os" to "Hệ điều hành"
    ),

    "keyboard" to listOf(
        "connection" to "Kết nối",
        "switchType" to "Loại switch",
        "layout" to "Số phím",
        "backlight" to "Đèn nền",
        "weight" to "Kích thước"
    )
)

// ----------------------------------------------------
// 4. MÀN HÌNH QUẢN LÝ SẢN PHẨM
// ----------------------------------------------------

@Composable
fun ManageProductScreen(navController: NavController) {
    Surface(
        modifier = Modifier.fillMaxSize()
    ) {
        ProductListScreen(navController)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductListScreen(
    navController: NavController,
    productController: ProductController = remember {
        ProductController()
    }
) {
    val context = LocalContext.current
    var showDialog by remember {
        mutableStateOf(false)
    }

    var productName by remember {
        mutableStateOf("")
    }

    var productPrice by remember {
        mutableStateOf("")
    }

    var productDescription by remember {
        mutableStateOf("")
    }

    var productBrand by remember {
        mutableStateOf("Apple")
    }

    var productQuantity by remember {
        mutableStateOf("")
    }

    var productWarranty by remember {
        mutableStateOf("12 tháng")
    }

    var productColor by remember {
        mutableStateOf("Đen")
    }

    var selectedCategory by remember {
        mutableStateOf(productCategories.first())
    }

    val specifications = remember {
        mutableStateMapOf<String, String>()
    }

    var isLoading by remember {
        mutableStateOf(false)
    }

    var showSuccessMessage by remember {
        mutableStateOf(false)
    }

    var errorMessage by remember {
        mutableStateOf<String?>(null)
    }

    var searchQuery by remember {
        mutableStateOf("")
    }

    val selectedImagePaths = remember {
        mutableStateListOf<String>()
    }

    val coroutineScope = rememberCoroutineScope()

    val pickImagesLauncher =
        rememberLauncherForActivityResult(
            ActivityResultContracts.GetContent()
        ) { uri ->
            uri?.let {
                selectedImagePaths.add(it.toString())
            }
        }

    // Lắng nghe dữ liệu sản phẩm từ Firestore.
    LaunchedEffect(Unit) {
        productController.listenToProducts(
            onSuccess = {},
            onError = { error ->
                errorMessage =
                    error.message ?: "Không thể tải sản phẩm"
            }
        )
    }

    // Tìm kiếm sản phẩm.
    val filteredProducts = productController.products.filter { product ->
        product.name.contains(searchQuery, ignoreCase = true) ||
                product.brand.contains(searchQuery, ignoreCase = true)
    }

    Column(
        modifier = Modifier.fillMaxSize()
    ) {

        TopAppBar(
            title = {
                Text("Manage Products")
            },
            navigationIcon = {
                IconButton(
                    onClick = {
                        navController.popBackStack()
                    }
                ) {
                    Icon(
                        Icons.Filled.ArrowBack,
                        contentDescription = "Back"
                    )
                }
            }
        )

        // Thanh tìm kiếm.
        TextField(
            value = searchQuery,
            onValueChange = {
                searchQuery = it
            },
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            placeholder = {
                Text("Tìm kiếm sản phẩm...")
            },
            singleLine = true,
            leadingIcon = {
                Icon(
                    Icons.Default.Search,
                    contentDescription = "Search"
                )
            },
            trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                    IconButton(
                        onClick = {
                            searchQuery = ""
                        }
                    ) {
                        Icon(
                            Icons.Default.Clear,
                            contentDescription = "Clear"
                        )
                    }
                }
            }
        )

        // Danh sách sản phẩm.
        LazyColumn(
            modifier = Modifier.weight(1f)
        ) {
            items(
                items = filteredProducts,
                key = { it.id }
            ) { product ->
                ProductItem(
                    product = product,
                    productController = productController
                )
            }
        }

        // Nút thêm sản phẩm.
        Button(
            onClick = {
                productName = ""
                productPrice = ""
                productDescription = ""

                selectedCategory = productCategories.first()

                productBrand =
                    brandsByCategory[selectedCategory.id]
                        ?.firstOrNull() ?: ""

                productQuantity = ""
                productWarranty = "12 tháng"
                selectedImagePaths.clear()

                specifications.clear()

                showDialog = true
            },
            modifier = Modifier
                .align(Alignment.End)
                .padding(end = 16.dp, bottom = 20.dp)
        ) {
            Text("Thêm sản phẩm")
        }
    }

    // ------------------------------------------------
    // 5. DIALOG THÊM SẢN PHẨM
    // ------------------------------------------------

    if (showDialog) {
        AlertDialog(
            onDismissRequest = {
                if (!isLoading) {
                    showDialog = false
                }
            },
            title = {
                Text("Thêm sản phẩm")
            },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 500.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {

                    Text("Tên sản phẩm")

                    TextField(
                        value = productName,
                        onValueChange = {
                            productName = it
                        },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    Text("Danh mục sản phẩm")

                    ProductCategoryDropdown(
                        selectedCategory = selectedCategory,
                        onCategorySelected = { category ->
                            selectedCategory = category

                            // Tự động chọn thương hiệu đầu tiên
                            // thuộc danh mục mới.
                            productBrand =
                                brandsByCategory[category.id]
                                    ?.firstOrNull() ?: ""

                            specifications.clear()
                        }
                    )

                    Text("Giá bán")

                    TextField(
                        value = productPrice,
                        onValueChange = {
                            productPrice = it
                        },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        placeholder = {
                            Text("Ví dụ: 15000000")
                        }
                    )

                    // DROPDOWN THƯƠNG HIỆU
                    Text("Thương hiệu")

                    ProductBrandDropdown(
                        categoryId = selectedCategory.id,
                        selectedBrand = productBrand,
                        onBrandSelected = {
                            productBrand = it
                        }
                    )

                    Text("Mô tả sản phẩm")

                    TextField(
                        value = productDescription,
                        onValueChange = {
                            productDescription = it
                        },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 2
                    )

                    Text("Số lượng tồn kho")

                    TextField(
                        value = productQuantity,
                        onValueChange = {
                            productQuantity = it
                        },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    Text("Bảo hành")

                    TextField(
                        value = productWarranty,
                        onValueChange = {
                            productWarranty = it
                        },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    Text("Màu sắc")

                    TextField(
                        value = productColor,
                        onValueChange = {
                            productColor = it
                        },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        placeholder = {
                            Text("Ví dụ: Đen, Trắng, Bạc...")
                        }
                    )

                    HorizontalDivider()

                    Text(
                        "Thông số kỹ thuật",
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    )

                    Text(
                        "Các trường thông tin thay đổi theo danh mục đã chọn.",
                        fontSize = 12.sp,
                        color = Color.Gray
                    )

                    ProductSpecificationsFields(
                        categoryId = selectedCategory.id,
                        specifications = specifications
                    )

                    HorizontalDivider()

                    Text(
                        "Hình ảnh sản phẩm",
                        fontWeight = FontWeight.Bold
                    )

                    Button(
                        onClick = {
                            pickImagesLauncher.launch("image/*")
                        }
                    ) {
                        Text("Chọn ảnh")
                    }

                    if (selectedImagePaths.isNotEmpty()) {
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(110.dp)
                        ) {
                            items(selectedImagePaths) { imagePath ->
                                Box(
                                    modifier = Modifier
                                        .size(100.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                ) {
                                    AsyncImage(
                                        model = imagePath,
                                        contentDescription = "Ảnh sản phẩm",
                                        modifier = Modifier.fillMaxSize(),
                                        contentScale = ContentScale.Crop
                                    )
                                    IconButton(
                                        onClick = { selectedImagePaths.remove(imagePath) },
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .size(28.dp)
                                            .background(Color.Black.copy(alpha = 0.6f), RoundedCornerShape(14.dp))
                                    ) {
                                        Icon(
                                            Icons.Default.Clear,
                                            contentDescription = "Xóa ảnh",
                                            tint = Color.White,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            },

            confirmButton = {
                Button(
                    enabled = !isLoading,
                    onClick = {
                        val price = productPrice.toDoubleOrNull()
                        val quantity = productQuantity.toIntOrNull()

                        when {
                            productName.isBlank() -> {
                                errorMessage =
                                    "Vui lòng nhập tên sản phẩm"
                            }

                            productBrand.isBlank() -> {
                                errorMessage =
                                    "Vui lòng chọn thương hiệu"
                            }

                            price == null || price <= 0 -> {
                                errorMessage =
                                    "Giá sản phẩm không hợp lệ"
                            }

                            quantity == null || quantity < 0 -> {
                                errorMessage =
                                    "Số lượng không hợp lệ"
                            }

                            selectedImagePaths.isEmpty() -> {
                                errorMessage =
                                    "Vui lòng chọn ít nhất một ảnh sản phẩm"
                            }

                            else -> {
                                isLoading = true

                                coroutineScope.launch {
                                    try {
                                        val cloudinaryManager = CloudinaryHelp(context)
                                        val uploadedUrls = cloudinaryManager.uploadImages(selectedImagePaths.toList())
                                        val finalImages = uploadedUrls.ifEmpty { selectedImagePaths.filter { it.startsWith("http") }.toList() }

                                        val success =
                                            productController.addProduct(
                                                name = productName.trim(),
                                                price = price,
                                                description = productDescription,
                                                brand = productBrand.trim(),
                                                category = selectedCategory.name,
                                                discountPrice = price,
                                                stock = quantity,
                                                color = productColor.trim().ifBlank { "Mặc định" },
                                                images = finalImages,
                                                warranty = productWarranty,
                                                specifications = specifications
                                                    .filterValues {
                                                        it.isNotBlank()
                                                    }
                                                    .toMap(),
                                                categoryId = selectedCategory.id
                                            )

                                        if (success) {
                                            showDialog = false
                                            showSuccessMessage = true

                                            productName = ""
                                            productPrice = ""
                                            productDescription = ""

                                            selectedCategory =
                                                productCategories.first()

                                            productBrand =
                                                brandsByCategory[
                                                    selectedCategory.id
                                                ]?.firstOrNull() ?: ""

                                            productQuantity = ""
                                            productWarranty = "12 tháng"
                                            productColor = "Đen"
                                            selectedImagePaths.clear()

                                            specifications.clear()

                                        } else {
                                            errorMessage =
                                                "Không thể thêm sản phẩm"
                                        }

                                    } catch (e: Exception) {
                                        errorMessage =
                                            e.message ?: "Đã xảy ra lỗi"

                                    } finally {
                                        isLoading = false
                                    }
                                }
                            }
                        }
                    }
                ) {
                    Text(
                        if (isLoading) {
                            "Đang lưu..."
                        } else {
                            "Thêm sản phẩm"
                        }
                    )
                }
            },

            dismissButton = {
                TextButton(
                    enabled = !isLoading,
                    onClick = {
                        showDialog = false
                    }
                ) {
                    Text("Hủy")
                }
            }
        )
    }

    // ------------------------------------------------
    // 6. THÔNG BÁO THÀNH CÔNG
    // ------------------------------------------------

    if (showSuccessMessage) {
        AlertDialog(
            onDismissRequest = {
                showSuccessMessage = false
            },
            title = {
                Text("Thành công")
            },
            text = {
                Text("Sản phẩm đã được thêm thành công!")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showSuccessMessage = false
                    }
                ) {
                    Text("OK")
                }
            }
        )
    }

    // ------------------------------------------------
    // 7. THÔNG BÁO LỖI
    // ------------------------------------------------

    errorMessage?.let { error ->
        AlertDialog(
            onDismissRequest = {
                errorMessage = null
            },
            title = {
                Text("Thông báo lỗi")
            },
            text = {
                Text(error)
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        errorMessage = null
                    }
                ) {
                    Text("OK")
                }
            }
        )
    }
}

// ----------------------------------------------------
// 8. DROPDOWN CHỌN DANH MỤC
// ----------------------------------------------------

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductCategoryDropdown(
    selectedCategory: ProductCategoryOption,
    onCategorySelected: (ProductCategoryOption) -> Unit
) {
    var expanded by remember {
        mutableStateOf(false)
    }

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = {
            expanded = !expanded
        }
    ) {
        TextField(
            value = selectedCategory.name,
            onValueChange = {},
            readOnly = true,
            label = {
                Text("Danh mục")
            },
            modifier = Modifier
                .fillMaxWidth()
                .menuAnchor(),
            trailingIcon = {
                ExposedDropdownMenuDefaults.TrailingIcon(
                    expanded = expanded
                )
            }
        )

        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = {
                expanded = false
            }
        ) {
            productCategories.forEach { category ->
                DropdownMenuItem(
                    text = {
                        Text(category.name)
                    },
                    onClick = {
                        onCategorySelected(category)
                        expanded = false
                    }
                )
            }
        }
    }
}

// ----------------------------------------------------
// 9. DROPDOWN CHỌN THƯƠNG HIỆU
// ----------------------------------------------------

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductBrandDropdown(
    categoryId: String,
    selectedBrand: String,
    onBrandSelected: (String) -> Unit
) {
    var expanded by remember {
        mutableStateOf(false)
    }

    val brands = brandsByCategory[categoryId].orEmpty()

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = {
            expanded = !expanded
        }
    ) {
        TextField(
            value = selectedBrand,
            onValueChange = {},
            readOnly = true,
            label = {
                Text("Thương hiệu")
            },
            placeholder = {
                Text("Chọn thương hiệu")
            },
            modifier = Modifier
                .fillMaxWidth()
                .menuAnchor(),
            trailingIcon = {
                ExposedDropdownMenuDefaults.TrailingIcon(
                    expanded = expanded
                )
            }
        )

        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = {
                expanded = false
            }
        ) {
            brands.forEach { brand ->
                DropdownMenuItem(
                    text = {
                        Text(brand)
                    },
                    onClick = {
                        onBrandSelected(brand)
                        expanded = false
                    }
                )
            }
        }
    }
}

// ----------------------------------------------------
// 10. CÁC TRƯỜNG THÔNG SỐ KỸ THUẬT ĐỘNG
// ----------------------------------------------------

@Composable
fun ProductSpecificationsFields(
    categoryId: String,
    specifications: MutableMap<String, String>
) {
    val fields = categorySpecFields[categoryId].orEmpty()

    fields.forEach { (key, label) ->
        Text(label)

        TextField(
            value = specifications[key] ?: "",
            onValueChange = {
                specifications[key] = it
            },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            placeholder = {
                Text("Nhập $label")
            }
        )
    }
}

// ----------------------------------------------------
// 11. ITEM SẢN PHẨM TRONG DANH SÁCH ADMIN
// ----------------------------------------------------

@Composable
fun ProductItem(
    product: Product,
    productController: ProductController
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    var showEditDialog by remember {
        mutableStateOf(false)
    }

    var editName by remember {
        mutableStateOf(product.name)
    }

    var editPrice by remember {
        mutableStateOf(product.price.toString())
    }

    var editDescription by remember {
        mutableStateOf(product.description)
    }

    var editBrand by remember {
        mutableStateOf(product.brand)
    }

    var editQuantity by remember {
        mutableStateOf(product.quantity.toString())
    }

    var editWarranty by remember {
        mutableStateOf(product.warranty)
    }

    var editColor by remember(product.id) {
        mutableStateOf(product.color)
    }

    var editCategory by remember {
        mutableStateOf(
            productCategories.find {
                it.id == product.categoryId
            } ?: productCategories.first()
        )
    }

    val editSpecifications = remember(product.id) {
        mutableStateMapOf<String, String>().apply {
            putAll(product.specifications)
        }
    }

    val editImagePaths = remember(product.id) {
        mutableStateListOf<String>().apply {
            addAll(product.images.ifEmpty { listOf(product.image).filter { it.isNotBlank() } })
        }
    }

    val pickEditImagesLauncher =
        rememberLauncherForActivityResult(
            ActivityResultContracts.GetContent()
        ) { uri ->
            uri?.let {
                editImagePaths.add(it.toString())
            }
        }

    var isLoading by remember {
        mutableStateOf(false)
    }

    var errorMessage by remember {
        mutableStateOf<String?>(null)
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp)
            .clickable {
                editName = product.name
                editPrice = product.price.toString()
                editDescription = product.description

                // Xác định danh mục của sản phẩm.
                val category = productCategories.find {
                    it.id == product.categoryId
                } ?: productCategories.first()

                editCategory = category

                // Giữ thương hiệu cũ nếu phù hợp.
                // Nếu không phù hợp thì chọn thương hiệu đầu tiên.
                val availableBrands =
                    brandsByCategory[category.id].orEmpty()

                editBrand = product.brand.takeIf {
                    it in availableBrands
                } ?: availableBrands.firstOrNull().orEmpty()

                editQuantity = product.quantity.toString()
                editWarranty = product.warranty
                editColor = product.color

                editSpecifications.clear()
                editSpecifications.putAll(product.specifications)

                editImagePaths.clear()
                editImagePaths.addAll(product.images.ifEmpty { listOf(product.image).filter { it.isNotBlank() } })

                showEditDialog = true
            }
    ) {
        Row(
            modifier = Modifier.padding(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AsyncImage(
                model = product.image,
                contentDescription = product.name,
                modifier = Modifier
                    .size(110.dp)
                    .clip(RoundedCornerShape(8.dp)),
                contentScale = ContentScale.Crop
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = product.name,
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.sp
                )

                Text(
                    text = product.brand,
                    color = Color.DarkGray
                )

                Text(
                    text = "Danh mục: ${product.category}",
                    fontSize = 13.sp
                )

                Text(
                    text = "Tồn kho: ${product.quantity}",
                    fontSize = 13.sp
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Filled.Star,
                        contentDescription = "Rating",
                        tint = Color.Yellow
                    )

                    Text(product.rating.toString())
                }

                Text(
                    text = "${product.price} VNĐ",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Blue
                )
            }

            IconButton(
                onClick = {
                    coroutineScope.launch {
                        val success =
                            productController.deleteProduct(product.id)

                        if (!success) {
                            errorMessage = "Không thể xóa sản phẩm"
                        }
                    }
                }
            ) {
                Icon(
                    Icons.Default.Delete,
                    contentDescription = "Delete",
                    tint = Color.Red
                )
            }
        }
    }

    // ------------------------------------------------
    // 12. DIALOG CHỈNH SỬA SẢN PHẨM
    // ------------------------------------------------

    if (showEditDialog) {
        AlertDialog(
            onDismissRequest = {
                if (!isLoading) {
                    showEditDialog = false
                }
            },
            title = {
                Text("Chỉnh sửa sản phẩm")
            },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 500.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {

                    Text("Tên sản phẩm")

                    TextField(
                        value = editName,
                        onValueChange = {
                            editName = it
                        },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Text("Danh mục")

                    ProductCategoryDropdown(
                        selectedCategory = editCategory,
                        onCategorySelected = { category ->
                            editCategory = category

                            // Tự động cập nhật thương hiệu.
                            editBrand =
                                brandsByCategory[category.id]
                                    ?.firstOrNull() ?: ""

                            // Chỉ giữ thông số phù hợp danh mục mới.
                            val validKeys =
                                categorySpecFields[category.id]
                                    .orEmpty()
                                    .map {
                                        it.first
                                    }
                                    .toSet()

                            val oldValues =
                                editSpecifications.toMap()

                            editSpecifications.clear()

                            oldValues
                                .filterKeys {
                                    it in validKeys
                                }
                                .forEach { (key, value) ->
                                    editSpecifications[key] = value
                                }
                        }
                    )

                    Text("Giá bán")

                    TextField(
                        value = editPrice,
                        onValueChange = {
                            editPrice = it
                        },
                        modifier = Modifier.fillMaxWidth()
                    )

                    // DROPDOWN THƯƠNG HIỆU KHI CHỈNH SỬA
                    Text("Thương hiệu")

                    ProductBrandDropdown(
                        categoryId = editCategory.id,
                        selectedBrand = editBrand,
                        onBrandSelected = {
                            editBrand = it
                        }
                    )

                    Text("Mô tả")

                    TextField(
                        value = editDescription,
                        onValueChange = {
                            editDescription = it
                        },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 2
                    )

                    Text("Số lượng")

                    TextField(
                        value = editQuantity,
                        onValueChange = {
                            editQuantity = it
                        },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Text("Bảo hành")

                    TextField(
                        value = editWarranty,
                        onValueChange = {
                            editWarranty = it
                        },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Text("Màu sắc")

                    TextField(
                        value = editColor,
                        onValueChange = {
                            editColor = it
                        },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        placeholder = {
                            Text("Ví dụ: Đen, Trắng, Bạc...")
                        }
                    )

                    HorizontalDivider()

                    Text(
                        "Thông số kỹ thuật",
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    )

                    ProductSpecificationsFields(
                        categoryId = editCategory.id,
                        specifications = editSpecifications
                    )

                    HorizontalDivider()

                    Text(
                        "Hình ảnh sản phẩm",
                        fontWeight = FontWeight.Bold
                    )

                    Button(
                        onClick = {
                            pickEditImagesLauncher.launch("image/*")
                        }
                    ) {
                        Text("Chọn ảnh")
                    }

                    if (editImagePaths.isNotEmpty()) {
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(110.dp)
                        ) {
                            items(editImagePaths) { imagePath ->
                                Box(
                                    modifier = Modifier
                                        .size(100.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                ) {
                                    AsyncImage(
                                        model = imagePath,
                                        contentDescription = "Ảnh sản phẩm",
                                        modifier = Modifier.fillMaxSize(),
                                        contentScale = ContentScale.Crop
                                    )
                                    IconButton(
                                        onClick = { editImagePaths.remove(imagePath) },
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .size(28.dp)
                                            .background(Color.Black.copy(alpha = 0.6f), RoundedCornerShape(14.dp))
                                    ) {
                                        Icon(
                                            Icons.Default.Clear,
                                            contentDescription = "Xóa ảnh",
                                            tint = Color.White,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            },

            confirmButton = {
                Button(
                    enabled = !isLoading,
                    onClick = {
                        val price = editPrice.toDoubleOrNull()
                        val quantity = editQuantity.toIntOrNull()

                        when {
                            editName.isBlank() -> {
                                errorMessage =
                                    "Vui lòng nhập tên sản phẩm"
                            }

                            editBrand.isBlank() -> {
                                errorMessage =
                                    "Vui lòng chọn thương hiệu"
                            }

                            price == null || price <= 0 -> {
                                errorMessage =
                                    "Giá sản phẩm không hợp lệ"
                            }

                            quantity == null || quantity < 0 -> {
                                errorMessage =
                                    "Số lượng không hợp lệ"
                            }

                            editImagePaths.isEmpty() -> {
                                errorMessage =
                                    "Vui lòng chọn ít nhất một ảnh sản phẩm"
                            }

                            else -> {
                                isLoading = true

                                coroutineScope.launch {
                                    try {
                                        val cloudinaryManager = CloudinaryHelp(context)
                                        val uploadedUrls = cloudinaryManager.uploadImages(editImagePaths.toList())
                                        val finalImages = uploadedUrls.ifEmpty { editImagePaths.filter { it.startsWith("http") }.toList() }

                                        val success =
                                            productController.updateProduct(
                                                productId = product.id,
                                                name = editName.trim(),
                                                price = price,
                                                description = editDescription,
                                                brand = editBrand.trim(),
                                                category = editCategory.name,
                                                categoryId = editCategory.id,
                                                discountPrice = price,
                                                stock = quantity,
                                                color = editColor.trim().ifBlank { "Mặc định" },
                                                images = finalImages,
                                                warranty = editWarranty,
                                                specifications =
                                                    editSpecifications
                                                        .filterValues {
                                                            it.isNotBlank()
                                                        }
                                                        .toMap()
                                            )

                                        if (success) {
                                            showEditDialog = false
                                        } else {
                                            errorMessage =
                                                "Không thể cập nhật sản phẩm"
                                        }

                                    } catch (e: Exception) {
                                        errorMessage =
                                            e.message ?: "Đã xảy ra lỗi"

                                    } finally {
                                        isLoading = false
                                    }
                                }
                            }
                        }
                    }
                ) {
                    Text(
                        if (isLoading) {
                            "Đang cập nhật..."
                        } else {
                            "Lưu thay đổi"
                        }
                    )
                }
            },

            dismissButton = {
                TextButton(
                    enabled = !isLoading,
                    onClick = {
                        showEditDialog = false
                    }
                ) {
                    Text("Hủy")
                }
            }
        )
    }

    // Thông báo lỗi trong ProductItem.
    errorMessage?.let { message ->
        AlertDialog(
            onDismissRequest = {
                errorMessage = null
            },
            title = {
                Text("Thông báo")
            },
            text = {
                Text(message)
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        errorMessage = null
                    }
                ) {
                    Text("OK")
                }
            }
        )
    }
}

