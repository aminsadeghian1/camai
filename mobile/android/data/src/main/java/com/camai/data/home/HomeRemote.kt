package com.camai.data.home

import com.camai.core.common.result.AppResult

interface HomeRemote {
    suspend fun recommendation(activeRoleId: String): AppResult<RecommendationDto>
    suspend fun skillOverview(activeRoleId: String): AppResult<SkillOverviewDto>
    suspend fun lessons(activeRoleId: String): AppResult<List<LessonSummaryDto>>
    suspend fun notes(activeRoleId: String): AppResult<List<NoteSummaryDto>>
}
