package com.example.myapplication.course.p4

import com.example.myapplication.course.p4.coroutines.FakeSdk
import com.example.myapplication.course.p4.coroutines.Gate
import com.example.myapplication.course.p4.coroutines.Strategy
import com.example.myapplication.course.p4.coroutines.SummaryMachine
import com.example.myapplication.course.p4.coroutines.await
import com.example.myapplication.course.p4.coroutines.backpressure
import com.example.myapplication.course.p4.coroutines.contextAsMap
import com.example.myapplication.course.p4.coroutines.flowThreads
import com.example.myapplication.course.p4.coroutines.jobTreeExperiment
import com.example.myapplication.course.p4.coroutines.peakConcurrency
import com.example.myapplication.course.p4.coroutines.sharedThreads
import com.example.myapplication.course.p4.coroutines.threadLocalExperiment
import java.io.IOException
import kotlin.coroutines.Continuation
import kotlin.coroutines.EmptyCoroutineContext
import kotlin.coroutines.resume
import kotlin.coroutines.suspendCoroutine
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.buffer
import kotlinx.coroutines.flow.conflate
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.test.currentTime
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.withContext
import kotlinx.coroutines.yield
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class CoroutinesInternalsTest {
    private fun show(title: String, lines: List<String>): List<String> {
        println("--- $title")
        lines.forEach(::println)
        return lines
    }

    // region machine-test
    @Test
    fun `state machine viet tay chay qua ba label`() {
        val user = Gate()
        val orders = Gate()
        val log = mutableListOf<String>()
        val machine = SummaryMachine(
            user, orders,
            Continuation(EmptyCoroutineContext) { log += "completion nhận: ${it.getOrNull()}" },
        ) { log += it }

        log += "trả về ${machine.invokeSuspend()}"
        user.open("user7")
        orders.open(5)

        show("machine", log)
        assertEquals("completion nhận: user7: 5 đơn", log.last())
    }
    // endregion

    // region bridge-test
    @Test
    fun `huy coroutine thi request cung bi huy`() = runBlocking {
        val log = mutableListOf<String>()
        val sdk = FakeSdk(delayMillis = 5_000) { log += it }
        val job = launch { sdk.await(1) }
        delay(50)
        job.cancelAndJoin()
        assertEquals(listOf("sdk: request #1 đã hủy"), show("cancel", log))
    }

    @Test
    fun `thanh cong va that bai`() = runBlocking {
        val sdk = FakeSdk(delayMillis = 10) {}
        assertEquals("sản phẩm #3", sdk.await(3))
        assertThrows(IOException::class.java) { runBlocking { sdk.await(-1) } }
        Unit
    }
    // endregion

    // region rules-test
    @Test
    fun `suspendCoroutine thuong khong huy duoc`() = runBlocking {
        val log = mutableListOf<String>()
        var saved: Continuation<String>? = null
        val job = launch {
            try {
                log += "nhận: " + suspendCoroutine { saved = it }
                delay(1) // điểm hủy đầu tiên sau khi được resume
                log += "không tới đây"
            } finally {
                log += "finally"
            }
        }
        yield()
        job.cancel()
        yield()
        log += "sau cancel: isCompleted=${job.isCompleted}"
        saved!!.resume("kết quả muộn")
        job.join()
        show("không hủy được", log)
        assertEquals("sau cancel: isCompleted=false", log.first())
    }

    @Test
    fun `resume hai lan la loi`() = runBlocking {
        var message: String? = null
        val value = suspendCancellableCoroutine { continuation ->
            continuation.resume("lần 1")
            message = runCatching { continuation.resume("lần 2") }.exceptionOrNull()?.message
        }
        show("resume 2 lần", listOf(value, message.orEmpty()))
        assertTrue(message!!.startsWith("Already resumed"))
    }

    @Test
    fun `handler o coroutine con bi bo qua`() = runBlocking {
        val log = mutableListOf<String>()
        val root = CoroutineExceptionHandler { _, e -> log += "handler gốc: ${e.message}" }
        val inner = CoroutineExceptionHandler { _, e -> log += "handler con: ${e.message}" }
        CoroutineScope(Job() + root).launch {
            launch(inner) { throw IOException("hỏng") }
        }.join()
        assertEquals(listOf("handler gốc: hỏng"), show("handler", log))
    }
    // endregion

    // region pool-test
    @Test
    fun `gioi han cua cac dispatcher`() = runBlocking {
        val cores = Runtime.getRuntime().availableProcessors()
        val default = peakConcurrency(Dispatchers.Default)
        val io = peakConcurrency(Dispatchers.IO)
        val io4 = peakConcurrency(Dispatchers.IO.limitedParallelism(4))
        val io100 = peakConcurrency(Dispatchers.IO.limitedParallelism(100))
        val shared = sharedThreads()
        show(
            "pool", listOf(
                "số nhân: $cores", "Default: $default", "IO: $io",
                "IO.limitedParallelism(4): $io4", "IO.limitedParallelism(100): $io100",
                "thread dùng chung giữa IO và Default: $shared",
            )
        )
        assertTrue(default <= cores)
        assertTrue(io <= maxOf(64, cores))
        assertTrue(io4 <= 4)
        assertTrue(io100 > 64)
        assertTrue(shared > 0)
    }
    // endregion

    @Test fun context() = runBlocking { show("context", contextAsMap()); Unit }

    @Test fun threadLocal() = runBlocking {
        val log = show("threadLocal", threadLocalExperiment())
        assertEquals("sau delay: req-1", log.last())
    }

    @Test fun jobTree() = runTest { show("jobTree", jobTreeExperiment()); Unit }

    @Test fun flowOnThreads() = runBlocking {
        show("flow thường", flowThreads(null))
        show("flowOn(Default)", flowThreads(Dispatchers.Default))
        Unit
    }

    // region invariant-test
    @Test
    fun `emit tu context khac bi SafeCollector chan`() = runBlocking {
        val wrong = flow { withContext(Dispatchers.Default) { emit(1) } }
        val error = assertThrows(IllegalStateException::class.java) {
            runBlocking { wrong.collect {} }
        }
        println("--- invariant")
        println(error.message)
    }
    // endregion

    // region fusion-test
    @Test
    fun `cac toan tu dem duoc gop lam mot`() {
        val source = flow { emit(1) }
        show(
            "fusion", listOf(
                source.flowOn(Dispatchers.IO).buffer(10).toString(),
                source.buffer(10).buffer(20).toString(),
                source.flowOn(Dispatchers.IO).flowOn(Dispatchers.Default).toString(),
                source.buffer(Channel.UNLIMITED).conflate().toString(),
            ).map { it.substringAfter(" -> ") }
        )
    }
    // endregion

    @Test
    fun backpressureTimings() = runTest {
        val results = Strategy.entries.map { backpressure(it) { currentTime } }
        show("backpressure", results)
        assertEquals("NONE: xử lý [1, 2, 3, 4, 5], 2000 ms", results[0])
        assertEquals("BUFFER: xử lý [1, 2, 3, 4, 5], 1600 ms", results[1])
        assertEquals("CONFLATE: xử lý [1, 3, 5], 1000 ms", results[2])
        assertEquals("LATEST: xử lý [5], 800 ms", results[3])
    }
}
