package com.camai.data.auth

import com.camai.core.common.result.AppError
import com.camai.core.common.result.AppResult
import com.camai.core.network.auth.StoredSession
import com.camai.core.network.auth.TokenStore
import com.camai.domain.auth.AuthFailure
import com.camai.domain.auth.AuthResult
import com.camai.domain.model.SessionUser
import com.camai.domain.repository.AuthRepository
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

@Singleton
class AuthRepositoryImpl @Inject constructor(
    private val remote: AuthRemote,
    private val tokenStore: TokenStore,
) : AuthRepository {

    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO

    override fun observeSession(): Flow<SessionUser?> = tokenStore.observe()
        .map { session -> session?.toSessionUser() }
        .flowOn(ioDispatcher)

    override suspend fun restoreSession(): SessionUser? = withContext(ioDispatcher) {
        tokenStore.read()?.toSessionUser()
    }

    override suspend fun signIn(
        email: String,
        password: String,
    ): AuthResult = withContext(ioDispatcher) {
        when (val result = remote.login(email.trim(), password)) {
            is AppResult.Success -> {
                val session = result.value.toStoredSession()
                tokenStore.write(session)
                AuthResult.Success(session.toSessionUser())
            }

            is AppResult.Failure -> AuthResult.Failure(
                result.error.toAuthFailure(unauthorized = AuthFailure.InvalidCredentials),
            )
        }
    }

    override suspend fun signUp(
        displayName: String,
        email: String,
        password: String,
    ): AuthResult = withContext(ioDispatcher) {
        when (val result = remote.register(displayName.trim(), email.trim(), password)) {
            is AppResult.Failure -> AuthResult.Failure(
                result.error.toAuthFailure(unauthorized = AuthFailure.Validation),
            )

            is AppResult.Success -> when (val loginResult = signIn(email, password)) {
                is AuthResult.Success -> loginResult
                is AuthResult.Failure -> AuthResult.Failure(AuthFailure.AccountCreated)
            }
        }
    }

    override suspend fun requestPasswordReset(
        email: String,
    ): AuthResult = withContext(ioDispatcher) {
        when (val result = remote.forgotPassword(email.trim())) {
            is AppResult.Success -> AuthResult.Success()
            is AppResult.Failure -> AuthResult.Failure(
                result.error.toAuthFailure(unauthorized = AuthFailure.Validation),
            )
        }
    }

    override suspend fun resetPassword(
        token: String,
        password: String,
    ): AuthResult = withContext(ioDispatcher) {
        when (val result = remote.resetPassword(token.trim(), password)) {
            is AppResult.Success -> AuthResult.Success()
            is AppResult.Failure -> AuthResult.Failure(
                result.error.toAuthFailure(unauthorized = AuthFailure.InvalidToken),
            )
        }
    }

    override suspend fun signOut() = withContext(ioDispatcher) {
        val session = tokenStore.read()
        val activeRoleId = session?.activeRoleId
        if (session != null && activeRoleId != null) {
            remote.logout(activeRoleId, session.refreshToken)
        }
        tokenStore.clear()
    }
}

private fun LoginResponseDto.toStoredSession(): StoredSession = StoredSession(
    accessToken = token,
    refreshToken = refreshToken,
    userId = user.id,
    displayName = user.displayName,
    email = user.email,
    activeRoleId = user.roles.firstOrNull()?.roleId,
)

private fun StoredSession.toSessionUser(): SessionUser = SessionUser(
    id = userId,
    displayName = displayName,
    email = email,
)

private fun AppError.toAuthFailure(unauthorized: AuthFailure): AuthFailure = when (this) {
    AppError.NetworkUnavailable -> AuthFailure.NetworkUnavailable

    is AppError.Api -> when {
        code == "UNAUTHORIZED" -> unauthorized
        code == "VALIDATION_FAILED" && message.orEmpty().contains("already registered", ignoreCase = true) ->
            AuthFailure.EmailInUse

        code == "VALIDATION_FAILED" -> AuthFailure.Validation
        else -> AuthFailure.Unknown
    }

    is AppError.Http -> if (code == 401) unauthorized else AuthFailure.Unknown
    is AppError.Serialization, is AppError.Unknown -> AuthFailure.Unknown
}
