package com.camai.android.ui.session

import com.camai.domain.auth.AuthResult
import com.camai.domain.model.SessionUser
import com.camai.domain.repository.AuthRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SessionGateViewModelTest {

    private val dispatcher = StandardTestDispatcher()
    private val repository = FakeAuthRepository()

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `starts loading then resolves to unauthenticated without a session`() = runTest(dispatcher) {
        val viewModel = SessionGateViewModel(repository)

        assertEquals(SessionGateState.Loading, viewModel.state.value)

        advanceUntilIdle()

        assertEquals(SessionGateState.Unauthenticated, viewModel.state.value)
    }

    @Test
    fun `resolves to authenticated when a session is restored`() = runTest(dispatcher) {
        repository.sessionFlow.value = user

        val viewModel = SessionGateViewModel(repository)
        advanceUntilIdle()

        assertEquals(SessionGateState.Authenticated(user), viewModel.state.value)
    }

    @Test
    fun `switches to authenticated when the session appears`() = runTest(dispatcher) {
        val viewModel = SessionGateViewModel(repository)
        advanceUntilIdle()
        assertEquals(SessionGateState.Unauthenticated, viewModel.state.value)

        repository.sessionFlow.value = user
        advanceUntilIdle()

        assertEquals(SessionGateState.Authenticated(user), viewModel.state.value)
    }

    @Test
    fun `switches to unauthenticated when the session clears`() = runTest(dispatcher) {
        repository.sessionFlow.value = user
        val viewModel = SessionGateViewModel(repository)
        advanceUntilIdle()
        assertEquals(SessionGateState.Authenticated(user), viewModel.state.value)

        repository.sessionFlow.value = null
        advanceUntilIdle()

        assertEquals(SessionGateState.Unauthenticated, viewModel.state.value)
    }

    private class FakeAuthRepository : AuthRepository {
        val sessionFlow = MutableStateFlow<SessionUser?>(null)

        override fun observeSession(): StateFlow<SessionUser?> = sessionFlow

        override suspend fun restoreSession(): SessionUser? = sessionFlow.value

        override suspend fun signIn(email: String, password: String): AuthResult =
            AuthResult.Success(sessionFlow.value)

        override suspend fun signUp(
            displayName: String,
            email: String,
            password: String,
        ): AuthResult = AuthResult.Success(sessionFlow.value)

        override suspend fun requestPasswordReset(email: String): AuthResult = AuthResult.Success()

        override suspend fun resetPassword(token: String, password: String): AuthResult =
            AuthResult.Success()

        override suspend fun signOut() {
            sessionFlow.value = null
        }
    }

    private companion object {
        val user = SessionUser(
            id = "user-1",
            displayName = "Learner",
            email = "learner@example.com",
        )
    }
}
