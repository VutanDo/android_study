package com.example.myapplication.course.p2

import com.example.myapplication.course.Demo
import com.example.myapplication.course.p2.flow.CallbackFlowDemo
import com.example.myapplication.course.p2.flow.HotColdDemo
import com.example.myapplication.course.p2.flow.SearchDemo

/** Bài 2.3: Flow & StateFlow. */
val lesson0203Demos: List<Demo> = listOf(
    Demo("0203-search", "2.3 · Tìm kiếm với debounce và flatMapLatest") { SearchDemo() },
    Demo("0203-hot-cold", "2.3 · Cold flow và stateIn") { HotColdDemo() },
    Demo("0203-callback", "2.3 · callbackFlow") { CallbackFlowDemo() },
)
