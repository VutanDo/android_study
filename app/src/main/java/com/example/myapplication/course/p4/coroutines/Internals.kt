package com.example.myapplication.course.p4.coroutines

import kotlin.coroutines.ContinuationInterceptor
import kotlin.coroutines.coroutineContext
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicInteger
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineName
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.asContextElement
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.buffer
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.conflate
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.job
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private fun threadName() = Thread.currentThread().name.substringBefore(" @")

// region parallelism
/** Chạy [tasks] việc chặn 50 ms trên [dispatcher], trả về số việc chạy cùng lúc nhiều nhất. */
suspend fun peakConcurrency(dispatcher: CoroutineDispatcher, tasks: Int = 200): Int {
    val running = AtomicInteger()
    val peak = AtomicInteger()
    coroutineScope {
        repeat(tasks) {
            launch(dispatcher) {
                peak.accumulateAndGet(running.incrementAndGet(), ::maxOf)
                Thread.sleep(50) // cố ý chặn thread
                running.decrementAndGet()
            }
        }
    }
    return peak.get()
}

/** IO và Default dùng chung kho thread: đếm thread xuất hiện ở cả hai. */
suspend fun sharedThreads(): Int {
    suspend fun namesOn(dispatcher: CoroutineDispatcher): Set<String> {
        val names = ConcurrentHashMap.newKeySet<String>()
        coroutineScope {
            repeat(64) {
                launch(dispatcher) {
                    names += threadName()
                    Thread.sleep(5)
                }
            }
        }
        return names
    }
    return (namesOn(Dispatchers.IO) intersect namesOn(Dispatchers.Default)).size
}
// endregion

// region context
/** CoroutineContext là một tập phần tử, tra bằng khóa; `+` ghi đè phần tử cùng khóa. */
suspend fun contextAsMap(): List<String> {
    val context = Job() + Dispatchers.Default + CoroutineName("tải")
    val renamed = context + CoroutineName("lưu")
    return listOf(
        "name: ${context[CoroutineName]?.name}",
        "sau khi +: ${renamed[CoroutineName]?.name}",
        "dispatcher: ${renamed[ContinuationInterceptor]}",
        "minusKey(Job) còn Job? ${renamed.minusKey(Job)[Job] != null}",
        "trong coroutine hiện tại có Job? ${coroutineContext[Job] != null}",
    )
}

val requestId = ThreadLocal<String?>()

/** ThreadLocal gắn với thread, coroutine thì đổi thread; asContextElement chép nó theo. */
suspend fun threadLocalExperiment(): List<String> {
    val log = mutableListOf<String>()
    requestId.set("req-1")
    withContext(Dispatchers.Default) { log += "không có element: ${requestId.get()}" }
    withContext(Dispatchers.Default + requestId.asContextElement("req-1")) {
        log += "có element: ${requestId.get()}"
        delay(10) // có thể resume trên thread khác
        log += "sau delay: ${requestId.get()}"
    }
    requestId.remove()
    return log
}
// endregion

// region jobtree
/** In cây Job: mỗi coroutine là một nút, con nằm trong job.children. */
fun Job.tree(depth: Int = 0): List<String> {
    val name = (this as? CoroutineScope)?.coroutineContext?.get(CoroutineName)?.name ?: "gốc"
    val state = when {
        isCancelled -> "cancelled"
        isCompleted -> "completed"
        else -> "active"
    }
    return listOf("  ".repeat(depth) + "$name: $state") + children.flatMap { it.tree(depth + 1) }
}

suspend fun jobTreeExperiment(): List<String> = coroutineScope {
    val log = mutableListOf<String>()
    val root = Job(coroutineContext.job)
    val scope = CoroutineScope(coroutineContext + root)
    val screen = scope.launch(CoroutineName("màn hình")) {
        launch(CoroutineName("tải ảnh")) { delay(10_000) }
        launch(CoroutineName("tải chữ")) { delay(10_000) }
    }
    delay(10)
    log += root.tree()
    screen.cancel()
    log += "--- ngay sau screen.cancel()"
    log += root.tree()
    screen.join()
    log += "--- sau join()"
    log += root.tree()
    root.cancel()
    log
}
// endregion

// region flow-threads
/** flow không có gì ma thuật: emit là lời gọi hàm thẳng vào collector. */
suspend fun flowThreads(upstream: CoroutineDispatcher?): List<String> {
    val log = mutableListOf<String>()
    var numbers: Flow<Int> = flow {
        for (i in 1..3) {
            log += "emit $i trên ${threadName()}"
            emit(i)
            log += "emit $i trở về"
        }
    }.map { it * 10 }
    if (upstream != null) numbers = numbers.flowOn(upstream)
    numbers.collect {
        log += "collect $it trên ${threadName()}"
    }
    return log
}
// endregion

// region backpressure
enum class Strategy { NONE, BUFFER, CONFLATE, LATEST }

/** Phát 5 giá trị, mỗi 100 ms một cái; xử lý mỗi cái mất 300 ms. */
suspend fun backpressure(strategy: Strategy, now: () -> Long): String {
    val source = flow {
        for (i in 1..5) {
            delay(100)
            emit(i)
        }
    }
    val done = mutableListOf<Int>()
    val start = now()
    suspend fun slow(value: Int) {
        delay(300)
        done += value
    }
    when (strategy) {
        Strategy.NONE -> source.collect { slow(it) }
        Strategy.BUFFER -> source.buffer().collect { slow(it) }
        Strategy.CONFLATE -> source.conflate().collect { slow(it) }
        Strategy.LATEST -> source.collectLatest { slow(it) }
    }
    return "${strategy.name}: xử lý $done, ${now() - start} ms"
}
// endregion
