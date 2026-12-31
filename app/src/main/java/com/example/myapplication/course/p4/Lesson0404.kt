package com.example.myapplication.course.p4

import com.example.myapplication.course.Demo
import com.example.myapplication.course.p4.memory.JankScreen
import com.example.myapplication.course.p4.memory.LeakScreen

/** Bài 4.4: Memory leak, ANR, Perfetto. */
val lesson0404Demos: List<Demo> = listOf(
    Demo("0404-leak", "4.4 Bộ nhớ: rò rỉ có kiểm soát") { LeakScreen() },
    Demo("0404-jank", "4.4 Main thread: jank, trace, StrictMode") { JankScreen() },
)
