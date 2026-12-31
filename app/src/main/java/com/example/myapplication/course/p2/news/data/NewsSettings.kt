package com.example.myapplication.course.p2.news.data

import android.content.Context
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map

// region model
enum class ThemeMode { SYSTEM, LIGHT, DARK }

data class NewsSettings(
    val theme: ThemeMode = ThemeMode.SYSTEM,
    val language: String = "vi",
    val autoRefresh: Boolean = true,
)

interface NewsSettingsRepository {
    val settings: Flow<NewsSettings>
    suspend fun setTheme(theme: ThemeMode)
    suspend fun setLanguage(language: String)
    suspend fun setAutoRefresh(enabled: Boolean)
}
// endregion

// region datastore
private val Context.newsSettingsStore by preferencesDataStore(name = "news_settings")

@Singleton
class DataStoreNewsSettingsRepository @Inject constructor(
    @param:ApplicationContext private val context: Context,
) : NewsSettingsRepository {
    private val themeKey = stringPreferencesKey("theme")
    private val languageKey = stringPreferencesKey("language")
    private val autoRefreshKey = booleanPreferencesKey("auto_refresh")

    override val settings: Flow<NewsSettings> = context.newsSettingsStore.data
        .catch { e -> if (e is IOException) emit(emptyPreferences()) else throw e }
        .map { it.toSettings() }

    private fun Preferences.toSettings() = NewsSettings(
        // giá trị lạ (app cũ, file hỏng) thì quay về mặc định thay vì crash
        theme = ThemeMode.entries.firstOrNull { it.name == this[themeKey] } ?: ThemeMode.SYSTEM,
        language = this[languageKey] ?: "vi",
        autoRefresh = this[autoRefreshKey] ?: true,
    )

    override suspend fun setTheme(theme: ThemeMode) {
        context.newsSettingsStore.edit { it[themeKey] = theme.name }
    }

    override suspend fun setLanguage(language: String) {
        context.newsSettingsStore.edit { it[languageKey] = language }
    }

    override suspend fun setAutoRefresh(enabled: Boolean) {
        context.newsSettingsStore.edit { it[autoRefreshKey] = enabled }
    }
}
// endregion
