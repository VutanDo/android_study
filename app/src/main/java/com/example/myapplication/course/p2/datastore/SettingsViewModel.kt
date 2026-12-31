package com.example.myapplication.course.p2.datastore

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import java.io.IOException
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

// region viewmodel
class SettingsViewModel(private val repository: SettingsRepository) : ViewModel() {
    // null = chưa đọc xong file; không đoán trước là theme sáng.
    val settings = repository.settings
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    var saveError by mutableStateOf<String?>(null)
        private set

    fun setUserName(name: String) = save { repository.setUserName(name) }
    fun setDarkTheme(enabled: Boolean) = save { repository.setDarkTheme(enabled) }
    fun setFontSize(size: FontSize) = save { repository.setFontSize(size) }

    // edit() ném IOException khi ghi đĩa thất bại: phải bắt, nếu không app crash.
    private fun save(block: suspend () -> Unit) {
        viewModelScope.launch {
            saveError = try {
                block()
                null
            } catch (e: IOException) {
                "Không lưu được cài đặt. Thử lại nhé."
            }
        }
    }
}
// endregion
