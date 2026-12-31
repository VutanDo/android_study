package com.example.myapplication.course.p2.news

import com.example.myapplication.course.p2.news.data.local.ArticleEntity
import com.example.myapplication.course.p2.news.data.local.ArticleRow
import com.example.myapplication.course.p2.news.data.local.FavoriteEntity
import com.example.myapplication.course.p2.news.data.local.NewsDao
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map

// region fakedao
/** DAO trong bộ nhớ: hai "bảng" là hai StateFlow. replaceFeed() thì dùng đúng code thật trong NewsDao. */
class FakeNewsDao : NewsDao {
    private val articles = MutableStateFlow<Map<String, ArticleEntity>>(emptyMap())
    private val favorites = MutableStateFlow<Set<String>>(emptySet())

    private val rows = combine(articles, favorites) { byId, favoriteIds ->
        byId.values.sortedByDescending { it.publishedAt }.map { ArticleRow(it, it.id in favoriteIds) }
    }

    override fun observeFeed(language: String): Flow<List<ArticleRow>> =
        rows.map { list -> list.filter { it.article.language == language } }.distinctUntilChanged()

    override fun observeFavorites(): Flow<List<ArticleRow>> =
        rows.map { list -> list.filter { it.isFavorite } }.distinctUntilChanged()

    override fun observeArticle(id: String): Flow<ArticleRow?> =
        rows.map { list -> list.firstOrNull { it.article.id == id } }.distinctUntilChanged()

    override suspend fun upsert(articles: List<ArticleEntity>) {
        this.articles.value += articles.associateBy { it.id }
    }

    override suspend fun deleteStale(language: String, keepIds: List<String>) {
        articles.value = articles.value.filterValues {
            it.language != language || it.id in keepIds || it.id in favorites.value
        }
    }

    override suspend fun addFavorite(favorite: FavoriteEntity) {
        favorites.value += favorite.articleId
    }

    override suspend fun removeFavorite(articleId: String) {
        favorites.value -= articleId
    }
}
// endregion
