package com.example.myapplication.course.p3

import com.example.myapplication.course.p2.viewmodel.MainDispatcherRule
import com.example.myapplication.course.p3.arch.data.FavoritesRepository
import com.example.myapplication.course.p3.arch.domain.GetShelfUseCase
import com.example.myapplication.course.p3.arch.ui.ShelfViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ShelfViewModelTest {
    @get:Rule
    val mainRule = MainDispatcherRule()

    private val repository = FakeBookRepository(listOf(book("a")))
    private val favorites = FavoritesRepository()
    private fun viewModel() = ShelfViewModel(GetShelfUseCase(repository, favorites), repository, favorites)

    // region vm-test
    @Test
    fun `mat mang thi bao loi, thu lai thi co sach`() = runTest {
        repository.offline = true
        val vm = viewModel()
        // uiState dùng WhileSubscribed: phải có người thu thập thì giá trị mới chảy
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.uiState.collect() }
        advanceUntilIdle()
        assertEquals("Không có kết nối mạng.", vm.uiState.value.errorMessage)

        repository.offline = false
        vm.refresh()
        advanceUntilIdle()

        assertFalse(vm.uiState.value.isLoading)
        assertEquals(listOf("a"), vm.uiState.value.books.map { it.id })
    }
    // endregion
}
