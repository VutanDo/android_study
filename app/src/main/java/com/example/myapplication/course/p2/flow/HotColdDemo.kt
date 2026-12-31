package com.example.myapplication.course.p2.flow

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update

// region clock
class ClockViewModel : ViewModel() {
    private val _coldStarts = MutableStateFlow(0)
    val coldStarts = _coldStarts.asStateFlow()
    private val _sharedStarts = MutableStateFlow(0)
    val sharedStarts = _sharedStarts.asStateFlow()

    private fun clock(starts: MutableStateFlow<Int>): Flow<Int> = flow {
        starts.update { it + 1 } // đếm số lần "nguồn" được khởi động
        var tick = 0
        while (true) {
            emit(tick++)
            delay(500)
        }
    }

    val cold: Flow<Int> = clock(_coldStarts)

    val shared = clock(_sharedStarts)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), 0)
}
// endregion

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HotColdDemo(viewModel: ClockViewModel = viewModel()) {
    var showSecond by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        delay(1_200) // người nghe thứ hai đến muộn
        showSecond = true
    }
    val coldStarts by viewModel.coldStarts.collectAsStateWithLifecycle()
    val sharedStarts by viewModel.sharedStarts.collectAsStateWithLifecycle()

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = { TopAppBar(title = { Text("Cold và hot") }) },
    ) { innerPadding ->
        Column(
            Modifier.padding(innerPadding).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text("Người nghe 2 đến sau người nghe 1 là 1,2 giây.")
            ListenerCard("Cold · người nghe 1", viewModel.cold)
            if (showSecond) ListenerCard("Cold · người nghe 2", viewModel.cold)
            Text("Nguồn cold đã khởi động: $coldStarts lần")
            ListenerCard("stateIn · người nghe 1", viewModel.shared)
            if (showSecond) ListenerCard("stateIn · người nghe 2", viewModel.shared)
            Text("Nguồn stateIn đã khởi động: $sharedStarts lần")
        }
    }
}

@Composable
private fun ListenerCard(label: String, ticks: Flow<Int>) {
    val tick by ticks.collectAsStateWithLifecycle(initialValue = 0)
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp)) {
            Text(label, style = MaterialTheme.typography.titleSmall)
            Text("tick $tick", style = MaterialTheme.typography.headlineSmall)
        }
    }
}
