package com.example.myapplication.course.p4.compose

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private fun runAll(): List<Pair<String, List<String>>> = listOf(
    "1. Cách ly" to isolationExperiment(),
    "2. Ảnh chụp" to timeTravelExperiment(),
    "3. Xung đột" to conflictExperiment(),
    "4. Cùng ghi 11" to conflictExperiment(secondAdds = 1),
    "5. Có merge policy" to conflictExperiment(SumPolicy),
    "6. 4 thread × 1000" to listOf(
        "ghi thẳng: ${plainIncrements()}",
        "có khóa: ${lockedIncrements()}",
    ),
)

@Composable
fun SnapshotDemo() {
    var round by remember { mutableIntStateOf(1) }
    var results by remember { mutableStateOf(emptyList<Pair<String, List<String>>>()) }
    // Chạy thí nghiệm ngoài composition, trên thread nền
    LaunchedEffect(round) { results = withContext(Dispatchers.Default) { runAll() } }

    Scaffold { insets ->
        Column(
            Modifier.fillMaxSize().padding(insets).padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text("Thí nghiệm Snapshot (lần $round)", style = MaterialTheme.typography.titleLarge)
            results.forEach { (title, lines) ->
                Column {
                    Text(title, style = MaterialTheme.typography.titleMedium)
                    lines.forEach { Text(it, fontFamily = FontFamily.Monospace) }
                }
            }
            Button(onClick = { round++ }) { Text("Chạy lại") }
        }
    }
}
