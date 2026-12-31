package com.example.myapplication.course.p1

// region imports
import com.example.myapplication.course.p1.notes.MAX_TITLE_LENGTH
import com.example.myapplication.course.p1.notes.NoteError
import com.example.myapplication.course.p1.notes.validateNote
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
// endregion

class ValidateNoteTest {

    // region first
    @Test
    fun blankTitleAndContent_returnsEmptyError() {
        // Arrange: chuẩn bị dữ liệu
        val title = "   "
        val content = ""

        // Act: gọi đúng một hành động cần kiểm tra
        val error = validateNote(title, content)

        // Assert: so kết quả thật với kết quả mong đợi
        assertEquals(NoteError.EMPTY, error)
    }
    // endregion

    // region boundaries
    @Test
    fun contentOnly_isValid() {
        assertNull(validateNote(title = "", content = "Mua sữa"))
    }

    @Test
    fun titleAtLimit_isValid() {
        val title = "a".repeat(MAX_TITLE_LENGTH)

        assertNull(validateNote(title, content = ""))
    }

    @Test
    fun titleOverLimit_returnsTooLongError() {
        val title = "a".repeat(MAX_TITLE_LENGTH + 1)

        assertEquals(NoteError.TITLE_TOO_LONG, validateNote(title, content = ""))
    }
    // endregion
}
