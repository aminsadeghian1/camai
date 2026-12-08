package com.camai.android.ui.notfound

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.camai.core.designsystem.theme.CamaiTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class NotFoundScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun explainsMissingRouteAndOffersHome() {
        var wentHome = false
        composeRule.setContent {
            CamaiTheme {
                NotFoundScreen(onGoHome = { wentHome = true })
            }
        }

        composeRule.onNodeWithText("Page not found").assertIsDisplayed()
        composeRule.onNodeWithText("Go home").performClick()
        composeRule.runOnIdle { assertTrue(wentHome) }
    }
}
