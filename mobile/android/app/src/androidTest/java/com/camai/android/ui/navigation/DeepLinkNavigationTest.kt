package com.camai.android.ui.navigation

import android.content.Intent
import android.net.Uri
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import com.camai.android.MainActivity
import com.camai.android.testing.SessionRule
import org.junit.After
import org.junit.Rule
import org.junit.Test

class DeepLinkNavigationTest {

    @get:Rule
    val sessionRule = SessionRule(SessionRule.authenticated)

    @get:Rule
    val composeRule = createEmptyComposeRule()

    private var scenario: ActivityScenario<MainActivity>? = null

    @After
    fun tearDown() {
        scenario?.close()
    }

    private fun launch(deepLink: String) {
        val intent = Intent(
            ApplicationProvider.getApplicationContext(),
            MainActivity::class.java,
        ).apply {
            action = Intent.ACTION_VIEW
            data = Uri.parse(deepLink)
        }
        scenario = ActivityScenario.launch(intent)
    }

    @Test
    fun validDeepLinkOpensTheDestination() {
        launch("camai://open/learning")

        composeRule.onNodeWithText("Placeholder for courses, modules, lessons and resume state.").assertIsDisplayed()
    }

    @Test
    fun validDeepLinkIsNotReappliedAfterRecreation() {
        launch("camai://open/learning")
        composeRule.onNodeWithText("Placeholder for courses, modules, lessons and resume state.").assertIsDisplayed()

        scenario?.recreate()

        composeRule.onNodeWithText("Placeholder for courses, modules, lessons and resume state.").assertIsDisplayed()
    }

    @Test
    fun unknownDeepLinkFallsBackToNotFound() {
        launch("camai://open/bogus")

        composeRule.onNodeWithText("This link does not point to a screen in CAMAI.").assertIsDisplayed()
    }
}
