package com.example.myapplication.course.p1

import com.example.myapplication.course.p1.exercises.Item
import com.example.myapplication.course.p1.exercises.isEmailLike
import com.example.myapplication.course.p1.exercises.mostExpensiveByCategory
import com.example.myapplication.course.p1.exercises.retry
import com.example.myapplication.course.p1.exercises.topNames
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

// region test-0102
class Exercises0102Test {

    private val items = listOf(
        Item("Cà phê", "Đồ uống", 25),
        Item("Trà đào", "Đồ uống", 35),
        Item("Bánh mì", "Đồ ăn", 20),
        Item("Phở", "Đồ ăn", 45),
    )

    @Test
    fun isEmailLike_needsAtThenDot() {
        assertTrue("an@mail.com".isEmailLike())
        assertFalse("an.mail@com".isEmailLike())
        assertFalse("@mail.com".isEmailLike())
        assertFalse("an@mail.".isEmailLike())
    }

    @Test
    fun topNames_doesNotChangeTheSource() {
        assertEquals(listOf("Phở", "Trà đào"), topNames(items, 2))
        assertEquals("Cà phê", items.first().name)
    }

    @Test
    fun mostExpensive_onePerCategory() {
        assertEquals(
            mapOf("Đồ uống" to "Trà đào", "Đồ ăn" to "Phở"),
            mostExpensiveByCategory(items),
        )
    }

    @Test
    fun retry_returnsFirstSuccess() {
        var calls = 0
        val result = retry(3) { attempt ->
            calls++
            if (attempt < 2) error("lỗi lần $attempt") else "OK lần $attempt"
        }
        assertEquals("OK lần 2", result)
        assertEquals(2, calls)
    }

    @Test
    fun retry_throwsLastErrorWhenOutOfAttempts() {
        val error = assertThrows(IllegalStateException::class.java) {
            retry<Unit>(3) { attempt -> error("lỗi lần $attempt") }
        }
        assertEquals("lỗi lần 3", error.message)
    }
}
// endregion
