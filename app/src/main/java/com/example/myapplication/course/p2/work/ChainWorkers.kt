package com.example.myapplication.course.p2.work

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequest
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import kotlinx.coroutines.delay

const val CHAIN_WORK_NAME = "lesson0208-chain"
const val TAG_ARTICLES = "lesson0208-articles"
const val TAG_CATEGORIES = "lesson0208-categories"
const val TAG_MERGE = "lesson0208-merge"
const val KEY_SOURCE = "source"
const val KEY_COUNT = "count"
const val KEY_SUMMARY = "summary"

// region workers
/** Không cần dependency nên là worker thường: constructor (Context, WorkerParameters). */
class DownloadWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result {
        val source = inputData.getString(KEY_SOURCE) ?: return Result.failure()
        val count = inputData.getInt(KEY_COUNT, 0)
        delay(2_000)
        // Mỗi nguồn dùng một key riêng để lúc gộp không đè lên nhau.
        return Result.success(workDataOf(source to count))
    }
}

class MergeWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result {
        delay(1_000)
        return Result.success(workDataOf(KEY_SUMMARY to mergeSummary(inputData.keyValueMap)))
    }
}

fun mergeSummary(input: Map<String, Any?>): String {
    val articles = input["articles"] as? Int ?: 0
    val categories = input["categories"] as? Int ?: 0
    return "$articles bài viết trong $categories chuyên mục"
}
// endregion

// region chain
fun enqueueChain(workManager: WorkManager) {
    fun download(source: String, count: Int, tag: String): OneTimeWorkRequest =
        OneTimeWorkRequestBuilder<DownloadWorker>()
            .setInputData(workDataOf(KEY_SOURCE to source, KEY_COUNT to count))
            .addTag(tag)
            .build()

    val merge = OneTimeWorkRequestBuilder<MergeWorker>().addTag(TAG_MERGE).build()

    workManager
        .beginUniqueWork(
            CHAIN_WORK_NAME,
            ExistingWorkPolicy.REPLACE,
            // Hai công việc trong danh sách chạy song song.
            listOf(download("articles", 12, TAG_ARTICLES), download("categories", 3, TAG_CATEGORIES)),
        )
        .then(merge) // chỉ chạy khi CẢ HAI thành công
        .enqueue()
}
// endregion
