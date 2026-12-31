package com.example.myapplication.course.p2.work

import androidx.work.WorkInfo
import kotlinx.coroutines.delay

// region logic
const val SYNC_ITEM_COUNT = 5

/** "Đồng bộ" giả: mỗi mục mất [stepMillis]. Không đụng Android nên test được trên JVM. */
suspend fun fakeSync(
    total: Int,
    stepMillis: Long = 1_000,
    onProgress: suspend (done: Int) -> Unit,
) {
    for (done in 1..total) {
        delay(stepMillis) // hủy công việc thì delay ném CancellationException, vòng lặp dừng ngay
        onProgress(done)
    }
}

/** Để tập backoff: lần chạy đầu tiên (runAttemptCount = 0) cố tình thất bại. */
fun shouldFailThisAttempt(failFirst: Boolean, runAttemptCount: Int): Boolean =
    failFirst && runAttemptCount == 0

fun statusText(state: WorkInfo.State?, runAttemptCount: Int): String = when (state) {
    null -> "Chưa xếp lịch"
    WorkInfo.State.ENQUEUED ->
        if (runAttemptCount > 0) "Chờ thử lại (đã thử $runAttemptCount lần)" else "Đang chờ tới lượt"
    WorkInfo.State.RUNNING -> "Đang chạy"
    WorkInfo.State.SUCCEEDED -> "Đã xong"
    WorkInfo.State.FAILED -> "Thất bại"
    WorkInfo.State.BLOCKED -> "Chờ công việc trước"
    WorkInfo.State.CANCELLED -> "Đã hủy"
}
// endregion
