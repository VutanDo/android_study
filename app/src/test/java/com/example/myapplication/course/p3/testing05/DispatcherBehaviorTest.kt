package com.example.myapplication.course.p3.testing05

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.currentTime
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

/** Không test app: đây là các "test khám phá" để thấy tận mắt hành vi của thư viện. */
@OptIn(ExperimentalCoroutinesApi::class)
class DispatcherBehaviorTest {
    // region standard-unconfined
    @Test
    fun standard_queuesNewCoroutine() = runTest {
        val log = mutableListOf<String>()
        launch { log += "con" }
        log += "cha"

        assertEquals(listOf("cha"), log) // coroutine con mới chỉ xếp hàng
        runCurrent()
        assertEquals(listOf("cha", "con"), log)
    }

    @Test
    fun unconfined_startsEagerly_butStopsAtSuspension() = runTest(UnconfinedTestDispatcher()) {
        val log = mutableListOf<String>()
        launch {
            log += "trước delay"
            delay(10)
            log += "sau delay"
        }

        assertEquals(listOf("trước delay"), log) // chạy ngay, nhưng chỉ tới chỗ treo
        advanceUntilIdle()
        assertEquals(listOf("trước delay", "sau delay"), log)
    }
    // endregion

    // region background
    @Test
    fun advanceUntilIdle_doesNotChaseBackgroundWork() = runTest {
        var ticks = 0
        backgroundScope.launch {
            while (true) {
                delay(1_000)
                ticks++
            }
        }

        advanceUntilIdle() // không còn việc "tiền cảnh" nên dừng ngay
        assertEquals(0, ticks)
        assertEquals(0, currentTime)

        advanceTimeBy(3_000) // muốn việc nền chạy thì tự tua đồng hồ
        runCurrent()
        assertEquals(3, ticks)
    } // hết test, backgroundScope bị hủy: vòng lặp vô tận không làm test treo
    // endregion
}
