package com.example.myapplication.course.p2.flow

import app.cash.turbine.test
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class FlowExamplesTest {
    // region turbine-basic
    @Test
    fun `StateFlow phat gia tri hien tai truoc`() = runTest {
        val count = MutableStateFlow(0)
        count.test {
            assertEquals(0, awaitItem()) // có ngay, không cần ai đổi
            count.value = 1
            assertEquals(1, awaitItem())
            count.value = 1 // bằng giá trị cũ
            expectNoEvents()
        }
    }
    // endregion

    /** In output thật để dán vào bài. */
    @Test
    fun `in output cua moi vi du`() = runBlocking {
        show("cold") { coldDemo(it) }
        show("operators") { operatorsDemo(it) }
        show("combine") { combineDemo(it) }
        show("debounce") { debounceDemo(it) }
        show("flatMapLatest") { flatMapLatestDemo(it) }
        show("collectLatest") { collectLatestDemo(it) }
        show("stateVsShared") { stateVsShared(it) }
    }

    private suspend fun show(name: String, block: suspend ((String) -> Unit) -> Unit) {
        println("--- $name")
        block { println(it) }
    }
}
