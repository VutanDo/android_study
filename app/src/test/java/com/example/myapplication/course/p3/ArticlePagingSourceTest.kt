package com.example.myapplication.course.p3

import androidx.paging.PagingSource.LoadResult
import androidx.paging.testing.TestPager
import com.example.myapplication.course.p3.paging.Article
import com.example.myapplication.course.p3.paging.ArticlePagingSource
import com.example.myapplication.course.p3.paging.FakeArticleServer
import com.example.myapplication.course.p3.paging.articlePagingConfig
import java.io.IOException
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ArticlePagingSourceTest {

    private val server = FakeArticleServer(total = 100)
    private fun pager() = TestPager(articlePagingConfig, ArticlePagingSource(server))
    private fun LoadResult<Int, Article>?.page() = this as LoadResult.Page<Int, Article>

    // region pager-test
    @Test
    fun `trang dau dung initialLoadSize, trang sau dung pageSize`() = runTest {
        val pager = pager()

        val first = pager.refresh().page()
        assertEquals((0..39).toList(), first.data.map { it.id })
        assertNull(first.prevKey)
        assertEquals(40, first.nextKey)

        val second = pager.append().page()
        assertEquals((40..59).toList(), second.data.map { it.id })
        assertEquals(60, second.nextKey)
    }

    @Test
    fun `het du lieu thi nextKey la null va append tra ve null`() = runTest {
        val pager = pager()
        val last = pager.refresh(initialKey = 90).page()
        assertEquals(10, last.data.size)
        assertNull(last.nextKey)
        assertNull(pager.append())
    }

    @Test
    fun `prepend gan dau danh sach khong tai trung`() = runTest {
        val pager = pager()
        pager.refresh(initialKey = 10)

        val before = pager.prepend().page()

        assertEquals((0..9).toList(), before.data.map { it.id }) // 10 bài, không phải 20
        assertNull(before.prevKey)
    }
    // endregion

    // region error-test
    @Test
    fun `loi mang thanh LoadResult Error, lan sau goi lai duoc`() = runTest {
        val pager = pager()
        pager.refresh()

        server.failNextPages = true
        val failed = pager.append()
        assertTrue(failed is LoadResult.Error && failed.throwable is IOException)

        server.failNextPages = false
        assertEquals(40, pager.append().page().data.first().id) // đúng trang bị hỏng
    }
    // endregion

    // region refresh-key-test
    @Test
    fun `refresh key nam quanh vi tri dang xem`() = runTest {
        val source = ArticlePagingSource(server)
        val pager = TestPager(articlePagingConfig, source)
        pager.refresh()
        pager.append()

        val state = pager.getPagingState(anchorPosition = 50)

        assertEquals(30, source.getRefreshKey(state)) // 50 - initialLoadSize / 2
    }
    // endregion
}
