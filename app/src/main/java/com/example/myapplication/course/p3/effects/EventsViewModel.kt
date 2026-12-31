package com.example.myapplication.course.p3.effects

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update

// region viewmodel
data class SaveUiState(val userMessage: String? = null)

class EventsViewModel : ViewModel() {
    // Cách 1: thông báo là một phần của state, tồn tại cho tới khi UI báo "đã hiện xong"
    private val _uiState = MutableStateFlow(SaveUiState())
    val uiState: StateFlow<SaveUiState> = _uiState.asStateFlow()

    // Cách 2: thông báo là một món hàng trong Channel, ai lấy ra rồi là hết
    private val channel = Channel<String>(Channel.BUFFERED)
    val events: Flow<String> = channel.receiveAsFlow()

    fun onSaveWithState() {
        _uiState.update { it.copy(userMessage = "Đã lưu (state)") }
    }

    fun onMessageShown() {
        _uiState.update { it.copy(userMessage = null) }
    }

    fun onSaveWithChannel() {
        channel.trySend("Đã lưu (Channel)")
    }
}
// endregion
