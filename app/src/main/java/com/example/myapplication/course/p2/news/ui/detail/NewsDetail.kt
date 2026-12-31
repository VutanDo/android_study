package com.example.myapplication.course.p2.news.ui.detail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import dagger.hilt.android.lifecycle.HiltViewModel
import com.example.myapplication.course.p2.news.data.NewsRepository
import com.example.myapplication.course.p2.news.domain.Article
import com.example.myapplication.course.p2.news.ui.ArticleCover
import com.example.myapplication.course.p2.news.ui.FavoriteButton
import com.example.myapplication.course.p2.news.ui.LoadingState
import com.example.myapplication.course.p2.news.ui.NewsDetailDestination
import com.example.myapplication.course.p2.news.ui.formatTime
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

// region viewmodel
@HiltViewModel
class NewsDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val repository: NewsRepository,
) : ViewModel() {
    // Chỉ id đi qua navigation; nội dung đọc từ database nên luôn là bản mới nhất
    private val id = savedStateHandle.toRoute<NewsDetailDestination>().id

    val article: StateFlow<Article?> = repository.observeArticle(id)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    fun toggleFavorite() {
        val current = article.value ?: return
        viewModelScope.launch { repository.setFavorite(current.id, !current.isFavorite) }
    }
}
// endregion

// region screen
@Composable
fun NewsDetailRoute(viewModel: NewsDetailViewModel, onBack: () -> Unit) {
    val article by viewModel.article.collectAsStateWithLifecycle()
    NewsDetailScreen(article, onBack, viewModel::toggleFavorite)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NewsDetailScreen(article: Article?, onBack: () -> Unit, onToggleFavorite: () -> Unit) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(article?.source.orEmpty()) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Quay lại")
                    }
                },
                actions = { article?.let { FavoriteButton(it.isFavorite, onToggleFavorite) } },
            )
        },
    ) { innerPadding ->
        if (article == null) {
            LoadingState(Modifier.padding(innerPadding))
            return@Scaffold
        }
        Column(Modifier.fillMaxSize().padding(innerPadding).verticalScroll(rememberScrollState())) {
            ArticleCover(article)
            Column(Modifier.padding(20.dp), Arrangement.spacedBy(12.dp)) {
                Text(article.title, style = MaterialTheme.typography.headlineSmall)
                Text(
                    "${article.source} · ${formatTime(article.publishedAt)}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                if (article.summary.isNotBlank()) {
                    Text(article.summary, style = MaterialTheme.typography.titleMedium)
                }
                Text(article.content, style = MaterialTheme.typography.bodyLarge)
            }
        }
    }
}
// endregion
