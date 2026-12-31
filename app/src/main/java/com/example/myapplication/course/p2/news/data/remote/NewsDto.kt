package com.example.myapplication.course.p2.news.data.remote

import com.example.myapplication.course.p2.news.domain.Article
import java.time.Instant
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// region dto
/** DTO (Data Transfer Object): chép đúng hình dạng JSON mà server trả về. */
@Serializable
data class NewsResponseDto(
    val status: String,
    val articles: List<ArticleDto>,
)

@Serializable
data class ArticleDto(
    val id: String,
    val title: String,
    val summary: String = "",              // server bỏ trường này thì dùng mặc định
    val content: String = "",
    val source: String,
    @SerialName("image_url") val imageUrl: String? = null,
    @SerialName("published_at") val publishedAt: String, // ISO-8601, ví dụ 2026-12-28T08:30:00Z
)
// endregion

// region mapper
/** Ranh giới giữa "chữ của server" và "kiểu của app": mọi chuyển đổi nằm ở đây. */
fun ArticleDto.toArticle() = Article(
    id = id,
    title = title,
    summary = summary,
    content = content,
    source = source,
    imageUrl = imageUrl,
    publishedAt = Instant.parse(publishedAt).toEpochMilli(),
)
// endregion
