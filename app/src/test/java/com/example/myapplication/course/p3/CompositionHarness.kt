package com.example.myapplication.course.p3

import android.os.Trace
import androidx.compose.runtime.AbstractApplier
import androidx.compose.runtime.BroadcastFrameClock
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Composition
import androidx.compose.runtime.Recomposer
import androidx.compose.runtime.snapshots.Snapshot
import io.mockk.every
import io.mockk.mockkStatic
import io.mockk.unmockkStatic
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent

// region harness
/**
 * Chạy composable không có giao diện ngay trên máy tính: Compose runtime tách rời Compose UI,
 * nên chỉ cần một Applier "không dựng gì cả". Đủ để quan sát effect chạy, hủy, dọn dẹp.
 */
private object NothingApplier : AbstractApplier<Unit>(Unit) {
    override fun insertTopDown(index: Int, instance: Unit) = Unit
    override fun insertBottomUp(index: Int, instance: Unit) = Unit
    override fun remove(index: Int, count: Int) = Unit
    override fun move(from: Int, to: Int, count: Int) = Unit
    override fun onClear() = Unit
}

@OptIn(ExperimentalCoroutinesApi::class)
class TestComposition(private val scope: TestScope) {
    init {
        // Compose bản Android gọi android.os.Trace, thứ không tồn tại trên máy tính: thay bằng hàm rỗng
        mockkStatic(Trace::class)
        every { Trace.beginSection(any()) } returns Unit
        every { Trace.endSection() } returns Unit
    }

    private val clock = BroadcastFrameClock()
    private val recomposer = Recomposer(scope.coroutineContext + clock)
    private val composition = Composition(NothingApplier, recomposer)
    private val job: Job = scope.launch(clock) { recomposer.runRecomposeAndApplyChanges() }

    fun setContent(content: @Composable () -> Unit) {
        // Báo trước các state vừa tạo trong test, kẻo lần settle đầu vẽ lại thừa một lần
        Snapshot.sendApplyNotifications()
        scope.runCurrent()
        composition.setContent(content)
        settle()
    }

    /** Cho Compose xử lý các thay đổi state: báo thay đổi, chạy một frame, chạy effect. */
    fun settle() {
        Snapshot.sendApplyNotifications()
        scope.runCurrent()
        clock.sendFrame(scope.testScheduler.currentTime * 1_000_000)
        scope.runCurrent()
    }

    fun advance(millis: Long) {
        scope.advanceTimeBy(millis)
        settle()
    }

    fun dispose() {
        composition.dispose()
        recomposer.cancel()
        job.cancel()
        scope.runCurrent()
        unmockkStatic(Trace::class)
    }
}
// endregion
