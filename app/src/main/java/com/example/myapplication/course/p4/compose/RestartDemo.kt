package com.example.myapplication.course.p4.compose

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun RestartDemo() {
    var tick by remember { mutableIntStateOf(0) }
    val shared = remember { MutableUser("An") }
    fun next() {
        shared.name = "An ${tick + 1}" // Compose không hề biết dòng này
        tick++
    }
    // Mở màn hình là đã có sẵn 3 lần recomposition để xem
    LaunchedEffect(Unit) {
        repeat(3) {
            withFrameNanos { }
            next()
        }
    }

    Scaffold { insets ->
        Column(
            Modifier.fillMaxSize().padding(insets).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text("Ai phải chạy lại?", style = MaterialTheme.typography.titleLarge)
            RestartScene(tick, shared) { label, runs, shown ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Column {
                        Text(label)
                        Text("đang hiện: $shown", style = MaterialTheme.typography.bodySmall)
                    }
                    Text("$runs lần", style = MaterialTheme.typography.titleMedium)
                }
            }
            Button(onClick = ::next) { Text("Recompose cha") }
        }
    }
}
