package com.example.myapplication.course.p3.effects

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay

// region ticker
/** Một nguồn kiểu callback, như cảm biến hay SDK bên ngoài: đăng ký thì phải gỡ. */
class PriceTicker {
    fun interface Listener {
        fun onPrice(price: Int)
    }

    private val listeners = mutableListOf<Listener>()
    var price = 100
        private set
    val listenerCount: Int get() = listeners.size

    fun addListener(listener: Listener) {
        listeners += listener
        listener.onPrice(price)
    }

    fun removeListener(listener: Listener) {
        listeners -= listener
    }

    fun tick() {
        price++
        listeners.toList().forEach { it.onPrice(price) }
    }
}
// endregion

// region good
@Composable
private fun PriceWidget(ticker: PriceTicker, log: EffectLog) {
    var price by remember { mutableIntStateOf(0) }

    DisposableEffect(ticker) {
        val listener = PriceTicker.Listener { price = it }
        ticker.addListener(listener)
        log.add("đăng ký, đang có ${ticker.listenerCount}")

        onDispose { // chạy khi widget rời màn hình, hoặc khi ticker đổi
            ticker.removeListener(listener)
            log.add("gỡ, còn ${ticker.listenerCount}")
        }
    }

    Text("Giá: $price", style = MaterialTheme.typography.headlineMedium)
}
// endregion

// region leaky
@Composable
private fun LeakyPriceWidget(ticker: PriceTicker, log: EffectLog) {
    var price by remember { mutableIntStateOf(0) }

    LaunchedEffect(ticker) { // SAI: không ai gỡ listener
        ticker.addListener { price = it }
        log.add("đăng ký, đang có ${ticker.listenerCount}")
    }

    Text("Giá: $price", style = MaterialTheme.typography.headlineMedium)
}
// endregion

@Composable
fun DisposableDemo() {
    val log = rememberEffectLog()
    val ticker = remember { PriceTicker() }
    var visible by remember { mutableStateOf(true) }
    var leaky by remember { mutableStateOf(false) }
    var listeners by remember { mutableIntStateOf(0) }

    LaunchedEffect(ticker) {
        while (true) {
            delay(1_000)
            ticker.tick()
            listeners = ticker.listenerCount
        }
    }

    EffectScaffold("DisposableEffect") {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Switch(checked = leaky, onCheckedChange = { leaky = it })
            Text(if (leaky) "Bản rò rỉ (quên gỡ)" else "Bản đúng (có onDispose)")
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = { visible = !visible }) { Text(if (visible) "Ẩn widget" else "Hiện widget") }
            OutlinedButton(onClick = { ticker.tick(); listeners = ticker.listenerCount }) { Text("Đổi giá") }
        }
        if (visible) {
            if (leaky) LeakyPriceWidget(ticker, log) else PriceWidget(ticker, log)
        }
        Text("Ticker đang giữ $listeners listener", style = MaterialTheme.typography.titleMedium)
        LogPanel(log)
    }
}
