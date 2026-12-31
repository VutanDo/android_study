package com.example.myapplication.course.p3.arch.data

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow

// region model
/** Model của tầng data: phần còn lại của app chỉ biết kiểu này, không biết JSON trông ra sao. */
data class Book(
    val id: String,
    val title: String,
    val author: String,
    val listPrice: Int,
    val discountPercent: Int,
    val rating: Double,
    val stock: Int,
)

fun BookDto.toBook() = Book(
    id = id,
    title = title,
    author = author,
    listPrice = list_price,
    discountPercent = discount_percent,
    rating = rating,
    stock = stock,
)
// endregion

// region repository
interface BookRepository {
    /** Danh sách sách hiện có. Ai thu thập cũng thấy cùng một dữ liệu. */
    val books: Flow<List<Book>>

    /** Tải bản mới từ server. Kết quả đi ra qua [books], không trả về trực tiếp. */
    suspend fun refresh()
}

@Singleton
class DefaultBookRepository @Inject constructor(
    private val api: BookApi,
) : BookRepository {
    // Single source of truth của danh sách sách. Chỉ repository được ghi vào đây.
    private val cache = MutableStateFlow<List<Book>>(emptyList())
    override val books: Flow<List<Book>> = cache

    override suspend fun refresh() {
        cache.value = api.books().map { it.toBook() } // Retrofit suspend đã main-safe
    }
}
// endregion

// region binds
@Module
@InstallIn(SingletonComponent::class)
interface BookDataModule {
    @Binds
    fun bookRepository(impl: DefaultBookRepository): BookRepository
}
// endregion
