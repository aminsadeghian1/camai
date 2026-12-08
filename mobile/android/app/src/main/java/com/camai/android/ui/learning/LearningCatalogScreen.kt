package com.camai.android.ui.learning

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.text.KeyboardOptions
import com.camai.android.R
import com.camai.core.designsystem.component.CamaiBanner
import com.camai.core.designsystem.component.CamaiBannerSeverity
import com.camai.core.designsystem.component.CamaiButton
import com.camai.core.designsystem.component.CamaiButtonSize
import com.camai.core.designsystem.component.CamaiButtonStyle
import com.camai.core.designsystem.component.CamaiCircularProgress
import com.camai.core.designsystem.component.CamaiEmptyState
import com.camai.core.designsystem.component.CamaiErrorState
import com.camai.core.designsystem.component.CamaiSegmentedControl
import com.camai.core.designsystem.component.CamaiSkeleton
import com.camai.core.designsystem.component.CamaiTextField
import com.camai.core.designsystem.icon.CamaiIcons
import com.camai.core.designsystem.theme.CamaiPillShape
import com.camai.core.designsystem.theme.CamaiRadii
import com.camai.core.designsystem.theme.CamaiSpacing
import com.camai.core.designsystem.theme.CamaiTheme
import com.camai.domain.learning.LearningFailure
import com.camai.domain.model.LearningCatalog
import com.camai.domain.model.LearningCourse
import com.camai.domain.model.LearningLesson
import com.camai.domain.model.LearningModule

@Composable
fun LearningCatalogScreen(
    uiState: LearningCatalogUiState,
    onQueryChange: (String) -> Unit,
    onDurationFilterChange: (LearningDurationFilter) -> Unit,
    onClearFilters: () -> Unit,
    onRefresh: () -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(),
) {
    val isOnline = when (uiState) {
        LearningCatalogUiState.Loading -> null
        is LearningCatalogUiState.Content -> uiState.isOnline
        is LearningCatalogUiState.Error -> uiState.isOnline
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = CamaiSpacing.Lg,
            end = CamaiSpacing.Lg,
            top = contentPadding.calculateTopPadding() + CamaiSpacing.Md,
            bottom = contentPadding.calculateBottomPadding() + CamaiSpacing.Lg,
        ),
        verticalArrangement = Arrangement.spacedBy(CamaiSpacing.Md),
    ) {
        if (isOnline == false) {
            item(key = "offline", contentType = "banner") {
                CamaiBanner(
                    title = stringResource(R.string.learning_offline_title),
                    message = stringResource(R.string.learning_offline_message),
                    severity = CamaiBannerSeverity.Offline,
                    actionLabel = stringResource(R.string.learning_action_retry),
                    onAction = onRetry,
                )
            }
        }

        when (uiState) {
            LearningCatalogUiState.Loading -> {
                item(key = "skeleton-search", contentType = "skeleton") {
                    CamaiSkeleton(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(72.dp),
                        shape = RoundedCornerShape(CamaiRadii.Lg),
                    )
                }
                item(key = "skeleton-filters", contentType = "skeleton") {
                    CamaiSkeleton(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(40.dp),
                        shape = RoundedCornerShape(CamaiRadii.Md),
                    )
                }
                items(count = 3, key = { index -> "skeleton-lesson-$index" }) {
                    CamaiSkeleton(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(96.dp),
                        shape = RoundedCornerShape(CamaiRadii.Xl),
                    )
                }
            }

            is LearningCatalogUiState.Error -> {
                item(key = "error", contentType = "state") {
                    CamaiErrorState(
                        title = stringResource(R.string.learning_error_title),
                        message = errorMessage(uiState.failure),
                        retryLabel = stringResource(R.string.learning_action_retry),
                        onRetry = onRetry,
                    )
                }
            }

            is LearningCatalogUiState.Content -> {
                item(key = "search", contentType = "search") {
                    CamaiTextField(
                        value = uiState.query,
                        onValueChange = onQueryChange,
                        label = stringResource(R.string.learning_search_label),
                        placeholder = stringResource(R.string.learning_search_placeholder),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                        modifier = Modifier.fillMaxWidth(),
                    )
                }

                item(key = "filters", contentType = "filters") {
                    DurationFilterRow(
                        selected = uiState.durationFilter,
                        onSelect = onDurationFilterChange,
                    )
                }

                if (uiState.isRefreshing) {
                    item(key = "refreshing", contentType = "indicator") {
                        RefreshingIndicator()
                    }
                }

                if (uiState.refreshFailure != null) {
                    item(key = "refresh-failure", contentType = "banner") {
                        CamaiBanner(
                            message = stringResource(R.string.learning_refresh_failed),
                            severity = CamaiBannerSeverity.Warning,
                            actionLabel = stringResource(R.string.learning_action_retry),
                            onAction = onRefresh,
                        )
                    }
                }

                when {
                    uiState.isCatalogEmpty -> {
                        item(key = "empty", contentType = "state") {
                            CamaiEmptyState(
                                icon = CamaiIcons.Camera,
                                title = stringResource(R.string.learning_empty_title),
                                message = stringResource(R.string.learning_empty_message),
                                actionLabel = stringResource(R.string.learning_action_refresh),
                                onAction = onRefresh,
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                    }

                    uiState.isResultEmpty -> {
                        item(key = "filter-empty", contentType = "state") {
                            CamaiEmptyState(
                                icon = CamaiIcons.Camera,
                                title = stringResource(R.string.learning_filter_empty_title),
                                message = stringResource(R.string.learning_filter_empty_message),
                                actionLabel = stringResource(R.string.learning_filter_clear),
                                onAction = onClearFilters,
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                    }

                    else -> {
                        if (uiState.hasActiveFilters) {
                            item(key = "result-count", contentType = "meta") {
                                FilterSummary(
                                    lessonCount = uiState.visibleCatalog.lessonCount,
                                    onClearFilters = onClearFilters,
                                )
                            }
                        }

                        uiState.visibleCatalog.courses.forEach { course ->
                            item(key = "course-${course.id}", contentType = "course") {
                                CourseHeader(course = course)
                            }
                            course.modules.forEach { module ->
                                item(key = "module-${module.id}", contentType = "module") {
                                    ModuleHeader(title = module.title)
                                }
                                items(
                                    items = module.lessons,
                                    key = { lesson -> "lesson-${lesson.id}" },
                                    contentType = { "lesson" },
                                ) { lesson ->
                                    LessonCard(lesson = lesson)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DurationFilterRow(
    selected: LearningDurationFilter,
    onSelect: (LearningDurationFilter) -> Unit,
    modifier: Modifier = Modifier,
) {
    val filters = LearningDurationFilter.entries
    val labels = filters.map { filter -> durationFilterLabel(filter) }
    CamaiSegmentedControl(
        options = labels,
        selectedIndex = filters.indexOf(selected),
        onSelect = { index -> onSelect(filters[index]) },
        modifier = modifier,
    )
}

@Composable
private fun FilterSummary(
    lessonCount: Int,
    onClearFilters: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = pluralStringResource(
                R.plurals.learning_result_count,
                lessonCount,
                lessonCount,
            ),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        CamaiButton(
            text = stringResource(R.string.learning_filter_clear),
            onClick = onClearFilters,
            style = CamaiButtonStyle.Text,
            size = CamaiButtonSize.Small,
        )
    }
}

@Composable
private fun CourseHeader(
    course: LearningCourse,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(CamaiSpacing.Xxs),
    ) {
        Text(
            text = course.title,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface,
        )
        val description = course.description
        if (!description.isNullOrBlank()) {
            Text(
                text = description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Text(
            text = pluralStringResource(
                R.plurals.learning_course_lesson_count,
                course.lessonCount,
                course.lessonCount,
            ),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun ModuleHeader(
    title: String,
    modifier: Modifier = Modifier,
) {
    Text(
        text = title,
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.primary,
        modifier = modifier
            .fillMaxWidth()
            .padding(top = CamaiSpacing.Sm),
    )
}

@Composable
private fun LessonCard(
    lesson: LearningLesson,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(CamaiRadii.Xl)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(MaterialTheme.colorScheme.surfaceContainer)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, shape)
            .padding(CamaiSpacing.Md),
        horizontalArrangement = Arrangement.spacedBy(CamaiSpacing.Space12),
        verticalAlignment = Alignment.Top,
    ) {
        Box(
            modifier = Modifier
                .size(72.dp)
                .clip(RoundedCornerShape(CamaiRadii.Sm))
                .background(MaterialTheme.colorScheme.surfaceContainerHighest),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = CamaiIcons.Camera,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(24.dp),
            )
        }
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(CamaiSpacing.Xs),
        ) {
            Text(
                text = lesson.title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            val objective = lesson.objective
            if (!objective.isNullOrBlank()) {
                Text(
                    text = objective,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Row(
                horizontalArrangement = Arrangement.spacedBy(CamaiSpacing.Sm),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.learning_lesson_minutes, lesson.estimatedMinutes),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                lesson.skills.take(2).forEach { skill ->
                    SkillPill(text = skill)
                }
            }
        }
    }
}

@Composable
private fun SkillPill(
    text: String,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .clip(CamaiPillShape)
            .background(MaterialTheme.colorScheme.secondaryContainer)
            .padding(
                horizontal = CamaiSpacing.Sm,
                vertical = CamaiSpacing.Xxs,
            ),
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSecondaryContainer,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun RefreshingIndicator(modifier: Modifier = Modifier) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(CamaiSpacing.Sm),
    ) {
        CamaiCircularProgress(
            progress = null,
            size = 16.dp,
            strokeWidth = 2.dp,
        )
        Text(
            text = stringResource(R.string.learning_refreshing),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun durationFilterLabel(filter: LearningDurationFilter): String = when (filter) {
    LearningDurationFilter.All -> stringResource(R.string.learning_duration_all)
    LearningDurationFilter.Short -> stringResource(R.string.learning_duration_short)
    LearningDurationFilter.Long -> stringResource(R.string.learning_duration_long)
}

@Composable
private fun errorMessage(failure: LearningFailure): String = when (failure) {
    LearningFailure.Unauthorized -> stringResource(R.string.learning_error_unauthorized)
    LearningFailure.Offline -> stringResource(R.string.learning_error_offline)
    LearningFailure.Unknown -> stringResource(R.string.learning_error_message)
}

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
                            objective = "Understand how the meter maps a scene to a value.",
                            estimatedMinutes = 8,
                            order = 0,
                            skills = listOf("Exposure", "Metering"),
                        ),
                        LearningLesson(
                            id = "lesson-2",
                            title = "Balancing aperture and shutter",
                            objective = "Trade depth of field against motion.",
                            estimatedMinutes = 14,
                            order = 1,
                            skills = listOf("Exposure"),
                        ),
                    ),
                ),
            ),
        ),
    ),
)

@Preview(showBackground = true)
@Composable
private fun LearningCatalogScreenPreview() {
    CamaiTheme {
        val catalog = sampleCatalog()
        LearningCatalogScreen(
            uiState = LearningCatalogUiState.Content(
                catalog = catalog,
                visibleCatalog = catalog,
                query = "",
                durationFilter = LearningDurationFilter.All,
                isOnline = true,
            ),
            onQueryChange = {},
            onDurationFilterChange = {},
            onClearFilters = {},
            onRefresh = {},
            onRetry = {},
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun LearningCatalogScreenEmptyPreview() {
    CamaiTheme {
        LearningCatalogScreen(
            uiState = LearningCatalogUiState.Content(
                catalog = LearningCatalog.Empty,
                visibleCatalog = LearningCatalog.Empty,
                query = "",
                durationFilter = LearningDurationFilter.All,
                isOnline = true,
            ),
            onQueryChange = {},
            onDurationFilterChange = {},
            onClearFilters = {},
            onRefresh = {},
            onRetry = {},
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun LearningCatalogScreenLoadingPreview() {
    CamaiTheme {
        LearningCatalogScreen(
            uiState = LearningCatalogUiState.Loading,
            onQueryChange = {},
            onDurationFilterChange = {},
            onClearFilters = {},
            onRefresh = {},
            onRetry = {},
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun LearningCatalogScreenErrorPreview() {
    CamaiTheme {
        LearningCatalogScreen(
            uiState = LearningCatalogUiState.Error(
                failure = LearningFailure.Offline,
                isOnline = false,
            ),
            onQueryChange = {},
            onDurationFilterChange = {},
            onClearFilters = {},
            onRefresh = {},
            onRetry = {},
        )
    }
}
