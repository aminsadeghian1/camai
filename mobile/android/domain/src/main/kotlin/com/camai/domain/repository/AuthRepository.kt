package com.camai.domain.repository

import com.camai.domain.auth.AuthResult
import com.camai.domain.model.SessionUser
import kotlinx.coroutines.flow.Flow

interface AuthRepository {
    fun observeSession(): Flow<SessionUser?>
    suspend fun restoreSession(): SessionUser?
    suspend fun signIn(email: String, password: String): AuthResult
    suspend fun signUp(displayName: String, email: String, password: String): AuthResult
    suspend fun requestPasswordReset(email: String): AuthResult
    suspend fun resetPassword(token: String, password: String): AuthResult
    suspend fun signOut()
}
