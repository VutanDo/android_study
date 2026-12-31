package com.example.myapplication.course.p4

import com.example.myapplication.course.p4.adaptive.WidthClass
import com.example.myapplication.course.p4.adaptive.contrastRatio
import com.example.myapplication.course.p4.adaptive.paneCountFor
import com.example.myapplication.course.p4.adaptive.ratingDescription
import com.example.myapplication.course.p4.adaptive.widthClassOf
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AdaptiveRulesTest {
    // region width-test
    @Test
    fun `nguong 600 va 840 thuoc ve muc lon hon`() {
        assertEquals(WidthClass.Compact, widthClassOf(599.9f))
        assertEquals(WidthClass.Medium, widthClassOf(600f))
        assertEquals(WidthClass.Medium, widthClassOf(839.9f))
        assertEquals(WidthClass.Expanded, widthClassOf(840f))
    }

    @Test
    fun `chi Expanded moi chia hai khung`() {
        assertEquals(listOf(1, 1, 2), WidthClass.entries.map(::paneCountFor))
    }
    // endregion

    // region contrast-test
    @Test
    fun `den tren trang la 21 va thu tu mau khong quan trong`() {
        assertEquals(21.0, contrastRatio(0x000000L, 0xFFFFFFL), 0.001)
        assertEquals(21.0, contrastRatio(0xFFFFFFL, 0x000000L), 0.001)
    }

    @Test
    fun `xam trong demo truoc truot chuan, xam demo sau dat chuan`() {
        assertTrue(contrastRatio(0xA8A8A8L, 0xFFFFFFL) < 4.5)
        assertTrue(contrastRatio(0x595959L, 0xFFFFFFL) >= 4.5)
    }
    // endregion

    @Test
    fun `cham sao doc thanh mot cau`() {
        assertEquals("Đánh giá 4 trên 5 sao", ratingDescription(4))
    }
}
