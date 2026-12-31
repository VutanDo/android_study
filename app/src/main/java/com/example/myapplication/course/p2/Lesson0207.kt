package com.example.myapplication.course.p2

import com.example.myapplication.course.Demo
import com.example.myapplication.course.p2.cafe.HiltCafeDemo
import com.example.myapplication.course.p2.cafe.ManualCafeDemo
import com.example.myapplication.course.p2.cafe.ScopesDemo

/** Bài 2.7: Hilt: Dependency Injection. */
val lesson0207Demos: List<Demo> = listOf(
    Demo("0207-manual-di", "2.7 · Quán cà phê: DI thủ công") { ManualCafeDemo() },
    Demo("0207-hilt-cafe", "2.7 · Quán cà phê: Hilt") { HiltCafeDemo() },
    Demo("0207-scopes", "2.7 · Scope: ai dùng chung object nào") { ScopesDemo() },
)
