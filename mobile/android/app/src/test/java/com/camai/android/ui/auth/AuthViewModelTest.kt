package com.camai.android.ui.auth

import com.camai.domain.auth.AuthFailure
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
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class AuthViewModelTest {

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
    fun `welcome step submit opens sign up`() = runTest(dispatcher) {
        val viewModel = viewModel()

        viewModel.submit()
        advanceUntilIdle()

        assertEquals(AuthStep.SignUp, viewModel.uiState.value.step)
    }

    @Test
    fun `sign up requires a display name`() = runTest(dispatcher) {
        val viewModel = viewModel()
        viewModel.changeStep(AuthStep.SignUp)
        viewModel.updateEmail("learner@example.com")
        viewModel.updatePassword("password123")
        viewModel.updateConfirmPassword("password123")

        viewModel.submit()
        advanceUntilIdle()

        assertEquals(
            AuthMessage.DisplayNameRequired,
            viewModel.uiState.value.fieldErrors[AuthField.DisplayName],
        )
        assertEquals(0, repository.signUpCalls)
    }

    @Test
    fun `sign up rejects a short password`() = runTest(dispatcher) {
        val viewModel = viewModel()
        viewModel.changeStep(AuthStep.SignUp)
        viewModel.updateDisplayName("Learner")
        viewModel.updateEmail("learner@example.com")
        viewModel.updatePassword("short")
        viewModel.updateConfirmPassword("short")

        viewModel.submit()
        advanceUntilIdle()

        assertEquals(
            AuthMessage.PasswordTooShort,
            viewModel.uiState.value.fieldErrors[AuthField.Password],
        )
        assertEquals(0, repository.signUpCalls)
    }

    @Test
    fun `sign up rejects mismatched confirmation`() = runTest(dispatcher) {
        val viewModel = viewModel()
        viewModel.changeStep(AuthStep.SignUp)
        viewModel.updateDisplayName("Learner")
        viewModel.updateEmail("learner@example.com")
        viewModel.updatePassword("password123")
        viewModel.updateConfirmPassword("password124")

        viewModel.submit()
        advanceUntilIdle()

        assertEquals(
            AuthMessage.PasswordMismatch,
            viewModel.uiState.value.fieldErrors[AuthField.ConfirmPassword],
        )
        assertEquals(0, repository.signUpCalls)
    }

    @Test
    fun `sign up with an existing email marks the email field`() = runTest(dispatcher) {
        repository.signUpResult = AuthResult.Failure(AuthFailure.EmailInUse)
        val viewModel = signedUpForm()

        viewModel.submit()
        advanceUntilIdle()

        assertEquals(
            AuthMessage.EmailInUse,
            viewModel.uiState.value.fieldErrors[AuthField.Email],
        )
    }

    @Test
    fun `sign up without a session moves to sign in with a banner`() = runTest(dispatcher) {
        repository.signUpResult = AuthResult.Failure(AuthFailure.AccountCreated)
        val viewModel = signedUpForm()

        viewModel.submit()
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertEquals(AuthStep.LogIn, state.step)
        assertEquals(AuthMessage.AccountCreated, state.message)
        assertEquals("learner@example.com", state.email)
        assertEquals("", state.password)
    }

    @Test
    fun `sign in failure shows invalid credentials`() = runTest(dispatcher) {
        repository.signInResult = AuthResult.Failure(AuthFailure.InvalidCredentials)
        val viewModel = signInForm()

        viewModel.submit()
        advanceUntilIdle()

        assertEquals(AuthMessage.InvalidCredentials, viewModel.uiState.value.message)
        assertNull(viewModel.uiState.value.session)
    }

    @Test
    fun `offline sign in reports the connection`() = runTest(dispatcher) {
        repository.signInResult = AuthResult.Failure(AuthFailure.NetworkUnavailable)
        val viewModel = signInForm()

        viewModel.submit()
        advanceUntilIdle()

        assertEquals(AuthMessage.NetworkUnavailable, viewModel.uiState.value.message)
    }

    @Test
    fun `successful sign in exposes the session`() = runTest(dispatcher) {
        val user = SessionUser(id = "user-1", displayName = "Learner", email = "learner@example.com")
        repository.signInResult = AuthResult.Success(user)
        val viewModel = signInForm()

        viewModel.submit()
        advanceUntilIdle()

        assertEquals(user, viewModel.uiState.value.session)
        assertNull(viewModel.uiState.value.message)
    }

    @Test
    fun `forgot password success shows a neutral confirmation`() = runTest(dispatcher) {
        val viewModel = viewModel()
        viewModel.changeStep(AuthStep.ForgotPassword)
        viewModel.updateEmail("learner@example.com")

        viewModel.submit()
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertEquals(AuthStep.ForgotPassword, state.step)
        assertEquals(AuthMessage.ResetRequested, state.message)
    }

    @Test
    fun `reset code is required`() = runTest(dispatcher) {
        val viewModel = viewModel()
        viewModel.changeStep(AuthStep.ResetPassword)
        viewModel.updatePassword("password123")
        viewModel.updateConfirmPassword("password123")

        viewModel.submit()
        advanceUntilIdle()

        assertEquals(
            AuthMessage.ResetTokenRequired,
            viewModel.uiState.value.fieldErrors[AuthField.ResetToken],
        )
    }

    @Test
    fun `invalid reset code marks the token field`() = runTest(dispatcher) {
        repository.resetResult = AuthResult.Failure(AuthFailure.InvalidToken)
        val viewModel = resetForm()

        viewModel.submit()
        advanceUntilIdle()

        assertEquals(
            AuthMessage.InvalidToken,
            viewModel.uiState.value.fieldErrors[AuthField.ResetToken],
        )
    }

    @Test
    fun `reset success returns to sign in`() = runTest(dispatcher) {
        val viewModel = resetForm()

        viewModel.submit()
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertEquals(AuthStep.LogIn, state.step)
        assertEquals(AuthMessage.PasswordReset, state.message)
        assertEquals("", state.password)
        assertEquals("", state.resetToken)
    }

    @Test
    fun `changing step clears secrets`() = runTest(dispatcher) {
        val viewModel = viewModel()
        viewModel.changeStep(AuthStep.LogIn)
        viewModel.updatePassword("password123")

        viewModel.changeStep(AuthStep.ForgotPassword)

        val state = viewModel.uiState.value
        assertEquals(AuthStep.ForgotPassword, state.step)
        assertEquals("", state.password)
        assertTrue(state.fieldErrors.isEmpty())
    }

    private fun viewModel(): AuthViewModel = AuthViewModel(repository)

    private fun signInForm(): AuthViewModel = viewModel().apply {
        changeStep(AuthStep.LogIn)
        updateEmail("learner@example.com")
        updatePassword("password123")
    }

    private fun signedUpForm(): AuthViewModel = viewModel().apply {
        changeStep(AuthStep.SignUp)
        updateDisplayName("Learner")
        updateEmail("learner@example.com")
        updatePassword("password123")
        updateConfirmPassword("password123")
    }

    private fun resetForm(): AuthViewModel = viewModel().apply {
        changeStep(AuthStep.ResetPassword)
        updateResetToken("reset-token")
        updatePassword("password123")
        updateConfirmPassword("password123")
    }

    private class FakeAuthRepository : AuthRepository {
        private val sessionFlow = MutableStateFlow<SessionUser?>(null)

        var signUpResult: AuthResult = AuthResult.Success()
        var signInResult: AuthResult = AuthResult.Success()
        var forgotResult: AuthResult = AuthResult.Success()
        var resetResult: AuthResult = AuthResult.Success()
        var signUpCalls = 0
        var signInCalls = 0

        override fun observeSession(): StateFlow<SessionUser?> = sessionFlow

        override suspend fun restoreSession(): SessionUser? = sessionFlow.value

        override suspend fun signIn(email: String, password: String): AuthResult {
            signInCalls += 1
            return applySession(signInResult)
        }

        override suspend fun signUp(
            displayName: String,
            email: String,
            password: String,
        ): AuthResult {
            signUpCalls += 1
            return applySession(signUpResult)
        }

        override suspend fun requestPasswordReset(email: String): AuthResult = forgotResult

        override suspend fun resetPassword(token: String, password: String): AuthResult = resetResult

        override suspend fun signOut() {
            sessionFlow.value = null
        }

        private fun applySession(result: AuthResult): AuthResult {
            val user = (result as? AuthResult.Success)?.user
            if (user != null) sessionFlow.value = user
            return result
        }
    }
}
