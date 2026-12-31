package com.example.myapplication.course.p3.effects

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

// region direct
@Composable
private fun DirectHint(listState: LazyListState) {
    val runs = remember { intArrayOf(0) }
    val showHint = listState.firstVisibleItemIndex > 0 // đọc thẳng: mỗi lần index đổi là chạy lại
    SideEffect { runs[0]++ }
    Text("Đọc thẳng: hiện nút = $showHint, composition thứ ${runs[0] + 1}")
}
// endregion

// region derived
@Composable
private fun DerivedHint(listState: LazyListState) {
    val runs = remember { intArrayOf(0) }
    val showHint by remember(listState) {
        derivedStateOf { listState.firstVisibleItemIndex > 0 } // chỉ báo khi true/false đổi
    }
    SideEffect { runs[0]++ }
    Text("derivedStateOf: hiện nút = $showHint, composition thứ ${runs[0] + 1}")
}
// endregion

// region remember-key
@Composable
private fun FilterSummary(numbers: List<Int>) {
    var onlyEven by remember { mutableStateOf(false) }
    var redraws by remember { mutableIntStateOf(0) }
    val computations = remember { intArrayOf(0) }

    // Đầu vào đổi thì kết quả cũng đổi: chỉ cần cache bằng remember(key)
    val filtered = remember(numbers, onlyEven) {
        computations[0]++
        if (onlyEven) numbers.filter { it % 2 == 0 } else numbers
    }

    Text("remember(key): ${filtered.size} dòng, đã lọc ${computations[0]} lần, vẽ lại $redraws lần")
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedButton(onClick = { onlyEven = !onlyEven }) { Text("Lọc số chẵn") }
        OutlinedButton(onClick = { redraws++ }) { Text("Vẽ lại") }
    }
}
// endregion

@Composable
fun DerivedStateDemo() {
    val listState = rememberLazyListState(initialFirstVisibleItemIndex = 3)
    val numbers = remember { (1..60).toList() }

    EffectScaffold("derivedStateOf") {
        DirectHint(listState)
        DerivedHint(listState)
        HorizontalDivider()
        FilterSummary(numbers)
        HorizontalDivider()
        LazyColumn(state = listState, modifier = Modifier.fillMaxWidth().weight(1f)) {
            items(numbers.size, key = { numbers[it] }) { index ->
                Text(
                    "Dòng ${numbers[index]}",
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier.height(48.dp).padding(top = 12.dp),
                )
            }
        }
    }
}
