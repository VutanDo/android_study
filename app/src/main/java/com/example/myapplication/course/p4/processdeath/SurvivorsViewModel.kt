package com.example.myapplication.course.p4.processdeath

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

private const val KEY = "count"

// region viewmodel
@HiltViewModel
class SurvivorsViewModel @Inject constructor(
    private val handle: SavedStateHandle,
    private val singleton: SingletonCounter,
    private val disk: DiskCounter,
) : ViewModel() {
    // 1. Field thường của ViewModel: chỉ nằm trên heap.
    private val _plain = MutableStateFlow(0)
    val plain: StateFlow<Int> = _plain.asStateFlow()

    // 2. SavedStateHandle: được chép vào Bundle khi Activity dừng.
    val saved: StateFlow<Int> = handle.getStateFlow(KEY, 0)

    val inSingleton: StateFlow<Int> = singleton.value.asStateFlow()
    val onDisk: StateFlow<Int> =
        disk.value.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), 0)

    fun incrementAll() {
        StaticCounter.value++
        singleton.value.update { it + 1 }
        _plain.update { it + 1 }
        handle[KEY] = saved.value + 1
        viewModelScope.launch { disk.increment() }
    }
}
// endregion
