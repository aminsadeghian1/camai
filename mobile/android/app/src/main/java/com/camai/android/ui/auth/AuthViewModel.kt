package com.camai.android.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.camai.domain.auth.AuthFailure
import com.camai.domain.auth.AuthResult
import com.camai.domain.repository.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val authRepository: AuthRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            authRepository.observeSession().collect { session ->
                _uiState.update { state -> state.copy(session = session) }
            }
        }
    }

    fun changeStep(step: AuthStep) {
        _uiState.update { state ->
            state.copy(
                step = step,
                password = "",
                confirmPassword = "",
                resetToken = "",
                fieldErrors = emptyMap(),
                message = null,
                submitting = false,
            )
        }
    }

    fun updateDisplayName(value: String) = updateField(AuthField.DisplayName, value)

    fun updateEmail(value: String) = updateField(AuthField.Email, value)

    fun updatePassword(value: String) = updateField(AuthField.Password, value)

    fun updateConfirmPassword(value: String) = updateField(AuthField.ConfirmPassword, value)

    fun updateResetToken(value: String) = updateField(AuthField.ResetToken, value)

    fun dismissMessage() {
        _uiState.update { state -> state.copy(message = null) }
    }

    fun submit() {
        val state = _uiState.value
        if (state.submitting) return
        when (state.step) {
            AuthStep.Welcome -> changeStep(AuthStep.SignUp)
            AuthStep.SignUp -> submitSignUp(state)
            AuthStep.LogIn -> submitSignIn(state)
            AuthStep.ForgotPassword -> submitForgotPassword(state)
            AuthStep.ResetPassword -> submitResetPassword(state)
        }
    }

    private fun updateField(field: AuthField, value: String) {
        _uiState.update { state ->
            val next = when (field) {
                AuthField.DisplayName -> state.copy(displayName = value)
                AuthField.Email -> state.copy(email = value)
                AuthField.Password -> state.copy(password = value)
                AuthField.ConfirmPassword -> state.copy(confirmPassword = value)
                AuthField.ResetToken -> state.copy(resetToken = value)
            }
            next.copy(fieldErrors = state.fieldErrors - field, message = null)
        }
    }

    private fun submitSignUp(state: AuthUiState) {
        val errors = validateSignUp(state)
        if (errors.isNotEmpty()) {
            showFieldErrors(errors)
            return
        }
        request(
            call = {
                authRepository.signUp(
                    displayName = state.displayName.trim(),
                    email = state.email.trim(),
                    password = state.password,
                )
            },
            onResult = { result -> handleResult(result, AuthStep.SignUp) },
        )
    }

    private fun submitSignIn(state: AuthUiState) {
        val errors = validateCredentials(state)
        if (errors.isNotEmpty()) {
            showFieldErrors(errors)
            return
        }
        request(
            call = { authRepository.signIn(email = state.email.trim(), password = state.password) },
            onResult = { result -> handleResult(result, AuthStep.LogIn) },
        )
    }

    private fun submitForgotPassword(state: AuthUiState) {
        val errors = validateEmail(state)
        if (errors.isNotEmpty()) {
            showFieldErrors(errors)
            return
        }
        request(
            call = { authRepository.requestPasswordReset(email = state.email.trim()) },
            onResult = { result -> handleResult(result, AuthStep.ForgotPassword) },
        )
    }

    private fun submitResetPassword(state: AuthUiState) {
        val errors = buildMap {
            if (state.resetToken.isBlank()) put(AuthField.ResetToken, AuthMessage.ResetTokenRequired)
            putAll(validatePassword(state))
            if (state.confirmPassword != state.password) {
                put(AuthField.ConfirmPassword, AuthMessage.PasswordMismatch)
            }
        }
        if (errors.isNotEmpty()) {
            showFieldErrors(errors)
            return
        }
        request(
            call = { authRepository.resetPassword(token = state.resetToken.trim(), password = state.password) },
            onResult = { result -> handleResult(result, AuthStep.ResetPassword) },
        )
    }

    private fun validateEmail(state: AuthUiState): Map<AuthField, AuthMessage> = buildMap {
        if (!EMAIL_PATTERN.matches(state.email.trim())) {
            put(AuthField.Email, AuthMessage.EmailInvalid)
        }
    }

    private fun validatePassword(state: AuthUiState): Map<AuthField, AuthMessage> = buildMap {
        if (state.password.length < MIN_PASSWORD_LENGTH) {
            put(AuthField.Password, AuthMessage.PasswordTooShort)
        }
    }

    private fun validateCredentials(state: AuthUiState): Map<AuthField, AuthMessage> = buildMap {
        putAll(validateEmail(state))
        putAll(validatePassword(state))
    }

    private fun validateSignUp(state: AuthUiState): Map<AuthField, AuthMessage> = buildMap {
        when {
            state.displayName.isBlank() -> put(AuthField.DisplayName, AuthMessage.DisplayNameRequired)
            state.displayName.trim().length > MAX_DISPLAY_NAME_LENGTH ->
                put(AuthField.DisplayName, AuthMessage.DisplayNameTooLong)
        }
        putAll(validateCredentials(state))
        if (state.confirmPassword != state.password) {
            put(AuthField.ConfirmPassword, AuthMessage.PasswordMismatch)
        }
    }

    private fun request(
        call: suspend () -> AuthResult,
        onResult: (AuthResult) -> Unit,
    ) {
        viewModelScope.launch {
            _uiState.update { state -> state.copy(submitting = true, message = null) }
            val result = call()
            _uiState.update { state -> state.copy(submitting = false) }
            onResult(result)
        }
    }

    private fun handleResult(result: AuthResult, step: AuthStep) {
        when (result) {
            is AuthResult.Success -> when (step) {
                AuthStep.ForgotPassword -> showMessage(AuthMessage.ResetRequested)

                AuthStep.ResetPassword -> _uiState.update { state ->
                    state.copy(
                        step = AuthStep.LogIn,
                        password = "",
                        confirmPassword = "",
                        resetToken = "",
                        fieldErrors = emptyMap(),
                        message = AuthMessage.PasswordReset,
                    )
                }

                else -> Unit
            }

            is AuthResult.Failure -> handleFailure(result.reason)
        }
    }

    private fun handleFailure(reason: AuthFailure) {
        when (reason) {
            AuthFailure.InvalidCredentials -> showMessage(AuthMessage.InvalidCredentials)
            AuthFailure.EmailInUse -> showFieldErrors(mapOf(AuthField.Email to AuthMessage.EmailInUse))
            AuthFailure.InvalidToken -> showFieldErrors(mapOf(AuthField.ResetToken to AuthMessage.InvalidToken))
            AuthFailure.Validation -> showMessage(AuthMessage.Validation)
            AuthFailure.NetworkUnavailable -> showMessage(AuthMessage.NetworkUnavailable)
            AuthFailure.AccountCreated -> {
                _uiState.update { state ->
                    state.copy(
                        step = AuthStep.LogIn,
                        password = "",
                        confirmPassword = "",
                        fieldErrors = emptyMap(),
                        message = AuthMessage.AccountCreated,
                    )
                }
            }

            AuthFailure.Unknown -> showMessage(AuthMessage.Unknown)
        }
    }

    private fun showFieldErrors(errors: Map<AuthField, AuthMessage>) {
        _uiState.update { state -> state.copy(fieldErrors = errors, message = null) }
    }

    private fun showMessage(message: AuthMessage) {
        _uiState.update { state -> state.copy(message = message, fieldErrors = emptyMap()) }
    }

    private companion object {
        val EMAIL_PATTERN = Regex("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")
        const val MIN_PASSWORD_LENGTH = 10
        const val MAX_DISPLAY_NAME_LENGTH = 100
    }
}
