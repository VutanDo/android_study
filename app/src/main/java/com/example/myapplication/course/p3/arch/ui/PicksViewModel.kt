package com.example.myapplication.course.p3.arch.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.course.p3.arch.data.BookRepository
import com.example.myapplication.course.p3.arch.data.FavoritesRepository
import com.example.myapplication.course.p3.arch.domain.GetShelfUseCase
import com.example.myapplication.course.p3.arch.domain.ShelfBook
import dagger.hilt.android.lifecycle.HiltViewModel
import java.io.IOException
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

// region picks
/** Màn thứ hai dùng lại đúng use case đó: không một luật nào phải chép lại. */
@HiltViewModel
class PicksViewModel @Inject constructor(
    getShelf: GetShelfUseCase,
    bookRepository: BookRepository,
    private val favoritesRepository: FavoritesRepository,
) : ViewModel() {
    val picks: StateFlow<List<ShelfBook>> = getShelf()
        .map { shelf -> shelf.filterNot { it.isFavorite }.take(2) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    init {
        viewModelScope.launch {
            try {
                bookRepository.refresh()
            } catch (e: IOException) {
                // Màn gợi ý chỉ là phần phụ: mất mạng thì hiện dữ liệu đang có.
            }
        }
    }

    fun onToggleFavorite(id: String) = favoritesRepository.toggle(id)
}
// endregion
