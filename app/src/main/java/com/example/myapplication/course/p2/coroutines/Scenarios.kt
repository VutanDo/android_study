package com.example.myapplication.course.p2.coroutines

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.async
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.isActive
import kotlinx.coroutines.joinAll
import kotlinx.coroutines.launch
import kotlinx.coroutines.supervisorScope
import kotlinx.coroutines.withContext
import java.io.IOException

// region fetch
suspend fun fetchUser(latency: Long = 1_000): String {
    delay(latency) // giả lập thời gian chờ mạng; không chiếm thread
    return "An"
}

suspend fun fetchOrderCount(latency: Long = 1_000): Int {
    delay(latency)
    return 3
}

suspend fun loadSequential(latency: Long = 1_000): String {
    val user = fetchUser(latency) // xong mới sang dòng dưới
    val orders = fetchOrderCount(latency)
    return "$user có $orders đơn"
}

suspend fun loadParallel(latency: Long = 1_000): String = coroutineScope {
    val user = async { fetchUser(latency) } // khởi động ngay
    val orders = async { fetchOrderCount(latency) } // chạy chồng lên
    "${user.await()} có ${orders.await()} đơn"
}
// endregion

// region order
suspend fun launchOrder(log: (String) -> Unit) = coroutineScope {
    log("1. trước launch")
    launch {
        log("3. coroutine con bắt đầu")
        delay(100)
        log("5. coroutine con xong")
    }
    log("2. ngay sau launch")
    delay(50)
    log("4. cha thức dậy sau 50 ms")
}
// endregion

// region dispatchers
suspend fun whichThread(log: (String) -> Unit) {
    log("bắt đầu ở ${Thread.currentThread().name}")
    withContext(Dispatchers.IO) {
        log("đọc file ở ${Thread.currentThread().name}")
    }
    withContext(Dispatchers.Default) {
        log("sắp xếp ở ${Thread.currentThread().name}")
    }
    log("quay về ${Thread.currentThread().name}")
}
// endregion

// region cancel
suspend fun cancelStubborn(log: (String) -> Unit) = coroutineScope {
    val job = launch(Dispatchers.Default) {
        for (step in 1..5) {
            Thread.sleep(100) // việc nặng không có điểm suspend nào
            log("bước $step, isActive=$isActive")
        }
    }
    delay(250)
    log("gọi cancel")
    job.cancelAndJoin()
    log("job đã dừng")
}

suspend fun cancelCooperative(log: (String) -> Unit) = coroutineScope {
    val job = launch(Dispatchers.Default) {
        for (step in 1..5) {
            ensureActive() // ném CancellationException nếu đã bị hủy
            Thread.sleep(100)
            log("bước $step, isActive=$isActive")
        }
    }
    delay(250)
    log("gọi cancel")
    job.cancelAndJoin()
    log("job đã dừng")
}
// endregion

// region swallow
suspend fun swallowCancellation(log: (String) -> Unit) = coroutineScope {
    val job = launch {
        repeat(3) { i ->
            try {
                delay(100)
                log("gửi gói ${i + 1}")
            } catch (e: Exception) { // SAI: bắt luôn cả CancellationException
                log("gói ${i + 1} lỗi: ${e.javaClass.simpleName}, thử tiếp")
            }
        }
    }
    delay(150)
    job.cancelAndJoin()
}

suspend fun rethrowCancellation(log: (String) -> Unit) = coroutineScope {
    val job = launch {
        repeat(3) { i ->
            try {
                delay(100)
                log("gửi gói ${i + 1}")
            } catch (e: CancellationException) {
                throw e // để việc hủy đi tiếp
            } catch (e: Exception) {
                log("gói ${i + 1} lỗi, thử tiếp")
            } finally {
                log("dọn dẹp gói ${i + 1}")
            }
        }
    }
    delay(150)
    job.cancelAndJoin()
}
// endregion

// region supervisor
/** Ba việc con; việc B hỏng sau 100 ms. [parentJob] quyết định anh em của B có bị vạ lây không. */
suspend fun siblings(parentJob: Job, log: (String) -> Unit) {
    val handler = CoroutineExceptionHandler { _, e -> log("handler nhận: ${e.message}") }
    val scope = CoroutineScope(parentJob + handler)

    fun child(name: String, millis: Long, fails: Boolean = false) = scope.launch {
        try {
            delay(millis)
            if (fails) throw IOException("$name hỏng")
            log("$name xong")
        } catch (e: CancellationException) {
            log("$name bị hủy")
            throw e
        }
    }

    listOf(child("A", 50), child("B", 100, fails = true), child("C", 200)).joinAll()
    log("scope còn sống: ${parentJob.isActive}")
}

suspend fun withPlainJob(log: (String) -> Unit) = siblings(Job(), log)

suspend fun withSupervisorJob(log: (String) -> Unit) = siblings(SupervisorJob(), log)
// endregion

// region async-errors
suspend fun asyncInCoroutineScope(log: (String) -> Unit) {
    try {
        coroutineScope {
            val bad = async<Int> { throw IOException("mất mạng") }
            try {
                bad.await()
            } catch (e: IOException) {
                log("await ném: ${e.message}")
            }
            delay(10) // cha đã bị hủy nên dòng này ném CancellationException
            log("không bao giờ in ra")
        }
    } catch (e: IOException) {
        log("coroutineScope cũng ném: ${e.message}")
    }
}

suspend fun asyncInSupervisorScope(log: (String) -> Unit) = supervisorScope {
    val bad = async<Int> { throw IOException("mất mạng") }
    try {
        bad.await()
    } catch (e: IOException) {
        log("await ném: ${e.message}")
    }
    delay(10)
    log("scope vẫn chạy tiếp")
}
// endregion
