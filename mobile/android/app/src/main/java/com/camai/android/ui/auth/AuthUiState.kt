package com.camai.android.ui.auth

import androidx.annotation.StringRes
import com.camai.android.R
import com.camai.domain.model.SessionUser

enum class AuthStep {
    Welcome,
    SignUp,
    LogIn,
    ForgotPassword,
    ResetPassword,
}

enum class AuthField {
    DisplayName,
    Email,
    Password,
    ConfirmPassword,
    ResetToken,
}

enum class AuthMessage(@param:StringRes val messageRes: Int) {
    DisplayNameRequired(R.string.auth_error_display_name_required),
    DisplayNameTooLong(R.string.auth_error_display_name_long),
    EmailInvalid(R.string.auth_error_email_invalid),
    EmailInUse(R.string.auth_error_email_in_use),
    PasswordTooShort(R.string.auth_error_password_too_short),
    PasswordMismatch(R.string.auth_error_password_mismatch),
    ResetTokenRequired(R.string.auth_error_reset_token_required),
    InvalidCredentials(R.string.auth_error_invalid_credentials),
    InvalidToken(R.string.auth_error_invalid_token),
    Validation(R.string.auth_error_validation),
    NetworkUnavailable(R.string.auth_error_network),
    AccountCreated(R.string.auth_message_account_created),
    ResetRequested(R.string.auth_message_reset_requested),
    PasswordReset(R.string.auth_message_password_reset),
    Unknown(R.string.auth_error_unknown),
}

data class AuthUiState(
    val step: AuthStep = AuthStep.Welcome,
    val displayName: String = "",
    val email: String = "",
    val password: String = "",
    val confirmPassword: String = "",
    val resetToken: String = "",
    val fieldErrors: Map<AuthField, AuthMessage> = emptyMap(),
    val message: AuthMessage? = null,
    val submitting: Boolean = false,
    val session: SessionUser? = null,
)
