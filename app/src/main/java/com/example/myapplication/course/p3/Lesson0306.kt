package com.example.myapplication.course.p3

import com.example.myapplication.course.Demo
import com.example.myapplication.course.p3.interop06.ComposeInXmlScreen
import com.example.myapplication.course.p3.interop06.FragmentScreen
import com.example.myapplication.course.p3.interop06.ReuseScreen
import com.example.myapplication.course.p3.interop06.SpannableScreen
import com.example.myapplication.course.p3.interop06.WebViewScreen

/** Bài 3.6: Fragment, View/XML & interop. */
val lesson0306Demos: List<Demo> = listOf(
    Demo("0306-spannable", "3.6 · TextView có Spannable trong Compose") { SpannableScreen() },
    Demo("0306-webview", "3.6 · WebView trong Compose") { WebViewScreen() },
    Demo("0306-view-reuse", "3.6 · AndroidView trong LazyColumn") { ReuseScreen() },
    Demo("0306-fragment", "3.6 · AndroidFragment và vòng đời") { FragmentScreen() },
    Demo("0306-compose-in-xml", "3.6 · ComposeView trong layout XML") { ComposeInXmlScreen() },
)
