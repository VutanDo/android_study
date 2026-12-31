package com.example.myapplication.course.p3.effects

import android.os.SystemClock
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import java.util.Locale
import kotlinx.coroutines.delay

private const val WAIT_MS = 2_000L

private fun report(message: String, startedAt: Long): String {
    val seconds = (SystemClock.elapsedRealtime() - startedAt) / 1000.0
    return String.format(Locale.US, "sau %.1f s đọc được: %s", seconds, message)
}

// region stale
@Composable
private fun StaleTimer(message: String, startedAt: Long) {
    var result by remember { mutableStateOf("đang chờ…") }
    LaunchedEffect(Unit) {
        delay(WAIT_MS)
        result = report(message, startedAt) // message của lần composition ĐẦU TIÊN
    }
    TimerCard("LaunchedEffect(Unit): giá trị cũ", result)
}
// endregion

// region restart
@Composable
private fun RestartingTimer(message: String, startedAt: Long) {
    var result by remember { mutableStateOf("đang chờ…") }
    LaunchedEffect(message) {
        delay(WAIT_MS) // message đổi thì đếm lại từ đầu
        result = report(message, startedAt)
    }
    TimerCard("LaunchedEffect(message): đúng chữ, sai giờ", result)
}
// endregion

// region updated
@Composable
private fun UpdatedTimer(message: String, startedAt: Long) {
    var result by remember { mutableStateOf("đang chờ…") }
    val currentMessage by rememberUpdatedState(message)
    LaunchedEffect(Unit) {
        delay(WAIT_MS) // không khởi động lại
        result = report(currentMessage, startedAt) // đọc bản mới nhất lúc cần dùng
    }
    TimerCard("rememberUpdatedState: đúng chữ, đúng giờ", result)
}
// endregion

@Composable
private fun TimerCard(title: String, result: String) {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(12.dp)) {
            Text(title, style = MaterialTheme.typography.titleSmall)
            Text(result)
        }
    }
}

@Composable
fun UpdatedStateDemo() {
    var run by remember { mutableIntStateOf(1) }

    EffectScaffold("rememberUpdatedState") {
        Button(onClick = { run++ }) { Text("Chạy lại") }
        key(run) { // đổi key: bỏ toàn bộ bên trong và dựng mới
            val startedAt = remember { SystemClock.elapsedRealtime() }
            var message by remember { mutableStateOf("Chào buổi sáng") }
            LaunchedEffect(Unit) {
                delay(1_000)
                message = "Chào buổi tối"
            }
            Text("Lời chào hiện tại: $message", style = MaterialTheme.typography.titleMedium)
            Text("Đổi sau 1 giây. Mỗi đồng hồ hẹn 2 giây.")
            StaleTimer(message, startedAt)
            RestartingTimer(message, startedAt)
            UpdatedTimer(message, startedAt)
        }
    }
}
