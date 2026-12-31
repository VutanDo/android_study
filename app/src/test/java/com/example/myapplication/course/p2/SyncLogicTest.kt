package com.example.myapplication.course.p2

import androidx.work.OverwritingInputMerger
import androidx.work.WorkInfo
import androidx.work.workDataOf
import com.example.myapplication.course.p2.work.fakeSync
import com.example.myapplication.course.p2.work.mergeSummary
import com.example.myapplication.course.p2.work.shouldFailThisAttempt
import com.example.myapplication.course.p2.work.statusText
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.currentTime
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SyncLogicTest {

    // region sync_tests
    @Test
    fun fakeSync_reportsEveryItem_inFiveVirtualSeconds() = runTest {
        val progress = mutableListOf<Int>()

        fakeSync(total = 5) { progress += it }

        assertEquals(listOf(1, 2, 3, 4, 5), progress)
        assertEquals(5_000L, currentTime) // thời gian ảo: test chạy xong gần như ngay
    }

    @Test
    fun fakeSync_cancelled_stopsReporting() = runTest {
        val progress = mutableListOf<Int>()
        val job = launch { fakeSync(total = 5) { progress += it } }

        advanceTimeBy(2_000)
        runCurrent()
        job.cancel()

        assertEquals(listOf(1, 2), progress)
    }

    @Test
    fun failFirst_onlyFailsAttemptZero() {
        assertTrue(shouldFailThisAttempt(failFirst = true, runAttemptCount = 0))
        assertFalse(shouldFailThisAttempt(failFirst = true, runAttemptCount = 1))
        assertFalse(shouldFailThisAttempt(failFirst = false, runAttemptCount = 0))
    }
    // endregion

    @Test
    fun statusText_tellsRetryApartFromFirstWait() {
        assertEquals("Đang chờ tới lượt", statusText(WorkInfo.State.ENQUEUED, 0))
        assertEquals("Chờ thử lại (đã thử 1 lần)", statusText(WorkInfo.State.ENQUEUED, 1))
    }

    // region merge_tests
    @Test
    fun merger_keepsBothKeys_whenNamesDiffer() {
        val merged = OverwritingInputMerger().merge(
            listOf(workDataOf("articles" to 12), workDataOf("categories" to 3)),
        )

        assertEquals("12 bài viết trong 3 chuyên mục", mergeSummary(merged.keyValueMap))
    }

    @Test
    fun merger_losesOneValue_whenNamesCollide() {
        val merged = OverwritingInputMerger().merge(
            listOf(workDataOf("count" to 12), workDataOf("count" to 3)),
        )

        assertEquals(1, merged.keyValueMap.size)
        assertEquals(3, merged.getInt("count", 0))
    }
    // endregion
}
