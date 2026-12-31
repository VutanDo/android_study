package com.example.myapplication.course.p2.news.domain

// region article
/** Một bài báo theo cách app hiểu: không annotation của JSON, không annotation của Room. */
data class Article(
    val id: String,
    val title: String,
    val summary: String,
    val content: String,
    val source: String,
    val imageUrl: String?,
    val publishedAt: Long, // epoch millis: so sánh và sắp xếp được ngay
    val isFavorite: Boolean = false,
)
// endregion
