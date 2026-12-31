package com.example.myapplication.course.p2

import androidx.compose.runtime.Composable
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import com.example.myapplication.course.Demo
import com.example.myapplication.course.p2.news.data.remote.FakeNewsControls
import com.example.myapplication.course.p2.news.ui.HeadlinesRoute
import com.example.myapplication.course.p2.news.ui.HeadlinesViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

// region demos
/** Bài 2.9: 🛠 Dự án Tin tức (1): Data offline-first. */
val lesson0209Demos: List<Demo> = listOf(
    Demo("0209-list", "Tin tức: danh sách từ Retrofit") {
        // key riêng cho từng demo để hai demo không dùng chung một ViewModel
        HeadlinesRoute(hiltViewModel<HeadlinesViewModel>(key = "0209-list"))
    },
    Demo("0209-error", "Tin tức: lỗi mạng và thử lại") { FlakyNetworkDemo() },
)

@Composable
private fun FlakyNetworkDemo() {
    // Phải tạo TRƯỚC HeadlinesViewModel, vì ViewModel kia gọi mạng ngay trong init
    hiltViewModel<FailFirstRequestViewModel>()
    HeadlinesRoute(hiltViewModel<HeadlinesViewModel>(key = "0209-error"))
}

/** Chỉ phục vụ demo: cho request đầu tiên hỏng, bấm "Thử lại" là thành công. */
@HiltViewModel
class FailFirstRequestViewModel @Inject constructor(controls: FakeNewsControls) : ViewModel() {
    init {
        controls.failNextRequests(1)
    }
}
// endregion
