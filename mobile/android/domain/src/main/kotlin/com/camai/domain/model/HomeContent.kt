package com.camai.domain.model

/**
 * The learner dashboard, assembled from the verified backend acts:
 * `recommendation.getNext`, `skillProgress.getOverview`, `lesson.gets`, and
 * `note.gets`. Sections may be empty; nothing here is fabricated.
 */
data class HomeContent(
    val recommendation: HomeRecommendation?,
    val skills: List<HomeSkill>,
    val lessons: List<HomeLessonSummary>,
    val notes: List<HomeNoteSummary>,
) {
    companion object {
        val Empty = HomeContent(
            recommendation = null,
            skills = emptyList(),
            lessons = emptyList(),
            notes = emptyList(),
        )
    }
}

data class HomeRecommendation(
    val reasonCode: String,
    val activityType: HomeActivityType,
    val activityId: String?,
    val explanation: String,
)

enum class HomeActivityType {
    Lesson,
    Lab,
    Practice,
    Challenge,
    Review,
    Unknown,
    ;

    companion object {
        fun fromWire(value: String): HomeActivityType = when (value) {
            "lesson" -> Lesson
            "lab" -> Lab
            "practice" -> Practice
            "challenge" -> Challenge
            "review" -> Review
            else -> Unknown
        }
    }
}

data class HomeSkill(
    val id: String,
    val key: String,
    val title: String,
    val state: HomeSkillState,
    val confidence: Float,
)

enum class HomeSkillState {
    Unseen,
    Learning,
    Practicing,
    Competent,
    Mastered,
    Unknown,
    ;

    companion object {
        fun fromWire(value: String): HomeSkillState = when (value) {
            "unseen" -> Unseen
            "learning" -> Learning
            "practicing" -> Practicing
            "competent" -> Competent
            "mastered" -> Mastered
            else -> Unknown
        }
    }
}

data class HomeLessonSummary(
    val id: String,
    val title: String,
    val objective: String?,
    val estimatedMinutes: Int,
)

data class HomeNoteSummary(
    val id: String,
    val body: String,
    val targetType: String,
    val targetId: String?,
)
