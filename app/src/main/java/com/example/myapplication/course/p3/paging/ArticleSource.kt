package com.example.myapplication.course.p3.paging

import androidx.paging.PagingSource
import androidx.paging.PagingState
import java.io.IOException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

// region server
data class Article(val id: Int, val title: String, val topic: String)

private val topics = listOf("Kotlin", "Compose", "Android")

/** "Server" giả: [total] bài viết, trả lời chậm [delayMillis], bật lỗi được. Bài thứ i có id = i. */
class FakeArticleServer(val total: Int = 1000, private val delayMillis: Long = 700) {
    var failFirstPage = false
    var failNextPages = false

    private val _requests = MutableStateFlow(0)
    val requests: StateFlow<Int> = _requests.asStateFlow()

    suspend fun fetch(offset: Int, limit: Int): List<Article> {
        _requests.update { it + 1 }
        delay(delayMillis)
        if (if (offset == 0) failFirstPage else failNextPages) {
            throw IOException("Mất kết nối (giả lập)")
        }
        return (offset until minOf(offset + limit, total)).map { i ->
            val topic = topics[i % topics.size]
            Article(id = i, title = "Bài ${i + 1}: mẹo $topic", topic = topic)
        }
    }
}
// endregion

// region source
/** Key là offset. Với Prepend, key là vị trí NGAY SAU đoạn cần tải (không bao gồm). */
class ArticlePagingSource(private val server: FakeArticleServer) : PagingSource<Int, Article>() {

    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, Article> {
        val start: Int
        val count: Int
        if (params is LoadParams.Prepend) {
            start = maxOf(0, params.key - params.loadSize)
            count = params.key - start // gần đầu danh sách thì ít hơn loadSize, tránh trùng
        } else {
            start = params.key ?: 0 // lần đầu key = null
            count = params.loadSize
        }
        return try {
            val items = server.fetch(start, count)
            val end = start + items.size
            LoadResult.Page(
                data = items,
                prevKey = start.takeIf { it > 0 }, // null = đã tới đầu
                nextKey = end.takeIf { items.isNotEmpty() && it < server.total }, // null = đã tới cuối
            )
        } catch (e: IOException) {
            LoadResult.Error(e) // chỉ bắt lỗi dự kiến được; bug thì cứ để nổ
        }
    }

    // Sau refresh: tải lại quanh bài người dùng đang xem, không nhảy về đầu.
    override fun getRefreshKey(state: PagingState<Int, Article>): Int? {
        val anchor = state.anchorPosition ?: return null
        val article = state.closestItemToPosition(anchor) ?: return null
        return (article.id - state.config.initialLoadSize / 2).coerceAtLeast(0)
    }
}
// endregion
