package com.example.myapplication.course.p1

import com.example.myapplication.course.p1.notes.v1.NEW_NOTE_ID
import com.example.myapplication.course.p1.notes.v1.Note
import com.example.myapplication.course.p1.notes.v1.NotesState
import org.junit.Assert.assertEquals
import org.junit.Test

// region v1-tests
class NotesV1StateTest {

    @Test
    fun save_existingId_replacesThatNoteOnly() {
        val state = NotesState(listOf(Note(1, "A", "a"), Note(2, "B", "b")))

        state.save(2, "B mới", "b")

        assertEquals(listOf(Note(1, "A", "a"), Note(2, "B mới", "b")), state.notes)
    }

    @Test
    fun save_newNote_goesToTop() {
        val state = NotesState(listOf(Note(1, "A", "a")))

        state.save(NEW_NOTE_ID, "Mới", "")

        assertEquals(Note(2, "Mới", ""), state.notes.first())
    }
}
// endregion
