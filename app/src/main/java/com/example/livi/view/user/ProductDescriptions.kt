package com.example.livi.view.user

/**
 * Mô tả / review ngắn của từng sản phẩm (nguồn: "Reviews (10).docx").
 *
 * Cách tìm: tên sản phẩm được chuẩn hoá (chữ thường, bỏ khoảng trắng và ký tự đặc biệt) rồi
 * so khớp với các key bên dưới; key dài nhất khớp trước. Ví dụ "Redmi Note 17 Pro Max 5G 512GB"
 * khớp key "redminote17pro". Sản phẩm không có key => trả về null (màn hình tự ẩn phần mô tả).
 *
 * TODO: iPhone Duo - trong file docx nội dung đang bị copy nhầm từ iPhone 18 Pro Max nên chưa đưa vào.
 *       iPhone 17e cũng chưa có mô tả. Thêm key "iphoneduo" / "iphone17e" khi có nội dung.
 */
object ProductDescriptions {

    fun find(productName: String): List<String>? {
        val n = normalize(productName)
        return entries.firstOrNull { n.contains(it.first) }?.second
    }

    private fun normalize(s: String) = s.lowercase().filter { it.isLetterOrDigit() }

    // Sắp xếp key dài -> ngắn để "redminote17pro" thắng "redminote17".
    private val entries: List<Pair<String, List<String>>> by lazy {
        raw.sortedByDescending { it.first.length }
    }

    private val raw: List<Pair<String, List<String>>> = listOf(
        "iphone17promax" to listOf(
            "iPhone 17 Pro Max nổi bật với thiết kế cao cấp, sang trọng và hoàn thiện tinh tế.",
            "Màn hình lớn hiển thị sắc nét, màu sắc sống động cùng độ sáng ấn tượng.",
            "Hiệu năng mạnh mẽ giúp xử lý mượt mà mọi tác vụ từ công việc đến giải trí.",
            "Hệ thống camera chuyên nghiệp cho chất lượng ảnh và video xuất sắc trong nhiều điều kiện.",
            "Thời lượng pin bền bỉ cùng trải nghiệm iOS ổn định khiến đây là một flagship rất đáng sở hữu.",
        ),
        "iphone18promax" to listOf(
            "iPhone 18 Pro Max sở hữu màn hình 120Hz siêu mượt, chip A20 Pro mạnh mẽ cùng hệ thống camera 48MP cao cấp.",
            "Khả năng zoom quang học lên đến 8x, hỗ trợ Apple Intelligence và tùy chọn bộ nhớ tối đa 2TB, phù hợp cho người dùng cần một flagship hiệu năng cao và chuyên về nhiếp ảnh.",
        ),
        "xiaomi18promax" to listOf(
            "Xiaomi 18 Pro Max nổi bật với thiết kế hai màn hình cực kỳ độc đáo và khác biệt.",
            "Camera Leica kép 200MP cho chất lượng ảnh sắc nét, chuyên nghiệp.",
            "Hiệu năng mạnh mẽ nhờ chip Snapdragon 8 Elite Extreme Gen 6.",
            "Pin 7.050mAh kết hợp sạc nhanh 100W đáp ứng tốt nhu cầu cả ngày.",
            "Đây là mẫu flagship phù hợp cho người thích công nghệ, nhiếp ảnh và trải nghiệm cao cấp",
        ),
        "xiaomi17tpro" to listOf(
            "Xiaomi 17T Pro mang đến trải nghiệm cao cấp với thiết kế đẹp và hiện đại.",
            "Màn hình sắc nét, màu sắc rực rỡ giúp xem phim và chơi game rất đã mắt.",
            "Hiệu năng mạnh mẽ, đa nhiệm mượt mà và phản hồi nhanh.",
            "Camera cho chất lượng ảnh tốt trong nhiều điều kiện ánh sáng khác nhau.",
            "Đây là lựa chọn đáng cân nhắc cho người dùng cần một chiếc smartphone mạnh và toàn diện.",
        ),
        "redminote17pro" to listOf(
            "Redmi Note 17 Pro sở hữu thiết kế hiện đại cùng màn hình AMOLED hiển thị sắc nét và màu sắc sống động.",
            "Hiệu năng ổn định, đáp ứng tốt nhu cầu học tập, làm việc và giải trí hằng ngày.",
            "Camera chụp ảnh chi tiết, tái tạo màu sắc tự nhiên trong nhiều điều kiện ánh sáng.",
            "Viên pin dung lượng lớn cho thời gian sử dụng bền bỉ, kết hợp sạc nhanh tiện lợi.",
            "Đây là một lựa chọn đáng giá trong phân khúc tầm trung nhờ sự cân bằng giữa hiệu năng và trải nghiệm.",
        ),
        "redminote15pro" to listOf(
            "Redmi Note 15 Pro sở hữu thiết kế trẻ trung, hiện đại cùng cảm giác cầm nắm thoải mái.",
            "Màn hình AMOLED hiển thị sắc nét, màu sắc đẹp và cho trải nghiệm vuốt chạm mượt mà.",
            "Hiệu năng ổn định, đáp ứng tốt nhu cầu học tập, làm việc và giải trí hằng ngày.",
            "Camera cho chất lượng ảnh khá tốt, tái tạo màu sắc tự nhiên và chi tiết rõ ràng.",
            "Với pin lớn và sạc nhanh tiện lợi, đây là lựa chọn đáng giá trong phân khúc tầm trung.",
        ),
        "redmia7" to listOf(
            "Redmi A7 có thiết kế đơn giản, trẻ trung và phù hợp với nhu cầu sử dụng hằng ngày.",
            "Màn hình lớn mang lại không gian hiển thị thoải mái khi xem phim và lướt web.",
            "Hiệu năng ổn định cho các tác vụ cơ bản như gọi điện, nhắn tin và mạng xã hội.",
            "Viên pin dung lượng lớn giúp sử dụng bền bỉ suốt cả ngày.",
            "Đây là lựa chọn phù hợp cho học sinh, sinh viên hoặc người cần một chiếc điện thoại giá tốt, dễ sử dụng.",
        ),
        "redminote17" to listOf(
            "Redmi Note 17 sở hữu thiết kế trẻ trung, hiện đại và cảm giác cầm nắm thoải mái.",
            "Màn hình lớn với chất lượng hiển thị sắc nét, màu sắc sống động.",
            "Hiệu năng ổn định đáp ứng tốt nhu cầu học tập, làm việc và giải trí hằng ngày.",
            "Camera cho ảnh rõ nét, hỗ trợ ghi lại những khoảnh khắc đáng nhớ một cách dễ dàng.",
            "Với pin dung lượng lớn và sạc nhanh tiện lợi, đây là lựa chọn đáng cân nhắc trong phân khúc tầm trung.",
        ),
        "redmi175g" to listOf(
            "Redmi 17 5G sở hữu thiết kế hiện đại với màn hình lớn, mang lại trải nghiệm xem nội dung thoải mái.",
            "Kết nối 5G giúp truy cập internet nhanh và ổn định cho nhu cầu học tập, làm việc và giải trí.",
            "Hiệu năng đáp ứng tốt các tác vụ hằng ngày như lướt web, mạng xã hội và xem video.",
            "Viên pin dung lượng lớn cho thời gian sử dụng bền bỉ suốt cả ngày dài.",
            "Đây là lựa chọn phù hợp cho người dùng cần một chiếc smartphone giá tốt, hỗ trợ 5G và có thời lượng pin ấn tượng.",
        ),
        "ipada16" to listOf(
            "iPad A16 sở hữu thiết kế mỏng nhẹ, sang trọng và dễ dàng mang theo khi di chuyển.",
            "Màn hình lớn hiển thị sắc nét, phù hợp cho học tập, làm việc và giải trí.",
            "Chip Apple A16 mang lại hiệu năng mạnh mẽ, xử lý mượt mà các tác vụ hằng ngày.",
            "Thời lượng pin tốt giúp sử dụng liên tục trong nhiều giờ mà không lo gián đoạn.",
            "Đây là lựa chọn đáng cân nhắc cho học sinh, sinh viên và người dùng cần một thiết bị đa năng.",
        ),
        "ipadairm4" to listOf(
            "iPad Air M4 11 inch sở hữu thiết kế mỏng nhẹ, sang trọng và rất thuận tiện khi mang theo.",
            "Chip Apple M4 mạnh mẽ giúp xử lý mượt mà từ học tập, làm việc đến sáng tạo nội dung.",
            "Màn hình 11 inch hiển thị sắc nét, màu sắc chân thực và trải nghiệm cảm ứng nhạy bén.",
            "Thiết bị hỗ trợ Apple Pencil và Magic Keyboard, nâng cao hiệu quả làm việc và ghi chú.",
        ),
        "ipadmini7" to listOf(
            "iPad mini 7 sở hữu thiết kế nhỏ gọn, dễ dàng mang theo và sử dụng bằng một tay.",
            "Màn hình 8.3 inch sắc nét, hiển thị màu sắc đẹp và phù hợp để đọc sách, xem phim.",
            "Hiệu năng mạnh mẽ giúp xử lý mượt mà các tác vụ học tập, làm việc và giải trí.",
            "Thiết bị hỗ trợ Apple Pencil, thuận tiện cho việc ghi chú và phác thảo ý tưởng.",
        ),
        "redmipad2pro" to listOf(
            "Xiaomi Pad 2 Pro sở hữu màn hình lớn sắc nét, mang đến trải nghiệm học tập và giải trí ấn tượng.",
            "Thiết kế mỏng nhẹ, hiện đại giúp dễ dàng mang theo khi di chuyển.",
            "Hiệu năng mạnh mẽ đáp ứng tốt nhu cầu đa nhiệm, làm việc và xem phim chất lượng cao.",
        ),
        "redmipad297" to listOf(
            "Xiaomi Redmi Pad 2 9.7 sở hữu thiết kế mỏng nhẹ, hiện đại và dễ dàng mang theo bên mình.",
            "Màn hình 9.7 inch hiển thị rõ nét, mang đến trải nghiệm học tập và giải trí thoải mái.",
            "Hiệu năng ổn định đáp ứng tốt các nhu cầu như xem phim, lướt web và học online.",
        ),
        "macbookairm5" to listOf(
            "MacBook Air M5 nổi bật với thiết kế mỏng nhẹ, sang trọng và tính di động cao.",
            "Chip Apple M5 mang lại hiệu năng mạnh mẽ, xử lý mượt mà các tác vụ học tập, làm việc và sáng tạo nội dung.",
            "Màn hình Retina sắc nét, màu sắc chân thực giúp trải nghiệm xem và chỉnh sửa hình ảnh tốt hơn.",
        ),
        "macbookneo" to listOf(
            "MacBook Neo nổi bật với thiết kế mỏng nhẹ 1,23 kg, màn hình Liquid Retina sắc nét và chip A18 Pro cho hiệu năng mạnh mẽ.",
            "Thời lượng pin lên đến 16 giờ cùng Wi‑Fi 6E mang lại trải nghiệm học tập, làm việc và giải trí hiệu quả",
        ),
        "macbookprom5" to listOf(
            "MacBook Pro M5 là mẫu laptop cao cấp dành cho người dùng chuyên nghiệp cần hiệu năng mạnh mẽ.",
            "Màn hình Liquid Retina XDR cho chất lượng hiển thị xuất sắc với màu sắc chính xác và độ sáng cao.",
            "Chip M5 xử lý mượt mà các tác vụ thiết kế, lập trình và chỉnh sửa video chuyên sâu.",
            "Thời lượng pin lên đến 24 giờ giúp làm việc liên tục mà không lo gián đoạn.",
        ),
        "modern15" to listOf(
            "MSI Modern 15 F1MG-1264VN sở hữu thiết kế mỏng nhẹ, thanh lịch và phù hợp cho môi trường học tập, văn phòng.",
            "Màn hình 15.6 inch mang đến không gian làm việc rộng rãi và trải nghiệm hiển thị thoải mái.",
            "Hiệu năng ổn định giúp xử lý tốt các tác vụ văn phòng, học online và làm việc đa nhiệm.",
            "Bàn phím đầy đủ cùng thời lượng pin tốt hỗ trợ làm việc hiệu quả suốt ngày dài.",
        ),
        "cyborg15" to listOf(
            "MSI Cyborg 15 Black Edition A13VEO nổi bật với thiết kế gaming phong cách tương lai và cá tính.",
            "Trang bị cấu hình mạnh mẽ, đáp ứng tốt các tựa game phổ biến và công việc đồ họa.",
            "Màn hình tần số quét cao cho trải nghiệm chơi game mượt mà và hình ảnh sắc nét.",
            "Hệ thống tản nhiệt hoạt động hiệu quả giúp máy vận hành ổn định trong thời gian dài.",
        ),
        "530bt" to listOf(
            "JBL Tune 530BT có thiết kế gọn nhẹ, đeo thoải mái trong thời gian dài.",
            "Âm thanh JBL Pure Bass mạnh mẽ, phù hợp với các thể loại nhạc sôi động.",
            "Kết nối Bluetooth ổn định, thao tác sử dụng đơn giản.",
            "Thời lượng pin ấn tượng giúp nghe nhạc nhiều giờ liên tục.",
            "Đây là lựa chọn đáng cân nhắc cho người dùng cần tai nghe không dây giá tốt.",
        ),
        "780nc" to listOf(
            "JBL Live 780NC nổi bật với công nghệ chống ồn chủ động giúp tập trung hơn khi nghe nhạc.",
            "Chất âm cân bằng, chi tiết và hỗ trợ âm thanh không gian sống động.",
            "Thiết kế cao cấp cùng đệm tai êm ái mang lại cảm giác đeo dễ chịu.",
            "Thời lượng pin dài đáp ứng tốt nhu cầu học tập, làm việc và giải trí.",
        ),
        "680nc" to listOf(
            "JBL Live 680NC sở hữu thiết kế hiện đại và khả năng chống ồn hiệu quả.",
            "Âm thanh rõ ràng, dải bass mạnh mẽ và phù hợp với nhiều thể loại nhạc.",
            "Kết nối nhanh chóng với các thiết bị qua Bluetooth ổn định.",
            "Pin bền bỉ giúp sử dụng thoải mái trong thời gian dài.",
        ),
        "ch730n" to listOf(
            "Sony WH-CH730N sở hữu thiết kế hiện đại, đeo thoải mái trong thời gian dài.",
            "Công nghệ chống ồn giúp hạn chế tạp âm và nâng cao trải nghiệm nghe nhạc.",
            "Chất âm cân bằng, âm bass chắc khỏe phù hợp với nhiều thể loại nhạc.",
            "Kết nối Bluetooth ổn định cùng thời lượng pin dài đáp ứng nhu cầu sử dụng hằng ngày.",
        ),
        "ch530" to listOf(
            "Sony WH-CH530 có thiết kế gọn nhẹ, trẻ trung và dễ dàng mang theo khi di chuyển.",
            "Âm thanh rõ ràng, chi tiết đáp ứng tốt nhu cầu nghe nhạc và xem phim.",
            "Kết nối Bluetooth nhanh chóng, ổn định với nhiều thiết bị khác nhau.",
            "Thời lượng pin bền bỉ giúp sử dụng liên tục trong nhiều giờ.",
        ),
        "magickeyboard" to listOf(
            "Apple Magic Keyboard + Touch ID sở hữu thiết kế tối giản, sang trọng và hoàn thiện cao cấp.",
            "Bàn phím cho cảm giác gõ êm, độ nảy tốt và phù hợp cho công việc trong thời gian dài.",
            "Tích hợp Touch ID giúp mở khóa và xác thực nhanh chóng, an toàn chỉ với một chạm.",
            "Kết nối không dây ổn định, pin lâu và tương thích tốt với hệ sinh thái Apple.",
        ),
        "k98m" to listOf(
            "Logitech Alto Keys K98M sở hữu thiết kế hiện đại với bố cục phím tối ưu cho công việc văn phòng.",
            "Phím bấm êm, độ phản hồi tốt giúp gõ văn bản chính xác và thoải mái trong thời gian dài.",
            "Kết nối ổn định, đáp ứng tốt nhu cầu làm việc và học tập hằng ngày.",
            "Thiết kế gọn gàng giúp tối ưu không gian làm việc chuyên nghiệp.",
        ),
        "k380s" to listOf(
            "Logitech Pebble Keys 2 K380S nổi bật với thiết kế nhỏ gọn, thời trang và dễ dàng mang theo.",
            "Bàn phím hỗ trợ kết nối nhiều thiết bị, chuyển đổi nhanh giữa máy tính, điện thoại và máy tính bảng.",
            "Phím bấm êm ái, mang lại trải nghiệm gõ thoải mái và hạn chế tiếng ồn.",
            "Thời lượng pin dài giúp sử dụng ổn định trong thời gian dài mà không cần thay pin thường xuyên.",
        ),
        "coretype" to listOf(
            "HyperWork Core Type sở hữu thiết kế tối giản, hiện đại và phù hợp với mọi góc làm việc.",
            "Phím bấm cho cảm giác gõ êm ái, độ phản hồi tốt giúp nâng cao hiệu suất làm việc.",
            "Kết nối ổn định với nhiều thiết bị, đáp ứng nhu cầu học tập và văn phòng hằng ngày.",
            "Thiết kế gọn gàng giúp tối ưu không gian bàn làm việc một cách hiệu quả.",
        ),
        "ts01m" to listOf(
            "HyperWork SilentKey Mini TS01M nổi bật với thiết kế nhỏ gọn và dễ dàng mang theo khi di chuyển.",
            "Công nghệ phím êm giúp giảm tiếng ồn, tạo cảm giác gõ dễ chịu trong môi trường làm việc yên tĩnh.",
            "Hỗ trợ kết nối không dây ổn định với nhiều thiết bị khác nhau.",
            "Thời lượng pin tốt, đáp ứng nhu cầu làm việc và học tập trong thời gian dài.",
        ),
    )
}