package com.camai.android.ui.navigation

import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.camai.android.MainActivity
import com.camai.android.testing.SessionRule
import org.junit.Rule
import org.junit.rules.RuleChain
import org.junit.rules.TestRule
import org.junit.Test

class TopBarPatternsTest {

    private val composeRule = createAndroidComposeRule<MainActivity>()

    @get:Rule
    val rule: TestRule = RuleChain
        .outerRule(SessionRule(SessionRule.authenticated))
        .around(composeRule)

    private fun tab(label: String) = composeRule.onNode(
        hasText(label) and SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Tab),
    )

    private fun title(label: String) = composeRule.onNode(
        hasText(label) and SemanticsMatcher.keyNotDefined(SemanticsActions.OnClick),
    )

    @Test
    fun homeShowsCenteredWordmark() {
        composeRule.onNodeWithText("CAMAI").assertIsDisplayed()
    }

    @Test
    fun learningUsesLargeTitle() {
        tab("Learning").performClick()
        title("Learning").assertIsDisplayed()
        composeRule
            .onNodeWithText("Placeholder for courses, modules, lessons and resume state.")
            .assertIsDisplayed()
    }

    @Test
    fun smartCameraUsesOverMediaTitle() {
        tab("Smart Camera").performClick()
        title("Smart Camera").assertIsDisplayed()
        composeRule
            .onNodeWithText("Placeholder for live CameraX guidance and on-device scene analysis.")
            .assertIsDisplayed()
    }
}
