package com.example.myapplication.course.p3

import com.example.myapplication.course.Demo
import com.example.myapplication.course.p3.security.KeystoreScreen
import com.example.myapplication.course.p3.security.KiemTraLinkScreen

/** Bài 3.8: Bảo mật & R8. */
val lesson0308Demos: List<Demo> = listOf(
    Demo("0308-keystore", "3.8 Mã hóa bằng Android Keystore") { KeystoreScreen() },
    Demo("0308-link", "3.8 Lọc link trước khi mở WebView") { KiemTraLinkScreen() },
)
