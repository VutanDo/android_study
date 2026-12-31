package com.example.myapplication.course.p4.coroutines

import android.os.SystemClock
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import kotlin.coroutines.Continuation
import kotlin.coroutines.EmptyCoroutineContext
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.launch

@Composable
private fun Screen(title: String, content: @Composable ColumnScope.() -> Unit) {
    Scaffold { insets ->
        Column(
            Modifier.fillMaxSize().padding(insets).padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(title, style = MaterialTheme.typography.titleLarge)
            content()
        }
    }
}

@Composable
private fun Lines(lines: List<String>) = Column {
    lines.forEach { Text(it, fontFamily = FontFamily.Monospace) }
}

/** Một lần chạy của state machine viết tay; mỗi lần bấm là một lần "server trả lời". */
private class Run {
    val log = mutableStateListOf<String>()
    var step by mutableIntStateOf(0)
    private val user = Gate()
    private val orders = Gate()
    private val machine = SummaryMachine(
        user, orders,
        Continuation(EmptyCoroutineContext) { log += "completion nhận: ${it.getOrNull()}" },
    ) { log += it }

    init {
        val first = machine.invokeSuspend()
        log += "trả về $first"
    }

    fun answer() {
        if (step == 0) user.open("user7") else orders.open(5)
        step++
    }
}

@Composable
fun StateMachineDemo() {
    var run by remember { mutableStateOf(Run()) }
    Screen("State machine viết tay") {
        Lines(run.log)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = { run.answer() }, enabled = run.step < 2) { Text("Server trả lời") }
            OutlinedButton(onClick = { run = Run() }) { Text("Làm lại") }
        }
    }
}

@Composable
fun BridgeDemo() {
    val log = remember { mutableStateListOf<String>() }
    val scope = rememberCoroutineScope()
    var job by remember { mutableStateOf<Job?>(null) }
    val sdk = remember { FakeSdk { log += it } }

    fun load(id: Int) {
        job = scope.launch {
            log += "chờ #$id…"
            try {
                log += "nhận: ${sdk.await(id)}"
            } catch (e: CancellationException) {
                log += "coroutine bị hủy"
                throw e
            } catch (e: java.io.IOException) {
                log += "lỗi: ${e.message}"
            }
        }
    }
    LaunchedEffect(Unit) { load(1) }

    Screen("Callback thành suspend") {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = { load(2) }) { Text("Tải") }
            OutlinedButton(onClick = { job?.cancel() }) { Text("Hủy") }
            OutlinedButton(onClick = { load(-1) }) { Text("Lỗi") }
        }
        Lines(log)
    }
}

@Composable
fun FlowInternalsDemo() {
    var round by remember { mutableIntStateOf(1) }
    val results = remember { mutableStateListOf<String>() }
    val tree = remember { mutableStateListOf<String>() }
    LaunchedEffect(round) {
        results.clear()
        tree.clear()
        tree += jobTreeExperiment()
        // Chạy song song cho đỡ phải chờ; in ra theo đúng thứ tự
        Strategy.entries.map { async { backpressure(it, SystemClock::elapsedRealtime) } }
            .forEach { results += it.await() }
    }
    Screen("Cây Job và backpressure") {
        Lines(tree)
        Text("Phát mỗi 100 ms, xử lý 300 ms", style = MaterialTheme.typography.titleMedium)
        Lines(results)
        Button(onClick = { round++ }) { Text("Chạy lại") }
    }
}
