package com.example.myapplication.course.p3

import com.example.myapplication.course.Demo
import com.example.myapplication.course.p3.performance.DanhSachChamScreen
import com.example.myapplication.course.p3.performance.DanhSachNhanhScreen
import com.example.myapplication.course.p3.performance.StrictModeScreen

/** Bài 3.7: Hiệu năng & Baseline Profile. */
val lesson0307Demos: List<Demo> = listOf(
    Demo("0307-cham", "3.7 Danh sách recompose thừa") { DanhSachChamScreen() },
    Demo("0307-nhanh", "3.7 Danh sách đã sửa") { DanhSachNhanhScreen() },
    Demo("0307-strictmode", "3.7 StrictMode bắt ghi đĩa trên main") { StrictModeScreen() },
)
