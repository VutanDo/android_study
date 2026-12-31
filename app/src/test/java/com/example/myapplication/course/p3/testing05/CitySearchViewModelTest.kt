package com.example.myapplication.course.p3.testing05

import app.cash.turbine.test
import io.mockk.confirmVerified
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

// region setup
@OptIn(ExperimentalCoroutinesApi::class)
class CitySearchViewModelTest {
    @get:Rule
    val mainRule = MainDispatcherRule()

    private val repository = FakeCityRepository()
    private val analytics = mockk<SearchAnalytics>(relaxUnitFun = true)

    private fun createViewModel() = CitySearchViewModel(repository, analytics)

    /** uiState dùng WhileSubscribed: không ai collect thì pipeline không chạy. */
    private fun TestScope.collectState(viewModel: CitySearchViewModel) {
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect()
        }
    }

    private fun CitySearchViewModel.names() =
        (uiState.value as CitySearchUiState.Content).rows.map { it.city.name }
    // endregion

    // region debounce-test
    @Test
    fun typing_searchesOnlyAfterUserPauses() = runTest {
        val viewModel = createViewModel()
        collectState(viewModel)
        advanceUntilIdle() // lần tìm đầu tiên với ô trống

        viewModel.onQueryChange("H")
        advanceTimeBy(100)
        viewModel.onQueryChange("Hu")
        advanceTimeBy(100)
        viewModel.onQueryChange("Huế")
        advanceTimeBy(SEARCH_DEBOUNCE_MILLIS)
        runCurrent() // chạy nốt việc đến hạn đúng tại mốc này

        assertEquals(listOf("", "Huế"), repository.searchedQueries)
        assertEquals(CitySearchUiState.Loading, viewModel.uiState.value)

        advanceTimeBy(repository.latencyMillis)
        runCurrent()
        assertEquals(listOf("Huế"), viewModel.names())
    }
    // endregion

    // region error-test
    @Test
    fun failure_showsError_thenRetrySucceeds() = runTest {
        repository.failing = true
        val viewModel = createViewModel()
        collectState(viewModel)
        advanceUntilIdle()
        assertEquals(CitySearchUiState.Error, viewModel.uiState.value)

        repository.failing = false
        viewModel.onRetry()
        advanceUntilIdle()

        assertEquals(sampleCities.size, viewModel.names().size)
    }
    // endregion

    // region turbine-test
    @Test
    fun uiState_goesFromLoadingToContentToEmpty() = runTest {
        val viewModel = createViewModel()

        viewModel.uiState.test {
            assertEquals(CitySearchUiState.Loading, awaitItem())
            assertTrue(awaitItem() is CitySearchUiState.Content)

            viewModel.onQueryChange("zzz")
            assertEquals(CitySearchUiState.Loading, awaitItem())
            assertEquals(CitySearchUiState.Empty("zzz"), awaitItem())
        }
    }
    // endregion

    // region mock-test
    @Test
    fun toggleFavorite_updatesRow_andReportsOnce() = runTest {
        val viewModel = createViewModel()
        collectState(viewModel)
        advanceUntilIdle()

        viewModel.onToggleFavorite(4)
        advanceUntilIdle()

        val rows = (viewModel.uiState.value as CitySearchUiState.Content).rows
        assertTrue(rows.single { it.city.id == 4 }.favorite) // state: hỏi fake
        verify(exactly = 1) { analytics.favoriteChanged(4, true) } // tương tác: hỏi mock
        confirmVerified(analytics)
    }
    // endregion
}
