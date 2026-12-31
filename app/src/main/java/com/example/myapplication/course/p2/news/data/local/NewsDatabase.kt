package com.example.myapplication.course.p2.news.data.local

import androidx.room.Dao
import androidx.room.Database
import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.RoomDatabase
import androidx.room.Transaction
import androidx.room.Upsert
import com.example.myapplication.course.p2.news.domain.Article
import kotlinx.coroutines.flow.Flow

// region entities
@Entity(tableName = "articles")
data class ArticleEntity(
    @PrimaryKey val id: String,
    val language: String,
    val title: String,
    val summary: String,
    val content: String,
    val source: String,
    val imageUrl: String?,
    val publishedAt: Long,
)

/** Yêu thích là dữ liệu CỦA NGƯỜI DÙNG, để bảng riêng nên làm mới tin không đè lên được. */
@Entity(tableName = "favorites")
data class FavoriteEntity(@PrimaryKey val articleId: String)

/** Một dòng kết quả JOIN: các cột của articles cộng thêm cột isFavorite. */
data class ArticleRow(
    @Embedded val article: ArticleEntity,
    val isFavorite: Boolean,
)

fun ArticleRow.toArticle() = with(article) {
    Article(id, title, summary, content, source, imageUrl, publishedAt, isFavorite)
}

fun Article.toEntity(language: String) =
    ArticleEntity(id, language, title, summary, content, source, imageUrl, publishedAt)
// endregion

// region dao
@Dao
interface NewsDao {
    @Query(
        """
        SELECT a.*, f.articleId IS NOT NULL AS isFavorite
        FROM articles a LEFT JOIN favorites f ON f.articleId = a.id
        WHERE a.language = :language
        ORDER BY a.publishedAt DESC
        """,
    )
    fun observeFeed(language: String): Flow<List<ArticleRow>>

    @Query(
        """
        SELECT a.*, 1 AS isFavorite
        FROM articles a JOIN favorites f ON f.articleId = a.id
        ORDER BY a.publishedAt DESC
        """,
    )
    fun observeFavorites(): Flow<List<ArticleRow>>

    @Query(
        """
        SELECT a.*, f.articleId IS NOT NULL AS isFavorite
        FROM articles a LEFT JOIN favorites f ON f.articleId = a.id
        WHERE a.id = :id
        """,
    )
    fun observeArticle(id: String): Flow<ArticleRow?>

    @Upsert
    suspend fun upsert(articles: List<ArticleEntity>)

    @Query(
        """
        DELETE FROM articles
        WHERE language = :language
          AND id NOT IN (:keepIds)
          AND id NOT IN (SELECT articleId FROM favorites)
        """,
    )
    suspend fun deleteStale(language: String, keepIds: List<String>)

    /** Một transaction: người quan sát không bao giờ thấy trạng thái "ghi dở". */
    @Transaction
    suspend fun replaceFeed(language: String, articles: List<ArticleEntity>) {
        upsert(articles)
        deleteStale(language, articles.map { it.id })
    }

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun addFavorite(favorite: FavoriteEntity)

    @Query("DELETE FROM favorites WHERE articleId = :articleId")
    suspend fun removeFavorite(articleId: String)
}
// endregion

// region database
@Database(entities = [ArticleEntity::class, FavoriteEntity::class], version = 1, exportSchema = false)
abstract class NewsDatabase : RoomDatabase() {
    abstract fun newsDao(): NewsDao
}
// endregion
