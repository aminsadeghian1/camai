package com.camai.data.auth

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class AuthUserDto(
    @SerialName("_id") val id: String,
    val displayName: String = "",
    val email: String = "",
    val roles: List<AuthRoleDto> = emptyList(),
)

@Serializable
data class AuthRoleDto(
    val roleId: String,
    val name: String = "",
)

@Serializable
data class LoginResponseDto(
    val token: String,
    val refreshToken: String,
    val user: AuthUserDto,
)

@Serializable
data class RegisterResponseDto(
    @SerialName("_id") val id: String,
    val displayName: String = "",
    val email: String = "",
    val roles: List<AuthRoleDto> = emptyList(),
)

@Serializable
data class SimpleSuccessDto(
    val success: Int? = null,
)
