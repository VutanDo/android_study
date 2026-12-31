package com.example.myapplication.course.p3

import com.example.myapplication.course.Demo
import com.example.myapplication.course.p3.effects.DerivedStateDemo
import com.example.myapplication.course.p3.effects.DisposableDemo
import com.example.myapplication.course.p3.effects.EventsDemo
import com.example.myapplication.course.p3.effects.LaunchedEffectDemo
import com.example.myapplication.course.p3.effects.ProduceStateDemo
import com.example.myapplication.course.p3.effects.ScopeDemo
import com.example.myapplication.course.p3.effects.SideEffectDemo
import com.example.myapplication.course.p3.effects.SnapshotFlowDemo
import com.example.myapplication.course.p3.effects.UpdatedStateDemo
import com.example.myapplication.course.p3.effects.WrongKeyDemo

/** Bài 3.2: Compose: side-effects. */
val lesson0302Demos: List<Demo> = listOf(
    Demo("0302-launched-effect", "3.2 · LaunchedEffect và key") { LaunchedEffectDemo() },
    Demo("0302-wrong-key", "3.2 · Chọn sai key") { WrongKeyDemo() },
    Demo("0302-scope", "3.2 · rememberCoroutineScope") { ScopeDemo() },
    Demo("0302-disposable", "3.2 · DisposableEffect và rò rỉ") { DisposableDemo() },
    Demo("0302-updated-state", "3.2 · rememberUpdatedState") { UpdatedStateDemo() },
    Demo("0302-side-effect", "3.2 · SideEffect") { SideEffectDemo() },
    Demo("0302-produce-state", "3.2 · produceState") { ProduceStateDemo() },
    Demo("0302-derived", "3.2 · derivedStateOf và remember(key)") { DerivedStateDemo() },
    Demo("0302-snapshot-flow", "3.2 · snapshotFlow") { SnapshotFlowDemo() },
    Demo("0302-events", "3.2 · Sự kiện một lần từ ViewModel") { EventsDemo() },
)
