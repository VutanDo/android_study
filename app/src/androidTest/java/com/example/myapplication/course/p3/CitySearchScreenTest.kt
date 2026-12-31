package com.example.myapplication.course.p3

// region imports
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.printToLog
import com.example.myapplication.course.p3.testing05.City
import com.example.myapplication.course.p3.testing05.CityRow
import com.example.myapplication.course.p3.testing05.CitySearchScreen
import com.example.myapplication.course.p3.testing05.CitySearchTags
import com.example.myapplication.course.p3.testing05.CitySearchUiState
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
// endregion

// region setup
class CitySearchScreenTest {
    @get:Rule
    val composeRule = createComposeRule() // bản junit4.v2

    private val hue = CityRow(City(4, "Huế", "Việt Nam"), favorite = false)

    private var typed = ""
    private val toggled = mutableListOf<Int>()
    private var retries = 0

    /** Screen là stateless: đưa thẳng state muốn xem, ghi lại callback được gọi. */
    private fun show(state: CitySearchUiState) {
        composeRule.setContent {
            CitySearchScreen(
                query = "",
                state = state,
                onQueryChange = { typed = it },
                onToggleFavorite = { toggled += it },
                onRetry = { retries++ },
            )
        }
    }
    // endregion

    // region actions
    @Test
    fun tappingHeart_reportsCityId() {
        show(CitySearchUiState.Content(listOf(hue)))

        composeRule.onNodeWithContentDescription("Yêu thích Huế")
            .assertIsOff()
            .performClick()

        assertEquals(listOf(4), toggled)
    }

    @Test
    fun typing_reportsText() {
        show(CitySearchUiState.Content(listOf(hue)))

        composeRule.onNodeWithTag(CitySearchTags.FIELD).performTextInput("Hu")

        assertEquals("Hu", typed)
    }

    @Test
    fun error_offersRetry() {
        show(CitySearchUiState.Error)

        composeRule.onNodeWithText("Không tải được danh sách").assertIsDisplayed()
        composeRule.onNodeWithText("Thử lại").performClick()

        assertEquals(1, retries)
    }
    // endregion

    // region semantics
    @Test
    fun row_mergesTexts_butUnmergedTreeKeepsThem() {
        show(CitySearchUiState.Content(listOf(hue)))

        // Cây merged: một node mang cả hai dòng chữ.
        composeRule.onNodeWithTag(CitySearchTags.row(4))
            .assertTextContains("Huế")
            .assertTextContains("Việt Nam")

        // Tag nằm trên Text bên trong đã bị gộp mất, chỉ cây unmerged còn thấy.
        composeRule.onAllNodesWithTag(CitySearchTags.NAME).assertCountEquals(0)
        composeRule.onNode(hasTestTag(CitySearchTags.NAME), useUnmergedTree = true)
            .assertTextContains("Huế")

        composeRule.onNodeWithTag(CitySearchTags.row(4)).printToLog("Lesson0305Tree")
    }
    // endregion
}
