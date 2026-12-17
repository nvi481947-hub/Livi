package com.example.livi.view.user

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * 5 danh mục của Livi. Mỗi danh mục quyết định cách hiển thị trang chi tiết:
 *  - imageHeight   : chiều cao ảnh chính (điện thoại/tai nghe cao, laptop/bàn phím ngang)
 *  - optionLabel   : tiêu đề cho nhóm lựa chọn (field `size` của Product: dung lượng, cấu hình...)
 *  - aboutTitle    : tiêu đề mục mô tả sản phẩm
 */
enum class ProductCategory(
    val label: String,
    val optionLabel: String,
    val aboutTitle: String,
    val imageHeight: Dp,
) {
    Mobile(
        label = "Mobile",
        optionLabel = "Storage",
        aboutTitle = "About this phone",
        imageHeight = 280.dp,
    ),
    Tablets(
        label = "Tablets",
        optionLabel = "Storage",
        aboutTitle = "About this tablet",
        imageHeight = 260.dp,
    ),
    Laptop(
        label = "Laptop",
        optionLabel = "Configuration",
        aboutTitle = "About this laptop",
        imageHeight = 220.dp,
    ),
    Headphone(
        label = "Headphone",
        optionLabel = "Version",
        aboutTitle = "About this headphone",
        imageHeight = 260.dp,
    ),
    Keyboard(
        label = "Keyboard",
        optionLabel = "Layout",
        aboutTitle = "About this keyboard",
        imageHeight = 200.dp,
    );

    companion object {
        /**
         * Ưu tiên field category của Product; nếu rỗng/không nhận ra thì đoán theo tên sản phẩm.
         */
        fun resolve(category: String?, productName: String): ProductCategory {
            fromText(category)?.let { return it }
            fromText(productName)?.let { return it }
            return Mobile
        }

        private fun fromText(text: String?): ProductCategory? {
            val t = text?.lowercase()?.trim().orEmpty()
            if (t.isEmpty()) return null
            return when {
                "tablet" in t || "ipad" in t || "pad" in t -> Tablets
                "laptop" in t || "macbook" in t || "msi" in t -> Laptop
                "headphone" in t || "jbl" in t || "sony" in t || "tai nghe" in t -> Headphone
                "keyboard" in t || "bàn phím" in t || "k98m" in t || "k380" in t ||
                        "hyperwork" in t || "magic keyboard" in t -> Keyboard
                "mobile" in t || "phone" in t || "redmi" in t || "xiaomi" in t -> Mobile
                else -> null
            }
        }
    }
}