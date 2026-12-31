package com.example.myapplication.course.p2.flow

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import kotlinx.coroutines.Dispatchers

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchDemo(viewModel: SearchViewModel = viewModel { SearchViewModel() }) {
    // region collect
    // Chữ trong ô nhập phải về ngay, nên collect trên Main.immediate (xem bài 2.1).
    val query by viewModel.query.collectAsStateWithLifecycle(context = Dispatchers.Main.immediate)
    val inStockOnly by viewModel.inStockOnly.collectAsStateWithLifecycle()
    val searchCount by viewModel.searchCount.collectAsStateWithLifecycle()
    val result by viewModel.result.collectAsStateWithLifecycle()
    // endregion

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = { TopAppBar(title = { Text("Tìm món") }) },
    ) { innerPadding ->
        Column(
            Modifier.padding(innerPadding).imePadding().padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            OutlinedTextField(
                value = query,
                onValueChange = viewModel::onQueryChange,
                label = { Text("Tên món") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
            Row(
                Modifier.toggleable(
                    value = inStockOnly,
                    role = Role.Switch,
                    onValueChange = viewModel::onInStockOnlyChange,
                ),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("Chỉ món còn hàng", Modifier.weight(1f))
                Switch(checked = inStockOnly, onCheckedChange = null)
            }
            Text("Đã gọi repository: $searchCount lần", style = MaterialTheme.typography.bodySmall)
            // region render
            when (val current = result) {
                SearchResult.Loading -> LinearProgressIndicator(Modifier.fillMaxWidth())
                is SearchResult.Failure -> Text(current.message, color = MaterialTheme.colorScheme.error)
                is SearchResult.Success ->
                    if (current.products.isEmpty()) {
                        Text("Không có món nào")
                    } else {
                        LazyColumn {
                            items(current.products, key = { it.name }) { product ->
                                ListItem(
                                    headlineContent = { Text(product.name) },
                                    supportingContent = {
                                        Text(if (product.inStock) "Còn hàng" else "Hết hàng")
                                    },
                                )
                            }
                        }
                    }
            }
            // endregion
        }
    }
}
