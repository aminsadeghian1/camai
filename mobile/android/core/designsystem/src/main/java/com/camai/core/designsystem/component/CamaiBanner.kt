package com.camai.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarData
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.camai.core.designsystem.theme.CamaiRadii
import com.camai.core.designsystem.theme.CamaiSpacing
import com.camai.core.designsystem.theme.LocalCamaiExtendedColors
import com.camai.core.designsystem.theme.LocalCamaiIconSize

enum class CamaiBannerSeverity {
    Info,
    Success,
    Warning,
    Error,
    Offline,
}

object CamaiBannerDefaults {
    val Radius = CamaiRadii.Md
    val Padding = CamaiSpacing.Md
    val SnackbarRadius = CamaiRadii.Md
    val SnackbarPadding = CamaiSpacing.Md
    const val SnackbarMaxLines = 2
}

@Composable
fun CamaiBanner(
    message: String,
    severity: CamaiBannerSeverity,
    modifier: Modifier = Modifier,
    title: String? = null,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    onDismiss: (() -> Unit)? = null,
    dismissContentDescription: String? = null,
) {
    val extended = LocalCamaiExtendedColors.current
    val colors = MaterialTheme.colorScheme
    val (container, content, accent, icon) = when (severity) {
        CamaiBannerSeverity.Info -> BannerColors(
            extended.infoContainer,
            extended.onInfoContainer,
            extended.info,
            Icons.Filled.Info,
        )
        CamaiBannerSeverity.Success -> BannerColors(
            extended.successContainer,
            extended.onSuccessContainer,
            extended.success,
            Icons.Filled.CheckCircle,
        )
        CamaiBannerSeverity.Warning,
        CamaiBannerSeverity.Offline,
        -> BannerColors(
            extended.warningContainer,
            extended.onWarningContainer,
            extended.warning,
            Icons.Filled.Warning,
        )
        CamaiBannerSeverity.Error -> BannerColors(
            colors.errorContainer,
            colors.onErrorContainer,
            colors.error,
            Icons.Filled.Warning,
        )
    }
    val shape = RoundedCornerShape(CamaiBannerDefaults.Radius)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(container)
            .border(1.dp, accent.copy(alpha = 0.35f), shape)
            .padding(CamaiBannerDefaults.Padding),
        horizontalArrangement = Arrangement.spacedBy(CamaiSpacing.Space12),
        verticalAlignment = Alignment.Top,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = accent,
            modifier = Modifier.size(LocalCamaiIconSize.current.compact),
        )
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(CamaiSpacing.Xs),
        ) {
            if (title != null) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = content,
                )
            }
            Text(
                text = message,
                style = MaterialTheme.typography.bodySmall,
                color = content,
            )
            if (actionLabel != null && onAction != null) {
                TextButton(onClick = onAction, contentPadding = androidx.compose.foundation.layout.PaddingValues(0.dp)) {
                    Text(
                        text = actionLabel,
                        style = MaterialTheme.typography.labelMedium,
                        color = accent,
                    )
                }
            }
        }
        if (onDismiss != null) {
            IconButton(
                onClick = onDismiss,
                modifier = Modifier.size(LocalCamaiIconSize.current.touchTarget),
            ) {
                Icon(
                    imageVector = Icons.Filled.Close,
                    contentDescription = dismissContentDescription,
                    tint = content,
                    modifier = Modifier.size(LocalCamaiIconSize.current.compact),
                )
            }
        }
    }
}

private data class BannerColors(
    val container: Color,
    val content: Color,
    val accent: Color,
    val icon: ImageVector,
)

@Composable
fun CamaiSnackbar(
    message: String,
    modifier: Modifier = Modifier,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
) {
    val colors = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(CamaiBannerDefaults.SnackbarRadius)

    Snackbar(
        modifier = modifier.padding(CamaiSpacing.Md),
        shape = shape,
        containerColor = colors.inverseSurface,
        contentColor = colors.inverseOnSurface,
        actionContentColor = colors.inverseOnSurface,
        action = if (actionLabel != null && onAction != null) {
            {
                TextButton(onClick = onAction) {
                    Text(
                        text = actionLabel,
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.inverseOnSurface,
                    )
                }
            }
        } else {
            null
        },
    ) {
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = colors.inverseOnSurface,
            maxLines = CamaiBannerDefaults.SnackbarMaxLines,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
fun CamaiSnackbarHost(
    hostState: SnackbarHostState,
    modifier: Modifier = Modifier,
) {
    SnackbarHost(hostState = hostState, modifier = modifier) { data: SnackbarData ->
        CamaiSnackbar(
            message = data.visuals.message,
            actionLabel = data.visuals.actionLabel,
            onAction = { data.performAction() },
        )
    }
}
