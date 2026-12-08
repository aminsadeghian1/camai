package com.camai.data.learning

import com.camai.core.common.result.AppResult
import com.camai.core.network.lesan.LesanClient
import com.camai.core.network.lesan.LesanDetails
import com.camai.core.network.lesan.LesanRequest
import javax.inject.Inject
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject

class LesanLearningCatalogRemote @Inject constructor(
    private val lesanClient: LesanClient,
) : LearningCatalogRemote {

    override suspend fun courses(
        activeRoleId: String,
    ): AppResult<List<CourseCatalogDto>> = lesanClient.execute(
        request = LesanRequest(
            model = "course",
            act = "gets",
            details = LesanDetails(
                set = buildJsonObject {
                    put("activeRoleId", JsonPrimitive(activeRoleId))
                    put("limit", JsonPrimitive(CATALOG_LIMIT))
                    put("sortBy", JsonPrimitive("order"))
                    put("sortOrder", JsonPrimitive("asc"))
                },
                get = buildJsonObject {
                    put("_id", JsonPrimitive(1))
                    put("title", JsonPrimitive(1))
                    put("description", JsonPrimitive(1))
                    put("order", JsonPrimitive(1))
                },
            ),
        ),
        serializer = ListSerializer(CourseCatalogDto.serializer()),
    )

    override suspend fun modules(
        activeRoleId: String,
    ): AppResult<List<ModuleCatalogDto>> = lesanClient.execute(
        request = LesanRequest(
            model = "module",
            act = "gets",
            details = LesanDetails(
                set = buildJsonObject {
                    put("activeRoleId", JsonPrimitive(activeRoleId))
                    put("limit", JsonPrimitive(CATALOG_LIMIT))
                    put("sortBy", JsonPrimitive("order"))
                    put("sortOrder", JsonPrimitive("asc"))
                },
                get = buildJsonObject {
                    put("_id", JsonPrimitive(1))
                    put("title", JsonPrimitive(1))
                    put("description", JsonPrimitive(1))
                    put("order", JsonPrimitive(1))
                    put(
                        "course",
                        buildJsonObject {
                            put("_id", JsonPrimitive(1))
                            put("title", JsonPrimitive(1))
                            put("order", JsonPrimitive(1))
                        },
                    )
                },
            ),
        ),
        serializer = ListSerializer(ModuleCatalogDto.serializer()),
    )

    override suspend fun lessons(
        activeRoleId: String,
    ): AppResult<List<LessonCatalogDto>> = lesanClient.execute(
        request = LesanRequest(
            model = "lesson",
            act = "gets",
            details = LesanDetails(
                set = buildJsonObject {
                    put("activeRoleId", JsonPrimitive(activeRoleId))
                    put("limit", JsonPrimitive(CATALOG_LIMIT))
                    put("sortBy", JsonPrimitive("order"))
                    put("sortOrder", JsonPrimitive("asc"))
                },
                get = buildJsonObject {
                    put("_id", JsonPrimitive(1))
                    put("title", JsonPrimitive(1))
                    put("objective", JsonPrimitive(1))
                    put("estimatedMinutes", JsonPrimitive(1))
                    put("order", JsonPrimitive(1))
                    put(
                        "module",
                        buildJsonObject {
                            put("_id", JsonPrimitive(1))
                            put("title", JsonPrimitive(1))
                            put("order", JsonPrimitive(1))
                        },
                    )
                    put(
                        "prerequisiteSkills",
                        buildJsonObject {
                            put("_id", JsonPrimitive(1))
                            put("title", JsonPrimitive(1))
                            put("key", JsonPrimitive(1))
                        },
                    )
                },
            ),
        ),
        serializer = ListSerializer(LessonCatalogDto.serializer()),
    )

    private companion object {
        const val CATALOG_LIMIT = 200
    }
}
