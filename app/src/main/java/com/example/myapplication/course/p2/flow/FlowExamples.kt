package com.example.myapplication.course.p2.flow

import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.launch

// region cold
suspend fun coldDemo(log: (String) -> Unit) {
    val numbers: Flow<Int> = flow {
        log("  khối flow bắt đầu chạy")
        for (i in 1..2) {
            delay(100)
            log("  phát $i")
            emit(i)
        }
    }
    log("đã tạo flow, chưa có gì chạy")
    numbers.collect { log("A nhận $it") }
    numbers.collect { log("B nhận $it") }
}
// endregion

// region operators
suspend fun operatorsDemo(log: (String) -> Unit) {
    flow {
        for (i in 1..4) {
            log("phát $i")
            emit(i)
        }
    }
        .filter { it % 2 == 0 }
        .map { "số $it" }
        .collect { log("nhận $it") }
}
// endregion

// region combine
suspend fun combineDemo(log: (String) -> Unit) {
    val price = flow {
        emit(10)
        delay(200)
        emit(12)
    }
    val quantity = flow {
        delay(100)
        emit(1)
        delay(200)
        emit(2)
    }
    combine(price, quantity) { p, q -> "$p × $q = ${p * q}" }
        .collect { log(it) }
}
// endregion

/** Giả lập người gõ: chữ sau cách chữ trước [gap] ms. */
private fun typing(vararg steps: Pair<Long, String>): Flow<String> = flow {
    for ((gap, text) in steps) {
        delay(gap)
        emit(text)
    }
}

// region debounce
@OptIn(FlowPreview::class)
suspend fun debounceDemo(log: (String) -> Unit) {
    typing(0L to "c", 100L to "cà", 100L to "cà p", 500L to "cà ph")
        .debounce(300) // chỉ cho đi tiếp giá trị đã "yên" đủ 300 ms
        .collect { log("tìm \"$it\"") }
}
// endregion

// region latest
@OptIn(ExperimentalCoroutinesApi::class)
suspend fun flatMapLatestDemo(log: (String) -> Unit) {
    typing(0L to "a", 100L to "ab")
        .flatMapLatest { query ->
            flow {
                log("bắt đầu tìm \"$query\"")
                delay(300) // server chậm
                emit("kết quả cho \"$query\"")
            }
        }
        .collect { log(it) }
}

suspend fun collectLatestDemo(log: (String) -> Unit) {
    typing(0L to "a", 100L to "ab").collectLatest { query ->
        log("xử lý \"$query\"")
        delay(300)
        log("xong \"$query\"")
    }
}
// endregion

// region hot
suspend fun stateVsShared(log: (String) -> Unit) = coroutineScope {
    val state = MutableStateFlow(0)
    val events = MutableSharedFlow<String>() // replay = 0

    events.emit("sự kiện 1") // chưa ai nghe
    state.value = 1
    state.value = 2

    val a = launch(start = CoroutineStart.UNDISPATCHED) { state.collect { log("state: $it") } }
    val b = launch(start = CoroutineStart.UNDISPATCHED) { events.collect { log("event: $it") } }

    events.emit("sự kiện 2")
    delay(10)
    state.value = 2 // bằng giá trị cũ: bỏ qua
    state.value = 3
    delay(10)
    a.cancel() // hot flow không tự kết thúc, phải hủy
    b.cancel()
}
// endregion
