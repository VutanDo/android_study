package com.example.myapplication.course.p1.notes

import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable

// region state
const val NEW_NOTE_ID = -1

/** Thông tin cần giữ lại để hoàn tác việc xóa. */
data class DeletedNote(val index: Int, val note: Note)

class NotesState(
    initialNotes: List<Note>,
    // id chỉ tăng, không tái sử dụng -> "Hoàn tác" không bao giờ tạo 2 ghi chú trùng id
    private var nextId: Int = (initialNotes.maxOfOrNull { it.id } ?: 0) + 1,
) {
    private val _notes = mutableStateListOf<Note>().apply { addAll(initialNotes) }
    val notes: List<Note> get() = _notes

    fun find(id: Int): Note? = _notes.find { it.id == id }

    /** draft.id == NEW_NOTE_ID: thêm mới; ngược lại: cập nhật. */
    fun save(draft: Note) {
        val index = _notes.indexOfFirst { it.id == draft.id }
        if (index >= 0) {
            _notes[index] = draft
        } else if (draft.title.isNotBlank() || draft.content.isNotBlank()) {
            _notes.add(0, draft.copy(id = nextId++))
        }
    }

    fun delete(id: Int): DeletedNote? {
        val index = _notes.indexOfFirst { it.id == id }
        if (index < 0) return null
        return DeletedNote(index, _notes.removeAt(index))
    }

    fun restore(deleted: DeletedNote) {
        // coerceAtMost: danh sách có thể đã ngắn đi từ lúc xóa
        _notes.add(deleted.index.coerceAtMost(_notes.size), deleted.note)
    }

    // endregion

    // region saver
    companion object {
        val Saver: Saver<NotesState, Any> = listSaver(
            save = { state ->
                listOf<Any>(state.nextId) + state.notes.flatMap {
                    listOf<Any>(it.id, it.title, it.content, it.color.name, it.pinned)
                }
            },
            restore = { list ->
                NotesState(
                    initialNotes = list.drop(1).chunked(5).map { f ->
                        Note(
                            id = f[0] as Int,
                            title = f[1] as String,
                            content = f[2] as String,
                            color = NoteColor.valueOf(f[3] as String),
                            pinned = f[4] as Boolean,
                        )
                    },
                    nextId = list[0] as Int,
                )
            },
        )
    }
}

// endregion

// region remember
@Composable
fun rememberNotesState(initialNotes: List<Note>): NotesState =
    rememberSaveable(saver = NotesState.Saver) { NotesState(initialNotes) }
// endregion
