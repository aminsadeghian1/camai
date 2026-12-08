package com.camai.android.ui.home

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.camai.android.R
import com.camai.android.navigation.CamaiDestination
import com.camai.core.designsystem.component.CamaiBanner
import com.camai.core.designsystem.component.CamaiBannerSeverity
import com.camai.core.designsystem.component.CamaiButton
import com.camai.core.designsystem.component.CamaiButtonSize
import com.camai.core.designsystem.component.CamaiButtonStyle
import com.camai.core.designsystem.component.CamaiCard
import com.camai.core.designsystem.component.CamaiCardStyle
import com.camai.core.designsystem.component.CamaiCircularProgress
import com.camai.core.designsystem.component.CamaiErrorState
import com.camai.core.designsystem.component.CamaiSkeleton
import com.camai.core.designsystem.icon.CamaiIcons
import com.camai.core.designsystem.theme.CamaiPillShape
import com.camai.core.designsystem.theme.CamaiRadii
import com.camai.core.designsystem.theme.CamaiSpacing
import com.camai.core.designsystem.theme.CamaiTheme
import com.camai.domain.home.HomeFailure
import com.camai.domain.model.HomeActivityType
import com.camai.domain.model.HomeContent
import com.camai.domain.model.HomeLessonSummary
import com.camai.domain.model.HomeNoteSummary
import com.camai.domain.model.HomeRecommendation
import com.camai.domain.model.HomeSkill
import com.camai.domain.model.HomeSkillState

@Composable
fun HomeScreen(
    uiState: HomeUiState,
    greeting: String,
    onRefresh: () -> Unit,
    onRetry: () -> Unit,
    onDestinationSelected: (CamaiDestination) -> Unit,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(),
) {
    val isOnline = when (uiState) {
        HomeUiState.Loading -> null
        is HomeUiState.Content -> uiState.isOnline
        is HomeUiState.Error -> uiState.isOnline
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = CamaiSpacing.Lg,
            end = CamaiSpacing.Lg,
            top = contentPadding.calculateTopPadding() + CamaiSpacing.Md,
            bottom = contentPadding.calculateBottomPadding() + CamaiSpacing.Lg,
        ),
        verticalArrangement = Arrangement.spacedBy(CamaiSpacing.Lg),
    ) {
        item(key = "greeting", contentType = "header") {
            GreetingHeader(greeting = greeting)
        }

        if (isOnline == false) {
            item(key = "offline", contentType = "banner") {
                CamaiBanner(
                    title = stringResource(R.string.home_offline_title),
                    message = stringResource(R.string.home_offline_message),
                    severity = CamaiBannerSeverity.Offline,
                    actionLabel = stringResource(R.string.home_action_retry),
                    onAction = onRefresh,
                )
            }
        }

        when (uiState) {
            HomeUiState.Loading -> {
                item(key = "skeleton-hero", contentType = "skeleton") {
                    CamaiSkeleton(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(196.dp),
                        shape = RoundedCornerShape(CamaiRadii.Xxl),
                    )
                }
                item(key = "skeleton-skills", contentType = "skeleton") {
                    Row(horizontalArrangement = Arrangement.spacedBy(CamaiSpacing.Sm)) {
                        repeat(3) {
                            CamaiSkeleton(
                                modifier = Modifier
                                    .width(148.dp)
                                    .height(120.dp),
                                shape = RoundedCornerShape(CamaiRadii.Xl),
                            )
                        }
                    }
                }
                item(key = "skeleton-notes", contentType = "skeleton") {
                    CamaiSkeleton(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(96.dp),
                        shape = RoundedCornerShape(CamaiRadii.Xl),
                    )
                }
            }

            is HomeUiState.Error -> {
                item(key = "error", contentType = "state") {
                    CamaiErrorState(
                        title = stringResource(R.string.home_error_title),
                        message = errorMessage(uiState.failure),
                        retryLabel = stringResource(R.string.home_action_retry),
                        onRetry = onRetry,
                    )
                }
            }

            is HomeUiState.Content -> {
                if (uiState.isRefreshing) {
                    item(key = "refreshing", contentType = "indicator") {
                        RefreshingIndicator()
                    }
                }
                if (uiState.refreshFailure != null) {
                    item(key = "refresh-failure", contentType = "banner") {
                        CamaiBanner(
                            message = stringResource(R.string.home_refresh_failed),
                            severity = CamaiBannerSeverity.Warning,
                            actionLabel = stringResource(R.string.home_action_retry),
                            onAction = onRefresh,
                        )
                    }
                }

                item(key = "hero", contentType = "hero") {
                    HeroSection(
                        recommendation = uiState.content.recommendation,
                        onDestinationSelected = onDestinationSelected,
                    )
                }
                item(key = "camera", contentType = "card") {
                    CameraPrompt(
                        onOpen = { onDestinationSelected(CamaiDestination.SmartCamera) },
                    )
                }
                item(key = "skills-header", contentType = "section") {
                    SectionHeader(title = stringResource(R.string.home_skills_heading))
                }
                if (uiState.content.skills.isEmpty()) {
                    item(key = "skills-empty", contentType = "hint") {
                        EmptyHint(stringResource(R.string.home_skills_empty))
                    }
                } else {
                    item(key = "skills-rail", contentType = "rail") {
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(CamaiSpacing.Sm),
                        ) {
                            items(
                                items = uiState.content.skills,
                                key = { skill -> skill.id },
                                contentType = { "skill" },
                            ) { skill ->
                                SkillTile(skill = skill)
                            }
                        }
                    }
                }

                item(key = "lessons-header", contentType = "section") {
                    SectionHeader(
                        title = stringResource(R.string.home_lessons_heading),
                        actionLabel = stringResource(R.string.home_lessons_view_all),
                        onAction = { onDestinationSelected(CamaiDestination.Learning) },
                    )
                }
                if (uiState.content.lessons.isEmpty()) {
                    item(key = "lessons-empty", contentType = "hint") {
                        EmptyHint(stringResource(R.string.home_lessons_empty))
                    }
                } else {
                    items(
                        items = uiState.content.lessons,
                        key = { lesson -> lesson.id },
                        contentType = { "lesson" },
                    ) { lesson ->
                        LessonRow(
                            lesson = lesson,
                            onClick = { onDestinationSelected(CamaiDestination.Learning) },
                        )
                    }
                }

                item(key = "notes-header", contentType = "section") {
                    SectionHeader(title = stringResource(R.string.home_notes_heading))
                }
                if (uiState.content.notes.isEmpty()) {
                    item(key = "notes-empty", contentType = "hint") {
                        EmptyHint(stringResource(R.string.home_notes_empty))
                    }
                } else {
                    items(
                        items = uiState.content.notes,
                        key = { note -> note.id },
                        contentType = { "note" },
                    ) { note ->
                        NoteRow(note = note)
                    }
                }
            }
        }
    }
}

@Composable
private fun GreetingHeader(
    greeting: String,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(CamaiSpacing.Xs),
    ) {
        Text(
            text = greeting,
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
            text = stringResource(R.string.home_greeting_supporting),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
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
            text = stringResource(R.string.home_refreshing),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun HeroSection(
    recommendation: HomeRecommendation?,
    onDestinationSelected: (CamaiDestination) -> Unit,
    modifier: Modifier = Modifier,
) {
    if (recommendation == null) {
        StartFirstLessonCard(
            onClick = { onDestinationSelected(CamaiDestination.Learning) },
            modifier = modifier,
        )
        return
    }

    val title = heroTitleFor(recommendation.reasonCode)
    val destination = recommendationDestination(recommendation.activityType)
    CamaiCard(
        onClick = { onDestinationSelected(destination) },
        modifier = modifier.fillMaxWidth(),
        style = CamaiCardStyle.Feature,
    ) {
        Column(
            modifier = Modifier.padding(CamaiSpacing.Space20),
            verticalArrangement = Arrangement.spacedBy(CamaiSpacing.Sm),
        ) {
            Text(
                text = stringResource(R.string.home_hero_label),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
            )
            Text(
                text = heroTitleText(title),
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface,
            )
            if (recommendation.explanation.isNotBlank()) {
                Text(
                    text = recommendation.explanation,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            HeroPill(text = heroActionText(title = title, destination = destination))
        }
    }
}

@Composable
private fun StartFirstLessonCard(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    CamaiCard(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        style = CamaiCardStyle.Feature,
    ) {
        Column(
            modifier = Modifier.padding(CamaiSpacing.Space20),
            verticalArrangement = Arrangement.spacedBy(CamaiSpacing.Sm),
        ) {
            Text(
                text = stringResource(R.string.home_hero_label),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
            )
            Text(
                text = stringResource(R.string.home_hero_start_title),
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = stringResource(R.string.home_hero_start_reason),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            HeroPill(text = stringResource(R.string.home_hero_cta_browse))
        }
    }
}

@Composable
private fun HeroPill(
    text: String,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .clip(CamaiPillShape)
            .background(MaterialTheme.colorScheme.primary)
            .padding(
                horizontal = CamaiSpacing.Space20,
                vertical = CamaiSpacing.Sm,
            ),
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onPrimary,
        )
    }
}

@Composable
private fun CameraPrompt(
    onOpen: () -> Unit,
    modifier: Modifier = Modifier,
) {
    CamaiCard(
        onClick = onOpen,
        modifier = modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(CamaiSpacing.Md),
            horizontalArrangement = Arrangement.spacedBy(CamaiSpacing.Space12),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = CamaiIcons.Camera,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.secondary,
                modifier = Modifier.size(28.dp),
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(CamaiSpacing.Xxs),
            ) {
                Text(
                    text = stringResource(R.string.home_camera_title),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = stringResource(R.string.home_camera_message),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Text(
                text = stringResource(R.string.home_camera_action),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary,
            )
        }
    }
}

@Composable
private fun SectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
        )
        if (actionLabel != null && onAction != null) {
            CamaiButton(
                text = actionLabel,
                onClick = onAction,
                style = CamaiButtonStyle.Text,
                size = CamaiButtonSize.Small,
            )
        }
    }
}

@Composable
private fun SkillTile(
    skill: HomeSkill,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(CamaiRadii.Xl)
    Column(
        modifier = modifier
            .width(148.dp)
            .clip(shape)
            .background(MaterialTheme.colorScheme.surfaceContainer)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, shape)
            .padding(CamaiSpacing.Md),
        verticalArrangement = Arrangement.spacedBy(CamaiSpacing.Sm),
    ) {
        Text(
            text = skill.title,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
        SkillSegments(filled = skillSegmentCount(skill.state))
        Text(
            text = skillStateLabel(skill.state),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun SkillSegments(
    filled: Int,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(CamaiSpacing.Xxs),
    ) {
        repeat(SKILL_SEGMENTS) { index ->
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(4.dp)
                    .clip(CamaiPillShape)
                    .background(
                        if (index < filled) {
                            MaterialTheme.colorScheme.secondary
                        } else {
                            MaterialTheme.colorScheme.surfaceContainerHighest
                        },
                    ),
            )
        }
    }
}

@Composable
private fun LessonRow(
    lesson: HomeLessonSummary,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    CamaiCard(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(CamaiSpacing.Md),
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
            Text(
                text = stringResource(R.string.home_lesson_minutes, lesson.estimatedMinutes),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun NoteRow(
    note: HomeNoteSummary,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(CamaiRadii.Xl)
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(MaterialTheme.colorScheme.surfaceContainer)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, shape)
            .padding(CamaiSpacing.Md),
        verticalArrangement = Arrangement.spacedBy(CamaiSpacing.Xs),
    ) {
        Text(
            text = note.body,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 3,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            text = noteTargetLabel(note.targetType),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun EmptyHint(
    message: String,
    modifier: Modifier = Modifier,
) {
    Text(
        text = message,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = modifier.fillMaxWidth(),
    )
}

@Composable
private fun errorMessage(failure: HomeFailure): String = when (failure) {
    HomeFailure.Unauthorized -> stringResource(R.string.home_error_unauthorized)
    HomeFailure.Offline -> stringResource(R.string.home_error_offline)
    HomeFailure.Unknown -> stringResource(R.string.home_error_message)
}

@Composable
private fun heroTitleText(title: HeroTitle): String = when (title) {
    HeroTitle.Resume -> stringResource(R.string.home_reason_resume)
    HeroTitle.Practice -> stringResource(R.string.home_reason_practice)
    HeroTitle.WeakSkill -> stringResource(R.string.home_reason_weak_skill)
    HeroTitle.LowLabScore -> stringResource(R.string.home_reason_low_lab)
    HeroTitle.NextLesson -> stringResource(R.string.home_reason_next_lesson)
    HeroTitle.Review -> stringResource(R.string.home_reason_review)
    HeroTitle.Start -> stringResource(R.string.home_reason_explore)
}

@Composable
private fun heroActionText(title: HeroTitle, destination: CamaiDestination): String {
    if (title == HeroTitle.Start) {
        return stringResource(R.string.home_hero_cta_browse)
    }
    return when (destination) {
        CamaiDestination.PhotoLab -> stringResource(R.string.home_hero_cta_lab)
        CamaiDestination.Practice -> stringResource(R.string.home_hero_cta_practice)
        else -> stringResource(R.string.home_hero_cta_lesson)
    }
}

@Composable
private fun skillStateLabel(state: HomeSkillState): String = when (state) {
    HomeSkillState.Unseen -> stringResource(R.string.home_skill_state_unseen)
    HomeSkillState.Learning -> stringResource(R.string.home_skill_state_learning)
    HomeSkillState.Practicing -> stringResource(R.string.home_skill_state_practicing)
    HomeSkillState.Competent -> stringResource(R.string.home_skill_state_competent)
    HomeSkillState.Mastered -> stringResource(R.string.home_skill_state_mastered)
    HomeSkillState.Unknown -> stringResource(R.string.home_skill_state_unseen)
}

@Composable
private fun noteTargetLabel(targetType: String): String = when (targetType) {
    "lesson" -> stringResource(R.string.home_notes_target_lesson)
    "lab" -> stringResource(R.string.home_notes_target_lab)
    "practice" -> stringResource(R.string.home_notes_target_practice)
    "photo" -> stringResource(R.string.home_notes_target_photo)
    else -> stringResource(R.string.home_notes_target_general)
}

private const val SKILL_SEGMENTS = 4

@Preview(showBackground = true)
@Composable
private fun HomeScreenPreview() {
    CamaiTheme {
        HomeScreen(
            uiState = HomeUiState.Content(
                content = HomeContent(
                    recommendation = HomeRecommendation(
                        reasonCode = "RESUME_LESSON",
                        activityType = HomeActivityType.Lesson,
                        activityId = "lesson-1",
                        explanation = "Continue Exposure at block 3.",
                    ),
                    skills = listOf(
                        HomeSkill("1", "exposure", "Exposure", HomeSkillState.Practicing, 0.4f),
                        HomeSkill("2", "composition", "Composition", HomeSkillState.Learning, 0.2f),
                        HomeSkill("3", "light", "Light", HomeSkillState.Competent, 0.7f),
                    ),
                    lessons = listOf(
                        HomeLessonSummary("l1", "Reading light", "Find the direction of light.", 12),
                        HomeLessonSummary("l2", "Framing", "Place the subject with intent.", 9),
                    ),
                    notes = listOf(
                        HomeNoteSummary("n1", "Try a lower angle next time.", "lesson", "l1"),
                        HomeNoteSummary("n2", "Backlight works best at dusk.", "general", null),
                    ),
                ),
                isOnline = true,
            ),
            greeting = "Good evening, Amin",
            onRefresh = {},
            onRetry = {},
            onDestinationSelected = {},
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun HomeScreenEmptyPreview() {
    CamaiTheme {
        HomeScreen(
            uiState = HomeUiState.Content(
                content = HomeContent.Empty,
                isOnline = true,
            ),
            greeting = "Welcome back",
            onRefresh = {},
            onRetry = {},
            onDestinationSelected = {},
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun HomeScreenLoadingPreview() {
    CamaiTheme {
        HomeScreen(
            uiState = HomeUiState.Loading,
            greeting = "Welcome back",
            onRefresh = {},
            onRetry = {},
            onDestinationSelected = {},
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun HomeScreenErrorPreview() {
    CamaiTheme {
        HomeScreen(
            uiState = HomeUiState.Error(failure = HomeFailure.Offline, isOnline = false),
            greeting = "Welcome back",
            onRefresh = {},
            onRetry = {},
            onDestinationSelected = {},
        )
    }
}
