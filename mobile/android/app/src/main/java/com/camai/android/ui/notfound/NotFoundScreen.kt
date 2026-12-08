package com.camai.android.ui.notfound

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.camai.android.R
import com.camai.core.designsystem.component.CamaiEmptyState
import com.camai.core.designsystem.theme.CamaiTheme

@Composable
fun NotFoundScreen(
    onGoHome: () -> Unit,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(),
) {
    CamaiEmptyState(
        icon = Icons.Filled.Search,
        title = stringResource(R.string.nav_not_found),
        message = stringResource(R.string.nav_not_found_description),
        actionLabel = stringResource(R.string.action_go_home),
        onAction = onGoHome,
        modifier = modifier.padding(contentPadding),
    )
}

@Preview(showBackground = true)
@Composable
private fun NotFoundScreenPreview() {
    CamaiTheme {
        NotFoundScreen(onGoHome = {})
    }
}
