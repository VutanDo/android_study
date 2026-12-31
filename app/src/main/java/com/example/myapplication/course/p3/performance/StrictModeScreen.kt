package com.example.myapplication.course.p3.performance

import android.os.StrictMode
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StrictModeScreen() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val file = remember { File(context.cacheDir, "strictmode0307.txt") }
    var viPham by remember { mutableStateOf(emptyList<String>()) }

    // region strictmode
    DisposableEffect(Unit) {
        val cu = StrictMode.getThreadPolicy() // của main thread
        StrictMode.setThreadPolicy(
            StrictMode.ThreadPolicy.Builder()
                .detectDiskReads()
                .detectDiskWrites()
                .detectNetwork()
                .penaltyLog() // in ra Logcat, tag StrictMode
                .penaltyListener(context.mainExecutor) { v ->
                    viPham = viPham + v.javaClass.simpleName
                }
                .build(),
        )
        file.writeText("ghi trên main thread") // cố ý vi phạm
        onDispose { StrictMode.setThreadPolicy(cu) }
    }
    // endregion

    Scaffold(topBar = { TopAppBar(title = { Text("StrictMode") }) }) { inner ->
        Column(
            Modifier.padding(inner).padding(16.dp).fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Button(onClick = { file.writeText("lần nữa") }) { Text("Ghi trên main") }
            OutlinedButton(onClick = {
                scope.launch { withContext(Dispatchers.IO) { file.writeText("trên IO") } }
            }) { Text("Ghi trên Dispatchers.IO") }
            Text("Vi phạm bắt được: ${viPham.size}", style = MaterialTheme.typography.titleMedium)
            viPham.takeLast(8).forEach { Text("• $it", color = MaterialTheme.colorScheme.error) }
        }
    }
}
