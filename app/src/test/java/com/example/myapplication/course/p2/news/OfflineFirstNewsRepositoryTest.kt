package com.example.myapplication.course.p2.news

import app.cash.turbine.test
import com.example.myapplication.course.p2.news.data.OfflineFirstNewsRepository
import com.example.myapplication.course.p2.news.data.RemoteHeadlinesRepository
import com.example.myapplication.course.p2.news.data.remote.NewsService
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import mockwebserver3.MockResponse
import mockwebserver3.MockWebServer
import okhttp3.MediaType.Companion.toMediaType
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory

class OfflineFirstNewsRepositoryTest {
    // region setup
    private val server = MockWebServer()
    private lateinit var repository: OfflineFirstNewsRepository

    @Before
    fun setUp() {
        server.start()
        val json = Json { ignoreUnknownKeys = true }
        val service = Retrofit.Builder()
            .baseUrl(server.url("/")) // Retrofit thật, chỉ đổi địa chỉ sang server trên máy
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()
            .create(NewsService::class.java)
        repository = OfflineFirstNewsRepository(RemoteHeadlinesRepository(service), FakeNewsDao())
    }

    @After
    fun tearDown() = server.close()

    private fun enqueueArticles(vararg ids: String) {
        val items = ids.joinToString { id ->
            """{"id":"$id","title":"Bài $id","source":"Test","published_at":"2026-12-28T08:00:00Z","extra":1}"""
        }
        server.enqueue(MockResponse(body = """{"status":"ok","articles":[$items]}"""))
    }
    // endregion

    // region turbine
    @Test
    fun refresh_ghiVaoDatabase_nguoiQuanSatNhanDuLieuMoi() = runTest {
        enqueueArticles("a", "b")

        repository.observeFeed("vi").test {
            assertTrue(awaitItem().isEmpty()) // database còn trống

            repository.refresh("vi")

            assertEquals(listOf("a", "b"), awaitItem().map { it.id })
            cancelAndIgnoreRemainingEvents()
        }
        assertEquals("vi", server.takeRequest().url.queryParameter("lang"))
    }

    @Test
    fun refreshLoi_tinCuVanCon() = runTest {
        enqueueArticles("a")
        repository.refresh("vi")
        server.enqueue(MockResponse(code = 500))

        repository.observeFeed("vi").test {
            assertEquals(listOf("a"), awaitItem().map { it.id })

            val error = runCatching { repository.refresh("vi") }.exceptionOrNull()

            assertTrue(error is HttpException)
            expectNoEvents() // không ai ghi gì vào database
        }
    }
    // endregion

    // region favorites
    @Test
    fun baiYeuThich_khongBiXoaKhiServerBoNo() = runTest {
        enqueueArticles("a", "b")
        repository.refresh("vi")
        repository.setFavorite("a", true)
        enqueueArticles("c") // server không còn a và b

        repository.refresh("vi")

        repository.observeFeed("vi").test {
            val feed = awaitItem()
            assertEquals(setOf("a", "c"), feed.map { it.id }.toSet())
            assertTrue(feed.first { it.id == "a" }.isFavorite)
            cancelAndIgnoreRemainingEvents()
        }
    }
    // endregion
}
