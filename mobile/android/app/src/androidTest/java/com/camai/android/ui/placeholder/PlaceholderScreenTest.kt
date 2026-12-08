package com.camai.android.ui.placeholder

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import com.camai.core.designsystem.theme.CamaiTheme
import org.junit.Rule
import org.junit.Test

class PlaceholderScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun showsDescriptionAndPlaceholderMessage() {
        composeRule.setContent {
            CamaiTheme {
                PlaceholderScreen(description = "Lesson placeholder")
            }
        }

        composeRule.onNodeWithText("Lesson placeholder").assertIsDisplayed()
        composeRule.onNodeWithText("This screen is an architectural placeholder. No product behavior is implemented yet.").assertIsDisplayed()
    }
}
