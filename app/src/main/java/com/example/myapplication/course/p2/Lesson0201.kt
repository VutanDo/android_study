package com.example.myapplication.course.p2

import com.example.myapplication.course.Demo
import com.example.myapplication.course.p2.viewmodel.CounterCompareDemo
import com.example.myapplication.course.p2.viewmodel.SavedStateDemo
import com.example.myapplication.course.p2.viewmodel.TodoRoute

/** Bài 2.1: ViewModel & UDF. */
val lesson0201Demos: List<Demo> = listOf(
    Demo("0201-counter-vm", "2.1 · remember, rememberSaveable, ViewModel") { CounterCompareDemo() },
    Demo("0201-todo-udf", "2.1 · Todo theo UDF") { TodoRoute() },
    Demo("0201-saved-state", "2.1 · SavedStateHandle") { SavedStateDemo() },
)
