package com.camai.android.ui.navigation

import android.content.Context
import android.content.Intent
import android.content.pm.ActivityInfo
import android.content.res.Configuration
import android.net.Uri
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import com.camai.android.MainActivity
import com.camai.android.testing.SessionRule
import org.junit.After
import org.junit.Rule
import org.junit.Test

class StateRestorationTest {

    @get:Rule
    val sessionRule = SessionRule(SessionRule.authenticated)

    @get:Rule
    val composeRule = createEmptyComposeRule()

    private var scenario: ActivityScenario<MainActivity>? = null

    @After
    fun tearDown() {
        scenario?.onActivity { activity ->
            activity.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
        }
        scenario?.close()
    }

    private fun launch(deepLink: String? = null) {
        val intent = Intent(
            ApplicationProvider.getApplicationContext(),
            MainActivity::class.java,
        ).apply {
            if (deepLink != null) {
                action = Intent.ACTION_VIEW
                data = Uri.parse(deepLink)
            }
        }
        scenario = ActivityScenario.launch(intent)
    }

    private fun tab(label: String) = composeRule.onNode(
        hasText(label) and SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Tab),
    )

    private fun orientation(): Int =
        ApplicationProvider.getApplicationContext<Context>()
            .resources
            .configuration
            .orientation

    @Test
    fun selectedTabSurvivesRecreation() {
        launch()
        tab("Practice").performClick()
        composeRule.onNodeWithText("Placeholder for real-world assignments and submissions.").assertIsDisplayed()

        scenario?.recreate()

        composeRule.onNodeWithText("Placeholder for real-world assignments and submissions.").assertIsDisplayed()
        tab("Practice").assertIsSelected()
    }

    @Test
    fun homeGreetingSurvivesConfigurationChange() {
        launch()
        composeRule.onNodeWithText("Here is your next step.").assertIsDisplayed()

        scenario?.onActivity { activity ->
            activity.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
        }
        composeRule.waitUntil(timeoutMillis = 10_000) {
            orientation() == Configuration.ORIENTATION_LANDSCAPE
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithText("Here is your next step.").assertIsDisplayed()
    }

    @Test
    fun nestedRouteSurvivesRecreation() {
        launch("camai://open/photo_lab")
        composeRule.onNodeWithText("Placeholder for interactive exposure, depth of field and focal length labs.").assertIsDisplayed()

        scenario?.recreate()

        composeRule.onNodeWithText("Placeholder for interactive exposure, depth of field and focal length labs.").assertIsDisplayed()
    }
}
