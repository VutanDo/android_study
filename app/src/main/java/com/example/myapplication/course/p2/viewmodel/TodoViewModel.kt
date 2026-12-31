package com.example.myapplication.course.p2.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.IOException

// region ui-state
data class TodoItem(val id: Int, val title: String, val done: Boolean = false)

enum class TodoFilter(val label: String) { ALL("Tất cả"), ACTIVE("Chưa xong"), DONE("Đã xong") }

/** Ảnh chụp trọn vẹn của màn hình tại một thời điểm. Chỉ có val: muốn đổi thì copy(). */
data class TodoUiState(
    val items: List<TodoItem> = emptyList(),
    val filter: TodoFilter = TodoFilter.ALL,
    val isSaving: Boolean = false,
    val message: String? = null,
) {
    // Dữ liệu suy ra được thì tính, đừng lưu thêm một bản (bài 1.5).
    val visibleItems: List<TodoItem>
        get() = when (filter) {
            TodoFilter.ALL -> items
            TodoFilter.ACTIVE -> items.filterNot { it.done }
            TodoFilter.DONE -> items.filter { it.done }
        }
}
// endregion

// region saver
fun interface TodoSaver {
    suspend fun save(title: String)
}

/** Giả lập việc ghi chậm (server, ổ đĩa). Tiêu đề chứa chữ "lỗi" sẽ thất bại để bạn thử nhánh lỗi. */
class FakeTodoSaver : TodoSaver {
    override suspend fun save(title: String) {
        delay(800)
        if ("lỗi" in title.lowercase()) throw IOException("Máy chủ từ chối")
    }
}
// endregion

private const val KEY_DRAFT = "draft"
private const val KEY_FILTER = "filter"

// region todo-vm
class TodoViewModel(
    private val savedStateHandle: SavedStateHandle,
    private val saver: TodoSaver = FakeTodoSaver(),
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        TodoUiState(
            items = listOf(
                TodoItem(1, "Đọc bài 2.1", done = true),
                TodoItem(2, "Viết ViewModel đầu tiên"),
                TodoItem(3, "Xoay máy để kiểm tra"),
            ),
            filter = savedStateHandle[KEY_FILTER] ?: TodoFilter.ALL,
        ),
    )
    val uiState: StateFlow<TodoUiState> = _uiState.asStateFlow()

    // Chữ trong ô nhập dùng Compose state để ô nhận giá trị mới ngay trong cùng frame.
    var draft: String by mutableStateOf(savedStateHandle[KEY_DRAFT] ?: "")
        private set
    // endregion

    // region todo-events
    fun onDraftChange(text: String) {
        draft = text
        savedStateHandle[KEY_DRAFT] = text
    }

    fun onFilterChange(filter: TodoFilter) {
        savedStateHandle[KEY_FILTER] = filter
        _uiState.update { it.copy(filter = filter) }
    }

    fun onToggle(id: Int) {
        _uiState.update { state ->
            state.copy(items = state.items.map { if (it.id == id) it.copy(done = !it.done) else it })
        }
    }

    fun onMessageShown() {
        _uiState.update { it.copy(message = null) }
    }
    // endregion

    // region todo-add
    fun onAddClick() {
        val title = draft.trim()
        // Luật nằm ở đây chứ không chỉ ở nút: bấm đúp cũng không tạo hai việc.
        if (title.isEmpty() || _uiState.value.isSaving) return

        _uiState.update { it.copy(isSaving = true) }
        viewModelScope.launch {
            try {
                saver.save(title)
                _uiState.update { state ->
                    val newId = (state.items.maxOfOrNull { it.id } ?: 0) + 1
                    state.copy(
                        items = state.items + TodoItem(newId, title),
                        isSaving = false,
                        message = "Đã thêm “$title”",
                    )
                }
                onDraftChange("")
            } catch (e: IOException) {
                // Giữ nguyên draft để người dùng không phải gõ lại.
                _uiState.update { it.copy(isSaving = false, message = "Không lưu được: ${e.message}") }
            }
        }
    }
    // endregion
}
