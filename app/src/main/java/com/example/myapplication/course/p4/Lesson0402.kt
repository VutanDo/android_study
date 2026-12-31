package com.example.myapplication.course.p4

import com.example.myapplication.course.Demo
import com.example.myapplication.course.p4.coroutines.BridgeDemo
import com.example.myapplication.course.p4.coroutines.FlowInternalsDemo
import com.example.myapplication.course.p4.coroutines.StateMachineDemo

/** Bài 4.2: Coroutines internals. */
val lesson0402Demos: List<Demo> = listOf(
    Demo("0402-state-machine", "4.2 · State machine viết tay") { StateMachineDemo() },
    Demo("0402-bridge", "4.2 · suspendCancellableCoroutine") { BridgeDemo() },
    Demo("0402-flow", "4.2 · Cây Job và backpressure") { FlowInternalsDemo() },
)
