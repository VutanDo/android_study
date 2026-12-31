package com.example.myapplication.course.p2.work

import android.content.Context
import android.util.Log
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import java.util.concurrent.TimeUnit

const val PERIODIC_WORK_NAME = "lesson0208-periodic"

// region periodic
class HeartbeatWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result {
        Log.d(FakeSyncWorker.TAG, "heartbeat chạy")
        return Result.success()
    }
}

fun enqueuePeriodic(workManager: WorkManager) {
    val request = PeriodicWorkRequestBuilder<HeartbeatWorker>(15, TimeUnit.MINUTES) // nhỏ nhất: 15 phút
        .setConstraints(
            Constraints.Builder()
                .setRequiredNetworkType(NetworkType.CONNECTED)
                .setRequiresBatteryNotLow(true)
                .build(),
        )
        .build()

    // Gọi bao nhiêu lần cũng chỉ có MỘT lịch mang tên này.
    workManager.enqueueUniquePeriodicWork(PERIODIC_WORK_NAME, ExistingPeriodicWorkPolicy.KEEP, request)
}
// endregion
