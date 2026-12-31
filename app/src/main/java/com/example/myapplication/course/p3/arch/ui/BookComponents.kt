package com.example.myapplication.course.p3.arch.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.example.myapplication.course.p3.arch.domain.ShelfBook
import java.util.Locale

private val VIETNAM = Locale.forLanguageTag("vi-VN")

/** Định dạng chữ là việc của tầng UI: use case trả số, màn hình quyết định viết số đó thế nào. */
fun formatPrice(value: Int): String = String.format(VIETNAM, "%,d đ", value)

/** Khung chung của các demo bài 3.1. [chain] ghi đường phụ thuộc để phân biệt hai bản. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookListScaffold(
    title: String,
    chain: String,
    books: List<ShelfBook>,
    onToggleFavorite: (String) -> Unit,
    isLoading: Boolean = false,
    errorMessage: String? = null,
    onRetry: () -> Unit = {},
) {
    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = { TopAppBar(title = { Text(title) }) },
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier.padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            item { Text(chain, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary) }
            if (isLoading) item { LinearProgressIndicator(Modifier.fillMaxWidth()) }
            if (errorMessage != null) {
                item {
                    Text(errorMessage, color = MaterialTheme.colorScheme.error)
                    TextButton(onClick = onRetry) { Text("Thử lại") }
                }
            }
            items(books, key = { it.id }) { book -> BookRow(book, onToggleFavorite) }
        }
    }
}

@Composable
private fun BookRow(book: ShelfBook, onToggleFavorite: (String) -> Unit) {
    Card(Modifier.fillMaxWidth()) {
        Row(Modifier.padding(start = 16.dp, top = 10.dp, bottom = 10.dp, end = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(book.title, style = MaterialTheme.typography.titleMedium)
                Text("${book.author} · ★ ${book.rating}", style = MaterialTheme.typography.bodySmall)
                Row {
                    Text(formatPrice(book.salePrice), color = MaterialTheme.colorScheme.primary)
                    if (book.salePrice < book.listPrice) {
                        Spacer(Modifier.width(8.dp))
                        Text(formatPrice(book.listPrice), textDecoration = TextDecoration.LineThrough)
                    }
                }
            }
            IconButton(onClick = { onToggleFavorite(book.id) }) {
                Icon(
                    imageVector = if (book.isFavorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                    contentDescription = if (book.isFavorite) "Bỏ yêu thích ${book.title}" else "Yêu thích ${book.title}",
                )
            }
        }
    }
}
