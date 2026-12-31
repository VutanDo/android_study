package com.example.myapplication.course.p2.news.data.remote

import retrofit2.http.GET
import retrofit2.http.Query

// region service
/** Retrofit sinh phần cài đặt của interface này (bài 2.6). */
interface NewsService {
    @GET("v1/headlines")
    suspend fun headlines(@Query("lang") language: String): NewsResponseDto
}
// endregion
