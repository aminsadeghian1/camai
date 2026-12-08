package com.camai.android.ui.learning

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import com.camai.core.designsystem.theme.CamaiTheme
import com.camai.domain.model.LearningCatalog
import com.camai.domain.model.LearningCourse
import com.camai.domain.model.LearningLesson
import com.camai.domain.model.LearningModule
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class LearningCatalogScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun showsCourseModuleAndLessonContent() {
        composeRule.setContent {
            CamaiTheme {
                LearningCatalogScreen(
                    uiState = contentState(),
                    onQueryChange = {},
                    onDurationFilterChange = {},
                    onClearFilters = {},
                    onRefresh = {},
                    onRetry = {},
                )
            }
        }

        composeRule.onNodeWithText("Foundations of Light").assertIsDisplayed()
        composeRule.onNodeWithText("Read and shape light with confidence.").assertIsDisplayed()
        composeRule.onNodeWithText("Exposure basics").assertIsDisplayed()
        composeRule.onNodeWithText("Reading the light meter").assertIsDisplayed()
        composeRule.onNodeWithText("8 min").assertIsDisplayed()
        composeRule.onNodeWithText("Exposure").assertIsDisplayed()
        composeRule.onNodeWithText("Metering").assertIsDisplayed()
        composeRule.onNodeWithText("No published lessons yet").assertDoesNotExist()
    }

    @Test
    fun showsEmptyCatalogState() {
        composeRule.setContent {
            CamaiTheme {
                LearningCatalogScreen(
                    uiState = contentState(
                        catalog = LearningCatalog.Empty,
                        visibleCatalog = LearningCatalog.Empty,
                    ),
                    onQueryChange = {},
                    onDurationFilterChange = {},
                    onClearFilters = {},
                    onRefresh = {},
                    onRetry = {},
                )
            }
        }

        composeRule.onNodeWithText("No published lessons yet").assertIsDisplayed()
        composeRule.onNodeWithText("Refresh").assertIsDisplayed()
    }

    @Test
    fun showsFilterEmptyStateAndClearsFilters() {
        var cleared = false
        composeRule.setContent {
            CamaiTheme {
                LearningCatalogScreen(
                    uiState = contentState(
                        visibleCatalog = LearningCatalog.Empty,
                        query = "zzz",
                    ),
                    onQueryChange = {},
                    onDurationFilterChange = {},
                    onClearFilters = { cleared = true },
                    onRefresh = {},
                    onRetry = {},
                )
            }
        }

        composeRule.onNodeWithText("No lessons match").assertIsDisplayed()
        composeRule.onNodeWithText("Clear filters").performClick()

        assertTrue(cleared)
    }

    @Test
    fun typingInSearchForwardsQuery() {
        var query = ""
        composeRule.setContent {
            CamaiTheme {
                LearningCatalogScreen(
                    uiState = contentState(),
                    onQueryChange = { query = it },
                    onDurationFilterChange = {},
                    onClearFilters = {},
                    onRefresh = {},
                    onRetry = {},
                )
            }
        }

        composeRule.onNode(hasSetTextAction()).performTextInput("photo")

        assertEquals("photo", query)
    }

    @Test
    fun selectingDurationFilterForwardsFilter() {
        var selected: LearningDurationFilter? = null
        composeRule.setContent {
            CamaiTheme {
                LearningCatalogScreen(
                    uiState = contentState(),
                    onQueryChange = {},
                    onDurationFilterChange = { selected = it },
                    onClearFilters = {},
                    onRefresh = {},
                    onRetry = {},
                )
            }
        }

        composeRule.onNodeWithText("Over 10 min").performClick()

        assertEquals(LearningDurationFilter.Long, selected)
    }

    @Test
    fun showsOfflineBannerAndRetries() {
        var retried = false
        composeRule.setContent {
            CamaiTheme {
                LearningCatalogScreen(
                    uiState = contentState(isOnline = false),
                    onQueryChange = {},
                    onDurationFilterChange = {},
                    onClearFilters = {},
                    onRefresh = {},
                    onRetry = { retried = true },
                )
            }
        }

        composeRule.onNodeWithText("You're offline").assertIsDisplayed()
        composeRule.onNodeWithText("Retry").performClick()

        assertTrue(retried)
    }

    private fun contentState(
        catalog: LearningCatalog = sampleCatalog(),
        visibleCatalog: LearningCatalog = catalog,
        query: String = "",
        durationFilter: LearningDurationFilter = LearningDurationFilter.All,
        isOnline: Boolean? = true,
    ): LearningCatalogUiState.Content = LearningCatalogUiState.Content(
        catalog = catalog,
        visibleCatalog = visibleCatalog,
        query = query,
        durationFilter = durationFilter,
        isOnline = isOnline,
    )

    private fun sampleCatalog(): LearningCatalog = LearningCatalog(
        courses = listOf(
            LearningCourse(
                id = "course-1",
                title = "Foundations of Light",
                description = "Read and shape light with confidence.",
                order = 0,
                modules = listOf(
                    LearningModule(
                        id = "module-1",
                        title = "Exposure basics",
                        description = null,
                        order = 0,
                        lessons = listOf(
                            LearningLesson(
                                id = "lesson-1",
                                title = "Reading the light meter",
                                objective = "Understand the light meter.",
                                estimatedMinutes = 8,
                                order = 0,
                                skills = listOf("Exposure", "Metering"),
                            ),
                        ),
                    ),
                ),
            ),
        ),
    )
}
