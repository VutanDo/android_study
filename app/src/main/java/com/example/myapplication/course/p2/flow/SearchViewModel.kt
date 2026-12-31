package com.example.myapplication.course.p2.flow

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import java.io.IOException
import java.text.Normalizer

// region repo
data class Product(val name: String, val inStock: Boolean = true)

fun interface ProductRepository {
    suspend fun search(query: String): List<Product>
}

/** Dữ liệu giả, trả lời chậm 500 ms. Gõ "lỗi" để thử nhánh thất bại. */
class FakeProductRepository : ProductRepository {
    private val products = listOf(
        Product("Cà phê sữa"), Product("Cà phê đen"), Product("Cà rốt", inStock = false),
        Product("Cacao nóng"), Product("Cam vắt"), Product("Chanh muối", inStock = false),
        Product("Trà đào"), Product("Trà sữa"), Product("Sữa chua"), Product("Bánh mì"),
    )

    override suspend fun search(query: String): List<Product> {
        delay(500)
        if (query.fold() == "loi") throw IOException("Máy chủ không phản hồi")
        return products.filter { query.fold() in it.name.fold() }
    }

    // Bỏ dấu để "ca" tìm được "Cà" (kỹ thuật ở bài 1.11).
    private fun String.fold(): String = Normalizer.normalize(lowercase(), Normalizer.Form.NFD)
        .replace(Regex("\\p{Mn}+"), "")
        .replace('đ', 'd')
}
// endregion

// region search-state
sealed interface SearchResult {
    data object Loading : SearchResult
    data class Success(val products: List<Product>) : SearchResult
    data class Failure(val message: String) : SearchResult
}
// endregion

private const val INITIAL_QUERY = "cà"

@OptIn(FlowPreview::class, ExperimentalCoroutinesApi::class)
class SearchViewModel(
    private val repository: ProductRepository = FakeProductRepository(),
) : ViewModel() {

    // region inputs
    private val _query = MutableStateFlow(INITIAL_QUERY)
    val query: StateFlow<String> = _query.asStateFlow()

    private val _inStockOnly = MutableStateFlow(false)
    val inStockOnly: StateFlow<Boolean> = _inStockOnly.asStateFlow()

    private val _searchCount = MutableStateFlow(0)
    val searchCount: StateFlow<Int> = _searchCount.asStateFlow()

    fun onQueryChange(text: String) {
        _query.value = text
    }

    fun onInStockOnlyChange(value: Boolean) {
        _inStockOnly.value = value
    }
    // endregion

    // region pipeline
    private val searched = _query
        .map { it.trim() }
        .debounce(300) // đợi ngừng gõ
        .distinctUntilChanged() // "cà" rồi "cà " không tìm lại
        .flatMapLatest { query -> searchOnce(query) } // có chữ mới thì hủy lượt cũ

    val result: StateFlow<SearchResult> =
        combine(searched, _inStockOnly) { result, onlyInStock ->
            if (result is SearchResult.Success && onlyInStock) {
                SearchResult.Success(result.products.filter { it.inStock })
            } else {
                result
            }
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = SearchResult.Loading,
        )

    private fun searchOnce(query: String) = flow {
        emit(SearchResult.Loading)
        _searchCount.update { it + 1 }
        emit(SearchResult.Success(repository.search(query)) as SearchResult)
    }.catch { e ->
        // catch nằm trong luồng con: lỗi của một lượt không giết cả đường ống.
        if (e !is IOException) throw e
        emit(SearchResult.Failure(e.message ?: "Lỗi không rõ"))
    }
    // endregion
}
