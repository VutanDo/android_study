package com.example.myapplication.course.p2.viewmodel

import android.util.Log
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
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

private const val START = 3

// region counter-vm
class CounterViewModel : ViewModel() {
    // Bản ghi được (private) và bản chỉ đọc (public): chỉ ViewModel được đổi state.
    private val _count = MutableStateFlow(START)
    val count: StateFlow<Int> = _count.asStateFlow()

    init {
        Log.d("Lesson0201", "CounterViewModel tạo mới @${hashCode().toString(16)}")
    }

    fun onIncrease() {
        _count.update { it + 1 }
    }

    override fun onCleared() {
        Log.d("Lesson0201", "CounterViewModel onCleared @${hashCode().toString(16)}")
    }
}
// endregion

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CounterCompareDemo() {
    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = { TopAppBar(title = { Text("Ai sống qua xoay máy?") }) },
    ) { innerPadding ->
        // region counter-screen
        var inRemember by remember { mutableIntStateOf(START) }
        var inSaveable by rememberSaveable { mutableIntStateOf(START) }
        val viewModel: CounterViewModel = viewModel()
        val inViewModel by viewModel.count.collectAsStateWithLifecycle()
        // endregion

        Column(
            modifier = Modifier
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text("Cả ba bắt đầu từ $START. Bấm vài lần, rồi xoay máy.")
            CounterCard("remember", inRemember) { inRemember++ }
            CounterCard("rememberSaveable", inSaveable) { inSaveable++ }
            CounterCard("ViewModel", inViewModel, viewModel::onIncrease)
            Text(
                "ViewModel @${viewModel.hashCode().toString(16)}",
                style = MaterialTheme.typography.bodySmall,
            )
        }
    }
}

@Composable
private fun CounterCard(label: String, value: Int, onIncrease: () -> Unit) {
    Card(Modifier.fillMaxWidth()) {
        Row(
            Modifier.fillMaxWidth().padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column {
                Text(label, style = MaterialTheme.typography.titleMedium)
                Text("$value", style = MaterialTheme.typography.headlineMedium)
            }
            Button(onClick = onIncrease) { Text("+1") }
        }
    }
}
