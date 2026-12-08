package com.camai.domain.model

/**
 * The learner learning catalog, assembled from the verified backend acts
 * `course.gets`, `module.gets`, and `lesson.gets` (published only). Courses,
 * modules, and lessons keep their curriculum order. Nothing here is fabricated:
 * an empty list means the backend has no published content yet.
 */
data class LearningCatalog(
    val courses: List<LearningCourse>,
) {
    val lessonCount: Int get() = courses.sumOf { course -> course.lessonCount }

    companion object {
        val Empty = LearningCatalog(courses = emptyList())
    }
}

data class LearningCourse(
    val id: String,
    val title: String,
    val description: String?,
    val order: Int,
    val modules: List<LearningModule>,
) {
    val lessonCount: Int get() = modules.sumOf { module -> module.lessons.size }
}

data class LearningModule(
    val id: String,
    val title: String,
    val description: String?,
    val order: Int,
    val lessons: List<LearningLesson>,
)

data class LearningLesson(
    val id: String,
    val title: String,
    val objective: String?,
    val estimatedMinutes: Int,
    val order: Int,
    val skills: List<String>,
)
