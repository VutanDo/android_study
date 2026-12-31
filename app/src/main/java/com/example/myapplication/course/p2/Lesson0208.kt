package com.example.myapplication.course.p2

import com.example.myapplication.course.Demo
import com.example.myapplication.course.p2.work.ChainDemo
import com.example.myapplication.course.p2.work.PeriodicDemo
import com.example.myapplication.course.p2.work.SyncDemo

/** Bài 2.8: WorkManager, Notification, Permission. */
val lesson0208Demos: List<Demo> = listOf(
    Demo("0208-sync", "2.8 · Đồng bộ giả: tiến độ và thông báo") { SyncDemo() },
    Demo("0208-chain", "2.8 · Chuỗi công việc (chain)") { ChainDemo() },
    Demo("0208-periodic", "2.8 · Công việc định kỳ") { PeriodicDemo() },
)
