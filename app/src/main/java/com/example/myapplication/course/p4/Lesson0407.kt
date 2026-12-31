package com.example.myapplication.course.p4

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.myapplication.course.Demo
import com.example.myapplication.course.p4.capstone.ExpenseViewModel
import com.example.myapplication.course.p4.capstone.SyncState
import com.example.myapplication.course.p4.shared.formatVnd

/** Bài 4.7: 🛠 Capstone. */
val lesson0407Demos: List<Demo> = listOf(
    Demo("0407-capstone-skeleton", "4.7 · Khung đồ án: chi tiêu offline-first") { CapstoneSkeletonDemo() },
)

// region screen
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CapstoneSkeletonDemo(viewModel: ExpenseViewModel = viewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(topBar = { TopAppBar(title = { Text("Chi tiêu (bản khung)") }) }) { padding ->
        LazyColumn(Modifier.padding(padding).fillMaxSize()) {
            item {
                Text(
                    "Tổng: ${formatVnd(state.total)}",
                    Modifier.padding(horizontal = 16.dp),
                    style = MaterialTheme.typography.headlineSmall,
                )
                Text(
                    state.categories.joinToString("  ·  ") { (name, sum) -> "$name ${formatVnd(sum)}" },
                    Modifier.padding(horizontal = 16.dp),
                )
                Row(
                    Modifier
                        .fillMaxWidth()
                        .toggleable(state.online, role = Role.Switch, onValueChange = viewModel::setOnline)
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("Giả lập có mạng · ${state.pendingCount} khoản chờ gửi", Modifier.weight(1f))
                    Switch(checked = state.online, onCheckedChange = null)
                }
                Row(Modifier.padding(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(onClick = viewModel::addSample) { Text("Thêm trà đá") }
                    OutlinedButton(onClick = viewModel::sync) { Text("Đồng bộ") }
                }
                state.message?.let { Text(it, Modifier.padding(16.dp)) }
                HorizontalDivider(Modifier.padding(top = 8.dp))
            }
            items(state.expenses, key = { it.id }) { expense ->
                ListItem(
                    headlineContent = { Text(expense.title) },
                    supportingContent = {
                        val status = if (expense.syncState == SyncState.PENDING) "Chờ gửi" else "Đã đồng bộ"
                        Text("${expense.category} · $status")
                    },
                    trailingContent = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(formatVnd(expense.amount))
                            IconButton(onClick = { viewModel.delete(expense.id) }) {
                                Icon(Icons.Filled.Delete, contentDescription = "Xóa ${expense.title}")
                            }
                        }
                    },
                )
                HorizontalDivider()
            }
        }
    }
}
// endregion
