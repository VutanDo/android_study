package com.example.myapplication.course.p4

import com.example.myapplication.course.p4.memory.FrameGapTracker
import com.example.myapplication.course.p4.memory.LeakWatcher
import com.example.myapplication.course.p4.memory.countPrimes
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class Lesson0404Test {
    @Test
    fun `dem so nguyen to`() {
        assertEquals(0, countPrimes(2))
        assertEquals(4, countPrimes(10))
        assertEquals(168, countPrimes(1_000))
    }

    @Test
    fun `khoang trong lon nhat giua hai frame`() {
        val tracker = FrameGapTracker()
        assertFalse(tracker.onFrame(1_000_000_000))
        assertTrue(tracker.onFrame(1_016_000_000))
        assertTrue(tracker.onFrame(1_316_000_000))
        assertFalse(tracker.onFrame(1_332_000_000))
        assertEquals(300, tracker.worstGapMs)
    }

    @Test
    fun `xoa ky luc van do duoc khoang trong ke tiep`() {
        val tracker = FrameGapTracker()
        tracker.onFrame(1_000_000_000)
        tracker.resetWorst()
        tracker.onFrame(1_500_000_000)
        assertEquals(500, tracker.worstGapMs)
    }

    // region test-watcher
    @Test
    fun `object con bi giu thi watcher thay`() {
        val watcher = LeakWatcher<StringBuilder>()
        val held = StringBuilder("destroyed")
        watcher.watch(held)
        watcher.watch(held) // theo dõi hai lần vẫn chỉ tính một

        System.gc()

        assertEquals(1, watcher.retained { it.startsWith("destroyed") }.size)
        assertEquals(0, watcher.retained { it.startsWith("alive") }.size)
    }
    // endregion
}
