package com.example.myapplication.course.p2.news.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle

// region route
/** "Route": nối ViewModel với màn hình. Màn hình bên dưới không biết ViewModel tồn tại. */
@Composable
fun HeadlinesRoute(viewModel: HeadlinesViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    HeadlinesScreen(state = state, onRetry = viewModel::load)
}
// endregion

// region screen
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HeadlinesScreen(state: HeadlinesUiState, onRetry: () -> Unit) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Tin tức") },
                actions = {
                    IconButton(onClick = onRetry) {
                        Icon(Icons.Filled.Refresh, contentDescription = "Tải lại")
                    }
                },
            )
        },
    ) { innerPadding ->
        val modifier = Modifier.fillMaxSize().padding(innerPadding)
        // sealed interface: thiếu một nhánh là trình biên dịch báo lỗi
        when (state) {
            HeadlinesUiState.Loading -> LoadingState(modifier)
            is HeadlinesUiState.Error -> ErrorState(state.message, onRetry, modifier)
            is HeadlinesUiState.Success -> LazyColumn(
                modifier = modifier,
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                items(state.articles, key = { it.id }) { article ->
                    ArticleCard(article, onClick = {}) // bài 2.10 nối sang màn chi tiết
                }
            }
        }
    }
}
// endregion
