package com.example.myapplication.course.p3.paging

import androidx.paging.ExperimentalPagingApi
import androidx.paging.LoadType
import androidx.paging.Pager
import androidx.paging.PagingSource
import androidx.paging.PagingState
import androidx.paging.RemoteMediator
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.RoomDatabase
import androidx.room.Transaction
import androidx.room.Upsert
import java.io.IOException

// Phần giới thiệu RemoteMediator: biên dịch và test được, nhưng demo không dùng tới.

// region db
@Entity(tableName = "articles")
data class ArticleEntity(@PrimaryKey val id: Int, val title: String, val topic: String)

/** Một dòng duy nhất: lần APPEND tới phải xin server từ offset nào. */
@Entity(tableName = "next_offset")
data class NextOffset(@PrimaryKey val id: Int = 0, val offset: Int?)

/** Phần mediator cần ở database; tách thành interface để test bằng bản giả. */
interface ArticleStore {
    suspend fun nextOffset(): Int?
    suspend fun save(articles: List<ArticleEntity>, nextOffset: Int?, clear: Boolean)
}

@Dao
abstract class ArticleDao : ArticleStore {
    @Query("SELECT * FROM articles ORDER BY id")
    abstract fun pagingSource(): PagingSource<Int, ArticleEntity> // Room tự sinh PagingSource

    @Query("SELECT `offset` FROM next_offset WHERE id = 0")
    abstract override suspend fun nextOffset(): Int?

    @Upsert
    protected abstract suspend fun upsert(articles: List<ArticleEntity>)

    @Upsert
    protected abstract suspend fun upsert(next: NextOffset)

    @Query("DELETE FROM articles")
    protected abstract suspend fun deleteAll()

    @Transaction // xóa, ghi bài và ghi key: được cả hoặc không gì cả
    override suspend fun save(articles: List<ArticleEntity>, nextOffset: Int?, clear: Boolean) {
        if (clear) deleteAll()
        upsert(articles)
        upsert(NextOffset(offset = nextOffset))
    }
}

@Database(entities = [ArticleEntity::class, NextOffset::class], version = 1, exportSchema = false)
abstract class Lesson0304Database : RoomDatabase() {
    abstract fun articleDao(): ArticleDao
}
// endregion

// region mediator
@OptIn(ExperimentalPagingApi::class)
class ArticleRemoteMediator(
    private val server: FakeArticleServer,
    private val store: ArticleStore,
) : RemoteMediator<Int, ArticleEntity>() {

    override suspend fun load(
        loadType: LoadType,
        state: PagingState<Int, ArticleEntity>,
    ): MediatorResult {
        val offset = when (loadType) {
            LoadType.REFRESH -> 0
            LoadType.PREPEND -> return MediatorResult.Success(endOfPaginationReached = true)
            LoadType.APPEND -> store.nextOffset()
                ?: return MediatorResult.Success(endOfPaginationReached = true)
        }
        val limit = if (loadType == LoadType.REFRESH) state.config.initialLoadSize else state.config.pageSize
        return try {
            val articles = server.fetch(offset, limit)
            val next = (offset + articles.size).takeIf { articles.isNotEmpty() && it < server.total }
            store.save(
                articles.map { ArticleEntity(it.id, it.title, it.topic) },
                nextOffset = next,
                clear = loadType == LoadType.REFRESH, // chỉ xóa cache SAU KHI đã tải được bản mới
            )
            MediatorResult.Success(endOfPaginationReached = next == null)
        } catch (e: IOException) {
            MediatorResult.Error(e)
        }
    }
}

@OptIn(ExperimentalPagingApi::class)
fun offlineArticlePager(server: FakeArticleServer, dao: ArticleDao): Pager<Int, ArticleEntity> = Pager(
    config = articlePagingConfig,
    remoteMediator = ArticleRemoteMediator(server, dao), // mạng -> database
    pagingSourceFactory = { dao.pagingSource() }, // database -> giao diện
)
// endregion
