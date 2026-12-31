package com.example.myapplication.course.p4.memory

import android.app.Activity
import android.os.Debug
import android.os.Trace
import android.util.Log
import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

// region leak
private const val BALLAST_BYTES = 5 * 1024 * 1024
private const val MAX_LEAKS = 8

class LeakedScreen(val activity: Activity, val ballast: ByteArray = ByteArray(BALLAST_BYTES))

/** SAI CỐ Ý: một object (GC root qua class của nó) giữ strong reference tới Activity. */
object LeakyRegistry {
    val screens = mutableListOf<LeakedScreen>()

    fun keep(activity: Activity) {
        if (screens.size < MAX_LEAKS) screens += LeakedScreen(activity)
        Trace.setCounter("L0404 leaked", screens.size.toLong())
        Log.d("Lesson0404", "giữ ${activity.hashCode().toString(16)}, tổng ${screens.size}")
    }

    fun release() {
        screens.clear()
        Trace.setCounter("L0404 leaked", 0)
    }
}
// endregion

private val activityWatcher = LeakWatcher<Activity>()

private data class MemorySnapshot(val held: Int, val retained: Int, val javaMb: Long, val nativeMb: Long)

// region snapshot
private fun snapshot(): MemorySnapshot {
    val runtime = Runtime.getRuntime()
    return MemorySnapshot(
        held = LeakyRegistry.screens.size,
        retained = activityWatcher.retained { it.isDestroyed }.size,
        javaMb = (runtime.totalMemory() - runtime.freeMemory()) / (1024 * 1024),
        nativeMb = Debug.getNativeHeapAllocatedSize() / (1024 * 1024),
    )
}

/** Yêu cầu GC rồi đọc số. gc() chỉ là lời đề nghị, nhưng đủ tốt để quan sát khi học. */
private suspend fun collectThenSnapshot(): MemorySnapshot {
    Runtime.getRuntime().gc()
    delay(300)
    return snapshot()
}
// endregion

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LeakScreen() {
    val activity = LocalActivity.current ?: return
    val scope = rememberCoroutineScope()
    var memory by remember { mutableStateOf(snapshot()) }

    LaunchedEffect(activity) {
        activityWatcher.watch(activity)
        memory = collectThenSnapshot()
    }

    Scaffold(topBar = { TopAppBar(title = { Text("Rò rỉ có kiểm soát") }) }) { padding ->
        Column(
            Modifier.padding(padding).fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Activity hiện tại: @${activity.hashCode().toString(16)}")
                    Text("Trong static list: ${memory.held}", style = MaterialTheme.typography.titleMedium)
                    Text(
                        "Đã destroy mà chưa được thu hồi: ${memory.retained}",
                        style = MaterialTheme.typography.titleMedium,
                    )
                    Text("Java heap đang dùng: ${memory.javaMb} MB")
                    Text("Native heap đang cấp: ${memory.nativeMb} MB")
                }
            }
            Button(
                onClick = {
                    LeakyRegistry.keep(activity)
                    activity.recreate() // Activity này bị destroy, nhưng static list vẫn giữ nó
                },
                modifier = Modifier.fillMaxWidth(),
            ) { Text("Rò rỉ: giữ Activity rồi tạo lại") }
            OutlinedButton(onClick = { activity.recreate() }, modifier = Modifier.fillMaxWidth()) {
                Text("Chỉ tạo lại (không giữ)")
            }
            OutlinedButton(
                onClick = {
                    LeakyRegistry.release()
                    scope.launch { memory = collectThenSnapshot() }
                },
                modifier = Modifier.fillMaxWidth(),
            ) { Text("Gỡ rò rỉ và chạy GC") }
        }
    }
}
