package com.example.myapplication.course.p2

import com.example.myapplication.course.Demo
import com.example.myapplication.course.p2.coroutines.CancelDemo
import com.example.myapplication.course.p2.coroutines.RepeatLifecycleDemo
import com.example.myapplication.course.p2.coroutines.SupervisorDemo
import com.example.myapplication.course.p2.coroutines.TimingDemo

/** Bài 2.2: Coroutines. */
val lesson0202Demos: List<Demo> = listOf(
    Demo("0202-parallel", "2.2 · Tuần tự và song song") { TimingDemo() },
    Demo("0202-cancel", "2.2 · Hủy hợp tác") { CancelDemo() },
    Demo("0202-supervisor", "2.2 · Job và SupervisorJob") { SupervisorDemo() },
    Demo("0202-lifecycle", "2.2 · repeatOnLifecycle") { RepeatLifecycleDemo() },
)
