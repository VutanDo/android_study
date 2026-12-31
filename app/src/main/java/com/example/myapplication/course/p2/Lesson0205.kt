package com.example.myapplication.course.p2

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.myapplication.course.Demo
import com.example.myapplication.course.p2.datastore.FontSize
import com.example.myapplication.course.p2.datastore.Settings
import com.example.myapplication.course.p2.datastore.SettingsRepository
import com.example.myapplication.course.p2.datastore.SettingsViewModel
import com.example.myapplication.course.p2.datastore.lesson0205DataStore
import com.example.myapplication.course.p2.datastore.lesson0205ReadingStore
import com.example.myapplication.course.p2.datastore.toggleTopic
import com.example.myapplication.ui.theme.MyApplicationTheme
import kotlin.math.roundToInt
import kotlinx.coroutines.launch

/** Bài 2.5: DataStore. */
val lesson0205Demos: List<Demo> = listOf(
    Demo("0205-settings", "2.5 DataStore: cài đặt") { SettingsScreen() },
    Demo("0205-typed", "2.5 DataStore: kiểu riêng") { ReadingScreen() },
)

// region screen
@Composable
fun SettingsScreen() {
    val context = LocalContext.current.applicationContext
    val viewModel = viewModel { SettingsViewModel(SettingsRepository(context.lesson0205DataStore)) }
    val settings by viewModel.settings.collectAsStateWithLifecycle()

    val current = settings ?: return // đọc xong mới vẽ, tránh nháy theme sáng rồi chuyển tối
    MyApplicationTheme(darkTheme = current.darkTheme) {
        SettingsContent(
            settings = current,
            error = viewModel.saveError,
            onDarkTheme = viewModel::setDarkTheme,
            onFontSize = viewModel::setFontSize,
            onSaveName = viewModel::setUserName,
        )
    }
}
// endregion

// region content
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SettingsContent(
    settings: Settings,
    error: String?,
    onDarkTheme: (Boolean) -> Unit,
    onFontSize: (FontSize) -> Unit,
    onSaveName: (String) -> Unit,
) {
    Scaffold(topBar = { TopAppBar(title = { Text("Cài đặt") }) }) { padding ->
        Column(
            Modifier.padding(padding).padding(16.dp).fillMaxSize().verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Card(Modifier.fillMaxWidth()) {
                Text(
                    "Xin chào, ${settings.userName}! Đây là chữ cỡ ${settings.fontSize.label.lowercase()}.",
                    Modifier.padding(16.dp),
                    fontSize = settings.fontSize.sp.sp,
                    lineHeight = (settings.fontSize.sp * 1.4f).sp,
                )
            }
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text("Giao diện tối", Modifier.weight(1f))
                Switch(checked = settings.darkTheme, onCheckedChange = onDarkTheme)
            }
            Text("Cỡ chữ", style = MaterialTheme.typography.titleSmall)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FontSize.entries.forEach { size ->
                    FilterChip(
                        selected = size == settings.fontSize,
                        onClick = { onFontSize(size) },
                        label = { Text(size.label) },
                    )
                }
            }
            // Chữ đang gõ là state của màn hình; chỉ ghi xuống đĩa khi bấm Lưu.
            val name = rememberTextFieldState(settings.userName)
            OutlinedTextField(state = name, label = { Text("Tên của bạn") }, modifier = Modifier.fillMaxWidth())
            Button(onClick = { onSaveName(name.text.toString()) }) { Text("Lưu tên") }
            error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        }
    }
}
// endregion

// region typed
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReadingScreen() {
    val store = LocalContext.current.applicationContext.lesson0205ReadingStore
    val prefs by store.data.collectAsStateWithLifecycle(initialValue = null)
    val scope = rememberCoroutineScope() // demo nhỏ; app thật đưa vào ViewModel như màn Cài đặt

    Scaffold(topBar = { TopAppBar(title = { Text("Mục tiêu đọc") }) }) { padding ->
        val current = prefs ?: return@Scaffold
        Column(Modifier.padding(padding).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("${current.minutesPerDay} phút mỗi ngày", style = MaterialTheme.typography.headlineSmall)
            // Vị trí đang kéo là state tạm; chỉ ghi xuống đĩa khi thả tay.
            var minutes by remember(current.minutesPerDay) { mutableFloatStateOf(current.minutesPerDay.toFloat()) }
            Slider(
                value = minutes,
                valueRange = 5f..60f,
                steps = 10, // các nấc 5, 10, …, 60
                onValueChange = { minutes = it },
                onValueChangeFinished = {
                    scope.launch { store.updateData { it.copy(minutesPerDay = minutes.roundToInt()) } }
                },
            )
            Text("Chủ đề quan tâm")
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("Kotlin", "Compose", "Room").forEach { topic ->
                    FilterChip(
                        selected = topic in current.topics,
                        onClick = { scope.launch { store.updateData { it.toggleTopic(topic) } } },
                        label = { Text(topic) },
                    )
                }
            }
        }
    }
}
// endregion
