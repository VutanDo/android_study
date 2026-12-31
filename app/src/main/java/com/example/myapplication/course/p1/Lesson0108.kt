package com.example.myapplication.course.p1

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.navigation.compose.rememberNavController
import com.example.myapplication.course.Demo
import com.example.myapplication.course.p1.nav.ArgsNavDemo
import com.example.myapplication.course.p1.nav.BasicNavDemo
import com.example.myapplication.course.p1.nav.BottomBarDemo
import com.example.myapplication.course.p1.nav.LoginNavDemo
import com.example.myapplication.course.p1.nav.ProductDetailRoute

// region demos
val lesson0108Demos: List<Demo> = listOf(
    Demo("0108-basic", "Navigation: 2 màn hình") { BasicNavDemo() },
    Demo("0108-args", "Navigation: danh sách truyền id") { ArgsNavDemo() },
    Demo("0108-detail", "Navigation: màn chi tiết nhận id") { ArgsDetailDemo() },
    Demo("0108-popupto", "Navigation: popUpTo sau đăng nhập") { LoginNavDemo() },
    Demo("0108-bottom-bar", "Navigation: bottom bar 3 tab") { BottomBarDemo() },
)
// endregion

/** Mở thẳng màn chi tiết để chụp ảnh. */
@Composable
private fun ArgsDetailDemo() {
    val navController = rememberNavController()
    ArgsNavDemo(navController)
    LaunchOnce { navController.navigate(ProductDetailRoute(2)) }
}

/** Chạy [block] đúng một lần cho demo: xoay máy không chạy lại. */
@Composable
internal fun LaunchOnce(block: () -> Unit) {
    var done by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        if (!done) {
            done = true
            block()
        }
    }
}
