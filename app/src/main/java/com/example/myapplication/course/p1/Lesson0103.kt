package com.example.myapplication.course.p1

import android.content.res.Configuration
import android.os.Bundle
import android.util.Log
import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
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
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.savedstate.compose.LocalSavedStateRegistryOwner
import com.example.myapplication.R
import com.example.myapplication.course.Demo
import java.time.LocalTime
import java.time.format.DateTimeFormatter

private const val TAG = "Lifecycle0103"

// region nên
/**
 * Lịch sử sự kiện nằm trong object nên còn nguyên khi xoay màn hình (cùng process),
 * và mất sạch khi process bị hệ thống giết.
 */
private object LifecycleHistory {
    val entries = mutableStateListOf<String>()
    private val timeFormat = DateTimeFormatter.ofPattern("HH:mm:ss")

    fun add(activityId: String, event: String) {
        val line = "${LocalTime.now().format(timeFormat)}  @$activityId  $event"
        Log.d(TAG, line)
        entries.add(line)
    }
}
// endregion

// region log-lifecycle
@Composable
private fun LogLifecycle(activityId: String) {
    // Trong màn hình này, LocalLifecycleOwner chính là MainActivity
    val lifecycleOwner = LocalLifecycleOwner.current
    val activity = LocalActivity.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            // Ghi thêm lý do: Activity đi xuống vì đổi cấu hình hay vì bị đóng hẳn?
            val reason = when {
                event != Lifecycle.Event.ON_PAUSE && event != Lifecycle.Event.ON_DESTROY -> ""
                activity?.isChangingConfigurations == true -> " (đổi cấu hình)"
                activity?.isFinishing == true -> " (finish)"
                else -> ""
            }
            LifecycleHistory.add(activityId, event.name + reason)
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }
}

/** Ghi một dòng đúng lúc hệ thống đi gom dữ liệu vào Bundle (onSaveInstanceState). */
@Composable
private fun LogSaveState(activityId: String) {
    val registry = LocalSavedStateRegistryOwner.current.savedStateRegistry
    DisposableEffect(registry) {
        registry.registerSavedStateProvider(TAG) {
            LifecycleHistory.add(activityId, "SAVE_STATE")
            Bundle() // không cần lưu gì, chỉ muốn biết thời điểm
        }
        onDispose { registry.unregisterSavedStateProvider(TAG) }
    }
}
// endregion

// region lifecycle-screen
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun LifecycleScreen() {
    // Mỗi Activity mới có một mã khác → nhìn là biết Activity đã bị tạo lại
    val owner = LocalLifecycleOwner.current
    val activityId = remember(owner) { Integer.toHexString(System.identityHashCode(owner)) }
    LogLifecycle(activityId)
    LogSaveState(activityId)

    var resumeCount by rememberSaveable { mutableIntStateOf(0) }
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { resumeCount++ }

    var forgetful by remember { mutableIntStateOf(0) }
    var saved by rememberSaveable { mutableIntStateOf(0) }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = { TopAppBar(title = { Text("Vòng đời Activity") }) },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text("Activity hiện tại: @$activityId", style = MaterialTheme.typography.titleMedium)
            Text("Số lần ON_RESUME (được lưu lại): $resumeCount")

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = { forgetful++ }) { Text("remember: $forgetful") }
                Button(onClick = { saved++ }) { Text("saveable: $saved") }
            }
            Text(
                "Bấm vài lần rồi xoay máy để so sánh.",
                style = MaterialTheme.typography.bodySmall,
            )

            OutlinedButton(onClick = { LifecycleHistory.entries.clear() }) { Text("Xóa lịch sử") }

            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(12.dp)) {
                    Text("Lịch sử (mới nhất ở trên)", style = MaterialTheme.typography.titleSmall)
                    LifecycleHistory.entries.asReversed().forEach { line ->
                        Text(line, fontFamily = FontFamily.Monospace, fontSize = 13.sp)
                    }
                }
            }
        }
    }
}
// endregion

// region context-resources-screen
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ContextResourcesScreen() {
    val context = LocalContext.current
    // LocalConfiguration thay đổi → Compose vẽ lại với giá trị mới
    val configuration = LocalConfiguration.current

    val nightMask = configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK
    val isNight = nightMask == Configuration.UI_MODE_NIGHT_YES
    val isLandscape = configuration.orientation == Configuration.ORIENTATION_LANDSCAPE

    val rows = listOf(
        "stringResource(R.string.app_name)" to stringResource(R.string.app_name),
        "context.packageName" to context.packageName,
        "LocalContext là" to context.javaClass.simpleName,
        "applicationContext là" to context.applicationContext.javaClass.simpleName,
        "Ngôn ngữ (values-vi)" to configuration.locales[0].toLanguageTag(),
        "Giao diện tối (values-night)" to if (isNight) "Đang bật" else "Đang tắt",
        "Hướng màn hình (values-land)" to if (isLandscape) "Ngang" else "Dọc",
        "Chiều rộng hiện tại (values-w600dp)" to "${configuration.screenWidthDp} dp",
        "Cạnh ngắn nhất (values-sw600dp)" to "${configuration.smallestScreenWidthDp} dp",
        "Mật độ (drawable-xxhdpi)" to "${context.resources.displayMetrics.densityDpi} dpi",
    )

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = { TopAppBar(title = { Text("Context & Resources") }) },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            rows.forEach { (label, value) ->
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(12.dp)) {
                        Text(label, style = MaterialTheme.typography.labelMedium)
                        Text(value, style = MaterialTheme.typography.titleMedium)
                    }
                }
            }
        }
    }
}
// endregion

// region lesson0103-demos
val lesson0103Demos: List<Demo> = listOf(
    Demo("0103-lifecycle", "1.3 · Vòng đời Activity") { LifecycleScreen() },
    Demo("0103-context-resources", "1.3 · Context & Resources") { ContextResourcesScreen() },
)
// endregion
