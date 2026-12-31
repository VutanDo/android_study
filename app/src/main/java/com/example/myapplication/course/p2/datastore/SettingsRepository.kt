package com.example.myapplication.course.p2.datastore

// region model
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import java.io.IOException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map

enum class FontSize(val label: String, val sp: Int) {
    SMALL("Nhỏ", 14), MEDIUM("Vừa", 18), LARGE("Lớn", 24)
}

data class Settings(
    val userName: String = "Khách",
    val darkTheme: Boolean = false,
    val fontSize: FontSize = FontSize.MEDIUM,
)
// endregion

// region keys
object SettingsKeys {
    val USER_NAME = stringPreferencesKey("user_name")
    val DARK_THEME = booleanPreferencesKey("dark_theme")
    val FONT_SIZE = stringPreferencesKey("font_size")
}

fun Preferences.toSettings(): Settings {
    val default = Settings()
    return Settings(
        userName = this[SettingsKeys.USER_NAME] ?: default.userName,
        darkTheme = this[SettingsKeys.DARK_THEME] ?: default.darkTheme,
        // Tên lạ (ví dụ bản cũ lưu "HUGE") không được làm app crash.
        fontSize = FontSize.entries.firstOrNull { it.name == this[SettingsKeys.FONT_SIZE] } ?: default.fontSize,
    )
}
// endregion

// region repository
class SettingsRepository(private val dataStore: DataStore<Preferences>) {
    val settings: Flow<Settings> = dataStore.data
        .catch { error ->
            // Đọc file lỗi (IOException): dùng mặc định. Lỗi khác là bug, cứ để nó nổ.
            if (error is IOException) emit(emptyPreferences()) else throw error
        }
        .map { it.toSettings() }
        .distinctUntilChanged()

    suspend fun setUserName(name: String) {
        dataStore.edit { it[SettingsKeys.USER_NAME] = name.trim() }
    }

    suspend fun setDarkTheme(enabled: Boolean) {
        dataStore.edit { it[SettingsKeys.DARK_THEME] = enabled }
    }

    suspend fun setFontSize(size: FontSize) {
        dataStore.edit { it[SettingsKeys.FONT_SIZE] = size.name }
    }
}
// endregion
