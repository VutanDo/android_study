package com.example.myapplication.course.p2.news.di

import android.content.Context
import androidx.room.Room
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import com.example.myapplication.course.p2.news.data.DataStoreNewsSettingsRepository
import com.example.myapplication.course.p2.news.data.NewsRepository
import com.example.myapplication.course.p2.news.data.NewsSettingsRepository
import com.example.myapplication.course.p2.news.data.OfflineFirstNewsRepository
import com.example.myapplication.course.p2.news.data.local.NewsDao
import com.example.myapplication.course.p2.news.data.local.NewsDatabase
import com.example.myapplication.course.p2.news.work.NewsRefreshScheduler
import com.example.myapplication.course.p2.news.work.WorkManagerNewsRefreshScheduler
import javax.inject.Singleton

// region database
@Module
@InstallIn(SingletonComponent::class)
object NewsDatabaseModule {
    @Provides
    @Singleton // hai instance của cùng một file DB sẽ không báo thay đổi cho nhau
    fun database(@ApplicationContext context: Context): NewsDatabase =
        Room.databaseBuilder(context, NewsDatabase::class.java, "news.db").build()

    @Provides
    fun newsDao(database: NewsDatabase): NewsDao = database.newsDao()
}
// endregion

// region binds
@Module
@InstallIn(SingletonComponent::class)
interface NewsBindsModule {
    @Binds
    fun newsRepository(impl: OfflineFirstNewsRepository): NewsRepository

    @Binds
    fun settingsRepository(impl: DataStoreNewsSettingsRepository): NewsSettingsRepository

    @Binds
    fun refreshScheduler(impl: WorkManagerNewsRefreshScheduler): NewsRefreshScheduler
}
// endregion
