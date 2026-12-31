package com.example.myapplication.course.p3.testing05

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconToggleButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

// region tags
/** Tag chỉ dành cho test; khai báo một chỗ để app và test không gõ lệch nhau. */
object CitySearchTags {
    const val FIELD = "city-field"
    const val LIST = "city-list"
    const val LOADING = "city-loading"
    const val NAME = "city-name"
    fun row(id: Int) = "city-row-$id"
}
// endregion

// region route
@Composable
fun CitySearchRoute(viewModel: CitySearchViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    CitySearchScreen(
        query = viewModel.query,
        state = state,
        onQueryChange = viewModel::onQueryChange,
        onToggleFavorite = viewModel::onToggleFavorite,
        onRetry = viewModel::onRetry,
    )
}
// endregion

// region screen
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CitySearchScreen(
    query: String,
    state: CitySearchUiState,
    onQueryChange: (String) -> Unit,
    onToggleFavorite: (Int) -> Unit,
    onRetry: () -> Unit,
) {
    Scaffold(topBar = { TopAppBar(title = { Text("Tìm thành phố") }) }) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {
            OutlinedTextField(
                value = query,
                onValueChange = onQueryChange,
                label = { Text("Tên thành phố") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .testTag(CitySearchTags.FIELD),
            )
            when (state) {
                CitySearchUiState.Loading -> Centered {
                    CircularProgressIndicator(
                        Modifier
                            .testTag(CitySearchTags.LOADING)
                            .semantics { contentDescription = "Đang tìm" },
                    )
                }

                is CitySearchUiState.Empty -> Centered { Text("Không có thành phố nào khớp “${state.query}”") }

                CitySearchUiState.Error -> Centered {
                    Text("Không tải được danh sách")
                    Button(onClick = onRetry) { Text("Thử lại") }
                }

                is CitySearchUiState.Content -> LazyColumn(Modifier.testTag(CitySearchTags.LIST)) {
                    items(state.rows, key = { it.city.id }) { row ->
                        CityItem(row, onToggleFavorite)
                        HorizontalDivider()
                    }
                }
            }
        }
    }
}
// endregion

// region item
@Composable
private fun CityItem(row: CityRow, onToggleFavorite: (Int) -> Unit) {
    ListItem(
        headlineContent = { Text(row.city.name, Modifier.testTag(CitySearchTags.NAME)) },
        supportingContent = { Text(row.city.country) },
        trailingContent = {
            IconToggleButton(checked = row.favorite, onCheckedChange = { onToggleFavorite(row.city.id) }) {
                Icon(
                    if (row.favorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                    contentDescription = "Yêu thích ${row.city.name}",
                )
            }
        },
        // ListItem đã tự gộp tên và quốc gia thành một node để TalkBack đọc một lượt.
        // Nút tim bấm được nên vẫn là node riêng.
        modifier = Modifier.testTag(CitySearchTags.row(row.city.id)),
    )
}
// endregion

@Composable
private fun Centered(content: @Composable () -> Unit) {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) { content() }
    }
}
