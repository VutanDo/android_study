package com.example.myapplication.course.p1.notes.v1

import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable

// region state
const val NEW_NOTE_ID = -1

/** State holder: nơi DUY NHẤT được phép sửa danh sách ghi chú. */
class NotesState(initialNotes: List<Note>) {
    // Danh sách "quan sát được": thêm/sửa là UI tự vẽ lại
    private val _notes = mutableStateListOf<Note>().apply { addAll(initialNotes) }
    val notes: List<Note> get() = _notes

    fun find(id: Int): Note? = _notes.find { it.id == id }

    fun save(id: Int, title: String, content: String) {
        val index = _notes.indexOfFirst { it.id == id }
        if (index >= 0) {
            _notes[index] = _notes[index].copy(title = title, content = content)
        } else if (title.isNotBlank() || content.isNotBlank()) {
            val newId = (_notes.maxOfOrNull { it.id } ?: 0) + 1
            _notes.add(0, Note(newId, title, content)) // ghi chú mới lên đầu
        }
    }

    // endregion

    // region saver
    companion object {
        // Bundle không biết class Note -> "trải phẳng" thành id, title, content, id, ...
        val Saver: Saver<NotesState, Any> = listSaver(
            save = { state -> state.notes.flatMap { listOf<Any>(it.id, it.title, it.content) } },
            restore = { list ->
                NotesState(
                    list.chunked(3).map { (id, title, content) ->
                        Note(id as Int, title as String, content as String)
                    },
                )
            },
        )
    }
}
// endregion

// region remember

/** Giữ NotesState qua recomposition, xoay màn hình và process death. */
@Composable
fun rememberNotesState(initialNotes: List<Note>): NotesState =
    rememberSaveable(saver = NotesState.Saver) { NotesState(initialNotes) }
// endregion
