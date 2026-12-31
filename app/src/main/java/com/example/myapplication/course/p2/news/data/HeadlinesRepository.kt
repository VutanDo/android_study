package com.example.myapplication.course.p2.news.data

import com.example.myapplication.course.p2.news.data.remote.NewsService
import com.example.myapplication.course.p2.news.data.remote.toArticle
import com.example.myapplication.course.p2.news.domain.Article
import java.io.IOException
import javax.inject.Inject
import kotlinx.serialization.SerializationException
import retrofit2.HttpException

// region headlines
/** Bản đầu tiên của tầng data (bài 2.9): chỉ có mạng. Bài 2.10 thêm Room. */
interface HeadlinesRepository {
    suspend fun headlines(language: String): List<Article>
}

class RemoteHeadlinesRepository @Inject constructor(
    private val service: NewsService,
) : HeadlinesRepository {
    // suspend của Retrofit đã "main-safe": không cần withContext(Dispatchers.IO) ở đây
    override suspend fun headlines(language: String): List<Article> =
        service.headlines(language).articles
            .map { it.toArticle() }
            .sortedByDescending { it.publishedAt }
}
// endregion

// region messages
/** Đổi exception thành câu người dùng hiểu được. Lỗi lạ thì ném tiếp: đó là bug, đừng giấu. */
fun Throwable.toNewsMessage(): String = when (this) {
    is IOException -> "Không có kết nối mạng. Kiểm tra Wi-Fi rồi thử lại."
    is HttpException -> "Máy chủ báo lỗi ${code()}."
    is SerializationException -> "Dữ liệu từ máy chủ không đúng định dạng."
    else -> throw this
}
// endregion
