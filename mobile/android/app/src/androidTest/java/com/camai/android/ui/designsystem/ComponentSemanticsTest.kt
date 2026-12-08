package com.camai.android.ui.designsystem

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.assertRangeInfoEquals
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.camai.core.designsystem.component.CamaiButton
import com.camai.core.designsystem.component.CamaiChip
import com.camai.core.designsystem.component.CamaiLinearProgress
import com.camai.core.designsystem.component.CamaiNavigationItem
import com.camai.core.designsystem.component.CamaiBottomBar
import com.camai.core.designsystem.component.CamaiPhotoTile
import com.camai.core.designsystem.component.CamaiTextField
import com.camai.core.designsystem.theme.CamaiTheme
import org.junit.Rule
import org.junit.Test

class ComponentSemanticsTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun disabledButtonIsNotEnabled() {
        composeRule.setContent {
            CamaiTheme {
                CamaiButton(text = "Delete", onClick = {}, enabled = false)
            }
        }

        composeRule.onNodeWithText("Delete").assertIsNotEnabled()
    }

    @Test
    fun chipExposesAndTogglesCheckedState() {
        composeRule.setContent {
            CamaiTheme {
                var selected by remember { mutableStateOf(false) }
                CamaiChip(
                    label = "Portrait",
                    selected = selected,
                    onClick = { selected = !selected },
                )
            }
        }

        val chip = composeRule.onNodeWithText("Portrait")
        chip.assertIsOff()
        chip.performClick()
        chip.assertIsOn()
    }

    @Test
    fun textFieldAnnouncesError() {
        composeRule.setContent {
            CamaiTheme {
                CamaiTextField(
                    value = "bad",
                    onValueChange = {},
                    label = "Email",
                    errorText = "Enter a valid email address",
                )
            }
        }

        composeRule
            .onNode(SemanticsMatcher.keyIsDefined(SemanticsProperties.Error))
            .assertExists()
        composeRule.onNodeWithText("Enter a valid email address").assertExists()
    }

    @Test
    fun photoTileExposesSelectionAsCheckbox() {
        composeRule.setContent {
            CamaiTheme {
                CamaiPhotoTile(
                    selected = true,
                    onClick = {},
                    selectionContentDescription = "Selected photo",
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(MaterialTheme.colorScheme.surfaceContainerHighest),
                    )
                }
            }
        }

        composeRule
            .onNodeWithContentDescription("Selected photo")
            .assertExists()
        composeRule
            .onNode(SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Checkbox))
            .assertExists()
    }

    @Test
    fun determinateProgressExposesRangeInfo() {
        composeRule.setContent {
            CamaiTheme {
                CamaiLinearProgress(progress = 0.5f, animated = false)
            }
        }

        composeRule
            .onNode(SemanticsMatcher.keyIsDefined(SemanticsProperties.ProgressBarRangeInfo))
            .assertRangeInfoEquals(ProgressBarRangeInfo(0.5f, 0f..1f))
    }

    @Test
    fun bottomBarMarksSelectedItem() {
        composeRule.setContent {
            CamaiTheme {
                CamaiBottomBar(
                    items = listOf(
                        CamaiNavigationItem(label = "Home", icon = Icons.Filled.Search),
                        CamaiNavigationItem(label = "Profile", icon = Icons.Filled.Person),
                    ),
                    selectedIndex = 1,
                    onSelect = {},
                )
            }
        }

        composeRule.onNodeWithText("Profile").assertIsSelected()
        composeRule.onNodeWithText("Home").assertIsEnabled()
    }
}
