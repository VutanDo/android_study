package com.example.myapplication.course.p3

import com.example.myapplication.course.Demo
import com.example.myapplication.course.p3.arch.before.BeforeShelfRoute
import com.example.myapplication.course.p3.arch.ui.PicksRoute
import com.example.myapplication.course.p3.arch.ui.ShelfRoute

/** Bài 3.1: Clean Architecture & multi-module. */
val lesson0301Demos: List<Demo> = listOf(
    Demo("0301-before", "3.1 · ViewModel gọi API trực tiếp") { BeforeShelfRoute() },
    Demo("0301-after", "3.1 · Repository + use case") { ShelfRoute() },
    Demo("0301-reuse", "3.1 · Màn thứ hai dùng lại use case") { PicksRoute() },
)
