package com.camai.android.ui.placeholder

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.camai.android.R
import com.camai.core.designsystem.theme.CamaiSpacing
import com.camai.core.designsystem.theme.CamaiTheme

@Composable
fun PlaceholderScreen(
    description: String,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(),
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(contentPadding)
            .padding(
                horizontal = CamaiSpacing.Lg,
                vertical = CamaiSpacing.Md,
            ),
        verticalArrangement = Arrangement.spacedBy(CamaiSpacing.Md),
    ) {
        Text(
            text = description,
            style = MaterialTheme.typography.bodyLarge,
        )
        Text(
            text = stringResource(R.string.placeholder_message),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun PlaceholderScreenPreview() {
    CamaiTheme {
        PlaceholderScreen(description = "Placeholder")
    }
}
