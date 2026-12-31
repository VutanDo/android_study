package com.example.myapplication.course.p3.interop06

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class InteropLogicTest {
    @Test
    fun findMatches_ignoresCase_andReturnsEveryOccurrence() {
        assertEquals(listOf(0..3, 8..11), findMatches("View và view", "view"))
    }

    @Test
    fun findMatches_blankQuery_isEmpty() {
        assertTrue(findMatches(ARTICLE, "  ").isEmpty())
    }

    @Test
    fun findMatches_doesNotOverlap() {
        assertEquals(listOf(0..1), findMatches("aaa", "aa"))
    }

    // region html-test
    @Test
    fun articleHtml_escapesContent() {
        val html = articleHtml(Article("A & B", "<script>alert(1)</script>"))

        assertFalse("<script>" in html)
        assertTrue("A &amp; B" in html)
        assertTrue("&lt;script&gt;" in html)
    }
    // endregion

    // region state-test
    @Test
    fun lifecycleLog_keepsOnlyNewestEntries() {
        val log = LifecycleLogViewModel()

        repeat(LifecycleLogViewModel.MAX_ENTRIES + 5) { log.add("A", "call$it") }

        assertEquals(LifecycleLogViewModel.MAX_ENTRIES, log.entries.value.size)
        assertEquals("A · call5", log.entries.value.first())
    }

    @Test
    fun unfollow_neverGoesBelowZero() {
        val viewModel = FollowViewModel()

        repeat(200) { viewModel.unfollow() }

        assertEquals(0, viewModel.followers.value)
    }
    // endregion
}
