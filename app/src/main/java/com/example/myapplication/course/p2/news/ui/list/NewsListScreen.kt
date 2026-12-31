package com.example.myapplication.course.p2.news.ui.list

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.myapplication.course.p2.news.domain.Article
import com.example.myapplication.course.p2.news.ui.ArticleCard
import com.example.myapplication.course.p2.news.ui.ErrorState
import com.example.myapplication.course.p2.news.ui.LoadingState

@Composable
fun NewsListRoute(
    viewModel: NewsListViewModel,
    onArticleClick: (String) -> Unit,
    onSettingsClick: () -> Unit,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    NewsListScreen(
        state = state,
        onArticleClick = onArticleClick,
        onSettingsClick = onSettingsClick,
        onRefresh = viewModel::refresh,
        onToggleFavorite = viewModel::toggleFavorite,
        onFilterChange = viewModel::showFavoritesOnly,
        onErrorShown = viewModel::errorShown,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NewsListScreen(
    state: NewsListUiState,
    onArticleClick: (String) -> Unit,
    onSettingsClick: () -> Unit,
    onRefresh: () -> Unit,
    onToggleFavorite: (Article) -> Unit,
    onFilterChange: (Boolean) -> Unit,
    onErrorShown: () -> Unit,
) {
    // region snackbar
    val snackbar = remember { SnackbarHostState() }
    // Có tin cũ để xem thì lỗi chỉ là một dòng Snackbar, không chiếm cả màn hình
    val snackbarMessage = state.errorMessage?.takeIf { state.articles.isNotEmpty() }
    LaunchedEffect(snackbarMessage) {
        if (snackbarMessage != null) {
            snackbar.showSnackbar(snackbarMessage)
            onErrorShown()
        }
    }
    // endregion
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Tin tức") },
                actions = {
                    IconButton(onClick = onSettingsClick) {
                        Icon(Icons.Filled.Settings, contentDescription = "Cài đặt")
                    }
                },
            )
        },
        snackbarHost = { SnackbarHost(snackbar) },
    ) { innerPadding ->
        Column(Modifier.fillMaxSize().padding(innerPadding)) {
            Row(Modifier.padding(horizontal = 16.dp), Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = !state.favoritesOnly,
                    onClick = { onFilterChange(false) },
                    label = { Text("Tất cả") },
                )
                FilterChip(
                    selected = state.favoritesOnly,
                    onClick = { onFilterChange(true) },
                    label = { Text("Yêu thích") },
                )
            }
            // region pulltorefresh
            PullToRefreshBox(
                isRefreshing = state.isRefreshing,
                onRefresh = onRefresh,
                modifier = Modifier.fillMaxSize(),
            ) {
                val error = state.errorMessage
                when {
                    state.articles.isNotEmpty() -> LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        items(state.articles, key = { it.id }) { article ->
                            ArticleCard(
                                article = article,
                                onClick = { onArticleClick(article.id) },
                                onToggleFavorite = { onToggleFavorite(article) },
                                modifier = Modifier.animateItem(),
                            )
                        }
                    }
                    state.isLoadingCache || (state.isRefreshing && !state.favoritesOnly) -> LoadingState()
                    error != null && !state.favoritesOnly -> ErrorState(error, onRefresh)
                    // Phải cuộn được thì cử chỉ kéo xuống mới tới được PullToRefreshBox
                    else -> Column(
                        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text(if (state.favoritesOnly) "Chưa có bài yêu thích." else "Chưa có tin. Kéo xuống để tải.")
                    }
                }
            }
            // endregion
        }
    }
}
