package com.example.myapplication.course.p4.memory

import android.content.Context
import android.os.Handler
import android.os.Looper
import android.os.StrictMode
import android.os.Trace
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
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private const val PRIME_LIMIT = 1_000_000

// region block
private fun blockMain(millis: Long) = traceSection("L0404:sleep-$millis") {
    Thread.sleep(millis) // SAI CỐ Ý: main thread đứng yên, không vẽ, không nhận chạm
}

private fun primesOnMain(): Int = traceSection("L0404:primes-main") { countPrimes(PRIME_LIMIT) }

private suspend fun primesOnDefault(): Int {
    // Việc chạy qua nhiều thread dùng async section: ghép cặp bằng tên + cookie, không theo thread.
    Trace.beginAsyncSection("L0404:primes-async", 1)
    try {
        return withContext(Dispatchers.Default) {
            traceSection("L0404:primes-worker") { countPrimes(PRIME_LIMIT) }
        }
    } finally {
        Trace.endAsyncSection("L0404:primes-async", 1)
    }
}
// endregion

// region strict
/**
 * Bật StrictMode cho một đoạn code, ghi vi phạm vào [onViolation], rồi trả policy cũ.
 * StrictMode chỉ báo vi phạm khi message hiện tại của main thread chạy xong, và báo theo
 * policy đang đặt lúc đó. Trả policy cũ ngay trong `finally` thì listener mất trước khi kịp
 * được gọi (Logcat vẫn có, UI thì không), nên ta trả policy ở một message sau.
 */
private fun writeFileUnderStrictMode(context: Context, onViolation: (String) -> Unit) {
    val old = StrictMode.getThreadPolicy()
    StrictMode.setThreadPolicy(
        StrictMode.ThreadPolicy.Builder()
            .detectDiskReads()
            .detectDiskWrites()
            .penaltyLog()
            .penaltyListener(context.mainExecutor) { violation -> onViolation(violation.javaClass.simpleName) }
            .build(),
    )
    try {
        File(context.cacheDir, "l0404.txt").writeText("ghi trên main thread")
    } finally {
        Handler(Looper.getMainLooper()).post { StrictMode.setThreadPolicy(old) }
    }
}
// endregion

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun JankScreen() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var result by remember { mutableStateOf("Chưa chạy gì") }
    var allowAnr by remember { mutableStateOf(false) }

    // region frame-loop
    val tracker = remember { FrameGapTracker() }
    var worstGap by remember { mutableLongStateOf(0L) }
    LaunchedEffect(tracker) {
        // Vài frame đầu còn đang dựng màn hình: bỏ qua rồi mới đo.
        repeat(30) { withFrameNanos { tracker.onFrame(it) } }
        tracker.resetWorst()
        while (true) {
            withFrameNanos { if (tracker.onFrame(it)) worstGap = tracker.worstGapMs }
        }
    }
    // endregion

    fun run(label: String, work: () -> Unit) {
        tracker.resetWorst()
        worstGap = 0
        result = label
        work()
        Log.d("Lesson0404", "xong: $label")
    }

    Scaffold(topBar = { TopAppBar(title = { Text("Main thread dưới kính lúp") }) }) { padding ->
        Column(
            Modifier.padding(padding).fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            LinearProgressIndicator(Modifier.fillMaxWidth())
            Text("Thanh trên đứng hình khi main thread bị chặn.", style = MaterialTheme.typography.bodySmall)
            Text("Khoảng trống lớn nhất giữa hai frame: $worstGap ms", style = MaterialTheme.typography.titleMedium)
            Text(result)

            Button(onClick = { run("Đã sleep 300 ms trên main") { blockMain(300) } }, Modifier.fillMaxWidth()) {
                Text("Chặn main 300 ms")
            }
            Button(onClick = { run("Đếm trên main") { result = "Main: ${primesOnMain()} số nguyên tố" } }, Modifier.fillMaxWidth()) {
                Text("Đếm số nguyên tố trên main")
            }
            OutlinedButton(
                onClick = {
                    run("Đang đếm trên Default…") {
                        scope.launch { result = "Default: ${primesOnDefault()} số nguyên tố" }
                    }
                },
                modifier = Modifier.fillMaxWidth(),
            ) { Text("Cùng việc đó trên Dispatchers.Default") }
            OutlinedButton(
                onClick = {
                    run("Đã ghi file trên main") {
                        writeFileUnderStrictMode(context) { result = "StrictMode bắt được: $it" }
                    }
                },
                modifier = Modifier.fillMaxWidth(),
            ) { Text("Ghi file trên main (StrictMode)") }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Cho phép thử ANR thật", Modifier.weight(1f))
                Switch(checked = allowAnr, onCheckedChange = { allowAnr = it })
            }
            if (allowAnr) {
                Button(onClick = { run("Đã chặn 8 giây") { blockMain(8_000) } }, Modifier.fillMaxWidth()) {
                    Text("Chặn 8 giây, rồi chạm liên tục vào màn hình")
                }
            }
        }
    }
}
