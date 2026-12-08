package com.camai.data.learning

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class CourseCatalogDto(
    @SerialName("_id") val id: String,
    val title: String = "",
    val description: String? = null,
    val order: Int = 0,
)

@Serializable
data class CourseRefDto(
    @SerialName("_id") val id: String,
    val title: String = "",
    val order: Int = 0,
)

@Serializable
data class ModuleCatalogDto(
    @SerialName("_id") val id: String,
    val title: String = "",
    val description: String? = null,
    val order: Int = 0,
    val course: CourseRefDto? = null,
)

@Serializable
data class ModuleRefDto(
    @SerialName("_id") val id: String,
    val title: String = "",
    val order: Int = 0,
)

@Serializable
data class CatalogSkillDto(
    @SerialName("_id") val id: String? = null,
    val title: String = "",
    val key: String = "",
)

@Serializable
data class LessonCatalogDto(
    @SerialName("_id") val id: String,
    val title: String = "",
    val objective: String? = null,
    val estimatedMinutes: Int = 10,
    val order: Int = 0,
    val module: ModuleRefDto? = null,
    val prerequisiteSkills: List<CatalogSkillDto> = emptyList(),
)
