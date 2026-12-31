package com.example.myapplication.course.p2

import com.example.myapplication.course.Demo
import com.example.myapplication.course.p2.news.ui.NewsApp

// region demos
/** Bài 2.10: 🛠 Dự án Tin tức (2): UI & đồng bộ. */
val lesson0210Demos: List<Demo> = listOf(
    Demo("0210-final", "Tin tức: app offline-first hoàn chỉnh") { NewsApp() },
    Demo("0210-detail", "Tin tức: màn chi tiết") { NewsApp(initialArticleId = "vi-1") },
)
// endregion
