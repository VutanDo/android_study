package com.example.myapplication.course.p3.arch.before

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import com.example.myapplication.course.p3.arch.data.BookApi
import com.example.myapplication.course.p3.arch.domain.ShelfBook
import com.example.myapplication.course.p3.arch.ui.BookListScaffold
import com.example.myapplication.course.p3.arch.ui.ShelfUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import java.io.IOException
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

// region before-vm
@HiltViewModel
class BeforeShelfViewModel @Inject constructor(
    private val api: BookApi, // ViewModel biết thẳng nguồn dữ liệu
) : ViewModel() {
    private var favorites = setOf("b3") // bản "yêu thích" của riêng màn này

    private val _uiState = MutableStateFlow(ShelfUiState(isLoading = true))
    val uiState: StateFlow<ShelfUiState> = _uiState.asStateFlow()

    init {
        load()
    }

    fun load() {
        viewModelScope.launch {
            _uiState.value = ShelfUiState(isLoading = true)
            _uiState.value = try {
                // DTO, luật lọc, luật giá, luật sắp xếp: tất cả dồn vào đây
                val books = api.books()
                    .filter { it.stock > 0 }
                    .map { dto ->
                        val discount = dto.discount_percent.coerceIn(0, 50)
                        ShelfBook(
                            id = dto.id,
                            title = dto.title,
                            author = dto.author,
                            listPrice = dto.list_price,
                            salePrice = dto.list_price * (100 - discount) / 100 / 1000 * 1000,
                            rating = dto.rating,
                            isFavorite = dto.id in favorites,
                        )
                    }
                ShelfUiState(books = books.sortedForShelf())
            } catch (e: IOException) {
                ShelfUiState(errorMessage = "Không có kết nối mạng.")
            }
        }
    }

    fun onToggleFavorite(id: String) {
        favorites = if (id in favorites) favorites - id else favorites + id
        _uiState.update { state ->
            state.copy(
                books = state.books
                    .map { it.copy(isFavorite = it.id in favorites) }
                    .sortedForShelf(), // nhớ sắp lại, quên là lỗi
            )
        }
    }

    private fun List<ShelfBook>.sortedForShelf() = sortedWith(
        compareByDescending<ShelfBook> { it.isFavorite }.thenByDescending { it.rating }.thenBy { it.title },
    )
}
// endregion

@Composable
fun BeforeShelfRoute(viewModel: BeforeShelfViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    BookListScaffold(
        title = "Kệ sách (trước)",
        chain = "UI → ViewModel → API",
        books = state.books,
        isLoading = state.isLoading,
        errorMessage = state.errorMessage,
        onRetry = viewModel::load,
        onToggleFavorite = viewModel::onToggleFavorite,
    )
}
