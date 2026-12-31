package com.example.myapplication.course.p3.effects

import android.util.Log
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp

// region log
/** Ghi ra Logcat (tag Lesson0302) và giữ lại vài dòng cuối để hiện ngay trên màn hình. */
class EffectLog(private val sink: (String) -> Unit = { Log.d("Lesson0302", it) }) {
    private val items = mutableStateListOf<String>()
    val lines: List<String> get() = items
    private var count = 0

    fun add(message: String) {
        count++
        val line = "$count. $message"
        sink(line)
        items.add(line)
        if (items.size > MAX_LINES) items.removeAt(0)
    }

    private companion object {
        const val MAX_LINES = 9
    }
}
// endregion

@Composable
fun rememberEffectLog(): EffectLog = remember { EffectLog() }

/**
 * Panel nhật ký là một composable riêng: chỉ nó đọc danh sách dòng, nên thêm một dòng log
 * không làm composable chứa effect chạy lại.
 */
@Composable
fun LogPanel(log: EffectLog, modifier: Modifier = Modifier) {
    Card(modifier.fillMaxWidth()) {
        Column(Modifier.padding(12.dp)) {
            Text("Nhật ký (tag Lesson0302)", style = MaterialTheme.typography.labelLarge)
            if (log.lines.isEmpty()) Text("(chưa có dòng nào)", style = MaterialTheme.typography.bodySmall)
            log.lines.forEach {
                Text(it, fontFamily = FontFamily.Monospace, style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EffectScaffold(title: String, content: @Composable ColumnScope.() -> Unit) {
    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = { TopAppBar(title = { Text(title) }) },
    ) { innerPadding ->
        Column(
            modifier = Modifier.padding(innerPadding).padding(horizontal = 16.dp).fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            content = content,
        )
    }
}
