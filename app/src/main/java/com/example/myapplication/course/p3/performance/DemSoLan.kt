package com.example.myapplication.course.p3.performance

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.text.font.FontWeight

// region counter
/** Ô nhớ thường (không phải State): tăng nó không làm gì recompose thêm. */
class SoLan {
    var n = 0
}

/**
 * Trả về số lần composable GỌI hàm này đã chạy. Chỉ dùng để học và soi lỗi:
 * ghi vào biến trong lúc composition là side-effect, không đưa vào code thật.
 */
@Composable
fun demSoLanChay(): Int {
    val dem = remember { SoLan() }
    dem.n++
    return dem.n
}
// endregion

@Composable
fun NhanSoLan(ten: String, soLan: Int) {
    Text(
        "$ten ×$soLan",
        color = if (soLan > 1) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
        fontWeight = FontWeight.Bold,
    )
}
