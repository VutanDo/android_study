package com.example.myapplication.course.p3.paging

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.cachedIn
import androidx.paging.filter
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine

// region config
val articlePagingConfig = PagingConfig(
    pageSize = 20,
    prefetchDistance = 5,
    initialLoadSize = 40,
    enablePlaceholders = false,
)
// endregion

data class Faults(val firstPage: Boolean = false, val nextPages: Boolean = false)

class PagingViewModel(
    private val server: FakeArticleServer = FakeArticleServer(),
) : ViewModel() {

    val requests: StateFlow<Int> = server.requests

    private val _onlyKotlin = MutableStateFlow(false)
    val onlyKotlin: StateFlow<Boolean> = _onlyKotlin.asStateFlow()

    private val _faults = MutableStateFlow(Faults())
    val faults: StateFlow<Faults> = _faults.asStateFlow()

    // region pager
    private val pages: Flow<PagingData<Article>> = Pager(
        config = articlePagingConfig,
        pagingSourceFactory = { ArticlePagingSource(server) }, // mỗi lần gọi phải trả đối tượng MỚI
    ).flow.cachedIn(viewModelScope) // bắt buộc đặt TRƯỚC combine

    val articles: Flow<PagingData<Article>> =
        combine(pages, _onlyKotlin) { pagingData, only ->
            if (only) pagingData.filter { it.topic == "Kotlin" } else pagingData
        }.cachedIn(viewModelScope)
    // endregion

    fun setOnlyKotlin(value: Boolean) {
        _onlyKotlin.value = value
    }

    fun setFaults(value: Faults) {
        server.failFirstPage = value.firstPage
        server.failNextPages = value.nextPages
        _faults.value = value
    }
}
