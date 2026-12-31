package com.example.myapplication.course.p1.notes.v1

// region note
/** Một ghi chú. data class cho sẵn equals() và copy(). */
data class Note(
    val id: Int,
    val title: String,
    val content: String,
)
// endregion

// region samples

/** Dữ liệu mẫu để mở app lên là có cái để nhìn. */
val sampleNotes = listOf(
    Note(1, "Đi chợ cuối tuần", "Trứng, sữa tươi, rau cải, cà chua, 1 kg gạo."),
    Note(2, "Ý tưởng đồ án", "App ghi chi tiêu: thêm khoản chi, xem biểu đồ theo tháng."),
    Note(3, "Học Android", "Ôn lại state hoisting. Làm bài tập Navigation trước thứ Sáu."),
    Note(4, "Gọi cho mẹ", "Tối Chủ nhật, hỏi lịch về quê dịp Tết."),
)
// endregion
