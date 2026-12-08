package com.camai.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.camai.core.designsystem.theme.CamaiPillShape
import com.camai.core.designsystem.theme.CamaiSpacing
import com.camai.core.designsystem.theme.LocalCamaiExtendedColors

/**
 * Universal state views from `DESIGN.md` §9.14: a 48dp icon, `titleLarge`
 * title, one line of `bodyMedium` copy, and at most one primary action.
 * Loading keeps a 24dp indicator; pending never implies success.
 */
object CamaiStateDefaults {
    val IconSize = 48.dp
    val MaxContentWidth = 360.dp
    val IconTextGap = CamaiSpacing.Md
    val TextActionGap = CamaiSpacing.Lg
    val LoadingIndicatorSize = 24.dp
    val PendingBadgeHeight = 28.dp
    val PendingBadgePadding = CamaiSpacing.Space12
}

@Composable
fun CamaiEmptyState(
    icon: ImageVector,
    title: String,
    message: String,
    modifier: Modifier = Modifier,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
) {
    CamaiStateLayout(
        modifier = modifier,
        icon = icon,
        iconTint = MaterialTheme.colorScheme.onSurfaceVariant,
        title = title,
        message = message,
        actionLabel = actionLabel,
        onAction = onAction,
    )
}

@Composable
fun CamaiErrorState(
    title: String,
    message: String,
    retryLabel: String,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
    secondaryLabel: String? = null,
    onSecondary: (() -> Unit)? = null,
) {
    CamaiStateLayout(
        modifier = modifier,
        icon = Icons.Filled.Warning,
        iconTint = MaterialTheme.colorScheme.error,
        title = title,
        message = message,
        actionLabel = retryLabel,
        onAction = onRetry,
        secondaryLabel = secondaryLabel,
        onSecondary = onSecondary,
    )
}

@Composable
fun CamaiOfflineState(
    title: String,
    message: String,
    retryLabel: String,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
    lastUpdatedLabel: String? = null,
) {
    CamaiStateLayout(
        modifier = modifier,
        icon = Icons.Filled.Warning,
        iconTint = LocalCamaiExtendedColors.current.warning,
        title = title,
        message = message,
        supportingLabel = lastUpdatedLabel,
        actionLabel = retryLabel,
        onAction = onRetry,
    )
}

@Composable
fun CamaiPermissionState(
    title: String,
    message: String,
    actionLabel: String,
    onAction: () -> Unit,
    modifier: Modifier = Modifier,
    secondaryLabel: String? = null,
    onSecondary: (() -> Unit)? = null,
) {
    CamaiStateLayout(
        modifier = modifier,
        icon = Icons.Outlined.Lock,
        iconTint = MaterialTheme.colorScheme.onSurfaceVariant,
        title = title,
        message = message,
        actionLabel = actionLabel,
        onAction = onAction,
        secondaryLabel = secondaryLabel,
        onSecondary = onSecondary,
    )
}

@Composable
fun CamaiLoadingState(
    modifier: Modifier = Modifier,
    message: String? = null,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(CamaiSpacing.Lg),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        CamaiCircularProgress(
            progress = null,
            size = CamaiStateDefaults.LoadingIndicatorSize,
        )
        if (message != null) {
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = CamaiSpacing.Space12),
            )
        }
    }
}

@Composable
fun CamaiPendingState(
    label: String,
    modifier: Modifier = Modifier,
    message: String? = null,
    isWarning: Boolean = true,
) {
    val extended = LocalCamaiExtendedColors.current
    val container = if (isWarning) extended.warningContainer else extended.infoContainer
    val content = if (isWarning) extended.onWarningContainer else extended.onInfoContainer
    val icon = if (isWarning) Icons.Filled.Warning else Icons.Filled.Info

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(CamaiSpacing.Lg),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Row(
            modifier = Modifier
                .background(container, CamaiPillShape)
                .padding(
                    horizontal = CamaiStateDefaults.PendingBadgePadding,
                    vertical = CamaiSpacing.Sm,
                ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(CamaiSpacing.Sm),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = content,
                modifier = Modifier.size(CamaiSpacing.Md),
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = content,
            )
        }
        if (message != null) {
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = CamaiSpacing.Space12),
            )
        }
    }
}

@Composable
private fun CamaiStateLayout(
    icon: ImageVector,
    iconTint: Color,
    title: String,
    message: String,
    modifier: Modifier = Modifier,
    supportingLabel: String? = null,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    secondaryLabel: String? = null,
    onSecondary: (() -> Unit)? = null,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(CamaiSpacing.Lg),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Column(
            modifier = Modifier.widthIn(max = CamaiStateDefaults.MaxContentWidth),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(CamaiStateDefaults.IconSize),
            )
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = CamaiStateDefaults.IconTextGap),
            )
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = CamaiSpacing.Sm),
            )
            if (supportingLabel != null) {
                Text(
                    text = supportingLabel,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(top = CamaiSpacing.Xs),
                )
            }
            if (actionLabel != null && onAction != null) {
                CamaiButton(
                    text = actionLabel,
                    onClick = onAction,
                    style = CamaiButtonStyle.Secondary,
                    modifier = Modifier.padding(top = CamaiStateDefaults.TextActionGap),
                )
            }
            if (secondaryLabel != null && onSecondary != null) {
                CamaiButton(
                    text = secondaryLabel,
                    onClick = onSecondary,
                    style = CamaiButtonStyle.Text,
                    modifier = Modifier.padding(top = CamaiSpacing.Sm),
                )
            }
        }
    }
}
