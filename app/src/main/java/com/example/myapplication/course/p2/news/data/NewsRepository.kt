package com.example.myapplication.course.p2.news.data

import com.example.myapplication.course.p2.news.data.local.ArticleRow
import com.example.myapplication.course.p2.news.data.local.FavoriteEntity
import com.example.myapplication.course.p2.news.data.local.NewsDao
import com.example.myapplication.course.p2.news.data.local.toArticle
import com.example.myapplication.course.p2.news.data.local.toEntity
import com.example.myapplication.course.p2.news.domain.Article
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

// region contract
interface NewsRepository {
    /** Đọc: luôn từ database, phát lại mỗi khi bảng đổi. */
    fun observeFeed(language: String): Flow<List<Article>>
    fun observeFavorites(): Flow<List<Article>>
    fun observeArticle(id: String): Flow<Article?>

    /** Ghi: tải từ mạng rồi cất vào database. Không trả dữ liệu; lỗi thì ném exception. */
    suspend fun refresh(language: String)
    suspend fun setFavorite(id: String, favorite: Boolean)
}
// endregion

// region offlinefirst
class OfflineFirstNewsRepository @Inject constructor(
    private val remote: HeadlinesRepository, // tầng mạng của bài 2.9, dùng lại nguyên vẹn
    private val dao: NewsDao,
) : NewsRepository {
    override fun observeFeed(language: String): Flow<List<Article>> =
        dao.observeFeed(language).map { rows -> rows.map(ArticleRow::toArticle) }

    override fun observeFavorites(): Flow<List<Article>> =
        dao.observeFavorites().map { rows -> rows.map(ArticleRow::toArticle) }

    override fun observeArticle(id: String): Flow<Article?> =
        dao.observeArticle(id).map { it?.toArticle() }

    override suspend fun refresh(language: String) {
        // Mạng hỏng thì dòng này ném exception, database chưa bị đụng tới
        val articles = remote.headlines(language)
        dao.replaceFeed(language, articles.map { it.toEntity(language) })
    }

    override suspend fun setFavorite(id: String, favorite: Boolean) {
        if (favorite) dao.addFavorite(FavoriteEntity(id)) else dao.removeFavorite(id)
    }
}
// endregion
