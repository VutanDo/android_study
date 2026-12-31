package com.example.myapplication.course.p1.exercises

import android.os.SystemClock
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.LifecycleResumeEffect

/** Lời giải bài tập Khó của bài 1.3. */

// region foreground-timer
@Composable
fun ForegroundTimer() {
    var totalMillis by rememberSaveable { mutableLongStateOf(0L) }

    LifecycleResumeEffect(Unit) {
        val start = SystemClock.elapsedRealtime() // vừa RESUMED
        onPauseOrDispose {
            totalMillis += SystemClock.elapsedRealtime() - start
        }
    }

    Text("Đã xem: ${totalMillis / 1000} giây")
}
// endregion
