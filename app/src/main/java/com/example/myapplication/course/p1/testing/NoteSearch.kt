package com.example.myapplication.course.p1.testing

import com.example.myapplication.course.p1.notes.Note
import com.example.myapplication.course.p1.notes.NoteColor
import com.example.myapplication.course.p1.notes.filterNotes
import java.text.Normalizer

// region fold
/** "Đi Chợ" -> "di cho": tách dấu thành ký tự riêng rồi bỏ đi. */
fun String.foldAccents(): String =
    Normalizer.normalize(this, Normalizer.Form.NFD)
        .replace(Regex("\\p{Mn}+"), "")
        .lowercase()
        .replace('đ', 'd') // đ là một chữ cái riêng, NFD không tách được
// endregion

// region search

fun List<Note>.searchNotes(query: String, color: NoteColor? = null): List<Note> {
    val keyword = query.trim().foldAccents()
    return filterNotes("", color).filter { note ->
        keyword in note.title.foldAccents() || keyword in note.content.foldAccents()
    }
}
// endregion
