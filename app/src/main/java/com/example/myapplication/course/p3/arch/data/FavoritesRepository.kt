package com.example.myapplication.course.p3.arch.data

import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

// region favorites
/**
 * Nơi duy nhất giữ "cuốn nào được yêu thích". Giữ trong RAM cho gọn; app thật ghi vào DataStore
 * (bài 2.5) và không nơi nào khác phải đổi.
 */
@Singleton
class FavoritesRepository @Inject constructor() {
    private val ids = MutableStateFlow(setOf("b3"))
    val favoriteIds: StateFlow<Set<String>> = ids.asStateFlow()

    fun toggle(id: String) {
        ids.update { if (id in it) it - id else it + id }
    }
}
// endregion
