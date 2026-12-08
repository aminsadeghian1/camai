package com.camai.android.ui.navigation

import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import com.camai.android.MainActivity
import com.camai.android.testing.SessionRule
import org.junit.Rule
import org.junit.Test
import org.junit.rules.RuleChain
import org.junit.rules.TestRule

class AuthNavigationTest {

    private val composeRule = createAndroidComposeRule<MainActivity>()

    @get:Rule
    val rule: TestRule = RuleChain
        .outerRule(SessionRule(null))
        .around(composeRule)

    private val tabMatcher =
        SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Tab)

    @Test
    fun unauthenticatedStartShowsAuthGateOutsideTheShell() {
        composeRule.onNodeWithText("See more. Shoot better.").assertIsDisplayed()
        composeRule.onAllNodesWithText("Create account").assertCountEquals(1)
        composeRule.onAllNodesWithText("Sign in").assertCountEquals(1)
        composeRule.onAllNodes(tabMatcher).assertCountEquals(0)
    }
}
