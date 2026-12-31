package com.example.myapplication.course.p3.arch.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

// region route
@Composable
fun ShelfRoute(viewModel: ShelfViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    BookListScaffold(
        title = "Kệ sách (đã refactor)",
        chain = "UI → ViewModel → UseCase → Repository → API",
        books = state.books,
        isLoading = state.isLoading,
        errorMessage = state.errorMessage,
        onRetry = viewModel::refresh,
        onToggleFavorite = viewModel::onToggleFavorite,
    )
}
// endregion

@Composable
fun PicksRoute(viewModel: PicksViewModel = hiltViewModel()) {
    val picks by viewModel.picks.collectAsStateWithLifecycle()
    BookListScaffold(
        title = "Gợi ý hôm nay",
        chain = "2 cuốn điểm cao bạn chưa thích, cùng GetShelfUseCase",
        books = picks,
        onToggleFavorite = viewModel::onToggleFavorite,
    )
}
