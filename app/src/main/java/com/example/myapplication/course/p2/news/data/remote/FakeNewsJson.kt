package com.example.myapplication.course.p2.news.data.remote

/** Dữ liệu mẫu (hư cấu) của server giả. Để trong chuỗi Kotlin nên app và test dùng được mà không cần Context. */
object FakeNewsJson {
    /** Từ lần gọi thứ hai, server giả thêm một "tin mới" để bạn thấy làm mới có tác dụng. */
    fun headlines(language: String, revision: Int): String {
        val english = language == "en"
        val base = if (english) EN else VI
        val items = if (revision == 0) base else live(english, revision) + ",\n" + base
        return """{"status": "ok", "articles": [$items]}"""
    }

    private fun live(english: Boolean, revision: Int): String {
        val id = if (english) "en-live" else "vi-live"
        val title = if (english) "Live update #$revision" else "Tin cập nhật số $revision"
        val source = if (english) "Live desk" else "Trực tiếp"
        val minute = (revision % 60).toString().padStart(2, '0')
        return """{"id": "$id", "title": "$title", "source": "$source", "published_at": "2026-12-28T09:$minute:00Z"}"""
    }

    private val VI = """
        {"id": "vi-1", "title": "Thư viện thành phố mở cửa đến 22 giờ", "summary": "Phòng đọc kéo dài giờ phục vụ trong mùa thi.", "content": "Từ tuần sau, phòng đọc tầng hai mở đến 22 giờ các ngày trong tuần.\n\nThư viện bổ sung 60 chỗ ngồi có ổ cắm điện và khu học nhóm riêng.", "source": "Bản tin Đô thị", "image_url": "https://picsum.photos/seed/news-vi-1/800/450", "published_at": "2026-12-28T08:30:00Z"},
        {"id": "vi-2", "title": "Câu lạc bộ lập trình ra mắt ứng dụng đọc sách", "summary": "Sinh viên tự xây app đọc được cả khi không có mạng.", "content": "Nhóm sáu sinh viên mất ba tháng để hoàn thiện phiên bản đầu tiên.\n\nSách tải về được lưu trong máy, lần mở sau không cần mạng.", "source": "Góc Công nghệ", "image_url": "https://picsum.photos/seed/news-vi-2/800/450", "published_at": "2026-12-28T07:00:00Z"},
        {"id": "vi-3", "title": "Chợ hoa Tết bắt đầu nhận đăng ký gian hàng", "summary": "Năm nay có thêm khu dành cho nhà vườn nhỏ.", "content": "Ban tổ chức dành một dãy riêng cho các hộ trồng hoa quy mô nhỏ.\n\nThời hạn đăng ký kéo dài đến hết tuần thứ hai của tháng Một.", "source": "Bản tin Đô thị", "image_url": "https://picsum.photos/seed/news-vi-3/800/450", "published_at": "2026-12-27T15:45:00Z"},
        {"id": "vi-4", "title": "Đội bóng khu phố vô địch giải giao hữu", "summary": "Bàn thắng duy nhất đến ở phút cuối.", "content": "Trận chung kết giằng co suốt hai hiệp.\n\nCầu thủ dự bị ghi bàn từ một quả phạt góc khi đồng hồ sắp hết giờ.", "source": "Thể thao Cuối tuần", "image_url": "https://picsum.photos/seed/news-vi-4/800/450", "published_at": "2026-12-27T10:15:00Z"},
        {"id": "vi-5", "title": "Lớp nấu ăn chay miễn phí cho người mới", "summary": "Mỗi buổi học ba món từ rau theo mùa.", "content": "Lớp học tổ chức sáng Chủ nhật tại nhà văn hóa phường.\n\nHọc viên chỉ cần mang theo hộp đựng để đem món về.", "source": "Đời sống", "published_at": "2026-12-26T09:00:00Z"},
        {"id": "vi-6", "title": "Tuyến xe đạp công cộng thêm năm trạm mới", "summary": "Các trạm đặt gần trường học và bến xe buýt.", "content": "Người dùng quét mã để mở khóa xe và trả ở bất kỳ trạm nào.\n\nNăm trạm mới dự kiến hoạt động từ đầu tháng tới.", "source": "Giao thông", "image_url": "https://picsum.photos/seed/news-vi-6/800/450", "published_at": "2026-12-25T13:20:00Z"}
    """.trimIndent()

    private val EN = """
        {"id": "en-1", "title": "City library stays open until 10 pm", "summary": "Longer hours during the exam season.", "content": "Starting next week the second floor reading room closes at 10 pm on weekdays.\n\nSixty new seats have power sockets.", "source": "City Desk", "image_url": "https://picsum.photos/seed/news-en-1/800/450", "published_at": "2026-12-28T08:00:00Z"},
        {"id": "en-2", "title": "Student club ships an offline reading app", "summary": "Books stay available without a connection.", "content": "Six students spent three months on the first version.\n\nDownloaded books are stored on the device.", "source": "Tech Corner", "image_url": "https://picsum.photos/seed/news-en-2/800/450", "published_at": "2026-12-28T06:30:00Z"},
        {"id": "en-3", "title": "Flower market opens stall registration", "summary": "A new row is reserved for small growers.", "content": "Organisers set aside one row for family gardens.\n\nRegistration closes in the second week of January.", "source": "City Desk", "image_url": "https://picsum.photos/seed/news-en-3/800/450", "published_at": "2026-12-27T14:00:00Z"},
        {"id": "en-4", "title": "Neighbourhood team wins friendly cup", "summary": "The only goal came in the last minute.", "content": "The final stayed level for almost two halves.\n\nA substitute scored from a corner kick.", "source": "Weekend Sport", "image_url": "https://picsum.photos/seed/news-en-4/800/450", "published_at": "2026-12-27T09:00:00Z"}
    """.trimIndent()
}
