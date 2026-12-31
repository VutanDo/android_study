package com.example.myapplication.course.p2.flow

import android.content.Context
import android.content.SharedPreferences
import android.util.Log
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.edit
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.distinctUntilChanged

// region callback-flow
fun SharedPreferences.intFlow(key: String, default: Int): Flow<Int> = callbackFlow {
    val listener = SharedPreferences.OnSharedPreferenceChangeListener { prefs, changed ->
        if (changed == key) trySend(prefs.getInt(key, default))
    }
    Log.d("Lesson0203", "đăng ký listener")
    registerOnSharedPreferenceChangeListener(listener)
    trySend(getInt(key, default)) // giá trị hiện tại, để người nghe không phải chờ

    awaitClose { // chạy khi collector bị hủy: bắt buộc gỡ listener
        Log.d("Lesson0203", "gỡ listener")
        unregisterOnSharedPreferenceChangeListener(listener)
    }
}.distinctUntilChanged()
// endregion

private const val KEY = "cups"

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CallbackFlowDemo() {
    val context = LocalContext.current
    val prefs = remember(context) { context.getSharedPreferences("lesson0203", Context.MODE_PRIVATE) }
    val flow = remember(prefs) { prefs.intFlow(KEY, default = 5) }
    val cups by flow.collectAsStateWithLifecycle(initialValue = 5)

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = { TopAppBar(title = { Text("callbackFlow") }) },
    ) { innerPadding ->
        Column(
            Modifier.padding(innerPadding).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text("Số ly đã bán (lưu trong SharedPreferences)")
            Text("$cups", style = MaterialTheme.typography.displayMedium)
            // Nút chỉ ghi vào SharedPreferences; màn hình đổi là nhờ listener trong Flow.
            Button(onClick = { prefs.edit { putInt(KEY, prefs.getInt(KEY, 5) + 1) } }) {
                Text("Bán thêm 1 ly")
            }
        }
    }
}
