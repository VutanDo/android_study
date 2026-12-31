package com.example.myapplication.course.p2.news.work

import android.content.Context
import android.util.Log
import androidx.hilt.work.HiltWorker
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import dagger.hilt.android.qualifiers.ApplicationContext
import com.example.myapplication.course.p2.news.data.NewsRepository
import com.example.myapplication.course.p2.news.data.NewsSettingsRepository
import java.io.IOException
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import kotlinx.coroutines.flow.first
import kotlinx.serialization.SerializationException
import retrofit2.HttpException

private const val TAG = "NewsRefresh"

// region worker
@HiltWorker
class NewsRefreshWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted params: WorkerParameters,
    private val repository: NewsRepository,
    private val settings: NewsSettingsRepository,
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val language = settings.settings.first().language // đọc một lần, không quan sát
        return try {
            repository.refresh(language) // ghi vào Room; màn hình đang mở tự cập nhật
            Log.d(TAG, "Đã làm mới tin ($language)")
            Result.success()
        } catch (e: IOException) {
            Log.w(TAG, "Lỗi mạng, hẹn thử lại", e)
            Result.retry()
        } catch (e: HttpException) {
            if (e.code() >= 500) Result.retry() else Result.failure()
        } catch (e: SerializationException) {
            Log.e(TAG, "JSON sai định dạng, thử lại cũng vô ích", e)
            Result.failure()
        }
    }
}
// endregion

// region scheduler
interface NewsRefreshScheduler {
    fun setPeriodic(enabled: Boolean)
    fun refreshNow()
}

class WorkManagerNewsRefreshScheduler @Inject constructor(
    @param:ApplicationContext private val context: Context,
) : NewsRefreshScheduler {
    private val workManager get() = WorkManager.getInstance(context)

    private val onlyWhenConnected = Constraints.Builder()
        .setRequiredNetworkType(NetworkType.CONNECTED)
        .build()

    override fun setPeriodic(enabled: Boolean) {
        if (!enabled) {
            workManager.cancelUniqueWork(PERIODIC_NAME)
            return
        }
        val request = PeriodicWorkRequestBuilder<NewsRefreshWorker>(6, TimeUnit.HOURS)
            .setConstraints(onlyWhenConnected)
            // Mở app đã tự làm mới rồi, không cần worker chạy thêm ngay lúc này
            .setInitialDelay(6, TimeUnit.HOURS)
            .build()
        // KEEP: mở app 10 lần vẫn chỉ có một lịch, và chu kỳ không bị tính lại từ đầu
        workManager.enqueueUniquePeriodicWork(PERIODIC_NAME, ExistingPeriodicWorkPolicy.KEEP, request)
    }

    override fun refreshNow() {
        val request = OneTimeWorkRequestBuilder<NewsRefreshWorker>()
            .setConstraints(onlyWhenConnected)
            .build()
        workManager.enqueueUniqueWork(ONCE_NAME, ExistingWorkPolicy.REPLACE, request)
    }

    private companion object {
        const val PERIODIC_NAME = "news-periodic-refresh"
        const val ONCE_NAME = "news-refresh-now"
    }
}
// endregion
