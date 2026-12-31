package com.example.myapplication.course.p2.cafe

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.scopes.ActivityRetainedScoped
import dagger.hilt.android.scopes.ViewModelScoped
import java.util.concurrent.atomic.AtomicInteger
import javax.inject.Inject
import javax.inject.Singleton

// region trackers
private val nextNumber = AtomicInteger()

/** Mỗi object nhận một số riêng lúc được tạo: cùng số nghĩa là cùng object. */
abstract class Numbered {
    val number: Int = nextNumber.incrementAndGet()
}

@Singleton
class AppTracker @Inject constructor() : Numbered()

@ActivityRetainedScoped
class ActivityTracker @Inject constructor() : Numbered()

@ViewModelScoped
class ScreenTracker @Inject constructor() : Numbered()

class UnscopedTracker @Inject constructor() : Numbered()

/** Xin mỗi loại HAI lần để xem Hilt đưa lại object cũ hay tạo mới. */
@HiltViewModel
class ScopeViewModel @Inject constructor(
    app1: AppTracker, app2: AppTracker,
    activity1: ActivityTracker, activity2: ActivityTracker,
    screen1: ScreenTracker, screen2: ScreenTracker,
    plain1: UnscopedTracker, plain2: UnscopedTracker,
) : ViewModel() {
    val rows: List<Pair<String, String>> = listOf(
        "@Singleton" to "#${app1.number} và #${app2.number}",
        "@ActivityRetainedScoped" to "#${activity1.number} và #${activity2.number}",
        "@ViewModelScoped" to "#${screen1.number} và #${screen2.number}",
        "Không scope" to "#${plain1.number} và #${plain2.number}",
    )
}
// endregion

// region scopes_demo
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScopesDemo() {
    // Hai key khác nhau -> hai ViewModel khác nhau trong cùng một Activity.
    val first: ScopeViewModel = hiltViewModel(key = "lesson0207-A")
    val second: ScopeViewModel = hiltViewModel(key = "lesson0207-B")

    Scaffold(topBar = { TopAppBar(title = { Text("Ai dùng chung object nào?") }) }) { padding ->
        Column(
            Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text("Số giống nhau = cùng một object.", style = MaterialTheme.typography.bodyLarge)
            ScopeCard("ViewModel A", first.rows)
            ScopeCard("ViewModel B", second.rows)
        }
    }
}
// endregion

@Composable
private fun ScopeCard(title: String, rows: List<Pair<String, String>>) {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(title, style = MaterialTheme.typography.titleLarge)
            rows.forEach { (scope, numbers) ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(scope)
                    Text(numbers, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
