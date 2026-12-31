package com.example.myapplication.course.p3

import androidx.paging.testing.asSnapshot
import com.example.myapplication.course.p2.viewmodel.MainDispatcherRule
import com.example.myapplication.course.p3.paging.FakeArticleServer
import com.example.myapplication.course.p3.paging.PagingViewModel
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class PagingViewModelTest {

    @get:Rule
    val mainRule = MainDispatcherRule()

    // region snapshot-test
    @Test
    fun `cuon toi bai 100 thi cac trang truoc do da duoc nap`() = runTest(mainRule.dispatcher) {
        val viewModel = PagingViewModel(FakeArticleServer())

        val items = viewModel.articles.asSnapshot { scrollTo(index = 100) }

        assertTrue(items.size > 100)
        assertEquals(List(items.size) { it }, items.map { it.id }) // không trùng, không sót
    }

    @Test
    fun `loc chi Kotlin`() = runTest(mainRule.dispatcher) {
        val viewModel = PagingViewModel(FakeArticleServer(total = 90))
        viewModel.setOnlyKotlin(true)

        val items = viewModel.articles.asSnapshot()

        assertTrue(items.isNotEmpty())
        assertTrue(items.all { it.topic == "Kotlin" })
    }
    // endregion
}
