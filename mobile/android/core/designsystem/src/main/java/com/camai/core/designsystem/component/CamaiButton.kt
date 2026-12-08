package com.camai.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.camai.core.designsystem.theme.CamaiPillShape
import com.camai.core.designsystem.theme.CamaiPrimitives
import com.camai.core.designsystem.theme.CamaiSpacing
import com.camai.core.designsystem.theme.LocalCamaiGlass

enum class CamaiButtonStyle {
    Primary,
    Secondary,
    Text,
    Destructive,
}

enum class CamaiButtonSize(
    val height: Dp,
    val horizontalPadding: Dp,
) {
    Default(height = 52.dp, horizontalPadding = 24.dp),
    Compact(height = 44.dp, horizontalPadding = 24.dp),
    Small(height = 40.dp, horizontalPadding = 20.dp),
}

private val PrimaryLabelColor = Color(0xFF17301F)
private val PrimaryDisabledFill = CamaiPrimitives.Forest600
private val PrimaryDisabledLabel = CamaiPrimitives.Mist400
private val PrimaryGradient = Brush.linearGradient(
    listOf(CamaiPrimitives.Lime400, CamaiPrimitives.Lime100),
)

@Composable
fun CamaiButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    loading: Boolean = false,
    style: CamaiButtonStyle = CamaiButtonStyle.Primary,
    size: CamaiButtonSize = CamaiButtonSize.Default,
    leadingIcon: ImageVector? = null,
    trailingIcon: ImageVector? = null,
) {
    val isInteractive = enabled && !loading

    if (style == CamaiButtonStyle.Primary) {
        PrimaryButton(
            text = text,
            onClick = onClick,
            modifier = modifier,
            enabled = isInteractive,
            loading = loading,
            size = size,
            leadingIcon = leadingIcon,
            trailingIcon = trailingIcon,
        )
        return
    }

    val contentColor = when (style) {
        CamaiButtonStyle.Secondary -> MaterialTheme.colorScheme.onSurface
        CamaiButtonStyle.Text -> MaterialTheme.colorScheme.primary
        CamaiButtonStyle.Destructive -> MaterialTheme.colorScheme.error
        CamaiButtonStyle.Primary -> PrimaryLabelColor
    }
    val content: @Composable RowScope.() -> Unit = {
        ButtonLabel(
            text = text,
            loading = loading,
            contentColor = contentColor,
            leadingIcon = leadingIcon,
            trailingIcon = trailingIcon,
        )
    }
    val contentPadding = PaddingValues(horizontal = size.horizontalPadding)
    val interactionSource = remember { MutableInteractionSource() }
    val focusModifier = modifier
        .height(size.height)
        .camaiFocusRing(interactionSource, CamaiPillShape)

    when (style) {
        CamaiButtonStyle.Secondary -> {
            val glass = LocalCamaiGlass.current
            OutlinedButton(
                onClick = onClick,
                modifier = focusModifier,
                enabled = isInteractive,
                shape = CamaiPillShape,
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = glass.panelFill,
                    contentColor = contentColor,
                ),
                interactionSource = interactionSource,
                border = androidx.compose.foundation.BorderStroke(1.dp, glass.border),
                contentPadding = contentPadding,
                content = content,
            )
        }

        CamaiButtonStyle.Text -> TextButton(
            onClick = onClick,
            modifier = modifier.height(size.height),
            enabled = isInteractive,
            shape = CamaiPillShape,
            colors = ButtonDefaults.textButtonColors(contentColor = contentColor),
            contentPadding = contentPadding,
            content = content,
        )

        CamaiButtonStyle.Destructive -> OutlinedButton(
            onClick = onClick,
            modifier = modifier.height(size.height),
            enabled = isInteractive,
            shape = CamaiPillShape,
            colors = ButtonDefaults.outlinedButtonColors(contentColor = contentColor),
            border = androidx.compose.foundation.BorderStroke(
                width = 1.dp,
                color = MaterialTheme.colorScheme.error,
            ),
            contentPadding = contentPadding,
            content = content,
        )

        CamaiButtonStyle.Primary -> Unit
    }
}

@Composable
private fun PrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier,
    enabled: Boolean,
    loading: Boolean,
    size: CamaiButtonSize,
    leadingIcon: ImageVector?,
    trailingIcon: ImageVector?,
) {
    val fill = if (enabled) PrimaryGradient else Brush.linearGradient(
        listOf(PrimaryDisabledFill, PrimaryDisabledFill),
    )
    val labelColor = if (enabled) PrimaryLabelColor else PrimaryDisabledLabel
    val interactionSource = remember { MutableInteractionSource() }

    Row(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .height(size.height)
            .clip(CamaiPillShape)
            .background(fill)
            .clickable(
                interactionSource = interactionSource,
                enabled = enabled,
                role = Role.Button,
                onClick = onClick,
            )
            .camaiFocusRing(interactionSource, CamaiPillShape)
            .padding(horizontal = size.horizontalPadding),
        horizontalArrangement = Arrangement.spacedBy(CamaiSpacing.Xs),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        ButtonLabel(
            text = text,
            loading = loading,
            contentColor = labelColor,
            leadingIcon = leadingIcon,
            trailingIcon = trailingIcon,
        )
    }
}

@Composable
private fun RowScope.ButtonLabel(
    text: String,
    loading: Boolean,
    contentColor: Color,
    leadingIcon: ImageVector?,
    trailingIcon: ImageVector?,
) {
    if (leadingIcon != null) {
        Icon(
            imageVector = leadingIcon,
            contentDescription = null,
            tint = contentColor,
            modifier = Modifier.size(20.dp),
        )
    }
    Box(contentAlignment = Alignment.Center) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            color = contentColor,
            modifier = Modifier.alpha(if (loading) 0f else 1f),
        )
        if (loading) {
            CircularProgressIndicator(
                modifier = Modifier.size(20.dp),
                color = contentColor,
                strokeWidth = 2.dp,
            )
        }
    }
    if (trailingIcon != null) {
        Icon(
            imageVector = trailingIcon,
            contentDescription = null,
            tint = contentColor,
            modifier = Modifier.size(20.dp),
        )
    }
}

@Composable
fun CamaiIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    overMedia: Boolean = false,
) {
    val glass = LocalCamaiGlass.current
    val interactionSource = remember { MutableInteractionSource() }
    Box(
        modifier = modifier
            .size(48.dp)
            .clip(CircleShape)
            .clickable(
                interactionSource = interactionSource,
                enabled = enabled,
                role = Role.Button,
                onClick = onClick,
            )
            .camaiFocusRing(interactionSource, CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .then(
                    if (overMedia) {
                        Modifier
                            .background(glass.panelFill)
                            .border(1.dp, glass.border, CircleShape)
                    } else {
                        Modifier
                    },
                ),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = if (overMedia) {
                    MaterialTheme.colorScheme.onSurface
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                },
                modifier = Modifier.size(20.dp),
            )
        }
    }
}
