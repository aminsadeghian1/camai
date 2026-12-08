package com.camai.android.ui.home

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.camai.android.R
import com.camai.android.navigation.CamaiDestination
import java.time.LocalTime

@Composable
fun HomeRoute(
    displayName: String?,
    onDestinationSelected: (CamaiDestination) -> Unit,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(),
    viewModel: HomeViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val hour = remember { LocalTime.now().hour }
    val greeting = greetingText(hour = hour, displayName = displayName)

    HomeScreen(
        uiState = uiState,
        greeting = greeting,
        onRefresh = viewModel::refresh,
        onRetry = viewModel::retry,
        onDestinationSelected = onDestinationSelected,
        modifier = modifier,
        contentPadding = contentPadding,
    )
}

@Composable
private fun greetingText(hour: Int, displayName: String?): String {
    if (displayName.isNullOrBlank()) {
        return stringResource(R.string.home_greeting_fallback)
    }
    return when (greetingPeriod(hour)) {
        GreetingPeriod.Morning -> stringResource(R.string.home_greeting_morning, displayName)
        GreetingPeriod.Afternoon -> stringResource(R.string.home_greeting_afternoon, displayName)
        GreetingPeriod.Evening -> stringResource(R.string.home_greeting_evening, displayName)
    }
}
