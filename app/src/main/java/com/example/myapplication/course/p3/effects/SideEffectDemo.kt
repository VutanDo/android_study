package com.example.myapplication.course.p3.effects

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.unit.dp

// region sdk
/** Đóng vai SDK analytics: object thường, Compose không biết gì về nó. */
class FakeAnalytics {
    var userPlan: String = "chưa đặt"
        private set
    var writes: Int = 0
        private set

    fun setUserPlan(plan: String) {
        userPlan = plan
        writes++
    }

    fun describe() = "SDK đang giữ gói: $userPlan (đã ghi $writes lần)"
}
// endregion

// region publish
@Composable
private fun PlanBanner(plan: String, redraws: Int, analytics: FakeAnalytics) {
    SideEffect { // chạy sau MỖI lần PlanBanner được (re)compose thành công
        analytics.setUserPlan(plan)
    }
    Text("Gói: $plan · vẽ lại $redraws lần", style = MaterialTheme.typography.titleMedium)
}
// endregion

@Composable
fun SideEffectDemo() {
    val analytics = remember { FakeAnalytics() }
    var plan by remember { mutableStateOf("miễn phí") }
    var redraws by remember { mutableIntStateOf(0) }
    var reading by remember { mutableStateOf("…") }

    LaunchedEffect(Unit) { reading = analytics.describe() }

    EffectScaffold("SideEffect") {
        PlanBanner(plan, redraws, analytics)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = { plan = if (plan == "miễn phí") "cao cấp" else "miễn phí" }) { Text("Đổi gói") }
            OutlinedButton(onClick = { redraws++ }) { Text("Vẽ lại") }
        }
        OutlinedButton(onClick = { reading = analytics.describe() }) { Text("Đọc SDK") }
        Text(reading)
    }
}
