package com.example.myapplication.course.p3.effects

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.unit.dp
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.delay

private val NAMES = listOf("An", "Bình", "Chi", "Dũng")

// region loader
@Composable
fun ProfileCard(userId: Int, redraws: Int, log: EffectLog) {
    var name by remember { mutableStateOf("đang tải…") }

    LaunchedEffect(userId) { // chạy lại chỉ khi userId đổi
        log.add("bắt đầu tải user $userId")
        name = "đang tải…"
        try {
            delay(1_500) // giả một request
            name = NAMES[(userId - 1) % NAMES.size]
            log.add("tải xong user $userId")
        } catch (e: CancellationException) {
            log.add("HỦY việc tải user $userId")
            throw e // luôn ném lại: coroutine phải được hủy thật
        }
    }

    Text("User $userId: $name", style = MaterialTheme.typography.headlineSmall)
    Text("Đã vẽ lại thủ công $redraws lần")
}
// endregion

@Composable
fun LaunchedEffectDemo() {
    val log = rememberEffectLog()
    var userId by remember { mutableIntStateOf(1) }
    var redraws by remember { mutableIntStateOf(0) }

    EffectScaffold("LaunchedEffect và key") {
        ProfileCard(userId, redraws, log)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = { userId++ }) { Text("User kế tiếp") }
            OutlinedButton(onClick = { redraws++ }) { Text("Vẽ lại") }
        }
        LogPanel(log)
    }
}
