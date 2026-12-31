package com.example.myapplication.course.p4.processdeath

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

data class Note(val id: Int, val title: String, val body: String)

/** Đứng thay cho Room/server: nguồn dữ liệu bền, đọc lại được bằng id. */
object NoteSource {
    val notes: List<Note> = listOf(
        Note(1, "Đi chợ", "Trứng, sữa, rau muống."),
        Note(2, "Họp nhóm", "Thứ Ba 9 giờ, phòng 204."),
        Note(3, "Sách cần đọc", "Chương 4: quản lý bộ nhớ."),
        Note(4, "Sửa xe", "Thay dầu, kiểm tra phanh."),
    )

    fun byId(id: Int): Note? = notes.firstOrNull { it.id == id }
}

// region restore-vm
data class RestoreUiState(val selected: Note?, val draft: String)

class RestoreViewModel(private val handle: SavedStateHandle) : ViewModel() {
    // Chỉ hai thứ nhỏ đi vào Bundle: id đang chọn và chữ người dùng đang gõ.
    private val selectedId = handle.getStateFlow(KEY_ID, 3)
    private val draft = handle.getStateFlow(KEY_DRAFT, "")

    // Object Note được DỰNG LẠI từ id, không được lưu.
    val state: StateFlow<RestoreUiState> =
        combine(selectedId, draft) { id, text -> RestoreUiState(NoteSource.byId(id), text) }
            .stateIn(
                viewModelScope,
                SharingStarted.WhileSubscribed(5_000),
                RestoreUiState(NoteSource.byId(selectedId.value), draft.value),
            )

    fun select(id: Int) {
        handle[KEY_ID] = id
    }

    fun onDraftChange(text: String) {
        handle[KEY_DRAFT] = text.take(MAX_DRAFT) // chặn trên để Bundle không phình vô hạn
    }

    companion object {
        const val KEY_ID = "selectedId"
        const val KEY_DRAFT = "draft"
        const val MAX_DRAFT = 2_000
    }
}
// endregion
