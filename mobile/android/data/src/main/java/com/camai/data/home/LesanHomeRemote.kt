package com.camai.data.home

import com.camai.core.common.result.AppResult
import com.camai.core.network.lesan.LesanClient
import com.camai.core.network.lesan.LesanDetails
import com.camai.core.network.lesan.LesanRequest
import javax.inject.Inject
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject

class LesanHomeRemote @Inject constructor(
    private val lesanClient: LesanClient,
) : HomeRemote {

    override suspend fun recommendation(
        activeRoleId: String,
    ): AppResult<RecommendationDto> = lesanClient.execute(
        request = LesanRequest(
            model = "recommendation",
            act = "getNext",
            details = LesanDetails(
                set = buildJsonObject {
                    put("activeRoleId", JsonPrimitive(activeRoleId))
                },
                get = buildJsonObject {
                    put("_id", JsonPrimitive(1))
                    put("reasonCode", JsonPrimitive(1))
                    put("activityType", JsonPrimitive(1))
                    put("activityId", JsonPrimitive(1))
                    put("explanation", JsonPrimitive(1))
                },
            ),
        ),
        serializer = RecommendationDto.serializer(),
    )

    override suspend fun skillOverview(
        activeRoleId: String,
    ): AppResult<SkillOverviewDto> = lesanClient.execute(
        request = LesanRequest(
            model = "skillProgress",
            act = "getOverview",
            details = LesanDetails(
                set = buildJsonObject {
                    put("activeRoleId", JsonPrimitive(activeRoleId))
                },
            ),
        ),
        serializer = SkillOverviewDto.serializer(),
    )

    override suspend fun lessons(
        activeRoleId: String,
    ): AppResult<List<LessonSummaryDto>> = lesanClient.execute(
        request = LesanRequest(
            model = "lesson",
            act = "gets",
            details = LesanDetails(
                set = buildJsonObject {
                    put("activeRoleId", JsonPrimitive(activeRoleId))
                    put("limit", JsonPrimitive(HOME_SECTION_LIMIT))
                    put("sortBy", JsonPrimitive("order"))
                    put("sortOrder", JsonPrimitive("asc"))
                },
                get = buildJsonObject {
                    put("_id", JsonPrimitive(1))
                    put("title", JsonPrimitive(1))
                    put("objective", JsonPrimitive(1))
                    put("estimatedMinutes", JsonPrimitive(1))
                    put("order", JsonPrimitive(1))
                },
            ),
        ),
        serializer = ListSerializer(LessonSummaryDto.serializer()),
    )

    override suspend fun notes(
        activeRoleId: String,
    ): AppResult<List<NoteSummaryDto>> = lesanClient.execute(
        request = LesanRequest(
            model = "note",
            act = "gets",
            details = LesanDetails(
                set = buildJsonObject {
                    put("activeRoleId", JsonPrimitive(activeRoleId))
                    put("limit", JsonPrimitive(HOME_SECTION_LIMIT))
                },
                get = buildJsonObject {
                    put("_id", JsonPrimitive(1))
                    put("body", JsonPrimitive(1))
                    put("targetType", JsonPrimitive(1))
                    put("targetId", JsonPrimitive(1))
                },
            ),
        ),
        serializer = ListSerializer(NoteSummaryDto.serializer()),
    )

    private companion object {
        const val HOME_SECTION_LIMIT = 3
    }
}
