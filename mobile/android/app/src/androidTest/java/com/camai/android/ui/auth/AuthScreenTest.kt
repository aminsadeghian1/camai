package com.camai.android.ui.auth

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.platform.app.InstrumentationRegistry
import com.camai.android.R
import com.camai.core.designsystem.theme.CamaiTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class AuthScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val context = InstrumentationRegistry.getInstrumentation().targetContext

    private fun string(id: Int): String = context.getString(id)

    @Test
    fun welcomeOffersBothEntryPoints() {
        var step: AuthStep? = null
        composeRule.setContent {
            CamaiTheme {
                AuthScreen(
                    uiState = AuthUiState(),
                    onDisplayNameChange = {},
                    onEmailChange = {},
                    onPasswordChange = {},
                    onConfirmPasswordChange = {},
                    onResetTokenChange = {},
                    onSubmit = {},
                    onStepChange = { step = it },
                    onDismissMessage = {},
                )
            }
        }

        composeRule.onNodeWithText(string(R.string.auth_create_account)).assertIsDisplayed()
        composeRule.onNodeWithText(string(R.string.auth_sign_in)).assertIsDisplayed()
        composeRule.onNodeWithText(string(R.string.auth_create_account)).performClick()
        composeRule.runOnIdle { assertEquals(AuthStep.SignUp, step) }
    }

    @Test
    fun signUpShowsFieldErrorsAndBanner() {
        composeRule.setContent {
            CamaiTheme {
                AuthScreen(
                    uiState = AuthUiState(
                        step = AuthStep.SignUp,
                        fieldErrors = mapOf(
                            AuthField.DisplayName to AuthMessage.DisplayNameRequired,
                            AuthField.Password to AuthMessage.PasswordTooShort,
                        ),
                        message = AuthMessage.Validation,
                    ),
                    onDisplayNameChange = {},
                    onEmailChange = {},
                    onPasswordChange = {},
                    onConfirmPasswordChange = {},
                    onResetTokenChange = {},
                    onSubmit = {},
                    onStepChange = {},
                    onDismissMessage = {},
                )
            }
        }

        composeRule.onNodeWithText(string(R.string.auth_error_display_name_required))
            .assertIsDisplayed()
        composeRule.onNodeWithText(string(R.string.auth_error_password_too_short))
            .assertIsDisplayed()
        composeRule.onNodeWithText(string(R.string.auth_error_validation))
            .assertIsDisplayed()
    }

    @Test
    fun logInShowsForgotPasswordAndInvalidCredentials() {
        var step: AuthStep? = null
        composeRule.setContent {
            CamaiTheme {
                AuthScreen(
                    uiState = AuthUiState(
                        step = AuthStep.LogIn,
                        message = AuthMessage.InvalidCredentials,
                    ),
                    onDisplayNameChange = {},
                    onEmailChange = {},
                    onPasswordChange = {},
                    onConfirmPasswordChange = {},
                    onResetTokenChange = {},
                    onSubmit = {},
                    onStepChange = { step = it },
                    onDismissMessage = {},
                )
            }
        }

        composeRule.onNodeWithText(string(R.string.auth_error_invalid_credentials))
            .assertIsDisplayed()
        composeRule.onNodeWithText(string(R.string.auth_forgot_password))
            .performScrollTo()
            .performClick()
        composeRule.runOnIdle { assertEquals(AuthStep.ForgotPassword, step) }
    }

    @Test
    fun forgotPasswordExplainsDeliveryGap() {
        composeRule.setContent {
            CamaiTheme {
                AuthScreen(
                    uiState = AuthUiState(step = AuthStep.ForgotPassword),
                    onDisplayNameChange = {},
                    onEmailChange = {},
                    onPasswordChange = {},
                    onConfirmPasswordChange = {},
                    onResetTokenChange = {},
                    onSubmit = {},
                    onStepChange = {},
                    onDismissMessage = {},
                )
            }
        }

        composeRule.onNodeWithText(string(R.string.auth_forgot_delivery_note))
            .performScrollTo()
            .assertIsDisplayed()
        composeRule.onNodeWithText(string(R.string.auth_send_reset))
            .performScrollTo()
            .assertIsDisplayed()
    }
}
