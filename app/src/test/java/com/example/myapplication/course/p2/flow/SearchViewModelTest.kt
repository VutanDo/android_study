package com.example.myapplication.course.p2.flow

import app.cash.turbine.test
import com.example.myapplication.course.p2.viewmodel.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.currentTime
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import java.io.IOException

@OptIn(ExperimentalCoroutinesApi::class)
class SearchViewModelTest {
    @get:Rule
    val mainRule = MainDispatcherRule()

    // region fake
    private val calls = mutableListOf<String>()
    private val repository = ProductRepository { query ->
        calls += query
        delay(500)
        if (query == "lỗi") throw IOException("sập")
        listOf(Product("món $query"), Product("hết $query", inStock = false))
    }

    private fun success(query: String) =
        SearchResult.Success(listOf(Product("món $query"), Product("hết $query", inStock = false)))
    // endregion

    // region search-test
    @Test
    fun `go lien tuc chi tim mot lan`() = runTest {
        val vm = SearchViewModel(repository)
        vm.result.test {
            assertEquals(SearchResult.Loading, awaitItem())
            vm.onQueryChange("t")
            advanceTimeBy(100)
            vm.onQueryChange("tr")
            advanceTimeBy(100)
            vm.onQueryChange("trà")

            assertEquals(success("trà"), awaitItem())
            assertEquals(listOf("trà"), calls)
            assertEquals(1_000, currentTime) // 200 gõ + 300 debounce + 500 tìm
        }
    }
    // endregion

    // region latest-test
    @Test
    fun `chu moi huy luot tim cu`() = runTest {
        val vm = SearchViewModel(repository)
        vm.result.test {
            assertEquals(SearchResult.Loading, awaitItem())
            vm.onQueryChange("a")
            advanceTimeBy(400) // qua debounce, đang tìm "a" dở
            vm.onQueryChange("ab")

            assertEquals(success("ab"), awaitItem()) // không hề thấy kết quả của "a"
            assertEquals(listOf("a", "ab"), calls)
        }
    }
    // endregion

    // region error-test
    @Test
    fun `loi mot luot khong giet duong ong`() = runTest {
        val vm = SearchViewModel(repository)
        vm.result.test {
            assertEquals(SearchResult.Loading, awaitItem())
            vm.onQueryChange("lỗi")
            assertEquals(SearchResult.Failure("sập"), awaitItem())

            vm.onQueryChange("trà")
            assertEquals(SearchResult.Loading, awaitItem())
            assertEquals(success("trà"), awaitItem())
        }
    }
    // endregion

    @Test
    fun `loc con hang khong goi lai repository`() = runTest {
        val vm = SearchViewModel(repository)
        vm.result.test {
            assertEquals(SearchResult.Loading, awaitItem())
            assertEquals(success("cà"), awaitItem())

            vm.onInStockOnlyChange(true)

            assertEquals(SearchResult.Success(listOf(Product("món cà"))), awaitItem())
            assertEquals(1, calls.size)
        }
    }

    // region subscribed-test
    @Test
    fun `WhileSubscribed giu nguon 5 giay sau khi het nguoi nghe`() = runTest {
        val vm = SearchViewModel(repository)
        suspend fun visit() = vm.result.test {
            while (awaitItem() == SearchResult.Loading) Unit
        }

        visit()
        advanceTimeBy(4_000) // quay lại trước hạn: nguồn còn chạy
        visit()
        assertEquals(1, calls.size)

        advanceTimeBy(6_000) // quá 5 giây: nguồn đã dừng, lần sau tìm lại
        vm.result.test {
            advanceTimeBy(1_000)
            cancelAndIgnoreRemainingEvents()
        }
        assertEquals(2, calls.size)
    }
    // endregion
}
