package com.example.myapplication.course.p3

import androidx.paging.ExperimentalPagingApi
import androidx.paging.LoadType
import androidx.paging.PagingState
import androidx.paging.RemoteMediator.MediatorResult
import com.example.myapplication.course.p3.paging.ArticleEntity
import com.example.myapplication.course.p3.paging.ArticleRemoteMediator
import com.example.myapplication.course.p3.paging.ArticleStore
import com.example.myapplication.course.p3.paging.FakeArticleServer
import com.example.myapplication.course.p3.paging.articlePagingConfig
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

@OptIn(ExperimentalPagingApi::class)
class ArticleRemoteMediatorTest {

    private class FakeStore : ArticleStore {
        val saved = mutableListOf<ArticleEntity>()
        var next: Int? = null
        override suspend fun nextOffset() = next
        override suspend fun save(articles: List<ArticleEntity>, nextOffset: Int?, clear: Boolean) {
            if (clear) saved.clear()
            saved += articles
            next = nextOffset
        }
    }

    private val server = FakeArticleServer(total = 100)
    private val store = FakeStore()
    private val mediator = ArticleRemoteMediator(server, store)
    private val state = PagingState<Int, ArticleEntity>(emptyList(), null, articlePagingConfig, 0)

    // region mediator-test
    @Test
    fun `refresh roi append ghi noi tiep vao kho`() = runTest {
        mediator.load(LoadType.REFRESH, state)
        val result = mediator.load(LoadType.APPEND, state)

        assertFalse((result as MediatorResult.Success).endOfPaginationReached)
        assertEquals((0..59).toList(), store.saved.map { it.id })
        assertEquals(60, store.next)
    }

    @Test
    fun `refresh that bai thi cache cu con nguyen`() = runTest {
        mediator.load(LoadType.REFRESH, state)
        server.failFirstPage = true

        val result = mediator.load(LoadType.REFRESH, state)

        assertTrue(result is MediatorResult.Error)
        assertEquals(40, store.saved.size)
    }
    // endregion
}
