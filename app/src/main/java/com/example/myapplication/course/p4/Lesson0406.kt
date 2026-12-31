package com.example.myapplication.course.p4

import android.os.Build
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.myapplication.course.Demo
import com.example.myapplication.course.p4.shared.AmountResult
import com.example.myapplication.course.p4.shared.PlatformInfo
import com.example.myapplication.course.p4.shared.formatVnd
import com.example.myapplication.course.p4.shared.greeting
import com.example.myapplication.course.p4.shared.parseAmount

/** Bài 4.6: Kotlin Multiplatform. */
val lesson0406Demos: List<Demo> = listOf(
    Demo("0406-shared-logic", "4.6 · Logic chia sẻ được") { SharedLogicDemo() },
)

// region android-side
/** Phần riêng của Android: được phép dùng android.os.Build. */
private class AndroidPlatformInfo : PlatformInfo {
    override val name = "Android API ${Build.VERSION.SDK_INT}"
}
// endregion

// region screen
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SharedLogicDemo() {
    var input by rememberSaveable { mutableStateOf("45k") }
    val result = parseAmount(input) // logic chung: không biết gì về Compose hay Android

    Scaffold(topBar = { TopAppBar(title = { Text("Logic chia sẻ được") }) }) { padding ->
        Column(
            Modifier.padding(padding).fillMaxSize().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(greeting(AndroidPlatformInfo()), style = MaterialTheme.typography.titleMedium)
            OutlinedTextField(
                value = input,
                onValueChange = { input = it },
                label = { Text("Số tiền") },
                isError = result is AmountResult.Invalid,
                supportingText = {
                    Text(
                        when (result) {
                            is AmountResult.Valid -> "Hiểu là ${formatVnd(result.amount)}"
                            is AmountResult.Invalid -> result.reason
                        },
                    )
                },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
            HorizontalDivider()
            Text("Vài trường hợp chạy qua cùng hàm đó:", style = MaterialTheme.typography.titleSmall)
            listOf("45000", "1.200.000", "0", "12a", "").forEach { sample ->
                val text = when (val r = parseAmount(sample)) {
                    is AmountResult.Valid -> formatVnd(r.amount)
                    is AmountResult.Invalid -> r.reason
                }
                Text("\"$sample\"  →  $text")
            }
        }
    }
}
// endregion
