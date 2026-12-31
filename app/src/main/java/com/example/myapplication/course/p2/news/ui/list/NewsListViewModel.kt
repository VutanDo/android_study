package com.example.myapplication.course.p2.news.ui.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import com.example.myapplication.course.p2.news.data.NewsRepository
import com.example.myapplication.course.p2.news.data.NewsSettingsRepository
import com.example.myapplication.course.p2.news.data.toNewsMessage
import com.example.myapplication.course.p2.news.domain.Article
import javax.inject.Inject
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

// region uistate
/**
 * Offline-first: "đang tải", "lỗi" và "có dữ liệu" có thể cùng đúng một lúc
 * (đang hiện tin cũ, làm mới thất bại), nên không còn dùng sealed interface.
 */
data class NewsListUiState(
    val articles: List<Article> = emptyList(),
    val isLoadingCache: Boolean = true, // chưa đọc xong database
    val isRefreshing: Boolean = false,
    val errorMessage: String? = null,
    val favoritesOnly: Boolean = false,
)

private data class RefreshStatus(val running: Boolean = false, val error: String? = null)
// endregion

// region viewmodel
@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class NewsListViewModel @Inject constructor(
    private val repository: NewsRepository,
    settings: NewsSettingsRepository,
) : ViewModel() {
    private val language = settings.settings.map { it.language }.distinctUntilChanged()
    private val favoritesOnly = MutableStateFlow(false)
    private val refreshStatus = MutableStateFlow(RefreshStatus())
    private var currentLanguage: String? = null
    private var refreshJob: Job? = null

    // Đổi bộ lọc hoặc ngôn ngữ thì bỏ Flow cũ, quan sát Flow mới
    private val articles = combine(favoritesOnly, language, ::Pair)
        .flatMapLatest { (onlyFavorites, lang) ->
            val source =
                if (onlyFavorites) repository.observeFavorites() else repository.observeFeed(lang)
            source.map { onlyFavorites to it }
        }

    val uiState: StateFlow<NewsListUiState> =
        combine(articles, refreshStatus) { (onlyFavorites, list), status ->
            NewsListUiState(
                articles = list,
                isLoadingCache = false,
                isRefreshing = status.running,
                errorMessage = status.error,
                favoritesOnly = onlyFavorites,
            )
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), NewsListUiState())

    init {
        // Làm mới khi mở app, và mỗi khi đổi ngôn ngữ nguồn
        viewModelScope.launch {
            language.collect { lang ->
                currentLanguage = lang
                startRefresh(lang)
            }
        }
    }

    fun refresh() {
        val lang = currentLanguage ?: return
        if (refreshJob?.isActive == true) return // đang làm mới rồi
        startRefresh(lang)
    }

    private fun startRefresh(lang: String) {
        refreshJob?.cancel() // đổi ngôn ngữ giữa chừng: bỏ request của ngôn ngữ cũ
        refreshJob = viewModelScope.launch {
            refreshStatus.value = RefreshStatus(running = true)
            refreshStatus.value = try {
                repository.refresh(lang)
                RefreshStatus()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                RefreshStatus(error = e.toNewsMessage())
            }
        }
    }

    fun toggleFavorite(article: Article) {
        viewModelScope.launch { repository.setFavorite(article.id, !article.isFavorite) }
    }

    fun showFavoritesOnly(only: Boolean) = favoritesOnly.update { only }

    fun errorShown() = refreshStatus.update { it.copy(error = null) }
}
// endregion
