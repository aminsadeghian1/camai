package com.camai.android.ui.navigation

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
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

class BottomNavigationTest {

    private val composeRule = createAndroidComposeRule<MainActivity>()

    @get:Rule
    val rule: TestRule = RuleChain
        .outerRule(SessionRule(SessionRule.authenticated))
        .around(composeRule)

    private fun tab(label: String) = composeRule.onNode(
        hasText(label) and SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Tab),
    )

    @Test
    fun homeIsSelectedAtStart() {
        tab("Home").assertIsSelected()
        tab("Learning").assertIsNotSelected()
    }

    @Test
    fun switchesBetweenTopLevelDestinations() {
        tab("Learning").performClick()
        composeRule
            .onNodeWithText("Placeholder for courses, modules, lessons and resume state.")
            .assertIsDisplayed()
        tab("Learning").assertIsSelected()

        tab("Smart Camera").performClick()
        composeRule
            .onNodeWithText("Placeholder for live CameraX guidance and on-device scene analysis.")
            .assertIsDisplayed()
        tab("Smart Camera").assertIsSelected()
        tab("Learning").assertIsNotSelected()

        tab("Home").performClick()
        tab("Home").assertIsSelected()
    }
}
