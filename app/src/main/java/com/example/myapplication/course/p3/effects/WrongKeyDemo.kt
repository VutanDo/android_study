package com.example.myapplication.course.p3.effects

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

// region query
/** Quên chữ data: mỗi lần tạo là một object "khác" mọi object trước, dù userId y hệt. */
class BrokenQuery(val userId: Int)

/** data class so bằng nội dung: cùng userId thì equals trả về true. */
data class GoodQuery(val userId: Int)
// endregion

// region probe
@Composable
private fun KeyProbe(label: String, key: Any, userId: Int, redraws: Int) {
    val starts = remember { mutableIntStateOf(0) }
    val loadedUser = remember { mutableIntStateOf(0) }

    LaunchedEffect(key) {
        starts.intValue++
        loadedUser.intValue = userId
    }

    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(12.dp)) {
            Text(label, style = MaterialTheme.typography.titleSmall)
            Text("Màn hình muốn user $userId (vẽ lại $redraws lần)")
            Text("Effect đã chạy ${starts.intValue} lần, đang giữ user ${loadedUser.intValue}")
        }
    }
}

// endregion

@Composable
fun WrongKeyDemo() {
    var userId by remember { mutableIntStateOf(1) }
    var redraws by remember { mutableIntStateOf(0) }

    EffectScaffold("Chọn sai key") {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = { userId++ }) { Text("Đổi user") }
            OutlinedButton(onClick = { redraws++ }) { Text("Vẽ lại") }
        }
        // region probes
        KeyProbe("key = Unit (thiếu key)", Unit, userId, redraws)
        KeyProbe("key = BrokenQuery(userId) (key thừa đổi)", BrokenQuery(userId), userId, redraws)
        KeyProbe("key = GoodQuery(userId) (đúng)", GoodQuery(userId), userId, redraws)
        // endregion
    }
}
