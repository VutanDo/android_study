package com.example.myapplication.course.p2.room

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

// region viewmodel
class TaskViewModel(private val dao: TaskDao) : ViewModel() {
    // null = chưa đọc xong; danh sách rỗng = đọc xong và không có gì.
    val tasks = dao.observeTasks()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    val projects = dao.observeProjects()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    fun add(input: String) {
        val title = normalizeTitle(input) ?: return
        // Không cần cập nhật tasks bằng tay: Flow ở trên tự phát danh sách mới.
        viewModelScope.launch { dao.insert(TaskEntity(projectId = 1, title = title)) }
    }

    fun toggle(task: TaskEntity) {
        viewModelScope.launch { dao.setDone(task.id, !task.done) }
    }

    fun delete(task: TaskEntity) {
        viewModelScope.launch { dao.delete(task) }
    }

    fun addSampleProject() {
        viewModelScope.launch {
            dao.addProjectWithTasks("Du lịch Đà Lạt", listOf("Đặt vé xe", "Đặt phòng", "Xem thời tiết"))
        }
    }
}
// endregion
