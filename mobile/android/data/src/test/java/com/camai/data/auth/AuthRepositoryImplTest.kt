package com.camai.data.auth

import com.camai.core.common.result.AppError
import com.camai.core.common.result.AppResult
import com.camai.core.network.auth.StoredSession
import com.camai.core.network.auth.TokenStore
import com.camai.domain.auth.AuthFailure
import com.camai.domain.auth.AuthResult
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AuthRepositoryImplTest {

    private val user = AuthUserDto(
        id = "user-1",
        displayName = "Ava",
        email = "ava@example.com",
        roles = listOf(AuthRoleDto(roleId = "role-1", name = "Learner")),
    )

    @Test
    fun `sign in stores the session and exposes the user`() = runTest {
        val store = MemoryTokenStore()
        val remote = FakeAuthRemote(
            loginResult = AppResult.Success(
                LoginResponseDto(
                    token = "access-1",
                    refreshToken = "refresh-1",
                    user = user,
                ),
            ),
        )
        val repository = AuthRepositoryImpl(remote, store)

        val result = repository.signIn(" ava@example.com ", "password1")

        assertTrue(result is AuthResult.Success)
        assertEquals("ava@example.com", (result as AuthResult.Success).user?.email)
        assertEquals("access-1", store.read()?.accessToken)
        assertEquals("role-1", store.read()?.activeRoleId)
    }

    @Test
    fun `invalid credentials map to a typed failure`() = runTest {
        val repository = AuthRepositoryImpl(
            FakeAuthRemote(
                loginResult = AppResult.Failure(
                    AppError.Api(code = "UNAUTHORIZED", httpStatus = 401),
                ),
            ),
            MemoryTokenStore(),
        )

        val result = repository.signIn("ava@example.com", "wrong-pass")

        assertEquals(AuthResult.Failure(AuthFailure.InvalidCredentials), result)
    }

    @Test
    fun `duplicate email maps to email in use`() = runTest {
        val repository = AuthRepositoryImpl(
            FakeAuthRemote(
                registerResult = AppResult.Failure(
                    AppError.Api(
                        code = "VALIDATION_FAILED",
                        message = "Email is already registered",
                        httpStatus = 400,
                    ),
                ),
            ),
            MemoryTokenStore(),
        )

        val result = repository.signUp("Ava", "ava@example.com", "password1")

        assertEquals(AuthResult.Failure(AuthFailure.EmailInUse), result)
    }

    @Test
    fun `sign up signs in when registration succeeds`() = runTest {
        val store = MemoryTokenStore()
        val repository = AuthRepositoryImpl(
            FakeAuthRemote(
                registerResult = AppResult.Success(
                    RegisterResponseDto(id = "user-1", displayName = "Ava", email = "ava@example.com"),
                ),
                loginResult = AppResult.Success(
                    LoginResponseDto("access-1", "refresh-1", user),
                ),
            ),
            store,
        )

        val result = repository.signUp("Ava", "ava@example.com", "password1")

        assertTrue(result is AuthResult.Success)
        assertEquals("access-1", store.read()?.accessToken)
    }

    @Test
    fun `sign up reports account created when automatic sign in fails`() = runTest {
        val repository = AuthRepositoryImpl(
            FakeAuthRemote(
                registerResult = AppResult.Success(
                    RegisterResponseDto(id = "user-1", displayName = "Ava", email = "ava@example.com"),
                ),
                loginResult = AppResult.Failure(AppError.NetworkUnavailable),
            ),
            MemoryTokenStore(),
        )

        val result = repository.signUp("Ava", "ava@example.com", "password1")

        assertEquals(AuthResult.Failure(AuthFailure.AccountCreated), result)
    }

    @Test
    fun `reset password maps an expired token`() = runTest {
        val repository = AuthRepositoryImpl(
            FakeAuthRemote(
                resetResult = AppResult.Failure(
                    AppError.Api(code = "UNAUTHORIZED", httpStatus = 401),
                ),
            ),
            MemoryTokenStore(),
        )

        val result = repository.resetPassword("token", "password1")

        assertEquals(AuthResult.Failure(AuthFailure.InvalidToken), result)
    }

    @Test
    fun `sign out revokes the session then clears local tokens`() = runTest {
        val store = MemoryTokenStore(
            StoredSession(
                accessToken = "access-1",
                refreshToken = "refresh-1",
                userId = "user-1",
                displayName = "Ava",
                email = "ava@example.com",
                activeRoleId = "role-1",
            ),
        )
        val remote = FakeAuthRemote()
        val repository = AuthRepositoryImpl(remote, store)

        repository.signOut()

        assertEquals("role-1", remote.loggedOutRoleId)
        assertEquals("refresh-1", remote.loggedOutRefreshToken)
        assertNull(store.read())
    }

    @Test
    fun `sign out clears local tokens even when revocation fails`() = runTest {
        val store = MemoryTokenStore(
            StoredSession(
                accessToken = "access-1",
                refreshToken = "refresh-1",
                userId = "user-1",
                displayName = "Ava",
                email = "ava@example.com",
                activeRoleId = "role-1",
            ),
        )
        val repository = AuthRepositoryImpl(
            FakeAuthRemote(logoutResult = AppResult.Failure(AppError.NetworkUnavailable)),
            store,
        )

        repository.signOut()

        assertNull(store.read())
    }

    @Test
    fun `restore returns the stored user without a network call`() = runTest {
        val store = MemoryTokenStore(
            StoredSession(
                accessToken = "access-1",
                refreshToken = "refresh-1",
                userId = "user-1",
                displayName = "Ava",
                email = "ava@example.com",
                activeRoleId = "role-1",
            ),
        )
        val remote = FakeAuthRemote()
        val repository = AuthRepositoryImpl(remote, store)

        val restored = repository.restoreSession()

        assertEquals("user-1", restored?.id)
        assertEquals(0, remote.calls)
    }

    private class FakeAuthRemote(
        private val loginResult: AppResult<LoginResponseDto> =
            AppResult.Failure(AppError.NetworkUnavailable),
        private val registerResult: AppResult<RegisterResponseDto> =
            AppResult.Failure(AppError.NetworkUnavailable),
        private val resetResult: AppResult<SimpleSuccessDto> =
            AppResult.Failure(AppError.NetworkUnavailable),
        private val logoutResult: AppResult<SimpleSuccessDto> =
            AppResult.Success(SimpleSuccessDto(success = 1)),
    ) : AuthRemote {

        var calls = 0
        var loggedOutRoleId: String? = null
        var loggedOutRefreshToken: String? = null

        override suspend fun login(
            email: String,
            password: String,
        ): AppResult<LoginResponseDto> {
            calls++
            return loginResult
        }

        override suspend fun register(
            displayName: String,
            email: String,
            password: String,
        ): AppResult<RegisterResponseDto> = registerResult

        override suspend fun forgotPassword(email: String): AppResult<SimpleSuccessDto> =
            AppResult.Success(SimpleSuccessDto(success = 1))

        override suspend fun resetPassword(
            token: String,
            password: String,
        ): AppResult<SimpleSuccessDto> = resetResult

        override suspend fun logout(
            activeRoleId: String,
            refreshToken: String,
        ): AppResult<SimpleSuccessDto> {
            loggedOutRoleId = activeRoleId
            loggedOutRefreshToken = refreshToken
            return logoutResult
        }
    }

    private class MemoryTokenStore(initial: StoredSession? = null) : TokenStore {
        private val state = MutableStateFlow(initial)

        override fun read(): StoredSession? = state.value

        override fun write(session: StoredSession) {
            state.value = session
        }

        override fun clear() {
            state.value = null
        }

        override fun observe(): Flow<StoredSession?> = state
    }
}
