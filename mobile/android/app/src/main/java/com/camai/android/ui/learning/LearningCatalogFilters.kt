package com.camai.android.ui.learning

import com.camai.domain.model.LearningCatalog
import com.camai.domain.model.LearningLesson

/**
 * The only duration filters the catalog can back with real data
 * (`lesson.estimatedMinutes`). Progress-based chips (In progress, Completed,
 * Saved) are intentionally absent: the backend has no bulk lesson-progress read
 * or saved-lesson contract yet, and the UI does not fabricate one.
 */
enum class LearningDurationFilter {
    All,
    Short,
    Long,
    ;

    companion object {
        private const val SHORT_THRESHOLD_MINUTES = 10

        fun matches(lesson: LearningLesson, filter: LearningDurationFilter): Boolean =
            when (filter) {
                All -> true
                Short -> lesson.estimatedMinutes <= SHORT_THRESHOLD_MINUTES
                Long -> lesson.estimatedMinutes > SHORT_THRESHOLD_MINUTES
            }
    }
}

/**
 * Filters the loaded catalog in memory by the search query (title, objective,
 * or skill) and the duration bucket, dropping modules and courses that end up
 * with no lessons. Curriculum order is preserved.
 */
fun filterLearningCatalog(
    catalog: LearningCatalog,
    query: String,
    durationFilter: LearningDurationFilter,
): LearningCatalog {
    val normalized = query.trim()
    if (normalized.isEmpty() && durationFilter == LearningDurationFilter.All) return catalog

    val courses = catalog.courses.mapNotNull { course ->
        val modules = course.modules.mapNotNull { module ->
            val lessons = module.lessons.filter { lesson ->
                lesson.matchesQuery(normalized) && LearningDurationFilter.matches(lesson, durationFilter)
            }
            if (lessons.isEmpty()) null else module.copy(lessons = lessons)
        }
        if (modules.isEmpty()) null else course.copy(modules = modules)
    }
    return LearningCatalog(courses = courses)
}

private fun LearningLesson.matchesQuery(query: String): Boolean {
    if (query.isEmpty()) return true
    return title.contains(query, ignoreCase = true) ||
        objective?.contains(query, ignoreCase = true) == true ||
        skills.any { skill -> skill.contains(query, ignoreCase = true) }
}
