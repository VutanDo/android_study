package com.example.myapplication.course.p3.effects

import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow

private const val BANNER_MS = 8_000L

// region state-banner
@Composable
private fun StateBanner(message: String?, onShown: () -> Unit) {
    if (message != null) {
        LaunchedEffect(message) {
            delay(BANNER_MS)
            onShown() // chỉ khi hiện trọn vẹn mới xóa
        }
    }
    Banner("Từ UiState", message)
}
// endregion

// region channel-banner
@Composable
private fun ChannelBanner(events: Flow<String>) {
    var message by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(events) {
        events.collect {
            message = it
            delay(BANNER_MS)
            message = null
        }
    }
    Banner("Từ Channel", message)
}
// endregion

@Composable
private fun Banner(source: String, message: String?) {
    Card(Modifier.fillMaxWidth()) {
        Text("$source: ${message ?: "(trống)"}", Modifier.padding(16.dp), style = MaterialTheme.typography.titleMedium)
    }
}

@Composable
fun EventsDemo(viewModel: EventsViewModel = viewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var generation by remember { mutableIntStateOf(0) }
    var seeded by rememberSaveable { mutableStateOf(false) }

    // Gửi sẵn hai thông báo một lần, để mở demo là thấy ngay
    LaunchedEffect(Unit) {
        if (!seeded) {
            seeded = true
            viewModel.onSaveWithState()
            viewModel.onSaveWithChannel()
        }
    }

    EffectScaffold("Sự kiện một lần") {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = viewModel::onSaveWithState) { Text("Lưu (state)") }
            Button(onClick = viewModel::onSaveWithChannel) { Text("Lưu (Channel)") }
        }
        OutlinedButton(onClick = { generation++ }) { Text("Dựng lại giao diện") }
        key(generation) { // giả lập việc giao diện bị hủy và dựng lại (như khi xoay máy)
            StateBanner(state.userMessage, viewModel::onMessageShown)
            ChannelBanner(viewModel.events)
        }
        Text("Giao diện đã dựng lại $generation lần")
    }
}
