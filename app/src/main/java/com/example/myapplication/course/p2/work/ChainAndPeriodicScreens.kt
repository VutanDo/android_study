package com.example.myapplication.course.p2.work

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.work.WorkInfo
import androidx.work.WorkManager
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

// region chain_demo
@Composable
fun ChainDemo() {
    val context = LocalContext.current
    val workManager = remember { WorkManager.getInstance(context) }
    val flow = remember { workManager.getWorkInfosForUniqueWorkFlow(CHAIN_WORK_NAME) }
    val infos by flow.collectAsStateWithLifecycle(initialValue = emptyList<WorkInfo>())

    // Danh sách trả về không theo thứ tự chain: tìm từng công việc bằng tag.
    fun find(tag: String) = infos.firstOrNull { tag in it.tags }

    WorkScaffold("Chuỗi công việc") {
        Text("Hai việc tải chạy song song, việc gộp chờ cả hai.")
        WorkRow("1a. Tải bài viết", find(TAG_ARTICLES))
        WorkRow("1b. Tải chuyên mục", find(TAG_CATEGORIES))
        WorkRow("2. Gộp kết quả", find(TAG_MERGE))
        Text(
            find(TAG_MERGE)?.outputData?.getString(KEY_SUMMARY) ?: "Chưa có kết quả",
            style = MaterialTheme.typography.titleLarge,
        )
        Button(onClick = { enqueueChain(workManager) }, modifier = Modifier.fillMaxWidth()) {
            Text("Chạy chuỗi")
        }
    }
}
// endregion

@Composable
fun PeriodicDemo() {
    val context = LocalContext.current
    val workManager = remember { WorkManager.getInstance(context) }
    val flow = remember { workManager.getWorkInfosForUniqueWorkFlow(PERIODIC_WORK_NAME) }
    val infos by flow.collectAsStateWithLifecycle(initialValue = emptyList<WorkInfo>())
    val info = infos.firstOrNull()

    WorkScaffold("Công việc định kỳ") {
        Text("Chu kỳ 15 phút, chỉ chạy khi có mạng và pin không yếu.")
        WorkRow("Heartbeat", info)
        // nextScheduleTimeMillis chỉ có nghĩa khi công việc đang ENQUEUED.
        if (info?.state == WorkInfo.State.ENQUEUED && info.nextScheduleTimeMillis != Long.MAX_VALUE) {
            val time = Instant.ofEpochMilli(info.nextScheduleTimeMillis)
                .atZone(ZoneId.systemDefault())
                .format(DateTimeFormatter.ofPattern("HH:mm:ss"))
            Text("Sớm nhất chạy lúc: $time")
        }
        Button(onClick = { enqueuePeriodic(workManager) }, modifier = Modifier.fillMaxWidth()) {
            Text("Bật lịch định kỳ")
        }
        OutlinedButton(
            onClick = { workManager.cancelUniqueWork(PERIODIC_WORK_NAME) },
            modifier = Modifier.fillMaxWidth(),
        ) { Text("Tắt lịch") }
    }
}

@Composable
private fun WorkRow(name: String, info: WorkInfo?) {
    ListItem(
        headlineContent = { Text(name) },
        supportingContent = { Text(statusText(info?.state, info?.runAttemptCount ?: 0)) },
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun WorkScaffold(title: String, content: @Composable ColumnScope.() -> Unit) {
    Scaffold(topBar = { TopAppBar(title = { Text(title) }) }) { padding ->
        Column(
            Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            content = content,
        )
    }
}
