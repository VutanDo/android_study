package com.example.myapplication.course.p2.work

import android.content.Context
import android.util.Log
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject

// region worker
@HiltWorker
class FakeSyncWorker @AssistedInject constructor(
    @Assisted context: Context,               // WorkManager đưa vào lúc chạy
    @Assisted params: WorkerParameters,       // WorkManager đưa vào lúc chạy
    private val notifier: SyncNotifier,       // Hilt đưa vào
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val total = inputData.getInt(KEY_TOTAL, SYNC_ITEM_COUNT)
        val failFirst = inputData.getBoolean(KEY_FAIL_FIRST, false)
        Log.d(TAG, "doWork bắt đầu, runAttemptCount=$runAttemptCount")

        if (shouldFailThisAttempt(failFirst, runAttemptCount)) {
            Log.d(TAG, "giả lập lỗi mạng -> Result.retry()")
            return Result.retry()
        }

        fakeSync(total) { done ->
            setProgress(workDataOf(KEY_DONE to done, KEY_TOTAL to total))
            Log.d(TAG, "tiến độ $done/$total")
        }

        val notified = notifier.showDone(total)
        Log.d(TAG, "xong, đã gửi thông báo: $notified")
        return Result.success(workDataOf(KEY_DONE to total, KEY_TOTAL to total, KEY_NOTIFIED to notified))
    }

    companion object {
        const val TAG = "Lesson0208"
        const val KEY_TOTAL = "total"
        const val KEY_DONE = "done"
        const val KEY_FAIL_FIRST = "fail_first"
        const val KEY_NOTIFIED = "notified"
    }
}
// endregion
