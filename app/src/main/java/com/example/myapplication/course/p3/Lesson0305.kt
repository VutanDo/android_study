package com.example.myapplication.course.p3

import com.example.myapplication.course.Demo
import com.example.myapplication.course.p3.testing05.CitySearchRoute
import com.example.myapplication.course.p3.testing05.FlakyLabScreen

/** Bài 3.5: Testing chuyên sâu. */
val lesson0305Demos: List<Demo> = listOf(
    Demo("0305-city-search", "3.5 · Màn hình được test: tìm thành phố") { CitySearchRoute() },
    Demo("0305-flaky-lab", "3.5 · Phòng thí nghiệm flaky test") { FlakyLabScreen() },
)
