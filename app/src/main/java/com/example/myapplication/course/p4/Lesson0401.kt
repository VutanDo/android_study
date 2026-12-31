package com.example.myapplication.course.p4

import com.example.myapplication.course.Demo
import com.example.myapplication.course.p4.compose.RestartDemo
import com.example.myapplication.course.p4.compose.SnapshotDemo

/** Bài 4.1: Compose internals. */
val lesson0401Demos: List<Demo> = listOf(
    Demo("0401-snapshot", "4.1 · Thí nghiệm Snapshot") { SnapshotDemo() },
    Demo("0401-restart", "4.1 · Đếm restart") { RestartDemo() },
)
