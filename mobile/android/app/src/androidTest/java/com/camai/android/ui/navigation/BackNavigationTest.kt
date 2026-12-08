package com.camai.android.ui.navigation

import android.content.Intent
import android.net.Uri
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import com.camai.android.MainActivity
import com.camai.android.testing.SessionRule
import org.junit.After
import org.junit.Rule
import org.junit.Test

class BackNavigationTest {

    @get:Rule
    val sessionRule = SessionRule(SessionRule.authenticated)

    @get:Rule
    val composeRule = createEmptyComposeRule()

    private var scenario: ActivityScenario<MainActivity>? = null

    @After
    fun tearDown() {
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

    @Test
    fun systemBackReturnsToHomeFromTopLevelTab() {
        launch()
        tab("Learning").performClick()
        composeRule
            .onNodeWithText("Placeholder for courses, modules, lessons and resume state.")
            .assertIsDisplayed()

        scenario?.onActivity { activity ->
            activity.onBackPressedDispatcher.onBackPressed()
        }

        composeRule.onNodeWithText("CAMAI").assertIsDisplayed()
    }

    @Test
    fun toolbarBackLeavesDetailRoute() {
        launch("camai://open/photo_lab")
        composeRule
            .onNodeWithText("Placeholder for interactive exposure, depth of field and focal length labs.")
            .assertIsDisplayed()

        composeRule.onNodeWithContentDescription("Back").performClick()

        composeRule.onNodeWithText("CAMAI").assertIsDisplayed()
    }
}
