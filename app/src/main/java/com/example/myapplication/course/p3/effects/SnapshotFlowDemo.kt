package com.example.myapplication.course.p3.effects

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.onEach

@OptIn(FlowPreview::class)
@Composable
fun SnapshotFlowDemo() {
    val log = rememberEffectLog()
    val listState = rememberLazyListState()

    // region snapshotflow
    LaunchedEffect(listState) {
        snapshotFlow { listState.firstVisibleItemIndex } // State của Compose -> Flow
            .onEach { log.add("đang xem từ dòng ${it + 1}") }
            .debounce(500) // người dùng ngừng cuộn nửa giây
            .collect { log.add("  đã dừng: lưu vị trí ${it + 1}") }
    }
    // endregion

    EffectScaffold("snapshotFlow") {
        LogPanel(log)
        LazyColumn(state = listState, modifier = Modifier.fillMaxWidth().weight(1f)) {
            items(60, key = { it }) { index ->
                Text(
                    "Dòng ${index + 1}",
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier.height(48.dp).padding(top = 12.dp),
                )
            }
        }
    }
}
