package com.example.myapplication.course.p3.effects

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay

private val QUOTES = listOf(
    "Làm cho chạy, làm cho đúng, rồi mới làm cho nhanh.",
    "Code được đọc nhiều hơn được viết.",
    "Đặt tên tốt đỡ được một dòng comment.",
)

// region suspend
@Composable
private fun rememberQuote(id: Int, log: EffectLog): State<String> =
    produceState(initialValue = "đang tải…", id) { // id đổi: hủy producer cũ, chạy producer mới
        value = "đang tải…" // State cũ được giữ lại, nên tự đặt lại trạng thái chờ
        log.add("tải câu $id")
        delay(800)
        value = QUOTES[id % QUOTES.size]
    }
// endregion

// region callback
@Composable
private fun rememberPrice(ticker: PriceTicker, log: EffectLog): State<Int> =
    produceState(initialValue = 0, ticker) {
        val listener = PriceTicker.Listener { value = it }
        ticker.addListener(listener)
        awaitDispose { // đóng vai onDispose của DisposableEffect
            ticker.removeListener(listener)
            log.add("produceState đã gỡ listener")
        }
    }
// endregion

@Composable
fun ProduceStateDemo() {
    val log = rememberEffectLog()
    val ticker = remember { PriceTicker() }
    var id by remember { mutableIntStateOf(0) }
    val quote by rememberQuote(id, log)
    val price by rememberPrice(ticker, log)

    LaunchedEffect(ticker) {
        while (true) {
            delay(1_000)
            ticker.tick()
        }
    }

    EffectScaffold("produceState") {
        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp)) {
                Text("Câu số $id (nguồn suspend)", style = MaterialTheme.typography.labelLarge)
                Text(quote, style = MaterialTheme.typography.titleMedium)
            }
        }
        Button(onClick = { id++ }) { Text("Câu khác") }
        Text("Giá từ nguồn callback: $price", style = MaterialTheme.typography.titleMedium)
        LogPanel(log)
    }
}
