package com.example.myapplication.course.p2.coroutines

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.currentTime
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ScenariosTest {
    // region virtual-time
    @Test
    fun `tuan tu mat 2 giay, song song mat 1 giay`() = runTest {
        val start = currentTime
        assertEquals("An có 3 đơn", loadSequential())
        assertEquals(2_000, currentTime - start)

        val middle = currentTime
        assertEquals("An có 3 đơn", loadParallel())
        assertEquals(1_000, currentTime - middle)
    }
    // endregion

    @Test
    fun `thu tu in cua launch`() = runTest {
        val lines = mutableListOf<String>()
        launchOrder(lines::add)
        assertEquals(listOf("1", "2", "3", "4", "5"), lines.map { it.substringBefore('.') })
    }

    @Test
    fun `SupervisorJob khong huy anh em`() = runTest {
        val lines = record { withSupervisorJob(it) }
        assertEquals(listOf("A xong", "handler nhận: B hỏng", "C xong", "scope còn sống: true"), lines)
    }

    @Test
    fun `Job thuong huy ca anh em`() = runTest {
        val lines = record { withPlainJob(it) }
        assertEquals(listOf("A xong", "handler nhận: B hỏng", "C bị hủy", "scope còn sống: false"), lines)
    }

    /** In ra output thật (chạy bằng runBlocking, thời gian thật) để dán vào bài. */
    @Test
    fun `in output cua moi kich ban`() = runBlocking {
        show("launchOrder") { launchOrder(it) }
        show("whichThread") { whichThread(it) }
        show("cancelStubborn") { cancelStubborn(it) }
        show("cancelCooperative") { cancelCooperative(it) }
        show("swallow") { swallowCancellation(it) }
        show("rethrow") { rethrowCancellation(it) }
        show("job") { withPlainJob(it) }
        show("supervisor") { withSupervisorJob(it) }
        show("asyncCoroutineScope") { asyncInCoroutineScope(it) }
        show("asyncSupervisorScope") { asyncInSupervisorScope(it) }
    }

    private suspend fun record(block: suspend ((String) -> Unit) -> Unit): List<String> {
        val lines = mutableListOf<String>()
        block { synchronized(lines) { lines.add(it) } }
        return lines
    }

    private suspend fun show(name: String, block: suspend ((String) -> Unit) -> Unit) {
        println("--- $name")
        record(block).forEach(::println)
    }
}
