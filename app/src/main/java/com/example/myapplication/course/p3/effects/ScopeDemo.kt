package com.example.myapplication.course.p3.effects

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

// region panel
@Composable
private fun DownloadPanel(log: EffectLog) {
    val scope = rememberCoroutineScope() // sống đúng bằng DownloadPanel trên màn hình
    val jobNumber = remember { intArrayOf(0) }

    Card {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Bảng tải")
            Button(onClick = {
                val n = ++jobNumber[0]
                scope.launch { // gọi trong onClick, không phải trong thân composable
                    log.add("việc $n: bắt đầu")
                    try {
                        delay(3_000)
                        log.add("việc $n: xong")
                    } catch (e: CancellationException) {
                        log.add("việc $n: bị hủy")
                        throw e
                    }
                }
            }) { Text("Tải (3 giây)") }
        }
    }
}
// endregion

@Composable
fun ScopeDemo() {
    val log = rememberEffectLog()
    var visible by remember { mutableStateOf(true) }

    EffectScaffold("rememberCoroutineScope") {
        Text("Bấm Tải rồi bấm Ẩn bảng trước khi đủ 3 giây.")
        OutlinedButton(onClick = { visible = !visible }) { Text(if (visible) "Ẩn bảng" else "Hiện bảng") }
        if (visible) DownloadPanel(log)
        LogPanel(log)
    }
}
