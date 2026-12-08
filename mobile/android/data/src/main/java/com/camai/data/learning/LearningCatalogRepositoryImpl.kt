package com.camai.data.learning

import com.camai.core.common.result.AppError
import com.camai.core.common.result.AppResult
import com.camai.core.common.result.getOrNull
import com.camai.core.network.auth.TokenStore
import com.camai.domain.learning.LearningCatalogResult
import com.camai.domain.learning.LearningFailure
import com.camai.domain.model.LearningCatalog
import com.camai.domain.model.LearningCourse
import com.camai.domain.model.LearningLesson
import com.camai.domain.model.LearningModule
import com.camai.domain.repository.LearningCatalogRepository
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext

@Singleton
class LearningCatalogRepositoryImpl @Inject constructor(
    private val remote: LearningCatalogRemote,
    private val tokenStore: TokenStore,
) : LearningCatalogRepository {

    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO

    override suspend fun load(): LearningCatalogResult = withContext(ioDispatcher) {
        val activeRoleId = tokenStore.read()?.activeRoleId
            ?: return@withContext LearningCatalogResult.Success(LearningCatalog.Empty)

        coroutineScope {
            val courses = async { remote.courses(activeRoleId) }
            val modules = async { remote.modules(activeRoleId) }
            val lessons = async { remote.lessons(activeRoleId) }

            val coursesResult = courses.await()
            val modulesResult = modules.await()
            val lessonsResult = lessons.await()

            val coursesValue = coursesResult.getOrNull()
            val modulesValue = modulesResult.getOrNull()
            val lessonsValue = lessonsResult.getOrNull()

            if (coursesValue == null || modulesValue == null || lessonsValue == null) {
                val error = listOf<AppResult<*>>(coursesResult, modulesResult, lessonsResult)
                    .firstNotNullOfOrNull { result -> (result as? AppResult.Failure)?.error }
                LearningCatalogResult.Failure(
                    (error ?: AppError.Unknown()).toLearningFailure(),
                )
            } else {
                LearningCatalogResult.Success(
                    buildLearningCatalog(coursesValue, modulesValue, lessonsValue),
                )
            }
        }
    }
}

/**
 * Groups published courses, modules, and lessons into curriculum order. Only
 * published courses are kept; modules and lessons that belong to a course the
 * learner cannot see are dropped, and empty modules/courses are omitted so the
 * catalog never shows a section with nothing in it.
 */
internal fun buildLearningCatalog(
    courses: List<CourseCatalogDto>,
    modules: List<ModuleCatalogDto>,
    lessons: List<LessonCatalogDto>,
): LearningCatalog {
    val publishedCourseIds = courses.map { course -> course.id }.toSet()

    val modulesByCourse = modules
        .filter { module ->
            val courseId = module.course?.id
            courseId != null && courseId in publishedCourseIds
        }
        .groupBy { module -> module.course?.id.orEmpty() }

    val lessonsByModule = buildMap<String, MutableList<LessonCatalogDto>> {
        for (lesson in lessons) {
            val moduleId = lesson.module?.id ?: continue
            getOrPut(moduleId) { mutableListOf() }.add(lesson)
        }
    }

    val builtCourses = courses
        .sortedWith(compareBy({ course -> course.order }, { course -> course.title }))
        .mapNotNull { course ->
            val courseModules = modulesByCourse[course.id].orEmpty()
                .sortedWith(compareBy({ module -> module.order }, { module -> module.title }))
                .mapNotNull { module ->
                    val moduleLessons = lessonsByModule[module.id].orEmpty()
                        .sortedWith(compareBy({ lesson -> lesson.order }, { lesson -> lesson.title }))
                        .map { lesson -> lesson.toDomain() }
                    if (moduleLessons.isEmpty()) {
                        null
                    } else {
                        LearningModule(
                            id = module.id,
                            title = module.title,
                            description = module.description,
                            order = module.order,
                            lessons = moduleLessons,
                        )
                    }
                }
            if (courseModules.isEmpty()) {
                null
            } else {
                LearningCourse(
                    id = course.id,
                    title = course.title,
                    description = course.description,
                    order = course.order,
                    modules = courseModules,
                )
            }
        }

    return LearningCatalog(courses = builtCourses)
}

private fun LessonCatalogDto.toDomain(): LearningLesson = LearningLesson(
    id = id,
    title = title,
    objective = objective,
    estimatedMinutes = estimatedMinutes,
    order = order,
    skills = prerequisiteSkills
        .map { skill -> skill.title }
        .filter { title -> title.isNotBlank() }
        .distinct(),
)

private fun AppError.toLearningFailure(): LearningFailure = when (this) {
    AppError.NetworkUnavailable -> LearningFailure.Offline
    is AppError.Api -> if (code == "UNAUTHORIZED") {
        LearningFailure.Unauthorized
    } else {
        LearningFailure.Unknown
    }

    is AppError.Http -> if (code == 401) LearningFailure.Unauthorized else LearningFailure.Unknown
    is AppError.Serialization, is AppError.Unknown -> LearningFailure.Unknown
}
