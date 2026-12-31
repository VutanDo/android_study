package com.example.myapplication.course.p3

import com.example.myapplication.course.p3.arch.data.Book
import com.example.myapplication.course.p3.arch.data.BookRepository
import java.io.IOException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow

// region fake
/** Fake viết tay: chưa đầy 15 dòng, không cần mock, không cần server. */
class FakeBookRepository(private val server: List<Book> = emptyList()) : BookRepository {
    private val cache = MutableStateFlow<List<Book>>(emptyList())
    override val books: Flow<List<Book>> = cache
    var offline = false

    override suspend fun refresh() {
        if (offline) throw IOException("mất mạng")
        cache.value = server
    }
}

fun book(id: String, price: Int = 100_000, discount: Int = 0, rating: Double = 4.0, stock: Int = 1) =
    Book(id, "Sách $id", "Tác giả", price, discount, rating, stock)
// endregion
