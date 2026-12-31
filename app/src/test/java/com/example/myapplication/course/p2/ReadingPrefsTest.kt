package com.example.myapplication.course.p2

import androidx.datastore.core.CorruptionException
import com.example.myapplication.course.p2.datastore.ReadingPrefs
import com.example.myapplication.course.p2.datastore.ReadingPrefsSerializer
import com.example.myapplication.course.p2.datastore.toggleTopic
import java.io.ByteArrayOutputStream
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ReadingPrefsTest {
    // region serializer-test
    @Test
    fun writeThenRead_returnsSameValue() = runTest {
        val prefs = ReadingPrefs(minutesPerDay = 30, topics = setOf("Room", "Compose"))
        val output = ByteArrayOutputStream()

        ReadingPrefsSerializer.writeTo(prefs, output)

        assertEquals(prefs, ReadingPrefsSerializer.readFrom(output.toByteArray().inputStream()))
    }

    @Test
    fun oldFileWithoutTopics_usesDefault() = runTest {
        val old = """{"minutesPerDay":20}""".byteInputStream()

        assertEquals(ReadingPrefs(20, setOf("Kotlin")), ReadingPrefsSerializer.readFrom(old))
    }

    @Test
    fun brokenFile_throwsCorruption() = runTest {
        val result = runCatching { ReadingPrefsSerializer.readFrom("{oops".byteInputStream()) }

        assertTrue(result.exceptionOrNull() is CorruptionException)
    }
    // endregion

    @Test
    fun toggleTopic_addsAndRemoves() {
        val start = ReadingPrefs(topics = setOf("Kotlin"))

        assertEquals(setOf("Kotlin", "Room"), start.toggleTopic("Room").topics)
        assertEquals(emptySet<String>(), start.toggleTopic("Kotlin").topics)
    }
}
