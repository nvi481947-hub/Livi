
package com.example.livi.controller

import com.example.livi.model.Order
import com.example.livi.model.OrderStatus
import com.example.livi.model.SalesDataPoint
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.tasks.await
import java.util.Calendar
import java.util.Date
import java.util.Locale

// Thông tin sản phẩm bán chạy nhất
data class BestSellingProduct(
    val name: String = "Chưa có dữ liệu",
    val quantity: Long = 0L
)

class AdminController {

    private val db = FirebaseFirestore.getInstance()
    private val salesCollection = db.collection("orders")

    // ==============================
    // 1. TỔNG SỐ NGƯỜI DÙNG
    // ==============================
    suspend fun getTotalUsers(): Long {
        val snapshot = db.collection("users").get().await()
        return snapshot.size().toLong()
    }

    // ==============================
    // 2. TỔNG SỐ SẢN PHẨM
    // ==============================
    suspend fun getTotalProducts(): Long {
        val snapshot = db.collection("products").get().await()
        return snapshot.size().toLong()
    }

    // ==============================
    // 3. TỔNG SỐ ĐƠN HÀNG
    // ==============================
    suspend fun getTotalOrders(): Long {
        val snapshot = salesCollection.get().await()
        return snapshot.size().toLong()
    }

    // ==============================
    // 4. TỔNG DOANH THU
    // Chỉ tính đơn hàng đã giao thành công
    // ==============================
    suspend fun getTotalRevenue(): Double {
        val snapshot = salesCollection.get().await()
        var total = 0.0

        for (doc in snapshot.documents) {
            val order = doc.toObject(Order::class.java) ?: continue
            if (order.status == OrderStatus.DELIVERED) {
                total += order.totalAmount
            }
        }

        return total
    }

    // ==============================
    // 5. SẢN PHẨM BÁN CHẠY NHẤT
    // Chỉ tính sản phẩm trong đơn đã giao
    // ==============================
    suspend fun getBestSellingProduct(): BestSellingProduct {

        val snapshot = salesCollection.get().await()

        val productSales = mutableMapOf<String, Long>()
        val productNames = mutableMapOf<String, String>()

        for (document in snapshot.documents) {

            val order = document.toObject(Order::class.java) ?: continue
            if (order.status != OrderStatus.DELIVERED) continue

            for (item in order.items) {

                if (item.productId.isBlank()) continue

                val quantity = item.quantity.coerceAtLeast(0).toLong()

                productSales[item.productId] =
                    (productSales[item.productId] ?: 0L) + quantity

                productNames[item.productId] = item.productName
            }
        }

        val bestSelling = productSales.maxByOrNull { it.value }
            ?: return BestSellingProduct()

        return BestSellingProduct(
            name = productNames[bestSelling.key]
                ?.ifBlank { "Sản phẩm không tên" }
                ?: "Sản phẩm không tên",
            quantity = bestSelling.value
        )
    }

    // ==============================
    // 6. DOANH THU HÔM NAY
    // Tính đơn đã giao và được tạo hôm nay
    // ==============================
    suspend fun getTodayRevenue(): Double {

        val calendar = Calendar.getInstance()

        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)

        val startOfDay = calendar.timeInMillis

        calendar.add(Calendar.DAY_OF_YEAR, 1)

        val startOfTomorrow = calendar.timeInMillis

        val snapshot = salesCollection
            .whereGreaterThanOrEqualTo("createdAt", startOfDay)
            .whereLessThan("createdAt", startOfTomorrow)
            .get()
            .await()

        var revenue = 0.0

        for (document in snapshot.documents) {
            val order = document.toObject(Order::class.java) ?: continue
            if (order.status == OrderStatus.DELIVERED) {
                revenue += order.totalAmount
            }
        }

        return revenue
    }

    // ==============================
    // 7. ĐƠN HÀNG CHỜ XÁC NHẬN
    // ==============================
    suspend fun getPendingOrders(): Long {

        val snapshot = salesCollection.get().await()

        return snapshot.documents.count { doc ->
            val order = doc.toObject(Order::class.java) ?: return@count false
            order.status == OrderStatus.PENDING
        }.toLong()
    }

    // ==============================
    // 8. SẢN PHẨM SẮP HẾT HÀNG
    // Số lượng tồn kho từ 1 đến 5
    // ==============================
    suspend fun getLowStockProducts(): Long {

        val snapshot = db.collection("products")
            .get()
            .await()

        return snapshot.documents.count { document ->

            val stock =
                (document.get("stock") as? Number)?.toInt() ?: 0

            stock in 1..5

        }.toLong()
    }

    // ==============================
    // 9. DỮ LIỆU DOANH THU THEO THỜI GIAN
    // ==============================
    suspend fun getSalesData(period: String): List<SalesDataPoint> {

        val calendar = Calendar.getInstance()
        val endTime = calendar.timeInMillis

        when (period) {
            "daily" -> calendar.add(Calendar.DAY_OF_YEAR, -1)
            "weekly" -> calendar.add(Calendar.WEEK_OF_YEAR, -1)
            "monthly" -> calendar.add(Calendar.MONTH, -1)
            "yearly" -> calendar.add(Calendar.YEAR, -1)
            else -> calendar.add(Calendar.MONTH, -1)
        }

        val startTime = calendar.timeInMillis

        val snapshot = salesCollection
            .whereGreaterThanOrEqualTo("createdAt", startTime)
            .whereLessThanOrEqualTo("createdAt", endTime)
            .orderBy("createdAt", Query.Direction.ASCENDING)
            .get()
            .await()

        return when (period) {
            "daily" -> groupByDays(snapshot.documents)
            "weekly" -> groupByWeeks(snapshot.documents)
            "monthly" -> groupByMonths(snapshot.documents)
            "yearly" -> groupByMonths(snapshot.documents)
            else -> groupByDays(snapshot.documents)
        }
    }

    // ==============================
    // 10. NHÓM DOANH THU THEO NGÀY
    // ==============================
    private fun groupByDays(
        documents: List<DocumentSnapshot>
    ): List<SalesDataPoint> {

        val dailyData = mutableMapOf<String, Double>()

        for (document in documents) {

            val order = document.toObject(Order::class.java) ?: continue

            if (order.status != OrderStatus.DELIVERED) continue

            val date = Date(order.createdAt)

            val calendar = Calendar.getInstance().apply {
                time = date
            }

            val dateString = String.format(
                Locale.getDefault(),
                "%04d-%02d-%02d",
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH) + 1,
                calendar.get(Calendar.DAY_OF_MONTH)
            )

            dailyData[dateString] =
                (dailyData[dateString] ?: 0.0) + order.totalAmount
        }

        return dailyData.map { (dateString, amount) ->

            val parts = dateString.split("-")

            val calendar = Calendar.getInstance().apply {
                clear()
                set(
                    parts[0].toInt(),
                    parts[1].toInt() - 1,
                    parts[2].toInt()
                )
            }

            SalesDataPoint(
                dateString,
                amount,
                calendar.timeInMillis
            )

        }.sortedBy { it.date }
    }

    // ==============================
    // 11. NHÓM DOANH THU THEO TUẦN
    // ==============================
    private fun groupByWeeks(
        documents: List<DocumentSnapshot>
    ): List<SalesDataPoint> {

        val weeklyData = mutableMapOf<String, Double>()

        for (document in documents) {

            val order = document.toObject(Order::class.java) ?: continue

            if (order.status != OrderStatus.DELIVERED) continue

            val calendar = Calendar.getInstance()
            calendar.timeInMillis = order.createdAt

            val year = calendar.get(Calendar.YEAR)
            val week = calendar.get(Calendar.WEEK_OF_YEAR)

            val weekKey = "$year-W$week"

            weeklyData[weekKey] =
                (weeklyData[weekKey] ?: 0.0) + order.totalAmount
        }

        return weeklyData.map { (weekString, amount) ->

            val parts = weekString.split("-W")

            val year = parts[0].toInt()
            val week = parts[1].toInt()

            val calendar = Calendar.getInstance()

            calendar.clear()
            calendar.firstDayOfWeek = Calendar.MONDAY
            calendar.setMinimalDaysInFirstWeek(4)
            calendar.set(Calendar.YEAR, year)
            calendar.set(Calendar.WEEK_OF_YEAR, week)
            calendar.set(Calendar.DAY_OF_WEEK, Calendar.MONDAY)

            SalesDataPoint(
                "W$week",
                amount,
                calendar.timeInMillis
            )

        }.sortedBy { it.date }
    }

    // ==============================
    // 12. NHÓM DOANH THU THEO THÁNG
    // Phân biệt tháng cùng tên ở các năm khác nhau
    // ==============================
    private fun groupByMonths(
        documents: List<DocumentSnapshot>
    ): List<SalesDataPoint> {

        val monthlyData = mutableMapOf<String, Double>()

        for (document in documents) {

            val order = document.toObject(Order::class.java) ?: continue

            if (order.status != OrderStatus.DELIVERED) continue

            val calendar = Calendar.getInstance()
            calendar.timeInMillis = order.createdAt

            val year = calendar.get(Calendar.YEAR)
            val month = calendar.get(Calendar.MONTH) + 1

            val monthKey = String.format(
                Locale.getDefault(),
                "%04d-%02d",
                year,
                month
            )

            monthlyData[monthKey] =
                (monthlyData[monthKey] ?: 0.0) + order.totalAmount
        }

        return monthlyData.map { (monthKey, amount) ->

            val parts = monthKey.split("-")

            val year = parts[0].toInt()
            val month = parts[1].toInt()

            val calendar = Calendar.getInstance().apply {
                clear()
                set(year, month - 1, 1)
            }

            val displayLabel = String.format(
                Locale.getDefault(),
                "%02d/%d",
                month,
                year
            )

            SalesDataPoint(
                displayLabel,
                amount,
                calendar.timeInMillis
            )

        }.sortedBy { it.date }
    }
}
