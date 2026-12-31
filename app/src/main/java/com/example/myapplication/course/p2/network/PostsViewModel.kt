package com.example.myapplication.course.p2.network

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

// region viewmodel
sealed interface PostsUiState {
    data object Loading : PostsUiState
    data class Content(val posts: List<Post>) : PostsUiState
    data class Error(val message: String) : PostsUiState
}

class PostsViewModel(private val repository: PostsRepository) : ViewModel() {
    private val _uiState = MutableStateFlow<PostsUiState>(PostsUiState.Loading)
    val uiState: StateFlow<PostsUiState> = _uiState.asStateFlow()
    private var job: Job? = null

    init {
        load()
    }

    fun load() {
        job?.cancel() // bấm liên tục: chỉ kết quả của lần cuối được hiện
        job = viewModelScope.launch {
            _uiState.value = PostsUiState.Loading
            _uiState.value = when (val result = repository.latest()) {
                is NetworkResult.Success -> PostsUiState.Content(result.data)
                is NetworkResult.Failure -> PostsUiState.Error(result.error.message())
            }
        }
    }
}
// endregion
