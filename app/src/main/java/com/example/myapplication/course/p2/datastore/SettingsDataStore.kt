package com.example.myapplication.course.p2.datastore

// region delegate
import android.content.Context
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import androidx.datastore.preferences.SharedPreferencesMigration
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.preferencesDataStore

// Khai báo ở top-level, đúng một lần cho mỗi file: cả app dùng chung một instance.
val Context.lesson0205DataStore by preferencesDataStore(
    name = "lesson0205", // file: files/datastore/lesson0205.preferences_pb
    corruptionHandler = ReplaceFileCorruptionHandler { emptyPreferences() },
    produceMigrations = { context ->
        // Lần đọc đầu tiên: chuyển dữ liệu từ SharedPreferences cũ (nếu có) rồi xóa bản cũ.
        listOf(SharedPreferencesMigration(context, "lesson0205_legacy"))
    },
)
// endregion
