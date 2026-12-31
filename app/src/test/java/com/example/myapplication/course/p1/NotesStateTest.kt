package com.example.myapplication.course.p1

import com.example.myapplication.course.p1.notes.NEW_NOTE_ID
import com.example.myapplication.course.p1.notes.Note
import com.example.myapplication.course.p1.notes.NotesState
import org.junit.Assert.assertEquals
import org.junit.Test

// region state-tests
class NotesStateTest {

    private val first = Note(1, "Một", "")
    private val second = Note(2, "Hai", "")

    @Test
    fun save_newNote_addsItOnTopWithNextId() {
        val state = NotesState(listOf(first, second))

        state.save(Note(NEW_NOTE_ID, "Ba", ""))

        assertEquals(listOf(3, 1, 2), state.notes.map { it.id })
    }

    @Test
    fun save_blankNewNote_isIgnored() {
        val state = NotesState(listOf(first))

        state.save(Note(NEW_NOTE_ID, "  ", ""))

        assertEquals(listOf(first), state.notes)
    }

    @Test
    fun restore_putsNoteBackAtOldPosition() {
        val state = NotesState(listOf(first, second))
        val deleted = state.delete(1)

        state.restore(deleted!!)

        assertEquals(listOf(first, second), state.notes)
    }

    @Test
    fun deletedId_isNeverReused() {
        val state = NotesState(listOf(first, second))
        val deleted = state.delete(2)!!

        state.save(Note(NEW_NOTE_ID, "Mới", ""))
        state.restore(deleted)

        // Hai ghi chú trùng id sẽ làm LazyColumn crash
        assertEquals(state.notes.size, state.notes.map { it.id }.toSet().size)
    }
}
// endregion
