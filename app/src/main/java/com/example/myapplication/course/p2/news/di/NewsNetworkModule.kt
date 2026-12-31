package com.example.myapplication.course.p2.news.di

import com.example.myapplication.course.p2.news.data.HeadlinesRepository
import com.example.myapplication.course.p2.news.data.RemoteHeadlinesRepository
import com.example.myapplication.course.p2.news.data.remote.FakeNewsInterceptor
import com.example.myapplication.course.p2.news.data.remote.NewsService
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Qualifier
import javax.inject.Singleton
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory

// region qualifier
/** Đánh dấu các binding kiểu "dùng chung" (OkHttpClient, Retrofit, Json) là của dự án Tin tức. */
@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class NewsApi
// endregion

// region network
@Module
@InstallIn(SingletonComponent::class)
object NewsNetworkModule {
    @Provides
    @NewsApi
    fun json(): Json = Json { ignoreUnknownKeys = true } // server thêm trường mới, app cũ vẫn chạy

    @Provides
    @Singleton
    @NewsApi
    fun okHttpClient(fake: FakeNewsInterceptor): OkHttpClient =
        OkHttpClient.Builder().addInterceptor(fake).build()

    @Provides
    @Singleton
    @NewsApi
    fun retrofit(@NewsApi client: OkHttpClient, @NewsApi json: Json): Retrofit =
        Retrofit.Builder()
            .baseUrl("https://news.example.com/")
            .client(client)
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()

    @Provides
    @Singleton
    fun newsService(@NewsApi retrofit: Retrofit): NewsService = retrofit.create(NewsService::class.java)
}
// endregion

// region binds
@Module
@InstallIn(SingletonComponent::class)
interface HeadlinesModule {
    @Binds
    fun headlinesRepository(impl: RemoteHeadlinesRepository): HeadlinesRepository
}
// endregion
