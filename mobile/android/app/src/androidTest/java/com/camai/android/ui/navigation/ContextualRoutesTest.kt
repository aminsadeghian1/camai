package com.camai.android.ui.navigation

import android.content.Intent
import android.net.Uri
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertCountEquals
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

class ContextualRoutesTest {

    @get:Rule
    val sessionRule = SessionRule(SessionRule.authenticated)

    @get:Rule
    val composeRule = createEmptyComposeRule()

    private var scenario: ActivityScenario<MainActivity>? = null

    @After
    fun tearDown() {
        scenario?.close()
    }

    private fun launch(route: String) {
        val intent = Intent(
            ApplicationProvider.getApplicationContext(),
            MainActivity::class.java,
        ).apply {
            action = Intent.ACTION_VIEW
            data = Uri.parse("camai://open/$route")
        }
        scenario = ActivityScenario.launch(intent)
    }

    private fun assertNoContextualTab() {
        composeRule
            .onAllNodes(SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Tab))
            .assertCountEquals(5)
    }

    @Test
    fun photoLibraryOpensAsGatedContextualRoute() {
        launch("photo_library")

        composeRule
            .onNodeWithText("Placeholder for the private photo library; gated until the backend media contracts exist.")
            .assertIsDisplayed()
        assertNoContextualTab()
    }

    @Test
    fun photoLabIsContextualRoute() {
        launch("photo_lab")

        composeRule
            .onNodeWithText("Placeholder for interactive exposure, depth of field and focal length labs.")
            .assertIsDisplayed()
        assertNoContextualTab()
    }

    @Test
    fun aiTeacherIsContextualRoute() {
        launch("ai_teacher")

        composeRule
            .onNodeWithText("Placeholder for server-side photo critique and coaching.")
            .assertIsDisplayed()
        assertNoContextualTab()
    }
}
