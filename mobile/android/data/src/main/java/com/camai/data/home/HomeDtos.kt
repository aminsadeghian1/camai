package com.camai.data.home

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class RecommendationDto(
    @SerialName("_id") val id: String? = null,
    val reasonCode: String = "",
    val activityType: String = "",
    val activityId: String? = null,
    val explanation: String = "",
)

@Serializable
data class SkillOverviewDto(
    val totalSkills: Int = 0,
    val byState: Map<String, Int> = emptyMap(),
    val averageConfidence: Double = 0.0,
    val topSkills: List<SkillProgressDto> = emptyList(),
    val weakSkills: List<SkillProgressDto> = emptyList(),
)

@Serializable
data class SkillProgressDto(
    @SerialName("_id") val id: String? = null,
    val state: String = "",
    val confidence: Double = 0.0,
    val skill: SkillRefDto? = null,
)

@Serializable
data class SkillRefDto(
    @SerialName("_id") val id: String? = null,
    val key: String = "",
    val title: String = "",
)

@Serializable
data class LessonSummaryDto(
    @SerialName("_id") val id: String,
    val title: String = "",
    val objective: String? = null,
    val estimatedMinutes: Int = 10,
    val order: Int = 0,
)

@Serializable
data class NoteSummaryDto(
    @SerialName("_id") val id: String,
    val body: String = "",
    val targetType: String = "",
    val targetId: String? = null,
)
