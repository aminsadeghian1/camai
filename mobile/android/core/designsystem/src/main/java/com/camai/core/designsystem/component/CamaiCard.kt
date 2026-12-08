package com.camai.core.designsystem.component

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.camai.core.designsystem.theme.CamaiRadii
import com.camai.core.designsystem.theme.CamaiSpacing
import com.camai.core.designsystem.theme.LocalCamaiGlass

enum class CamaiCardStyle {
    Standard,
    Feature,
}

object CamaiCardDefaults {
    val Radius = CamaiRadii.Xl
    val FeatureRadius = CamaiRadii.Xxl
    val BodyPadding = CamaiSpacing.Space12
    val Border = 1.dp
    val FocusBorder = 2.dp
    val PressedScale = 0.98f
    const val MediaAspectRatio = 4f / 3f
}

@Composable
fun CamaiCard(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    style: CamaiCardStyle = CamaiCardStyle.Standard,
    enabled: Boolean = true,
    content: @Composable () -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val focused by interactionSource.collectIsFocusedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) CamaiCardDefaults.PressedScale else 1f,
        animationSpec = tween(durationMillis = 120),
        label = "cardPress",
    )
    val colors = MaterialTheme.colorScheme
    val glass = LocalCamaiGlass.current
    val radius = if (style == CamaiCardStyle.Feature) {
        CamaiCardDefaults.FeatureRadius
    } else {
        CamaiCardDefaults.Radius
    }
    val shape = RoundedCornerShape(radius)
    val fill = when (style) {
        CamaiCardStyle.Standard -> colors.surfaceContainer
        CamaiCardStyle.Feature -> glass.panelFill
    }
    val borderWidth = if (focused) CamaiCardDefaults.FocusBorder else CamaiCardDefaults.Border
    val borderColor = if (focused) colors.primary else colors.outlineVariant

    Box(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(shape)
            .background(fill)
            .border(width = borderWidth, color = borderColor, shape = shape)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                enabled = enabled,
                role = Role.Button,
                onClick = onClick,
            ),
    ) {
        content()
    }
}

@Composable
fun CamaiSelectableCard(
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    content: @Composable () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(CamaiCardDefaults.Radius)
    val borderWidth = if (selected) CamaiCardDefaults.FocusBorder else CamaiCardDefaults.Border
    val borderColor = if (selected) colors.primary else colors.outlineVariant

    Box(
        modifier = modifier
            .clip(shape)
            .background(colors.surfaceContainer)
            .border(width = borderWidth, color = borderColor, shape = shape)
            .toggleable(
                value = selected,
                enabled = enabled,
                role = Role.Checkbox,
                onValueChange = { onClick() },
            ),
    ) {
        content()
    }
}

@Composable
fun CamaiMediaCard(
    title: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    metadata: String? = null,
    enabled: Boolean = true,
    mediaAspectRatio: Float = CamaiCardDefaults.MediaAspectRatio,
    media: @Composable () -> Unit,
) {
    CamaiCard(
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(mediaAspectRatio)
                    .clip(
                        RoundedCornerShape(
                            topStart = CamaiCardDefaults.Radius,
                            topEnd = CamaiCardDefaults.Radius,
                        ),
                    ),
            ) {
                media()
            }
            Column(
                modifier = Modifier.padding(CamaiCardDefaults.BodyPadding),
                verticalArrangement = Arrangement.spacedBy(CamaiSpacing.Xs),
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                if (metadata != null) {
                    Text(
                        text = metadata,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}
