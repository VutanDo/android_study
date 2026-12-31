package com.example.myapplication.course.p1

import com.example.myapplication.course.p1.notes.Note
import com.example.myapplication.course.p1.notes.NoteColor
import com.example.myapplication.course.p1.notes.filterNotes
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

// region filter-tests
class FilterNotesTest {

    // Dữ liệu riêng của test, nhỏ vừa đủ. Không dùng sampleNotes:
    // đổi dữ liệu mẫu của app không được làm test đỏ.
    private val market = Note(1, "Đi chợ", "Trứng, sữa", NoteColor.GREEN)
    private val study = Note(2, "Học Android", "Ôn state", NoteColor.YELLOW)
    private val call = Note(3, "Gọi mẹ", "Hỏi lịch về quê", NoteColor.GREEN, pinned = true)
    private val notes = listOf(market, study, call)

    @Test
    fun emptyQuery_keepsAll_pinnedFirst() {
        val result = notes.filterNotes(query = "", color = null)

        assertEquals(listOf(call, market, study), result)
    }

    @Test
    fun query_matchesContent_ignoringCase() {
        val result = notes.filterNotes(query = "  SỮA ", color = null)

        assertEquals(listOf(market), result)
    }

    @Test
    fun queryAndColor_mustBothMatch() {
        val result = notes.filterNotes(query = "học", color = NoteColor.GREEN)

        assertTrue(result.isEmpty())
    }
}
// endregion
