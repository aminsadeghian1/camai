package com.camai.android.ui.home

import com.camai.android.navigation.CamaiDestination
import com.camai.domain.model.HomeActivityType
import com.camai.domain.model.HomeSkillState

internal enum class HeroTitle {
    Resume,
    Practice,
    WeakSkill,
    LowLabScore,
    NextLesson,
    Review,
    Start,
}

internal fun heroTitleFor(reasonCode: String): HeroTitle = when (reasonCode) {
    "RESUME_LESSON" -> HeroTitle.Resume
    "PENDING_PRACTICE" -> HeroTitle.Practice
    "WEAK_SKILL" -> HeroTitle.WeakSkill
    "LOW_LAB_SCORE" -> HeroTitle.LowLabScore
    "NEXT_LESSON" -> HeroTitle.NextLesson
    "REVIEW_FUNDAMENTALS" -> HeroTitle.Review
    else -> HeroTitle.Start
}

internal fun recommendationDestination(type: HomeActivityType): CamaiDestination = when (type) {
    HomeActivityType.Lesson -> CamaiDestination.Learning
    HomeActivityType.Lab -> CamaiDestination.PhotoLab
    HomeActivityType.Practice, HomeActivityType.Challenge -> CamaiDestination.Practice
    HomeActivityType.Review -> CamaiDestination.Learning
    HomeActivityType.Unknown -> CamaiDestination.Learning
}

internal fun skillSegmentCount(state: HomeSkillState): Int = when (state) {
    HomeSkillState.Unseen -> 0
    HomeSkillState.Learning -> 1
    HomeSkillState.Practicing -> 2
    HomeSkillState.Competent -> 3
    HomeSkillState.Mastered -> 4
    HomeSkillState.Unknown -> 0
}
