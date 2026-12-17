
package com.example.livi.model

data class SpecField(
    val key: String,
    val label: String
)

object ProductSpecifications {

    // Danh sách danh mục sản phẩm
    val categories = listOf(
        "mobile" to "Điện thoại",
        "headphone" to "Tai nghe",
        "tablet" to "Máy tính bảng",
        "laptop" to "Laptop",
        "keyboard" to "Bàn phím"
    )

    // Lấy danh sách thông số theo danh mục
    fun getFields(categoryId: String): List<SpecField> {

        return when (categoryId) {

            // Điện thoại
            "mobile" -> listOf(
                SpecField("screen", "Màn hình"),
                SpecField("chip", "Chip xử lý"),
                SpecField("ram", "RAM"),
                SpecField("storage", "Dung lượng lưu trữ"),
                SpecField("camera", "Camera"),
                SpecField("battery", "Pin"),
                SpecField("os", "Hệ điều hành")
            )

            // Tai nghe
            "headphone" -> listOf(
                SpecField("connection", "Kết nối"),
                SpecField("battery", "Thời lượng pin"),
                SpecField("noiseCancelling", "Chống ồn"),
                SpecField("weight", "Trọng lượng")
            )

            // Máy tính bảng
            "tablet" -> listOf(
                SpecField("screen", "Màn hình"),
                SpecField("chip", "Chip xử lý"),
                SpecField("ram", "RAM"),
                SpecField("storage", "Dung lượng lưu trữ"),
                SpecField("battery", "Pin")
            )

            // Laptop
            "laptop" -> listOf(
                SpecField("screen", "Màn hình"),
                SpecField("cpu", "CPU"),
                SpecField("ram", "RAM"),
                SpecField("storage", "Dung lượng lưu trữ"),
                SpecField("gpu", "Card đồ họa"),
                SpecField("weight", "Trọng lượng"),
                SpecField("battery", "Pin")
            )

            // Bàn phím
            "keyboard" -> listOf(
                SpecField("layout", "Layout"),
                SpecField("connection", "Kết nối"),
                SpecField("switchType", "Loại switch"),
                SpecField("backlight", "Đèn nền")
            )

            else -> emptyList()
        }
    }
}
