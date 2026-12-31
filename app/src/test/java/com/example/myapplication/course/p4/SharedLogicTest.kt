package com.example.myapplication.course.p4

import com.example.myapplication.course.p4.shared.AmountResult
import com.example.myapplication.course.p4.shared.MAX_AMOUNT
import com.example.myapplication.course.p4.shared.PlatformInfo
import com.example.myapplication.course.p4.shared.formatVnd
import com.example.myapplication.course.p4.shared.greeting
import com.example.myapplication.course.p4.shared.parseAmount
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class SharedLogicTest {
    // region logic-test
    @Test
    fun `nhom ba chu so bang dau cham`() {
        assertEquals("0 đ", formatVnd(0))
        assertEquals("999 đ", formatVnd(999))
        assertEquals("1.000 đ", formatVnd(1_000))
        assertEquals("-1.234.567 đ", formatVnd(-1_234_567))
        assertEquals("-9.223.372.036.854.775.808 đ", formatVnd(Long.MIN_VALUE))
    }

    @Test
    fun `hieu cac cach go thuong gap`() {
        assertEquals(AmountResult.Valid(45_000), parseAmount("45k"))
        assertEquals(AmountResult.Valid(1_200_000), parseAmount(" 1.200.000 "))
        assertEquals(AmountResult.Valid(MAX_AMOUNT), parseAmount("$MAX_AMOUNT"))
    }

    @Test
    fun `tu choi rong, chu, so 0 va so qua lon`() {
        listOf("", "k", "12a", "-5", "0", "${MAX_AMOUNT + 1}", "99999999999999999999").forEach {
            assertTrue("'$it' phải bị từ chối", parseAmount(it) is AmountResult.Invalid)
        }
    }

    @Test
    fun `nen tang duoc thay bang ban gia`() {
        val fake = object : PlatformInfo {
            override val name = "JVM test"
        }
        assertEquals("Logic chung đang chạy trên JVM test", greeting(fake))
    }
    // endregion

    // region purity-test
    /** Gác cổng: package "shared" không được dính Android hay Java. Gradle chạy test ở thư mục module. */
    @Test
    fun `code chia se khong import android hay java`() {
        val dir = File("src/main/java/com/example/myapplication/course/p4/shared")
        val files = dir.walk().filter { it.extension == "kt" }.toList()
        assertTrue("Không tìm thấy file nào trong ${dir.absolutePath}", files.isNotEmpty())

        val banned = Regex("""^import\s+(android|androidx|java|javax)\.""")
        val violations = files.flatMap { file ->
            file.readLines().filter { banned.containsMatchIn(it) }.map { "${file.name}: $it" }
        }
        assertEquals(emptyList<String>(), violations)
    }
    // endregion
}
