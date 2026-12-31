package com.example.myapplication.course.p2

// region setup
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.mutablePreferencesOf
import com.example.myapplication.course.p2.datastore.FontSize
import com.example.myapplication.course.p2.datastore.Settings
import com.example.myapplication.course.p2.datastore.SettingsKeys
import com.example.myapplication.course.p2.datastore.SettingsRepository
import com.example.myapplication.course.p2.datastore.toSettings
import java.io.File
import java.io.IOException
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class SettingsRepositoryTest {
    @get:Rule val folder = TemporaryFolder()

    private fun TestScope.newStore(file: File) =
        PreferenceDataStoreFactory.create(scope = backgroundScope) { file }
    // endregion

    // region tests
    @Test
    fun emptyFile_givesDefaults() = runTest {
        val repository = SettingsRepository(newStore(File(folder.root, "a.preferences_pb")))

        assertEquals(Settings(), repository.settings.first())
    }

    @Test
    fun savedValues_areReadBack() = runTest {
        val repository = SettingsRepository(newStore(File(folder.root, "b.preferences_pb")))

        repository.setUserName("  Lan ")
        repository.setDarkTheme(true)
        repository.setFontSize(FontSize.LARGE)

        assertEquals(Settings("Lan", true, FontSize.LARGE), repository.settings.first())
    }

    @Test
    fun unknownFontSize_fallsBackToDefault() {
        val preferences = mutablePreferencesOf(SettingsKeys.FONT_SIZE to "HUGE")

        assertEquals(FontSize.MEDIUM, preferences.toSettings().fontSize)
    }

    @Test
    fun readIOException_givesDefaults() = runTest {
        // DataStore giả luôn lỗi khi đọc: không cần làm hỏng đĩa thật.
        val broken = object : DataStore<Preferences> {
            override val data = flow<Preferences> { throw IOException("disk") }
            override suspend fun updateData(transform: suspend (t: Preferences) -> Preferences): Preferences =
                throw IOException("disk")
        }

        assertEquals(Settings(), SettingsRepository(broken).settings.first())
    }
    // endregion

    // region two-instances
    @Test
    fun twoStoresOnSameFile_throw() = runTest {
        val file = File(folder.root, "c.preferences_pb")
        newStore(file).data.first()

        val result = runCatching { newStore(file).data.first() }

        val message = result.exceptionOrNull()?.message.orEmpty()
        println(message)
        assertTrue(message.startsWith("There are multiple DataStores active for the same file"))
    }
    // endregion
}
