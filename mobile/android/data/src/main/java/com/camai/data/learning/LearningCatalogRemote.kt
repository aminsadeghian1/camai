package com.camai.data.learning

import com.camai.core.common.result.AppResult

interface LearningCatalogRemote {
    suspend fun courses(activeRoleId: String): AppResult<List<CourseCatalogDto>>
    suspend fun modules(activeRoleId: String): AppResult<List<ModuleCatalogDto>>
    suspend fun lessons(activeRoleId: String): AppResult<List<LessonCatalogDto>>
}
