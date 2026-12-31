package com.example.myapplication.course.p2.coroutines

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.time.measureTimedValue

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DemoScreen(title: String, content: @Composable ColumnScope.() -> Unit) {
    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = { TopAppBar(title = { Text(title) }) },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            content = content,
        )
    }
}

@Composable
private fun ResultCard(title: String, content: @Composable ColumnScope.() -> Unit) {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            content()
        }
    }
}

// --- Demo 1: tuần tự và song song ---

data class TimingUiState(val sequential: String = "đang đo…", val parallel: String = "đang đo…")

class TimingViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(TimingUiState())
    val uiState = _uiState.asStateFlow()
    private var job: Job? = null

    init {
        measure()
    }

    // region timing-vm
    fun measure() {
        job?.cancel() // bấm lại thì bỏ lượt đo cũ
        job = viewModelScope.launch {
            _uiState.value = TimingUiState()
            val sequential = measureTimedValue { loadSequential(latency = 600) }
            _uiState.update {
                it.copy(sequential = "${sequential.value} · ${sequential.duration.inWholeMilliseconds} ms")
            }
            val parallel = measureTimedValue { loadParallel(latency = 600) }
            _uiState.update {
                it.copy(parallel = "${parallel.value} · ${parallel.duration.inWholeMilliseconds} ms")
            }
        }
    }
    // endregion
}

@Composable
fun TimingDemo(viewModel: TimingViewModel = viewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    DemoScreen("Tuần tự và song song") {
        Text("Hai lời gọi giả, mỗi lời chờ 600 ms.")
        ResultCard("Tuần tự") { Text(state.sequential) }
        ResultCard("Song song (async)") { Text(state.parallel) }
        Button(onClick = viewModel::measure) { Text("Đo lại") }
    }
}

// --- Demo 2: hủy hợp tác ---

private const val STEPS = 10

data class CancelUiState(val cooperative: Int = 0, val stubborn: Int = 0, val cancelled: Boolean = false)

class CancelViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(CancelUiState())
    val uiState = _uiState.asStateFlow()
    private var job: Job? = null

    init {
        start()
        // Tự hủy sau 1 giây để mở demo là thấy khác biệt.
        viewModelScope.launch {
            val first = job
            delay(1_000)
            if (job === first) cancel()
        }
    }

    // region cancel-vm
    fun start() {
        job?.cancel()
        _uiState.value = CancelUiState()
        job = viewModelScope.launch {
            val run = coroutineContext[Job]!! // lượt chạy này, để lượt cũ không ghi đè lượt mới
            launch(Dispatchers.Default) {
                for (step in 1..STEPS) {
                    ensureActive() // hợp tác: dừng ngay khi bị hủy
                    Thread.sleep(200)
                    _uiState.update { it.copy(cooperative = step) }
                }
            }
            launch(Dispatchers.Default) {
                for (step in 1..STEPS) {
                    Thread.sleep(200) // bướng bỉnh: không hề kiểm tra
                    if (job === run) { // chỉ để lượt cũ không ghi đè lượt mới
                        _uiState.update { it.copy(stubborn = step) }
                    }
                }
            }
        }
    }

    fun cancel() {
        job?.cancel()
        _uiState.update { it.copy(cancelled = true) }
    }
    // endregion
}

@Composable
fun CancelDemo(viewModel: CancelViewModel = viewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    DemoScreen("Hủy coroutine") {
        Text(if (state.cancelled) "Đã gọi cancel()" else "Đang chạy…")
        ResultCard("Có ensureActive(): ${state.cooperative}/$STEPS") {
            LinearProgressIndicator(
                progress = { state.cooperative / STEPS.toFloat() },
                modifier = Modifier.fillMaxWidth(),
            )
        }
        ResultCard("Không kiểm tra: ${state.stubborn}/$STEPS") {
            LinearProgressIndicator(
                progress = { state.stubborn / STEPS.toFloat() },
                modifier = Modifier.fillMaxWidth(),
            )
        }
        Button(onClick = viewModel::start) { Text("Chạy lại") }
        Button(onClick = viewModel::cancel) { Text("Hủy") }
    }
}

// --- Demo 3: Job và SupervisorJob ---

data class SupervisorUiState(val plain: List<String> = emptyList(), val supervisor: List<String> = emptyList())

class SupervisorViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(SupervisorUiState())
    val uiState = _uiState.asStateFlow()
    private var job: Job? = null

    init {
        run()
    }

    fun run() {
        job?.cancel()
        _uiState.value = SupervisorUiState()
        job = viewModelScope.launch {
            // siblings() tự tạo scope riêng nên chạy ở Default; update() an toàn giữa các thread.
            withContext(Dispatchers.Default) {
                withPlainJob { line -> _uiState.update { it.copy(plain = it.plain + line) } }
                withSupervisorJob { line -> _uiState.update { it.copy(supervisor = it.supervisor + line) } }
            }
        }
    }
}

@Composable
fun SupervisorDemo(viewModel: SupervisorViewModel = viewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    DemoScreen("Job và SupervisorJob") {
        Text("Ba coroutine con A, B, C. B ném lỗi sau 100 ms.")
        ResultCard("Job()") { state.plain.forEach { Text(it) } }
        ResultCard("SupervisorJob()") { state.supervisor.forEach { Text(it) } }
        Button(onClick = viewModel::run) { Text("Chạy lại") }
    }
}

// --- Demo 4: repeatOnLifecycle ---

@Composable
fun RepeatLifecycleDemo() {
    var always by remember { mutableIntStateOf(0) }
    var whileStarted by remember { mutableIntStateOf(0) }
    var runs by remember { mutableIntStateOf(0) }
    var lastStop by remember { mutableStateOf("chưa lần nào") }
    val lifecycleOwner = LocalLifecycleOwner.current

    LaunchedEffect(Unit) {
        while (true) {
            delay(1_000)
            always++
        }
    }
    // region repeat
    LaunchedEffect(lifecycleOwner) {
        lifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
            // Khối này được khởi động lại mỗi lần STARTED, và bị hủy khi xuống dưới STARTED.
            runs++
            try {
                while (true) {
                    delay(1_000)
                    whileStarted++
                }
            } finally {
                lastStop = "bị hủy sau lượt $runs"
            }
        }
    }
    // endregion

    DemoScreen("repeatOnLifecycle") {
        Text("Bấm Home, đợi 10 giây, quay lại và so hai số.")
        ResultCard("LaunchedEffect thường") { Text("$always giây") }
        ResultCard("Chỉ khi STARTED") {
            Text("$whileStarted giây")
            Text("Số lần khởi động khối: $runs")
            Text("Lần dừng gần nhất: $lastStop")
        }
    }
}
