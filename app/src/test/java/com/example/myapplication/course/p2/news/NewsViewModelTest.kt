package com.example.myapplication.course.p2.news

import app.cash.turbine.test
import com.example.myapplication.course.p2.news.data.HeadlinesRepository
import com.example.myapplication.course.p2.news.data.remote.FakeNewsControls
import com.example.myapplication.course.p2.news.data.remote.FakeNewsInterceptor
import com.example.myapplication.course.p2.news.data.remote.NewsResponseDto
import com.example.myapplication.course.p2.news.data.remote.toArticle
import com.example.myapplication.course.p2.news.domain.Article
import com.example.myapplication.course.p2.news.ui.HeadlinesUiState
import com.example.myapplication.course.p2.news.ui.HeadlinesViewModel
import com.example.myapplication.course.p2.viewmodel.MainDispatcherRule
import java.io.IOException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import okhttp3.OkHttpClient
import okhttp3.Request
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class NewsViewModelTest {
    // region viewmodeltest
    @get:Rule
    val mainRule = MainDispatcherRule() // bài 2.1

    private class FlakyRepository : HeadlinesRepository {
        var fail = true
        override suspend fun headlines(language: String): List<Article> {
            if (fail) throw IOException()
            return listOf(Article("a", "A", "", "", "Test", null, 0))
        }
    }

    @Test
    fun loi_roiThuLaiThanhCong() = runTest {
        val repository = FlakyRepository()
        val viewModel = HeadlinesViewModel(repository)

        viewModel.uiState.test {
            assertEquals(HeadlinesUiState.Loading, awaitItem())
            assertTrue(awaitItem() is HeadlinesUiState.Error)

            repository.fail = false
            viewModel.load()

            assertEquals(HeadlinesUiState.Loading, awaitItem())
            assertTrue(awaitItem() is HeadlinesUiState.Success)
        }
    }
    // endregion

    // region fakeservertest
    @Test
    fun serverGia_traJsonDocDuoc_vaBiLoiDungSoLan() {
        val controls = FakeNewsControls().apply { delayMillis = 0 }
        val client = OkHttpClient.Builder().addInterceptor(FakeNewsInterceptor(controls)).build()
        val request = Request.Builder().url("https://news.example.com/v1/headlines?lang=en").build()
        controls.failNextRequests(1)

        assertThrows(IOException::class.java) { client.newCall(request).execute() }

        val body = client.newCall(request).execute().use { it.body.string() }
        val articles = Json.decodeFromString<NewsResponseDto>(body).articles.map { it.toArticle() }
        assertEquals("en-1", articles.first().id)
    }
    // endregion
}
