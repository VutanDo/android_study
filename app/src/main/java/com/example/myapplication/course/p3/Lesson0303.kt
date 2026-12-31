package com.example.myapplication.course.p3

import com.example.myapplication.course.Demo
import com.example.myapplication.course.p3.anim.BasicsDemo
import com.example.myapplication.course.p3.anim.DonutDemo
import com.example.myapplication.course.p3.anim.SharedDemo
import com.example.myapplication.course.p3.anim.SwipeDemo

/** Bài 3.3: Animation, Canvas, custom layout. */
val lesson0303Demos: List<Demo> = listOf(
    Demo("0303-basics", "3.3 · Chọn API animation") { BasicsDemo() },
    Demo("0303-donut", "3.3 · Biểu đồ vòng (Canvas)") { DonutDemo() },
    Demo("0303-swipe", "3.3 · Thẻ vuốt có spring") { SwipeDemo() },
    Demo("0303-shared", "3.3 · AnimatedContent + shared element") { SharedDemo() },
)
