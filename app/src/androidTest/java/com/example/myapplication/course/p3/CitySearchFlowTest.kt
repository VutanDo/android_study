package com.example.myapplication.course.p3

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performTextInput
import com.example.myapplication.course.p3.testing05.CitySearchRoute
import com.example.myapplication.course.p3.testing05.CitySearchTags
import com.example.myapplication.course.p3.testing05.CitySearchViewModel
import com.example.myapplication.course.p3.testing05.InMemoryCityRepository
import org.junit.Rule
import org.junit.Test

/** Tích hợp: screen + ViewModel thật + repository trong RAM (có độ trễ thật 600 ms). */
class CitySearchFlowTest {
    @get:Rule
    val composeRule = createComposeRule()

    // region wait
    @Test
    fun typing_filtersList() {
        val viewModel = CitySearchViewModel(InMemoryCityRepository()) { _, _ -> }
        composeRule.setContent { CitySearchRoute(viewModel) }

        // delay() trong viewModelScope chạy giờ thật, Compose không biết để mà chờ.
        composeRule.waitUntilExactlyOneExists(hasTestTag(CitySearchTags.LIST), timeoutMillis = 5_000)

        composeRule.onNodeWithTag(CitySearchTags.FIELD).performTextInput("Tok")

        composeRule.waitUntilDoesNotExist(hasText("Hà Nội"), timeoutMillis = 5_000)
        composeRule.waitUntilExactlyOneExists(hasText("Tokyo"), timeoutMillis = 5_000)
        composeRule.onNodeWithText("Nhật Bản", substring = true).assertIsDisplayed()
    }
    // endregion
}
