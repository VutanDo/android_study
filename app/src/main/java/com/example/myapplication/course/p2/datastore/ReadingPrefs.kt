package com.example.myapplication.course.p2.datastore

// region serializer
import android.content.Context
import androidx.datastore.core.CorruptionException
import androidx.datastore.core.Serializer
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import androidx.datastore.dataStore
import java.io.InputStream
import java.io.OutputStream
import kotlinx.serialization.Serializable
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json

/** Kiểu dữ liệu của file. Mọi field có giá trị mặc định để đọc được file do bản cũ ghi. */
@Serializable
data class ReadingPrefs(
    val minutesPerDay: Int = 15,
    val topics: Set<String> = setOf("Kotlin"),
)

object ReadingPrefsSerializer : Serializer<ReadingPrefs> {
    private val json = Json { ignoreUnknownKeys = true }

    override val defaultValue = ReadingPrefs()

    override suspend fun readFrom(input: InputStream): ReadingPrefs = try {
        json.decodeFromString<ReadingPrefs>(input.readBytes().decodeToString())
    } catch (e: SerializationException) {
        // Báo đúng loại lỗi để corruptionHandler xử lý được.
        throw CorruptionException("Không đọc được ReadingPrefs", e)
    }

    override suspend fun writeTo(t: ReadingPrefs, output: OutputStream) {
        output.write(json.encodeToString(t).encodeToByteArray())
    }
}

val Context.lesson0205ReadingStore by dataStore(
    fileName = "lesson0205_reading.json",
    serializer = ReadingPrefsSerializer,
    corruptionHandler = ReplaceFileCorruptionHandler { ReadingPrefs() },
)
// endregion

// region toggle
fun ReadingPrefs.toggleTopic(topic: String): ReadingPrefs =
    copy(topics = if (topic in topics) topics - topic else topics + topic)
// endregion
