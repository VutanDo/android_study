package com.example.myapplication.course.p4

import com.example.myapplication.course.Demo
import com.example.myapplication.course.p4.processdeath.BundleSizeScreen
import com.example.myapplication.course.p4.processdeath.RestoreScreen
import com.example.myapplication.course.p4.processdeath.SurvivorsScreen

/** Bài 4.3: Process death & SavedState. */
val lesson0403Demos: List<Demo> = listOf(
    Demo("0403-survivors", "4.3 Process death: ai sống sót?") { SurvivorsScreen() },
    Demo("0403-restore", "4.3 Process death: lưu id, dựng lại object") { RestoreScreen() },
    Demo("0403-bundle-size", "4.3 Process death: Bundle nặng bao nhiêu?") { BundleSizeScreen() },
)
