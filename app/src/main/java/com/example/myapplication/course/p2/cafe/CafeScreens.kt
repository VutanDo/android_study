package com.example.myapplication.course.p2.cafe

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel

// Trong app thật container nằm trong class Application; ở đây demo tự giữ để không đụng app chung.
private val manualContainer by lazy { ManualCafeContainer() }

// region manual_demo
@Composable
fun ManualCafeDemo() {
    // Lambda này là "công thức" để tạo ViewModel; chỉ chạy khi ViewModel chưa tồn tại.
    val viewModel: CafeViewModel = viewModel(key = "lesson0207-manual") {
        manualContainer.cafeViewModel()
    }
    CafeRoute("DI thủ công", "Lắp bằng tay trong ManualCafeContainer", viewModel)
}
// endregion

// region hilt_demo
@Composable
fun HiltCafeDemo(viewModel: CafeViewModel = hiltViewModel()) {
    CafeRoute("Hilt", "Hilt tự tạo CafeViewModel và các dependency", viewModel)
}
// endregion

@Composable
private fun CafeRoute(title: String, note: String, viewModel: CafeViewModel) {
    val orders by viewModel.orders.collectAsStateWithLifecycle()
    CafeScreen(title, note, viewModel.greeting, orders, onOrder = viewModel::order)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CafeScreen(
    title: String,
    note: String,
    greeting: String,
    orders: List<CoffeeOrder>,
    onOrder: (String) -> Unit,
) {
    Scaffold(topBar = { TopAppBar(title = { Text("Quán cà phê · $title") }) }) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {
            Column(Modifier.padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(greeting, style = MaterialTheme.typography.headlineSmall)
                Text(note, style = MaterialTheme.typography.bodyMedium)
                Button(onClick = { onOrder("Cà phê sữa đá") }, modifier = Modifier.fillMaxWidth()) {
                    Text("Thêm cà phê sữa")
                }
                OutlinedButton(onClick = { onOrder("Trà đào") }, modifier = Modifier.fillMaxWidth()) {
                    Text("Thêm trà đào")
                }
                Text("Đơn đã gọi: ${orders.size}", style = MaterialTheme.typography.titleMedium)
            }
            LazyColumn(contentPadding = PaddingValues(bottom = 16.dp)) {
                items(orders, key = { it.id }) { order ->
                    ListItem(
                        headlineContent = { Text("#${order.id} ${order.drink}") },
                        supportingContent = { Text("Gọi lúc ${order.time}") },
                    )
                    HorizontalDivider()
                }
            }
        }
    }
}
