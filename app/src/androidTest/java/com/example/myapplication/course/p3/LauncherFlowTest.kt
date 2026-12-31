package com.example.myapplication.course.p3

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasScrollToNodeAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import com.example.myapplication.MainActivity
import org.junit.Rule
import org.junit.Test

/** Đầu cuối: mở Activity thật (Hilt thật), đi từ danh sách demo vào màn hình. */
class LauncherFlowTest {
    // region e2e
    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>() // không gọi setContent nữa

    @Test
    fun openCitySearchFromLauncher() {
        // Item ngoài màn hình của LazyColumn chưa tồn tại: phải cuộn tới trước.
        composeRule.onNode(hasScrollToNodeAction())
            .performScrollToNode(hasText("0305-city-search"))
        composeRule.onNodeWithText("0305-city-search").performClick()

        composeRule.onNodeWithText("Tìm thành phố").assertIsDisplayed()
    }
    // endregion
}
