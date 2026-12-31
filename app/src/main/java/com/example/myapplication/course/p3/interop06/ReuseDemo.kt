package com.example.myapplication.course.p3.interop06

import android.widget.TextView
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView

private class ViewCounters {
    var created by mutableIntStateOf(0)
    var reset by mutableIntStateOf(0)
    var released by mutableIntStateOf(0)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReuseScreen() {
    var reuse by remember { mutableStateOf(true) }
    // Đổi công tắc thì làm lại danh sách và bộ đếm từ đầu.
    val counters = remember(reuse) { ViewCounters() }
    val textColor = MaterialTheme.colorScheme.onSurface.toArgb()

    Scaffold(topBar = { TopAppBar(title = { Text("Tái sử dụng View") }) }) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {
            Column(Modifier.padding(horizontal = 16.dp)) {
                Text("Dùng onReset (cho phép tái sử dụng)")
                Switch(checked = reuse, onCheckedChange = { reuse = it })
                Text(
                    "factory: ${counters.created} · onReset: ${counters.reset} · onRelease: ${counters.released}",
                    style = MaterialTheme.typography.titleMedium,
                )
            }
            key(reuse) {
                LazyColumn(Modifier.fillMaxSize()) {
                    items(200) { index ->
                        // region reuse
                        AndroidView(
                            modifier = Modifier.fillMaxWidth().padding(16.dp),
                            factory = { context ->
                                counters.created++
                                TextView(context).apply { textSize = 18f }
                            },
                            // null = không tái sử dụng: cuộn khỏi màn hình là bỏ View.
                            onReset = if (reuse) {
                                { view ->
                                    counters.reset++
                                    view.text = "" // xóa trạng thái của dòng cũ
                                }
                            } else {
                                null
                            },
                            onRelease = { counters.released++ },
                            update = { view ->
                                view.setTextColor(textColor)
                                view.text = "Dòng số $index (một TextView)"
                            },
                        )
                        // endregion
                    }
                }
            }
        }
    }
}
