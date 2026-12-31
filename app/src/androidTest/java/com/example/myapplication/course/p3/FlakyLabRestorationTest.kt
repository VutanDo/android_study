package com.example.myapplication.course.p3

import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.StateRestorationTester
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.example.myapplication.course.p3.testing05.FlakyLabScreen
import org.junit.Rule
import org.junit.Test

class FlakyLabRestorationTest {
    @get:Rule
    val composeRule = createComposeRule()

    // region restoration
    @Test
    fun selectedSleep_survivesRecreation() {
        val tester = StateRestorationTester(composeRule)
        tester.setContent { FlakyLabScreen() }
        composeRule.onNodeWithText("sleep 1000").performClick()

        tester.emulateSavedInstanceStateRestore() // giả lập lưu rồi khôi phục instance state

        composeRule.onNodeWithText("sleep 1000").assertIsSelected()
    }
    // endregion
}
