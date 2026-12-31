package com.example.myapplication.course.p1

import com.example.myapplication.course.p1.notes.Note
import com.example.myapplication.course.p1.testing.searchNotes
import org.junit.Assert.assertEquals
import org.junit.Test

// region search-tests
class NoteSearchTest {

    private val market = Note(1, "Đi chợ cuối tuần", "Trứng, sữa")
    private val study = Note(2, "Học Android", "Ôn state")
    private val notes = listOf(market, study)

    @Test
    fun queryWithoutAccents_findsAccentedText() {
        assertEquals(listOf(study), notes.searchNotes("hoc"))
    }

    @Test
    fun plainD_findsVietnameseD() {
        assertEquals(listOf(market), notes.searchNotes("di cho"))
    }

    @Test
    fun accentedQuery_stillWorks() {
        assertEquals(listOf(study), notes.searchNotes("Học"))
    }
}
// endregion
