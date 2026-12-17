
package com.example.livi.controller

import androidx.compose.runtime.mutableStateListOf
import com.example.livi.model.Product
import com.example.livi.model.Review
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.tasks.await

class ProductController {

    private val db = FirebaseFirestore.getInstance()

    private val _products = mutableStateListOf<Product>()
    val products: List<Product> get() = _products

    // =====================================================
    // 1. CHUYỂN ĐỔI TÊN DANH MỤC THÀNH CATEGORY ID
    // =====================================================

    private fun getCategoryId(category: String): String {
        return when (category.trim().lowercase()) {
            "điện thoại", "mobile" -> "mobile"
            "tai nghe", "headphone" -> "headphone"
            "máy tính bảng", "tablet" -> "tablet"
            "laptop" -> "laptop"
            "bàn phím", "keyboard" -> "keyboard"
            else -> "other"
        }
    }

    // =====================================================
    // 2. HÀM CHUYỂN ĐỔI DỮ LIỆU FIRESTORE THÀNH PRODUCT
    // =====================================================

    private fun mapDocumentToProduct(
        doc: com.google.firebase.firestore.DocumentSnapshot
    ): Product {

        val category = doc.getString("category") ?: "Điện thoại"

        val specs = doc.get("specifications")
                as? Map<*, *> ?: emptyMap<Any, Any>()

        val reviewData = doc.get("reviews")
                as? List<Map<String, Any>> ?: emptyList()

        val imageList = doc.get("images") as? List<String>

        val images = imageList
            ?: listOfNotNull(
                doc.getString("image")?.takeIf { it.isNotEmpty() }
            )

        return Product(
            id = doc.id,
            name = doc.getString("name") ?: "",
            brand = doc.getString("brand") ?: "",

            category = category,
            categoryId = doc.getString("categoryId")
                ?: getCategoryId(category),

            description = doc.getString("description") ?: "",
            price = doc.getDouble("price") ?: 0.0,
            discountPrice = doc.getDouble("discountPrice") ?: 0.0,

            stock = doc.getLong("stock")?.toInt()
                ?: doc.getLong("quantity")?.toInt() ?: 100,

            color = doc.getString("color") ?: "Đen",
            images = images,

            warranty = doc.getString("warranty")
                ?: "12 tháng chính hãng",

            status = doc.getString("status")
                ?: "Đang kinh doanh",

            specifications = specs.mapNotNull { (key, value) ->
                if (key is String && value != null) {
                    key to value.toString()
                } else {
                    null
                }
            }.toMap(),

            createdAt = doc.getLong("createdAt")
                ?: System.currentTimeMillis(),

            updatedAt = doc.getLong("updatedAt")
                ?: System.currentTimeMillis(),

            rating = (doc.getDouble("rating") ?: 0.0).toFloat(),

            reviews = reviewData.map { review ->
                Review(
                    userId = review["userId"] as? String ?: "",
                    rating = (review["rating"] as? Number)?.toFloat() ?: 0f,
                    comment = review["comment"] as? String ?: "",
                    timestamp = (review["timestamp"] as? Number)
                        ?.toLong() ?: System.currentTimeMillis()
                )
            }
        )
    }

    // =====================================================
    // 3. LẮNG NGHE DANH SÁCH SẢN PHẨM TỪ FIRESTORE
    // =====================================================

    fun listenToProducts(
        onSuccess: () -> Unit,
        onError: (Exception) -> Unit
    ) {
        db.collection("products")
            .addSnapshotListener { snapshots, error ->

                if (error != null) {
                    onError(error)
                    return@addSnapshotListener
                }

                snapshots?.let { result ->

                    _products.clear()

                    _products.addAll(
                        result.documents.map { doc ->
                            mapDocumentToProduct(doc)
                        }
                    )

                    onSuccess()
                }
            }
    }

    // =====================================================
    // 4. THÊM ĐÁNH GIÁ SẢN PHẨM
    // =====================================================

    suspend fun addReview(
        productId: String,
        userId: String,
        rating: Float,
        comment: String
    ): Boolean {
        return try {

            val review = hashMapOf(
                "userId" to userId,
                "rating" to rating,
                "comment" to comment,
                "timestamp" to System.currentTimeMillis()
            )

            val productRef = db.collection("products")
                .document(productId)

            productRef.update(
                "reviews",
                FieldValue.arrayUnion(review)
            ).await()

            val product = productRef.get().await()

            val reviews = product.get("reviews")
                    as? List<Map<String, Any>> ?: emptyList()

            val averageRating = if (reviews.isNotEmpty()) {
                reviews.map {
                    (it["rating"] as? Number)?.toFloat() ?: 0f
                }.average().toFloat()
            } else {
                0f
            }

            productRef.update("rating", averageRating).await()

            true

        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    // =====================================================
    // 5. CẬP NHẬT ĐÁNH GIÁ SẢN PHẨM
    // =====================================================

    suspend fun updateReview(
        productId: String,
        userId: String,
        rating: Float,
        comment: String
    ): Boolean {
        return try {

            val productRef = db.collection("products")
                .document(productId)

            val product = productRef.get().await()

            val reviews = product.get("reviews")
                    as? List<Map<String, Any>> ?: emptyList()

            val oldReview = reviews.find {
                it["userId"] == userId
            }

            if (oldReview != null) {
                productRef.update(
                    "reviews",
                    FieldValue.arrayRemove(oldReview)
                ).await()
            }

            val newReview = hashMapOf(
                "userId" to userId,
                "rating" to rating,
                "comment" to comment,
                "timestamp" to System.currentTimeMillis()
            )

            productRef.update(
                "reviews",
                FieldValue.arrayUnion(newReview)
            ).await()

            val updatedProduct = productRef.get().await()

            val updatedReviews = updatedProduct.get("reviews")
                    as? List<Map<String, Any>> ?: emptyList()

            val averageRating = if (updatedReviews.isNotEmpty()) {
                updatedReviews.map {
                    (it["rating"] as? Number)?.toFloat() ?: 0f
                }.average().toFloat()
            } else {
                0f
            }

            productRef.update("rating", averageRating).await()

            true

        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    // =====================================================
    // 6. THÊM SẢN PHẨM - HÀM OVERLOAD CŨ
    // GIỮ TƯƠNG THÍCH VỚI ADMIN SCREEN HIỆN TẠI
    // =====================================================

    suspend fun addProduct(
        name: String,
        price: Double,
        description: String,
        brand: String,
        sizes: List<String>,
        quantity: Int,
        imagePaths: List<String>,
        color: String = "Mặc định",
        warranty: String = "12 tháng",
        category: String = "Điện thoại",
        categoryId: String = getCategoryId(category),
        specifications: Map<String, String> = emptyMap()
    ): Boolean {
        return try {
            val cloudinaryManager = CloudinaryHelp()
            val uploadedUrls = cloudinaryManager.uploadImages(imagePaths)
            val finalImages = uploadedUrls.ifEmpty { imagePaths.filter { it.startsWith("http") } }

            addProduct(
                name = name,
                price = price,
                description = description,
                brand = brand,
                category = category,
                discountPrice = price,
                stock = quantity,
                color = color,
                images = finalImages,
                warranty = warranty,
                specifications = specifications,
                categoryId = categoryId
            )
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    suspend fun addProduct(
        name: String,
        price: Double,
        description: String,
        brand: String,
        sizes: List<String>,
        quantity: Int,
        imagePath: String,
        reviews: List<Review> = emptyList()
    ): Boolean {
        return addProduct(
            name = name,
            price = price,
            description = description,
            brand = brand,
            sizes = sizes,
            quantity = quantity,
            imagePaths = listOf(imagePath),
            warranty = "12 tháng",
            category = "Điện thoại",
            categoryId = "mobile",
            specifications = emptyMap()
        )
    }

    // =====================================================
    // 7. THÊM SẢN PHẨM - HÀM MỚI
    // HỖ TRỢ CATEGORY ID VÀ SPECIFICATIONS
    // =====================================================

    suspend fun addProduct(
        name: String,
        price: Double,
        description: String,
        brand: String,
        category: String,
        discountPrice: Double,
        stock: Int,
        color: String,
        images: List<String>,
        warranty: String,
        specifications: Map<String, String>,
        categoryId: String = getCategoryId(category)
    ): Boolean {

        return try {

            val currentTime = System.currentTimeMillis()

            val productData = hashMapOf(
                "name" to name,
                "price" to price,
                "description" to description,
                "brand" to brand,

                "category" to category,
                "categoryId" to categoryId,

                "discountPrice" to discountPrice,
                "stock" to stock,
                "color" to color,

                "images" to images,
                "image" to (images.firstOrNull() ?: ""),

                "warranty" to warranty,
                "status" to "Đang kinh doanh",

                "specifications" to specifications,

                "reviews" to emptyList<Map<String, Any>>(),
                "rating" to 0.0,

                "createdAt" to currentTime,
                "updatedAt" to currentTime
            )

            db.collection("products")
                .add(productData)
                .await()

            true

        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    // =====================================================
    // 8. XÓA SẢN PHẨM
    // =====================================================

    suspend fun deleteProduct(productId: String): Boolean {
        return try {

            db.collection("products")
                .document(productId)
                .delete()
                .await()

            true

        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    // =====================================================
    // 9. CẬP NHẬT SẢN PHẨM - HÀM OVERLOAD CŨ
    // GIỮ TƯƠNG THÍCH VỚI ADMIN SCREEN HIỆN TẠI
    // =====================================================

    suspend fun updateProduct(
        productId: String,
        name: String,
        price: Double,
        description: String,
        brand: String,
        sizes: List<String>,
        quantity: Int,
        imagePath: String,
        preserveReviews: Boolean = true
    ): Boolean {

        return try {
            val productRef = db.collection("products")
                .document(productId)

            val oldDocument = productRef.get().await()

            val oldCategory = oldDocument.getString("category")
                ?: "Điện thoại"

            val oldCategoryId = oldDocument.getString("categoryId")
                ?: getCategoryId(oldCategory)

            val oldSpecs = oldDocument.get("specifications")
                    as? Map<*, *> ?: emptyMap<Any, Any>()

            val specifications = oldSpecs.mapNotNull { (key, value) ->
                if (key is String && value != null) {
                    key to value.toString()
                } else {
                    null
                }
            }.toMap()

            val oldColor = oldDocument.getString("color") ?: "Mặc định"
            val rawImages = oldDocument.get("images")
            val oldImages = when (rawImages) {
                is List<*> -> rawImages.mapNotNull { it?.toString() }
                else -> listOfNotNull(oldDocument.getString("image")?.takeIf { it.isNotEmpty() })
            }

            val finalImages = if (imagePath.isNotBlank()) {
                val imageUrl = if (imagePath.startsWith("http")) {
                    imagePath
                } else {
                    val cloudinaryManager = CloudinaryHelp()
                    cloudinaryManager.uploadImage(imagePath) ?: imagePath
                }
                listOf(imageUrl) + oldImages.filter { it != imageUrl }
            } else {
                oldImages
            }

            updateProduct(
                productId = productId,
                name = name,
                price = price,
                description = description,
                brand = brand,
                category = oldCategory,
                categoryId = oldCategoryId,
                discountPrice = price,
                stock = quantity,
                color = oldColor,
                images = finalImages,
                warranty = oldDocument.getString("warranty") ?: "12 tháng",
                specifications = specifications,
                preserveReviews = preserveReviews
            )

        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    // =====================================================
    // 10. CẬP NHẬT SẢN PHẨM - HÀM MỚI
    // =====================================================

    suspend fun updateProduct(
        productId: String,
        name: String,
        price: Double,
        description: String,
        brand: String,
        category: String,
        discountPrice: Double,
        stock: Int,
        color: String,
        images: List<String>,
        warranty: String,
        specifications: Map<String, String>,
        preserveReviews: Boolean = true,
        categoryId: String = getCategoryId(category)
    ): Boolean {

        return try {

            val productRef = db.collection("products")
                .document(productId)

            val oldDocument = productRef.get().await()

            if (!oldDocument.exists()) {
                return false
            }

            val currentTime = System.currentTimeMillis()

            val productData = hashMapOf<String, Any>(

                "name" to name,
                "price" to price,
                "description" to description,
                "brand" to brand,

                "category" to category,
                "categoryId" to categoryId,

                "discountPrice" to discountPrice,
                "stock" to stock,
                "color" to color,

                "images" to images,
                "image" to (images.firstOrNull() ?: ""),

                "warranty" to warranty,
                "specifications" to specifications,

                "status" to (
                        oldDocument.getString("status")
                            ?: "Đang kinh doanh"
                        ),

                "createdAt" to (
                        oldDocument.getLong("createdAt")
                            ?: currentTime
                        ),

                "updatedAt" to currentTime
            )

            // Giữ lại hoặc làm mới đánh giá
            if (preserveReviews) {

                productData["reviews"] =
                    oldDocument.get("reviews")
                        ?: emptyList<Map<String, Any>>()

                productData["rating"] =
                    oldDocument.getDouble("rating") ?: 0.0

            } else {

                productData["reviews"] =
                    emptyList<Map<String, Any>>()

                productData["rating"] = 0.0
            }

            // Merge để không xóa những trường khác
            productRef.set(
                productData,
                SetOptions.merge()
            ).await()

            true

        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    // =====================================================
    // 11. LẤY SẢN PHẨM THEO ID
    // =====================================================

    suspend fun getProductById(
        productId: String,
        onSuccess: (Product) -> Unit
    ) {

        try {

            val document = db.collection("products")
                .document(productId)
                .get()
                .await()

            if (document.exists()) {

                val product = mapDocumentToProduct(document)

                onSuccess(product)
            }

        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    // =====================================================
    // 12. GIẢM SỐ LƯỢNG SẢN PHẨM TRONG KHO
    // =====================================================

    suspend fun decreaseProductQuantity(
        productId: String,
        decreaseAmount: Int
    ): Boolean {

        return try {

            require(decreaseAmount > 0) {
                "Số lượng cần giảm phải lớn hơn 0"
            }

            val productRef = db.collection("products")
                .document(productId)

            db.runTransaction { transaction ->

                val snapshot = transaction.get(productRef)

                val currentStock = snapshot.getLong("stock")?.toInt()
                    ?: snapshot.getLong("quantity")?.toInt() ?: 0

                if (currentStock < decreaseAmount) {
                    throw Exception(
                        "Sản phẩm không đủ số lượng trong kho"
                    )
                }

                transaction.update(
                    productRef,
                    "stock",
                    currentStock - decreaseAmount
                )

                null
            }.await()

            true

        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }
}
