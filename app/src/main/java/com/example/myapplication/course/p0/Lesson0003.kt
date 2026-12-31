package com.example.myapplication.course.p0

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
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import com.example.myapplication.course.Demo

val lesson0003Demos: List<Demo> = listOf(
    Demo("0003-logcat", "Bài 0.3 · Ghi log với Logcat") { LogcatDemoScreen() },
    Demo("0003-debugger", "Bài 0.3 · Debug giỏ hàng tính sai") { DebuggerDemoScreen() },
)

// ---------- Demo 1: Logcat ----------

private const val LOG_TAG = "LogDemo"

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun LogcatDemoScreen() {
    // Lịch sử hiển thị trên màn hình, để đối chiếu với cửa sổ Logcat
    val history = remember { mutableStateListOf<String>() }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Logcat") }) },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text("Mở Logcat, lọc tag:$LOG_TAG rồi bấm từng nút.")

            // region log-buttons
            LogButton("Log.v · Verbose (chi tiết vụn vặt)") {
                Log.v(LOG_TAG, "Verbose: nút vừa được chạm")
                history.add("V  nút vừa được chạm")
            }
            LogButton("Log.d · Debug (khi phát triển)") {
                Log.d(LOG_TAG, "Debug: số dòng đã ghi = ${history.size}")
                history.add("D  số dòng đã ghi")
            }
            LogButton("Log.i · Info (sự kiện bình thường)") {
                Log.i(LOG_TAG, "Info: người dùng mở giỏ hàng")
                history.add("I  người dùng mở giỏ hàng")
            }
            LogButton("Log.w · Warn (đáng ngờ)") {
                Log.w(LOG_TAG, "Warn: mạng chậm, đang thử lại")
                history.add("W  mạng chậm, đang thử lại")
            }
            LogButton("Log.e · Error kèm stack trace") {
                try {
                    parsePrice("45k") // cố ý sai: "45k" không phải là số
                } catch (e: NumberFormatException) {
                    // Truyền e làm tham số thứ 3 để Logcat in cả stack trace
                    Log.e(LOG_TAG, "Error: không đọc được giá", e)
                    history.add("E  không đọc được giá")
                }
            }
            // endregion

            HorizontalDivider()
            Text("Đã ghi ${history.size} dòng", style = MaterialTheme.typography.titleMedium)
            history.asReversed().take(8).forEach { line ->
                Text(line, fontFamily = FontFamily.Monospace)
            }
        }
    }
}

@Composable
private fun LogButton(label: String, onClick: () -> Unit) {
    OutlinedButton(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
        Text(label)
    }
}

// region parse-price
private fun parsePrice(text: String): Int = text.toInt()
// endregion

// ---------- Demo 2: Debugger ----------

private const val CART_TAG = "CartDemo"
private const val FREE_SHIP_FROM = 200_000
private const val SHIP_FEE = 30_000

internal data class CartItem(val name: String, val price: Int, val quantity: Int)

private val sampleCart = listOf(
    CartItem("Cà phê sữa", price = 45_000, quantity = 2),
    CartItem("Bánh mì", price = 25_000, quantity = 3),
    CartItem("Trà sữa", price = 35_000, quantity = 1),
)

// region calculate-subtotal
// Hai hàm dưới đây có lỗi CỐ Ý để bạn tập debug.
internal fun calculateSubtotal(items: List<CartItem>): Int {
    var sum = 0
    for (i in 0 until items.size - 1) {
        val item = items[i]
        sum += item.price * item.quantity
    }
    return sum
}

internal fun shippingFee(subtotal: Int): Int {
    return if (subtotal > FREE_SHIP_FROM) 0 else SHIP_FEE
}
// endregion

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DebuggerDemoScreen() {
    var result by remember { mutableStateOf("Chưa tính. Bấm nút bên dưới.") }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Giỏ hàng (có lỗi)") }) },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            sampleCart.forEach { item ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text("${item.name} × ${item.quantity}")
                    Text("${item.price * item.quantity} đ")
                }
            }
            HorizontalDivider()
            Text("Miễn phí ship cho đơn từ $FREE_SHIP_FROM đ (phí ship $SHIP_FEE đ)")

            Button(
                // region cart-click
                onClick = {
                    val subtotal = calculateSubtotal(sampleCart)
                    val ship = shippingFee(subtotal)
                    result = "Tiền hàng: $subtotal đ\nPhí ship: $ship đ\nTổng: ${subtotal + ship} đ"
                },
                // endregion
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text("Tính tổng")
            }
            Text(result, style = MaterialTheme.typography.titleLarge)

            OutlinedButton(
                onClick = {
                    Log.d(CART_TAG, "cart = $sampleCart")
                    val subtotal = calculateSubtotal(sampleCart)
                    Log.w(CART_TAG, "subtotal = $subtotal, số món = ${sampleCart.size}")
                    val expected = sampleCart.sumOf { it.price * it.quantity }
                    if (subtotal != expected) {
                        Log.e(CART_TAG, "Sai tiền hàng! mong đợi $expected, nhận $subtotal")
                    }
                },
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text("Log")
            }
        }
    }
}
