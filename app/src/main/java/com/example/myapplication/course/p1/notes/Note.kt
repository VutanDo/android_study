package com.example.myapplication.course.p1.notes

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance

// region model
/** Nhãn màu. Mỗi màu có bản cho nền sáng và bản cho nền tối. */
enum class NoteColor(val label: String, private val light: Color, private val dark: Color) {
    DEFAULT("Mặc định", Color.Unspecified, Color.Unspecified),
    RED("Đỏ", Color(0xFFFFDAD6), Color(0xFF6B2C2A)),
    YELLOW("Vàng", Color(0xFFFFEFB0), Color(0xFF5A4A0F)),
    GREEN("Xanh lá", Color(0xFFCDEFD6), Color(0xFF1F4D33)),
    BLUE("Xanh dương", Color(0xFFD3E4FF), Color(0xFF1F3F66));

    /** Màu nền thẻ theo theme ĐANG ÁP DỤNG (không chỉ theo cài đặt máy). */
    @Composable
    fun container(): Color {
        if (this == DEFAULT) return MaterialTheme.colorScheme.surfaceContainerHighest
        val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
        return if (isDark) dark else light
    }
}

data class Note(
    val id: Int,
    val title: String,
    val content: String,
    val color: NoteColor = NoteColor.DEFAULT,
    val pinned: Boolean = false,
)
// endregion

// region samples

val sampleNotes = listOf(
    Note(1, "Đi chợ cuối tuần", "Trứng, sữa tươi, rau cải, cà chua, 1 kg gạo.", NoteColor.GREEN),
    Note(2, "Ý tưởng đồ án", "App ghi chi tiêu: thêm khoản chi, xem biểu đồ theo tháng.", NoteColor.BLUE),
    Note(3, "Học Android", "Ôn lại state hoisting. Làm bài tập Navigation trước thứ Sáu.", NoteColor.YELLOW, pinned = true),
    Note(4, "Gọi cho mẹ", "Tối Chủ nhật, hỏi lịch về quê dịp Tết.", NoteColor.RED),
    Note(5, "Sách muốn đọc", "Nhà giả kim; Đắc nhân tâm; Clean Code."),
)
// endregion
