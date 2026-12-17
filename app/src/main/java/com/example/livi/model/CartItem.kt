package com.example.livi.model

data class CartItem(
    val id: String = "",
    val productId: String = "",
    val productName: String = "",
    val image: String = "",
    val productPrice: Double = 0.0,
    val productBrand: String = "",
    val quantity: Int = 1,
    val size: String = "",
    val color: String = "",
    val userId: String = ""
) {
    val productImage: String
        get() = image

    constructor() : this(
        id = "",
        productId = "",
        productName = "",
        image = "",
        productPrice = 0.0,
        productBrand = "",
        quantity = 1,
        size = "",
        color = "",
        userId = ""
    )
}
