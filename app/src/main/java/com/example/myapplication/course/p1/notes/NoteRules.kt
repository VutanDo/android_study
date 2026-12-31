package com.example.myapplication.course.p1.notes

// Luật của app, viết bằng Kotlin thuần: không Composable, không Android.
// Nhờ vậy test được bằng JUnit ngay trên máy tính (bài 1.11).

// region filter
/** Lọc theo từ khóa + màu, ghi chú ghim lên đầu. */
fun List<Note>.filterNotes(query: String, color: NoteColor?): List<Note> {
    val keyword = query.trim()
    return filter { note ->
        (color == null || note.color == color) &&
            (note.title.contains(keyword, ignoreCase = true) ||
                note.content.contains(keyword, ignoreCase = true))
    }.sortedByDescending { it.pinned } // sắp xếp ổn định: thứ tự cũ được giữ trong mỗi nhóm
}
// endregion

// region validate
const val MAX_TITLE_LENGTH = 50

enum class NoteError(val message: String) {
    EMPTY("Ghi chú đang trống"),
    TITLE_TOO_LONG("Tiêu đề tối đa $MAX_TITLE_LENGTH ký tự"),
}

/** Trả về null nếu ghi chú hợp lệ, ngược lại là lý do không lưu được. */
fun validateNote(title: String, content: String): NoteError? = when {
    title.isBlank() && content.isBlank() -> NoteError.EMPTY
    title.length > MAX_TITLE_LENGTH -> NoteError.TITLE_TOO_LONG
    else -> null
}
// endregion
