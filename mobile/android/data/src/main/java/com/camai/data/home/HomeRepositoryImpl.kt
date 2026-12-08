package com.camai.data.home

import com.camai.core.common.result.AppError
import com.camai.core.common.result.AppResult
import com.camai.core.common.result.getOrNull
import com.camai.core.network.auth.TokenStore
import com.camai.domain.home.HomeFailure
import com.camai.domain.home.HomeResult
import com.camai.domain.model.HomeActivityType
import com.camai.domain.model.HomeContent
import com.camai.domain.model.HomeLessonSummary
import com.camai.domain.model.HomeNoteSummary
import com.camai.domain.model.HomeRecommendation
import com.camai.domain.model.HomeSkill
import com.camai.domain.model.HomeSkillState
import com.camai.domain.repository.HomeRepository
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext

@Singleton
class HomeRepositoryImpl @Inject constructor(
    private val remote: HomeRemote,
    private val tokenStore: TokenStore,
) : HomeRepository {

    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO

    override suspend fun load(): HomeResult = withContext(ioDispatcher) {
        val activeRoleId = tokenStore.read()?.activeRoleId
            ?: return@withContext HomeResult.Success(HomeContent.Empty)

        coroutineScope {
            val recommendation = async { remote.recommendation(activeRoleId) }
            val skills = async { remote.skillOverview(activeRoleId) }
            val lessons = async { remote.lessons(activeRoleId) }
            val notes = async { remote.notes(activeRoleId) }

            val recommendationResult = recommendation.await()
            val skillsResult = skills.await()
            val lessonsResult = lessons.await()
            val notesResult = notes.await()

            val recommendationValue = recommendationResult.getOrNull()
            val skillsValue = skillsResult.getOrNull()
            val lessonsValue = lessonsResult.getOrNull()
            val notesValue = notesResult.getOrNull()

            if (
                recommendationValue == null ||
                skillsValue == null ||
                lessonsValue == null ||
                notesValue == null
            ) {
                val error = sequenceOf(
                    recommendationResult,
                    skillsResult,
                    lessonsResult,
                    notesResult,
                ).firstNotNullOfOrNull { result ->
                    (result as? AppResult.Failure)?.error
                }
                HomeResult.Failure(
                    (error ?: AppError.Unknown()).toHomeFailure(),
                )
            } else {
                HomeResult.Success(
                    HomeContent(
                        recommendation = recommendationValue.toDomain(),
                        skills = skillsValue.topSkills
                            .mapNotNull { skill -> skill.toDomain() }
                            .take(SKILL_LIMIT),
                        lessons = lessonsValue.map { lesson -> lesson.toDomain() },
                        notes = notesValue.map { note -> note.toDomain() },
                    ),
                )
            }
        }
    }

    private companion object {
        const val SKILL_LIMIT = 5
    }
}

private fun RecommendationDto.toDomain(): HomeRecommendation = HomeRecommendation(
    reasonCode = reasonCode,
    activityType = HomeActivityType.fromWire(activityType),
    activityId = activityId,
    explanation = explanation,
)

private fun SkillProgressDto.toDomain(): HomeSkill? {
    val ref = skill ?: return null
    val id = ref.id ?: return null
    return HomeSkill(
        id = id,
        key = ref.key,
        title = ref.title,
        state = HomeSkillState.fromWire(state),
        confidence = confidence.toFloat(),
    )
}

private fun LessonSummaryDto.toDomain(): HomeLessonSummary = HomeLessonSummary(
    id = id,
    title = title,
    objective = objective,
    estimatedMinutes = estimatedMinutes,
)

private fun NoteSummaryDto.toDomain(): HomeNoteSummary = HomeNoteSummary(
    id = id,
    body = body,
    targetType = targetType,
    targetId = targetId,
)

private fun AppError.toHomeFailure(): HomeFailure = when (this) {
    AppError.NetworkUnavailable -> HomeFailure.Offline
    is AppError.Api -> if (code == "UNAUTHORIZED") HomeFailure.Unauthorized else HomeFailure.Unknown
    is AppError.Http -> if (code == 401) HomeFailure.Unauthorized else HomeFailure.Unknown
    is AppError.Serialization, is AppError.Unknown -> HomeFailure.Unknown
}
