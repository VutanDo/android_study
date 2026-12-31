package com.example.myapplication.course.p3

import com.example.myapplication.course.p3.arch.data.FavoritesRepository
import com.example.myapplication.course.p3.arch.domain.GetShelfUseCase
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

class GetShelfUseCaseTest {
    // region rules-test
    @Test
    fun `an sach het hang`() = runTest {
        val shelf = shelfOf(book("a", stock = 0), book("b", stock = 2))

        assertEquals(listOf("b"), shelf().first().map { it.id })
    }

    @Test
    fun `giam gia toi da 50 phan tram va lam tron xuong nghin`() = runTest {
        val shelf = shelfOf(
            book("a", price = 210_000, discount = 70),
            book("b", price = 99_500, discount = 10),
        )

        val prices = shelf().first().associate { it.id to it.salePrice }

        assertEquals(105_000, prices["a"]) // 70% bị chặn còn 50%
        assertEquals(89_000, prices["b"]) // 89.550 -> 89.000
    }
    // endregion

    // region order-test
    @Test
    fun `yeu thich len dau, con lai theo diem - va cap nhat khi doi yeu thich`() = runTest {
        val repository = FakeBookRepository(listOf(book("a", rating = 4.9), book("b", rating = 4.1)))
        val favorites = FavoritesRepository() // mặc định đang thích "b3", không có ở đây
        repository.refresh()
        val shelf = GetShelfUseCase(repository, favorites)
        assertEquals(listOf("a", "b"), shelf().first().map { it.id })
        assertFalse(shelf().first().any { it.isFavorite })

        favorites.toggle("b")

        assertEquals(listOf("b", "a"), shelf().first().map { it.id })
    }
    // endregion

    private suspend fun shelfOf(vararg books: com.example.myapplication.course.p3.arch.data.Book): GetShelfUseCase {
        val repository = FakeBookRepository(books.toList())
        repository.refresh()
        return GetShelfUseCase(repository, FavoritesRepository())
    }
}
