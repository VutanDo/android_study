package com.example.myapplication.course.p4.coroutines

import kotlin.coroutines.Continuation
import kotlin.coroutines.CoroutineContext
import kotlin.coroutines.intrinsics.COROUTINE_SUSPENDED
import kotlin.coroutines.intrinsics.startCoroutineUninterceptedOrReturn
import kotlin.coroutines.intrinsics.suspendCoroutineUninterceptedOrReturn
import kotlin.coroutines.resume
import kotlinx.coroutines.delay

// region source
suspend fun fetchUser(id: Int): String {
    delay(100)
    return "user$id"
}

suspend fun fetchOrders(user: String): Int {
    delay(100)
    return user.length
}

suspend fun loadSummary(id: Int): String {
    val user = fetchUser(id)
    val orders = fetchOrders(user)
    return "$user: $orders đơn"
}
// endregion

// region manual
/** "Trả lời sau": ai đó giữ continuation rồi resume. Thay cho delay để tự điều khiển. */
class Gate {
    private var waiting: Continuation<Any?>? = null

    @Suppress("UNCHECKED_CAST")
    suspend fun <T> await(): T = suspendCoroutineUninterceptedOrReturn { continuation ->
        waiting = continuation as Continuation<Any?>
        COROUTINE_SUSPENDED
    }

    fun open(value: Any?) {
        val continuation = checkNotNull(waiting) { "Không có ai đang chờ" }
        waiting = null
        continuation.resume(value)
    }
}

/** Đúng những gì trình biên dịch sinh ra cho loadSummary, viết bằng tay. */
class SummaryMachine(
    private val user: Gate,
    private val orders: Gate,
    private val completion: Continuation<String>,
    private val log: (String) -> Unit,
) : Continuation<Any?> {
    override val context: CoroutineContext get() = completion.context

    private var label = 0
    private var savedUser = ""          // biến cục bộ cần sống qua điểm tạm dừng
    private var result: Any? = null     // giá trị vừa được resume

    override fun resumeWith(result: Result<Any?>) {
        this.result = result.getOrElse { return completion.resumeWith(Result.failure(it)) }
        log("resumeWith(${this.result})")
        val outcome = invokeSuspend()
        if (outcome !== COROUTINE_SUSPENDED) completion.resume(outcome as String)
    }

    fun invokeSuspend(): Any? {
        while (true) {
            log("chạy với label=$label")
            when (label) {
                0 -> {
                    label = 1
                    val r = suspendOrValue(user)
                    if (r === COROUTINE_SUSPENDED) return r
                    result = r
                }
                1 -> {
                    savedUser = result as String
                    label = 2
                    val r = suspendOrValue(orders)
                    if (r === COROUTINE_SUSPENDED) return r
                    result = r
                }
                else -> return "$savedUser: ${result as Int} đơn"
            }
        }
    }

    /** Gọi một hàm suspend "kiểu CPS": đưa continuation là chính mình. */
    private fun suspendOrValue(gate: Gate): Any? {
        val call: suspend () -> Any? = { gate.await<Any?>() }
        return call.startCoroutineUninterceptedOrReturn(this)
    }
}
// endregion
