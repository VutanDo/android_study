package com.example.myapplication.course.p2.work

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.work.BackoffPolicy
import androidx.work.Constraints
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.OutOfQuotaPolicy
import androidx.work.WorkInfo
import androidx.work.WorkManager
import androidx.work.workDataOf
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

private const val SYNC_WORK_NAME = "lesson0208-sync"

@HiltViewModel
class SyncViewModel @Inject constructor(
    @ApplicationContext context: Context,
) : ViewModel() {

    private val workManager = WorkManager.getInstance(context)

    // region observe
    /** Trạng thái lấy từ database của WorkManager, nên mở lại app vẫn thấy đúng. */
    val work: StateFlow<WorkInfo?> = workManager
        .getWorkInfosForUniqueWorkFlow(SYNC_WORK_NAME)
        .map { infos -> infos.firstOrNull() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)
    // endregion

    // region enqueue
    fun startSync(failFirst: Boolean) {
        val request = OneTimeWorkRequestBuilder<FakeSyncWorker>()
            .setInputData(
                workDataOf(
                    FakeSyncWorker.KEY_TOTAL to SYNC_ITEM_COUNT,
                    FakeSyncWorker.KEY_FAIL_FIRST to failFirst,
                ),
            )
            .setConstraints(Constraints.Builder().setRequiresStorageNotLow(true).build())
            .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 10, TimeUnit.SECONDS)
            // Người dùng vừa bấm nút và đang chờ: xin chạy càng sớm càng tốt.
            .setExpedited(OutOfQuotaPolicy.RUN_AS_NON_EXPEDITED_WORK_REQUEST)
            .build()

        // KEEP: đang có một lượt chưa xong thì bỏ qua yêu cầu mới (bấm đúp không chạy hai lần).
        workManager.enqueueUniqueWork(SYNC_WORK_NAME, ExistingWorkPolicy.KEEP, request)
    }

    fun cancel() {
        workManager.cancelUniqueWork(SYNC_WORK_NAME)
    }
    // endregion
}
