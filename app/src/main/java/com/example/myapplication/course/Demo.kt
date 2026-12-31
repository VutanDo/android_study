package com.example.myapplication.course

import androidx.compose.runtime.Composable

/**
 * Một màn hình demo của khóa học. [id] trùng tên ảnh chụp trong course/assets/img/<id>.png.
 * Mở trực tiếp: adb shell am start -n com.example.myapplication/.MainActivity --es demo <id>
 */
data class Demo(
    val id: String,
    val title: String,
    val content: @Composable () -> Unit,
)
