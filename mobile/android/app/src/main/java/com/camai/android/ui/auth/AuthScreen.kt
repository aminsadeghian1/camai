package com.camai.android.ui.auth

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.camai.android.R
import com.camai.core.designsystem.component.CamaiBanner
import com.camai.core.designsystem.component.CamaiBannerSeverity
import com.camai.core.designsystem.component.CamaiButton
import com.camai.core.designsystem.component.CamaiButtonStyle
import com.camai.core.designsystem.component.CamaiTextField
import com.camai.core.designsystem.theme.CamaiRadii
import com.camai.core.designsystem.theme.CamaiSpacing
import com.camai.core.designsystem.theme.CamaiTheme
import com.camai.core.designsystem.theme.LocalCamaiMotion

@Composable
fun AuthScreen(
    uiState: AuthUiState,
    onDisplayNameChange: (String) -> Unit,
    onEmailChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onConfirmPasswordChange: (String) -> Unit,
    onResetTokenChange: (String) -> Unit,
    onSubmit: () -> Unit,
    onStepChange: (AuthStep) -> Unit,
    onDismissMessage: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    val motion = LocalCamaiMotion.current
    val duration = if (motion.isReducedMotion) {
        0
    } else {
        motion.durations.standard.inWholeMilliseconds.toInt()
    }
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(colors.background, colors.surfaceContainerLow),
                ),
            ),
    ) {
        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .widthIn(max = 480.dp)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = CamaiSpacing.Lg, vertical = CamaiSpacing.Xl),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            AuthBrand()
            Spacer(Modifier.height(CamaiSpacing.Xl))
            Crossfade(
                targetState = uiState.step,
                animationSpec = tween(
                    durationMillis = duration,
                    easing = motion.easings.standard,
                ),
                label = "authStep",
            ) { step ->
                when (step) {
                    AuthStep.Welcome -> WelcomeStep(
                        onStartSignUp = { onStepChange(AuthStep.SignUp) },
                        onStartLogIn = { onStepChange(AuthStep.LogIn) },
                    )

                    AuthStep.SignUp -> SignUpStep(
                        uiState = uiState,
                        onDisplayNameChange = onDisplayNameChange,
                        onEmailChange = onEmailChange,
                        onPasswordChange = onPasswordChange,
                        onConfirmPasswordChange = onConfirmPasswordChange,
                        onSubmit = onSubmit,
                        onStartLogIn = { onStepChange(AuthStep.LogIn) },
                        onDismissMessage = onDismissMessage,
                    )

                    AuthStep.LogIn -> LogInStep(
                        uiState = uiState,
                        onEmailChange = onEmailChange,
                        onPasswordChange = onPasswordChange,
                        onSubmit = onSubmit,
                        onStartSignUp = { onStepChange(AuthStep.SignUp) },
                        onForgotPassword = { onStepChange(AuthStep.ForgotPassword) },
                        onDismissMessage = onDismissMessage,
                    )

                    AuthStep.ForgotPassword -> ForgotPasswordStep(
                        uiState = uiState,
                        onEmailChange = onEmailChange,
                        onSubmit = onSubmit,
                        onEnterResetCode = { onStepChange(AuthStep.ResetPassword) },
                        onBackToSignIn = { onStepChange(AuthStep.LogIn) },
                        onDismissMessage = onDismissMessage,
                    )

                    AuthStep.ResetPassword -> ResetPasswordStep(
                        uiState = uiState,
                        onResetTokenChange = onResetTokenChange,
                        onPasswordChange = onPasswordChange,
                        onConfirmPasswordChange = onConfirmPasswordChange,
                        onSubmit = onSubmit,
                        onBackToSignIn = { onStepChange(AuthStep.LogIn) },
                        onDismissMessage = onDismissMessage,
                    )
                }
            }
            Spacer(Modifier.height(CamaiSpacing.Lg))
            Text(
                text = stringResource(R.string.auth_legal),
                style = MaterialTheme.typography.labelSmall,
                color = colors.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
private fun AuthBrand() {
    val colors = MaterialTheme.colorScheme
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .size(56.dp)
                .clip(CircleShape)
                .background(colors.primaryContainer),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = "C",
                style = MaterialTheme.typography.displaySmall,
                color = colors.onPrimaryContainer,
                fontWeight = FontWeight.SemiBold,
            )
        }
        Spacer(Modifier.height(CamaiSpacing.Md))
        Text(
            text = stringResource(R.string.app_name),
            style = MaterialTheme.typography.displaySmall,
            color = colors.onBackground,
            letterSpacing = 6.sp,
        )
        Spacer(Modifier.height(CamaiSpacing.Sm))
        Text(
            text = stringResource(R.string.auth_tagline),
            style = MaterialTheme.typography.headlineSmall,
            color = colors.onBackground,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(CamaiSpacing.Sm))
        Text(
            text = stringResource(R.string.auth_supporting),
            style = MaterialTheme.typography.bodyMedium,
            color = colors.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun AuthPanel(content: @Composable ColumnScope.() -> Unit) {
    val colors = MaterialTheme.colorScheme
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(CamaiRadii.Xxxxl),
        color = colors.surfaceContainerHigh,
        border = BorderStroke(1.dp, colors.outlineVariant),
    ) {
        Column(
            modifier = Modifier.padding(CamaiSpacing.Lg),
            content = content,
        )
    }
}

@Composable
private fun WelcomeStep(
    onStartSignUp: () -> Unit,
    onStartLogIn: () -> Unit,
) {
    AuthPanel {
        CamaiButton(
            text = stringResource(R.string.auth_create_account),
            onClick = onStartSignUp,
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(CamaiSpacing.Space12))
        CamaiButton(
            text = stringResource(R.string.auth_sign_in),
            onClick = onStartLogIn,
            modifier = Modifier.fillMaxWidth(),
            style = CamaiButtonStyle.Secondary,
        )
    }
}

@Composable
private fun SignUpStep(
    uiState: AuthUiState,
    onDisplayNameChange: (String) -> Unit,
    onEmailChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onConfirmPasswordChange: (String) -> Unit,
    onSubmit: () -> Unit,
    onStartLogIn: () -> Unit,
    onDismissMessage: () -> Unit,
) {
    val focusManager = LocalFocusManager.current
    AuthPanel {
        AuthMessageBanner(uiState = uiState, onDismiss = onDismissMessage)
        CamaiTextField(
            value = uiState.displayName,
            onValueChange = onDisplayNameChange,
            label = stringResource(R.string.auth_display_name),
            modifier = Modifier.fillMaxWidth(),
            errorText = uiState.fieldError(AuthField.DisplayName),
            enabled = !uiState.submitting,
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.Words,
                autoCorrectEnabled = false,
                imeAction = ImeAction.Next,
            ),
            keyboardActions = KeyboardActions(
                onNext = { focusManager.moveFocus(FocusDirection.Down) },
            ),
        )
        Spacer(Modifier.height(CamaiSpacing.Md))
        AuthEmailField(
            uiState = uiState,
            onEmailChange = onEmailChange,
            imeAction = ImeAction.Next,
            onNext = { focusManager.moveFocus(FocusDirection.Down) },
        )
        Spacer(Modifier.height(CamaiSpacing.Md))
        AuthPasswordField(
            value = uiState.password,
            onValueChange = onPasswordChange,
            label = stringResource(R.string.auth_password),
            errorText = uiState.fieldError(AuthField.Password),
            helperText = stringResource(R.string.auth_password_helper),
            enabled = !uiState.submitting,
            imeAction = ImeAction.Next,
            onNext = { focusManager.moveFocus(FocusDirection.Down) },
        )
        Spacer(Modifier.height(CamaiSpacing.Md))
        AuthPasswordField(
            value = uiState.confirmPassword,
            onValueChange = onConfirmPasswordChange,
            label = stringResource(R.string.auth_confirm_password),
            errorText = uiState.fieldError(AuthField.ConfirmPassword),
            enabled = !uiState.submitting,
            imeAction = ImeAction.Done,
            onDone = onSubmit,
        )
        Spacer(Modifier.height(CamaiSpacing.Lg))
        CamaiButton(
            text = stringResource(R.string.auth_create_account),
            onClick = onSubmit,
            modifier = Modifier.fillMaxWidth(),
            loading = uiState.submitting,
        )
        Spacer(Modifier.height(CamaiSpacing.Sm))
        TextButton(onClick = onStartLogIn, modifier = Modifier.fillMaxWidth()) {
            Text(stringResource(R.string.auth_have_account))
        }
    }
}

@Composable
private fun LogInStep(
    uiState: AuthUiState,
    onEmailChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onSubmit: () -> Unit,
    onStartSignUp: () -> Unit,
    onForgotPassword: () -> Unit,
    onDismissMessage: () -> Unit,
) {
    val focusManager = LocalFocusManager.current
    AuthPanel {
        AuthMessageBanner(uiState = uiState, onDismiss = onDismissMessage)
        AuthEmailField(
            uiState = uiState,
            onEmailChange = onEmailChange,
            imeAction = ImeAction.Next,
            onNext = { focusManager.moveFocus(FocusDirection.Down) },
        )
        Spacer(Modifier.height(CamaiSpacing.Md))
        AuthPasswordField(
            value = uiState.password,
            onValueChange = onPasswordChange,
            label = stringResource(R.string.auth_password),
            errorText = uiState.fieldError(AuthField.Password),
            enabled = !uiState.submitting,
            imeAction = ImeAction.Done,
            onDone = onSubmit,
        )
        Spacer(Modifier.height(CamaiSpacing.Lg))
        CamaiButton(
            text = stringResource(R.string.auth_sign_in),
            onClick = onSubmit,
            modifier = Modifier.fillMaxWidth(),
            loading = uiState.submitting,
        )
        Spacer(Modifier.height(CamaiSpacing.Sm))
        TextButton(onClick = onForgotPassword, modifier = Modifier.fillMaxWidth()) {
            Text(stringResource(R.string.auth_forgot_password))
        }
        TextButton(onClick = onStartSignUp, modifier = Modifier.fillMaxWidth()) {
            Text(stringResource(R.string.auth_new_here))
        }
    }
}

@Composable
private fun ForgotPasswordStep(
    uiState: AuthUiState,
    onEmailChange: (String) -> Unit,
    onSubmit: () -> Unit,
    onEnterResetCode: () -> Unit,
    onBackToSignIn: () -> Unit,
    onDismissMessage: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    AuthPanel {
        AuthMessageBanner(uiState = uiState, onDismiss = onDismissMessage)
        Text(
            text = stringResource(R.string.auth_forgot_title),
            style = MaterialTheme.typography.titleLarge,
            color = colors.onSurface,
        )
        Spacer(Modifier.height(CamaiSpacing.Sm))
        Text(
            text = stringResource(R.string.auth_forgot_body),
            style = MaterialTheme.typography.bodyMedium,
            color = colors.onSurfaceVariant,
        )
        Spacer(Modifier.height(CamaiSpacing.Md))
        AuthEmailField(
            uiState = uiState,
            onEmailChange = onEmailChange,
            imeAction = ImeAction.Done,
            onDone = onSubmit,
        )
        Spacer(Modifier.height(CamaiSpacing.Sm))
        Text(
            text = stringResource(R.string.auth_forgot_delivery_note),
            style = MaterialTheme.typography.labelSmall,
            color = colors.onSurfaceVariant,
        )
        Spacer(Modifier.height(CamaiSpacing.Lg))
        CamaiButton(
            text = stringResource(R.string.auth_send_reset),
            onClick = onSubmit,
            modifier = Modifier.fillMaxWidth(),
            loading = uiState.submitting,
        )
        Spacer(Modifier.height(CamaiSpacing.Sm))
        TextButton(onClick = onEnterResetCode, modifier = Modifier.fillMaxWidth()) {
            Text(stringResource(R.string.auth_have_code))
        }
        TextButton(onClick = onBackToSignIn, modifier = Modifier.fillMaxWidth()) {
            Text(stringResource(R.string.auth_back_to_sign_in))
        }
    }
}

@Composable
private fun ResetPasswordStep(
    uiState: AuthUiState,
    onResetTokenChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onConfirmPasswordChange: (String) -> Unit,
    onSubmit: () -> Unit,
    onBackToSignIn: () -> Unit,
    onDismissMessage: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val focusManager = LocalFocusManager.current
    AuthPanel {
        AuthMessageBanner(uiState = uiState, onDismiss = onDismissMessage)
        Text(
            text = stringResource(R.string.auth_reset_title),
            style = MaterialTheme.typography.titleLarge,
            color = colors.onSurface,
        )
        Spacer(Modifier.height(CamaiSpacing.Sm))
        Text(
            text = stringResource(R.string.auth_reset_body),
            style = MaterialTheme.typography.bodyMedium,
            color = colors.onSurfaceVariant,
        )
        Spacer(Modifier.height(CamaiSpacing.Md))
        CamaiTextField(
            value = uiState.resetToken,
            onValueChange = onResetTokenChange,
            label = stringResource(R.string.auth_reset_token),
            modifier = Modifier.fillMaxWidth(),
            errorText = uiState.fieldError(AuthField.ResetToken),
            enabled = !uiState.submitting,
            keyboardOptions = KeyboardOptions(
                autoCorrectEnabled = false,
                imeAction = ImeAction.Next,
            ),
            keyboardActions = KeyboardActions(
                onNext = { focusManager.moveFocus(FocusDirection.Down) },
            ),
        )
        Spacer(Modifier.height(CamaiSpacing.Md))
        AuthPasswordField(
            value = uiState.password,
            onValueChange = onPasswordChange,
            label = stringResource(R.string.auth_new_password),
            errorText = uiState.fieldError(AuthField.Password),
            helperText = stringResource(R.string.auth_password_helper),
            enabled = !uiState.submitting,
            imeAction = ImeAction.Next,
            onNext = { focusManager.moveFocus(FocusDirection.Down) },
        )
        Spacer(Modifier.height(CamaiSpacing.Md))
        AuthPasswordField(
            value = uiState.confirmPassword,
            onValueChange = onConfirmPasswordChange,
            label = stringResource(R.string.auth_confirm_password),
            errorText = uiState.fieldError(AuthField.ConfirmPassword),
            enabled = !uiState.submitting,
            imeAction = ImeAction.Done,
            onDone = onSubmit,
        )
        Spacer(Modifier.height(CamaiSpacing.Lg))
        CamaiButton(
            text = stringResource(R.string.auth_set_password),
            onClick = onSubmit,
            modifier = Modifier.fillMaxWidth(),
            loading = uiState.submitting,
        )
        Spacer(Modifier.height(CamaiSpacing.Sm))
        TextButton(onClick = onBackToSignIn, modifier = Modifier.fillMaxWidth()) {
            Text(stringResource(R.string.auth_back_to_sign_in))
        }
    }
}

@Composable
private fun AuthEmailField(
    uiState: AuthUiState,
    onEmailChange: (String) -> Unit,
    imeAction: ImeAction,
    onNext: (() -> Unit)? = null,
    onDone: (() -> Unit)? = null,
) {
    CamaiTextField(
        value = uiState.email,
        onValueChange = onEmailChange,
        label = stringResource(R.string.auth_email),
        modifier = Modifier.fillMaxWidth(),
        errorText = uiState.fieldError(AuthField.Email),
        enabled = !uiState.submitting,
        keyboardOptions = KeyboardOptions(
            keyboardType = KeyboardType.Email,
            autoCorrectEnabled = false,
            imeAction = imeAction,
        ),
        keyboardActions = KeyboardActions(
            onNext = { onNext?.invoke() },
            onDone = { onDone?.invoke() },
        ),
    )
}

@Composable
private fun AuthPasswordField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    errorText: String? = null,
    helperText: String? = null,
    enabled: Boolean = true,
    imeAction: ImeAction = ImeAction.Next,
    onNext: (() -> Unit)? = null,
    onDone: (() -> Unit)? = null,
) {
    var visible by rememberSaveable { mutableStateOf(false) }
    CamaiTextField(
        value = value,
        onValueChange = onValueChange,
        label = label,
        modifier = modifier.fillMaxWidth(),
        helperText = helperText,
        errorText = errorText,
        enabled = enabled,
        visualTransformation = if (visible) {
            VisualTransformation.None
        } else {
            PasswordVisualTransformation()
        },
        keyboardOptions = KeyboardOptions(
            keyboardType = KeyboardType.Password,
            autoCorrectEnabled = false,
            imeAction = imeAction,
        ),
        keyboardActions = KeyboardActions(
            onNext = { onNext?.invoke() },
            onDone = { onDone?.invoke() },
        ),
        trailingContent = {
            TextButton(
                onClick = { visible = !visible },
                modifier = Modifier.heightIn(min = 48.dp),
                contentPadding = PaddingValues(horizontal = CamaiSpacing.Sm),
            ) {
                Text(
                    text = stringResource(
                        if (visible) R.string.auth_hide_password else R.string.auth_show_password,
                    ),
                    style = MaterialTheme.typography.labelSmall,
                )
            }
        },
    )
}

@Composable
private fun AuthMessageBanner(
    uiState: AuthUiState,
    onDismiss: () -> Unit,
) {
    val message = uiState.message ?: return
    CamaiBanner(
        message = stringResource(message.messageRes),
        severity = message.severity(),
        onDismiss = onDismiss,
        dismissContentDescription = stringResource(R.string.action_dismiss),
    )
    Spacer(Modifier.height(CamaiSpacing.Md))
}

@Composable
private fun AuthUiState.fieldError(field: AuthField): String? =
    fieldErrors[field]?.let { message -> stringResource(message.messageRes) }

private fun AuthMessage.severity(): CamaiBannerSeverity = when (this) {
    AuthMessage.AccountCreated,
    AuthMessage.ResetRequested,
    AuthMessage.PasswordReset,
    -> CamaiBannerSeverity.Success

    AuthMessage.NetworkUnavailable -> CamaiBannerSeverity.Offline

    AuthMessage.DisplayNameRequired,
    AuthMessage.DisplayNameTooLong,
    AuthMessage.EmailInvalid,
    AuthMessage.EmailInUse,
    AuthMessage.PasswordTooShort,
    AuthMessage.PasswordMismatch,
    AuthMessage.ResetTokenRequired,
    AuthMessage.InvalidCredentials,
    AuthMessage.InvalidToken,
    AuthMessage.Validation,
    AuthMessage.Unknown,
    -> CamaiBannerSeverity.Error
}

@Preview(name = "Auth welcome", showBackground = true)
@Composable
private fun AuthWelcomePreview() {
    CamaiTheme {
        AuthScreen(
            uiState = AuthUiState(),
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

@Preview(name = "Auth log in dark", showBackground = true, uiMode = 0x20)
@Composable
private fun AuthLogInDarkPreview() {
    CamaiTheme {
        AuthScreen(
            uiState = AuthUiState(
                step = AuthStep.LogIn,
                email = "learner@example.com",
                message = AuthMessage.InvalidCredentials,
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

@Preview(name = "Auth sign up large text", showBackground = true, fontScale = 2f)
@Composable
private fun AuthSignUpLargeTextPreview() {
    CamaiTheme {
        AuthScreen(
            uiState = AuthUiState(step = AuthStep.SignUp),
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
