package com.camai.core.network.auth

import kotlinx.serialization.Serializable

@Serializable
data class StoredSession(
    val accessToken: String,
    val refreshToken: String,
    val userId: String,
    val displayName: String,
    val email: String,
    val activeRoleId: String?,
)
