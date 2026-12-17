
package com.example.livi.model

data class Product(
    val id: String = "",
    val name: String = "",
    val brand: String = "",

    // Thông tin danh mục
    val category: String = "Điện thoại",
    val categoryId: String = "mobile",

    val description: String = "",
    val price: Double = 0.0,
    val discountPrice: Double = 0.0,
    val stock: Int = 100,
    val color: String = "Đen",
    val images: List<String> = emptyList(),
    val warranty: String = "12 tháng chính hãng",
    val status: String = "Đang kinh doanh",

    // Thông số kỹ thuật theo từng danh mục
    val specifications: Map<String, String> = emptyMap(),

    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val reviews: List<Review> = emptyList(),
    val rating: Float = 0.0f

) {
    // Lấy ảnh đầu tiên
    val image: String
        get() = images.firstOrNull() ?: ""

    // Lấy dung lượng lưu trữ
    val size: List<String>
        get() = specifications["storage"]
            ?.let { listOf(it) }
            ?: emptyList()

    // Lấy danh sách màu sắc
    val colors: List<String>
        get() = color.split(",")
            .map { it.trim() }
            .filter { it.isNotBlank() }
            .ifEmpty { listOf(color.ifBlank { "Đen" }) }

    // Tương thích với code cũ
    val quantity: Int
        get() = stock

    // Constructor cũ
    constructor(
        id: String = "",
        name: String = "",
        brand: String = "",
        image: String = "",
        price: Double = 0.0,
        description: String = ""
    ) : this(
        id = id,
        name = name,
        brand = brand,
        images = if (image.isNotBlank()) listOf(image) else emptyList(),
        price = price,
        description = description
    )
}
