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
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import retrofit2.HttpException

// region uistate
data class ShelfUiState(
    val books: List<ShelfBook> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
)

private data class LoadState(val isLoading: Boolean, val errorMessage: String? = null)
// endregion

// region viewmodel
@HiltViewModel
class ShelfViewModel @Inject constructor(
    getShelf: GetShelfUseCase,
    private val bookRepository: BookRepository,
    private val favoritesRepository: FavoritesRepository,
) : ViewModel() {
    private val load = MutableStateFlow(LoadState(isLoading = true))

    val uiState: StateFlow<ShelfUiState> =
        combine(getShelf(), load) { books, load ->
            ShelfUiState(books, load.isLoading, load.errorMessage)
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ShelfUiState(isLoading = true))

    init {
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            load.value = LoadState(isLoading = true)
            load.value = try {
                bookRepository.refresh()
                LoadState(isLoading = false)
            } catch (e: IOException) {
                LoadState(isLoading = false, errorMessage = "Không có kết nối mạng.")
            } catch (e: HttpException) {
                LoadState(isLoading = false, errorMessage = "Máy chủ báo lỗi ${e.code()}.")
            }
        }
    }

    // Việc chỉ là chuyển lời cho repository thì gọi thẳng, không cần ToggleFavoriteUseCase.
    fun onToggleFavorite(id: String) = favoritesRepository.toggle(id)
}
// endregion
