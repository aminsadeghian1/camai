package com.camai.android.ui.shell

import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import com.camai.core.designsystem.theme.CamaiTheme
import org.junit.Rule
import org.junit.Test

class CamaiAppShellTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun rendersTopBarAndContentSlots() {
        composeRule.setContent {
            CamaiTheme {
                CamaiAppShell(
                    topBar = { Text("Learning") },
                ) {
                    Text("Lesson body")
                }
            }
        }

        composeRule.onNodeWithText("Learning").assertIsDisplayed()
        composeRule.onNodeWithText("Lesson body").assertIsDisplayed()
    }

    @Test
    fun rendersBottomBarSlot() {
        composeRule.setContent {
            CamaiTheme {
                CamaiAppShell(
                    bottomBar = { Text("Bottom bar") },
                ) {
                    Text("Body")
                }
            }
        }

        composeRule.onNodeWithText("Bottom bar").assertIsDisplayed()
    }

    @Test
    fun showsSnackbarFromHostState() {
        composeRule.setContent {
            CamaiTheme {
                val hostState = remember { SnackbarHostState() }
                LaunchedEffect(Unit) { hostState.showSnackbar("Draft saved") }
                CamaiAppShell(snackbarHostState = hostState) {
                    Text("Body")
                }
            }
        }

        composeRule.onNodeWithText("Draft saved").assertIsDisplayed()
    }
}
