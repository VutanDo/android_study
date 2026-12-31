package com.example.myapplication.course.p3.testing05

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kotlin.random.Random

// region simulate
/** Một lần chạy test: công việc mất [workMillis] mới xong. */
data class TestRun(val number: Int, val workMillis: Long, val sleepPasses: Boolean, val waitPasses: Boolean)

/**
 * Mô phỏng 10 lần chạy cùng một test. Seed cố định nên mọi lần mở ra cùng kết quả:
 * chính demo này cũng phải "không flaky".
 */
fun simulateRuns(sleepMillis: Long, slowMachine: Boolean, timeoutMillis: Long = 5_000, seed: Int = 7): List<TestRun> {
    val random = Random(seed)
    return List(10) { index ->
        val work = random.nextLong(200, 900) * if (slowMachine) 2 else 1
        TestRun(
            number = index + 1,
            workMillis = work,
            sleepPasses = work <= sleepMillis, // ngủ một khoảng cố định rồi kiểm tra
            waitPasses = work <= timeoutMillis, // hỏi liên tục, xong lúc nào đi tiếp lúc đó
        )
    }
}
// endregion

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FlakyLabScreen() {
    var sleep by rememberSaveable { mutableIntStateOf(600) }
    var slow by rememberSaveable { mutableStateOf(false) }
    val runs = simulateRuns(sleep.toLong(), slow)

    Scaffold(topBar = { TopAppBar(title = { Text("Phòng thí nghiệm flaky") }) }) { padding ->
        Column(
            Modifier.fillMaxSize().padding(padding).padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(300, 600, 1000).forEach { option ->
                    FilterChip(
                        selected = sleep == option,
                        onClick = { sleep = option },
                        label = { Text("sleep $option") },
                    )
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Switch(checked = slow, onCheckedChange = { slow = it })
                Text("Máy CI chậm gấp đôi")
            }
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(12.dp)) {
                    Text("Ngủ cố định: ${runs.count { it.sleepPasses }}/10 xanh", style = MaterialTheme.typography.titleMedium)
                    Text("Chờ điều kiện: ${runs.count { it.waitPasses }}/10 xanh", style = MaterialTheme.typography.titleMedium)
                }
            }
            runs.forEach { run ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Lần ${run.number}: xong sau ${run.workMillis} ms")
                    Text(
                        if (run.sleepPasses) "✅ xanh" else "❌ đỏ",
                        color = if (run.sleepPasses) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error,
                    )
                }
            }
        }
    }
}
