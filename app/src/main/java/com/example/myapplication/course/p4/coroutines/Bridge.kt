package com.example.myapplication.course.p4.coroutines

import java.io.IOException
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import kotlinx.coroutines.suspendCancellableCoroutine

// region callback-api
/** Giả lập thư viện kiểu callback: trả lời sau [delayMillis] trên thread riêng của nó. */
class FakeSdk(private val delayMillis: Long = 1_500, private val log: (String) -> Unit) {
    private val executor = Executors.newSingleThreadScheduledExecutor { task ->
        Thread(task, "sdk-thread").apply { isDaemon = true }
    }

    interface Callback {
        fun onSuccess(value: String)
        fun onError(error: IOException)
    }

    fun interface Request {
        fun cancel()
    }

    fun load(id: Int, callback: Callback): Request {
        val future = executor.schedule({
            if (id < 0) callback.onError(IOException("id âm"))
            else callback.onSuccess("sản phẩm #$id")
        }, delayMillis, TimeUnit.MILLISECONDS)
        return Request {
            future.cancel(false)
            log("sdk: request #$id đã hủy")
        }
    }
}
// endregion

// region bridge
suspend fun FakeSdk.await(id: Int): String = suspendCancellableCoroutine { continuation ->
    val request = load(id, object : FakeSdk.Callback {
        override fun onSuccess(value: String) = continuation.resume(value)
        override fun onError(error: IOException) = continuation.resumeWithException(error)
    })
    // Coroutine bị hủy -> báo cho thư viện dừng việc, đừng để nó chạy phí
    continuation.invokeOnCancellation { request.cancel() }
}
// endregion
