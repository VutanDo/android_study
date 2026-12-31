package com.example.myapplication.course.p3.paging

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.horizontalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.paging.LoadState
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import androidx.paging.compose.itemKey

@Composable
fun PagingDemo(viewModel: PagingViewModel = viewModel()) {
    // region collect
    val articles = viewModel.articles.collectAsLazyPagingItems()
    // endregion
    val requests by viewModel.requests.collectAsStateWithLifecycle()
    val onlyKotlin by viewModel.onlyKotlin.collectAsStateWithLifecycle()
    val faults by viewModel.faults.collectAsStateWithLifecycle()

    Scaffold(Modifier.fillMaxSize()) { padding ->
        Column(Modifier.padding(padding)) {
            Column(Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                Text("Đã nạp ${articles.itemCount} bài · $requests lần gọi server")
                Row(
                    Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    FilterChip(
                        selected = faults.nextPages,
                        onClick = { viewModel.setFaults(faults.copy(nextPages = !faults.nextPages)) },
                        label = { Text("Lỗi trang sau") },
                    )
                    FilterChip(
                        selected = faults.firstPage,
                        onClick = { viewModel.setFaults(faults.copy(firstPage = !faults.firstPage)) },
                        label = { Text("Lỗi trang đầu") },
                    )
                    FilterChip(
                        selected = onlyKotlin,
                        onClick = { viewModel.setOnlyKotlin(!onlyKotlin) },
                        label = { Text("Chỉ Kotlin") },
                    )
                    TextButton(onClick = { articles.refresh() }) { Text("Làm mới") }
                }
            }
            HorizontalDivider()
            ArticleList(articles)
        }
    }
}

// region list
@Composable
private fun ArticleList(articles: LazyPagingItems<Article>) {
    val refresh = articles.loadState.refresh
    // Chưa có gì để xem: trạng thái chiếm cả màn hình.
    if (articles.itemCount == 0 && refresh is LoadState.Loading) {
        Centered(Modifier.fillMaxSize()) { CircularProgressIndicator() }
        return
    }
    if (articles.itemCount == 0 && refresh is LoadState.Error) {
        Centered(Modifier.fillMaxSize()) { ErrorRow(refresh.error, onRetry = articles::retry) }
        return
    }
    // Làm mới thất bại nhưng còn dữ liệu cũ: báo phía trên, đừng xóa danh sách.
    // (Đặt ngoài LazyColumn: item chèn lên đầu dễ nằm khuất phía trên vùng nhìn.)
    if (refresh is LoadState.Error) ErrorRow(refresh.error, onRetry = articles::retry)
    LazyColumn(Modifier.fillMaxSize()) {
        items(count = articles.itemCount, key = articles.itemKey { it.id }) { index ->
            val article = articles[index] ?: return@items // articles[i] báo Paging "đã xem tới i"
            ListItem(
                headlineContent = { Text(article.title) },
                supportingContent = { Text(article.topic) },
            )
        }
        item(key = "append-state") {
            when (val append = articles.loadState.append) {
                is LoadState.Loading -> Centered(Modifier.fillMaxWidth()) { CircularProgressIndicator() }
                is LoadState.Error -> ErrorRow(append.error, onRetry = articles::retry)
                is LoadState.NotLoading ->
                    if (append.endOfPaginationReached) {
                        Centered(Modifier.fillMaxWidth()) { Text("Đã hết bài") }
                    }
            }
        }
    }
}
// endregion

@Composable
private fun ErrorRow(error: Throwable, onRetry: () -> Unit) {
    Column(
        Modifier.fillMaxWidth().padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(error.message ?: "Lỗi không rõ", color = MaterialTheme.colorScheme.error)
        Button(onClick = onRetry) { Text("Thử lại") }
    }
}

@Composable
private fun Centered(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    Box(modifier.padding(16.dp), contentAlignment = Alignment.Center) { content() }
}
