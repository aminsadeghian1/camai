package com.camai.data.auth

import com.camai.core.common.result.AppResult

interface AuthRemote {
    suspend fun login(email: String, password: String): AppResult<LoginResponseDto>
    suspend fun register(
        displayName: String,
        email: String,
        password: String,
    ): AppResult<RegisterResponseDto>
    suspend fun forgotPassword(email: String): AppResult<SimpleSuccessDto>
    suspend fun resetPassword(token: String, password: String): AppResult<SimpleSuccessDto>
    suspend fun logout(activeRoleId: String, refreshToken: String): AppResult<SimpleSuccessDto>
}
