package com.camai.android.ui.auth

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
fun AuthRoute(
    onAuthenticated: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: AuthViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    LaunchedEffect(uiState.session) {
        if (uiState.session != null) onAuthenticated()
    }
    AuthScreen(
        uiState = uiState,
        onDisplayNameChange = viewModel::updateDisplayName,
        onEmailChange = viewModel::updateEmail,
        onPasswordChange = viewModel::updatePassword,
        onConfirmPasswordChange = viewModel::updateConfirmPassword,
        onResetTokenChange = viewModel::updateResetToken,
        onSubmit = viewModel::submit,
        onStepChange = viewModel::changeStep,
        onDismissMessage = viewModel::dismissMessage,
        modifier = modifier,
    )
}
