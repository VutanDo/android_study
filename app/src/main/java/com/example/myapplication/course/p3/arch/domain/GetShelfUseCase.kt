package com.example.myapplication.course.p3.arch.domain

import com.example.myapplication.course.p3.arch.data.Book
import com.example.myapplication.course.p3.arch.data.BookRepository
import com.example.myapplication.course.p3.arch.data.FavoritesRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

// region model
/** Một cuốn sách "đã qua luật kinh doanh": giá cuối cùng đã tính, đã biết có được yêu thích không. */
data class ShelfBook(
    val id: String,
    val title: String,
    val author: String,
    val listPrice: Int,
    val salePrice: Int,
    val rating: Double,
    val isFavorite: Boolean,
)
// endregion

// region usecase
/**
 * Luật của kệ sách, ở một chỗ duy nhất:
 *  1. Sách hết hàng không hiện.
 *  2. Giảm giá tối đa 50%, giá bán làm tròn xuống hàng nghìn.
 *  3. Sách yêu thích lên đầu, rồi đến điểm cao, rồi theo tên.
 */
class GetShelfUseCase @Inject constructor(
    private val bookRepository: BookRepository,
    private val favoritesRepository: FavoritesRepository,
) {
    operator fun invoke(): Flow<List<ShelfBook>> =
        combine(bookRepository.books, favoritesRepository.favoriteIds) { books, favorites ->
            books
                .filter { it.stock > 0 }
                .map { it.toShelfBook(isFavorite = it.id in favorites) }
                .sortedWith(SHELF_ORDER)
        }

    private fun Book.toShelfBook(isFavorite: Boolean): ShelfBook {
        val discount = discountPercent.coerceIn(0, MAX_DISCOUNT)
        return ShelfBook(
            id = id,
            title = title,
            author = author,
            listPrice = listPrice,
            salePrice = listPrice * (100 - discount) / 100 / 1000 * 1000,
            rating = rating,
            isFavorite = isFavorite,
        )
    }

    private companion object {
        const val MAX_DISCOUNT = 50
        val SHELF_ORDER = compareByDescending<ShelfBook> { it.isFavorite }
            .thenByDescending { it.rating }
            .thenBy { it.title }
    }
}
// endregion
