package com.example.myapplication.course.p3.testing05

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import java.io.IOException
import javax.inject.Inject
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

// region ui-state
data class CityRow(val city: City, val favorite: Boolean)

sealed interface CitySearchUiState {
    data object Loading : CitySearchUiState
    data class Content(val rows: List<CityRow>) : CitySearchUiState
    data class Empty(val query: String) : CitySearchUiState
    data object Error : CitySearchUiState
}
// endregion

const val SEARCH_DEBOUNCE_MILLIS = 300L

// region view-model
@OptIn(FlowPreview::class, ExperimentalCoroutinesApi::class)
@HiltViewModel
class CitySearchViewModel @Inject constructor(
    private val repository: CityRepository,
    private val analytics: SearchAnalytics,
) : ViewModel() {

    // Chữ trong ô nhập giữ bằng Compose state (bài 2.1); queryFlow là bản sao cho pipeline.
    var query by mutableStateOf("")
        private set
    private val queryFlow = MutableStateFlow("")
    private val retryCount = MutableStateFlow(0)

    private val results = combine(
        // Ô trống (lúc mở màn hình) thì tìm ngay; đang gõ thì chờ người dùng ngừng tay.
        queryFlow.debounce { if (it.isEmpty()) 0L else SEARCH_DEBOUNCE_MILLIS },
        retryCount,
    ) { text, _ -> text }
        .flatMapLatest { text ->
            flow {
                emit(SearchResult.Loading)
                emit(
                    try {
                        SearchResult.Found(text, repository.search(text))
                    } catch (e: IOException) {
                        SearchResult.Failed
                    },
                )
            }
        }

    val uiState: StateFlow<CitySearchUiState> =
        combine(results, repository.favorites) { result, favorites ->
            when (result) {
                SearchResult.Loading -> CitySearchUiState.Loading
                SearchResult.Failed -> CitySearchUiState.Error
                is SearchResult.Found ->
                    if (result.cities.isEmpty()) {
                        CitySearchUiState.Empty(result.query)
                    } else {
                        CitySearchUiState.Content(result.cities.map { CityRow(it, it.id in favorites) })
                    }
            }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), CitySearchUiState.Loading)

    fun onQueryChange(text: String) {
        query = text
        queryFlow.value = text
    }

    fun onRetry() = retryCount.update { it + 1 }

    fun onToggleFavorite(cityId: Int) {
        viewModelScope.launch {
            val favorite = repository.toggleFavorite(cityId)
            analytics.favoriteChanged(cityId, favorite)
        }
    }

    private sealed interface SearchResult {
        data object Loading : SearchResult
        data object Failed : SearchResult
        data class Found(val query: String, val cities: List<City>) : SearchResult
    }
}
// endregion
