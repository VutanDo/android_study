package com.example.myapplication.course.p3.interop06

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

// region log-vm
/** Sổ ghi callback, sống ở phạm vi Activity để cả Fragment lẫn Compose cùng thấy. */
class LifecycleLogViewModel : ViewModel() {
    private val _entries = MutableStateFlow(emptyList<String>())
    val entries: StateFlow<List<String>> = _entries.asStateFlow()

    fun add(who: String, callback: String) =
        _entries.update { (it + "$who · $callback").takeLast(MAX_ENTRIES) }

    fun clear() {
        _entries.value = emptyList()
    }

    companion object {
        const val MAX_ENTRIES = 40
    }
}
// endregion
