package com.example.myapplication.course.p2.news.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import com.example.myapplication.course.p2.news.data.HeadlinesRepository
import com.example.myapplication.course.p2.news.data.toNewsMessage
import com.example.myapplication.course.p2.news.domain.Article
import javax.inject.Inject
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

// region uistate
/** Màn danh sách luôn ở đúng MỘT trong ba trạng thái này. */
sealed interface HeadlinesUiState {
    data object Loading : HeadlinesUiState
    data class Success(val articles: List<Article>) : HeadlinesUiState
    data class Error(val message: String) : HeadlinesUiState
}
// endregion

// region viewmodel
@HiltViewModel
class HeadlinesViewModel @Inject constructor(
    private val repository: HeadlinesRepository,
) : ViewModel() {
    private val _uiState = MutableStateFlow<HeadlinesUiState>(HeadlinesUiState.Loading)
    val uiState: StateFlow<HeadlinesUiState> = _uiState.asStateFlow()

    private var loadJob: Job? = null

    init {
        load() // gọi một lần cho mỗi ViewModel, xoay máy không gọi lại
    }

    fun load() {
        loadJob?.cancel() // bấm "Thử lại" liên tục cũng chỉ có một request đang chạy
        loadJob = viewModelScope.launch {
            _uiState.value = HeadlinesUiState.Loading
            _uiState.value = try {
                HeadlinesUiState.Success(repository.headlines("vi"))
            } catch (e: CancellationException) {
                throw e // hủy coroutine không phải là lỗi
            } catch (e: Exception) {
                HeadlinesUiState.Error(e.toNewsMessage())
            }
        }
    }
}
// endregion
