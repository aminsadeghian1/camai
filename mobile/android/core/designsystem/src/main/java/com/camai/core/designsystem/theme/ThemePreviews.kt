package com.camai.core.designsystem.theme

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Composable
private fun Swatch(label: String, color: Color, contentColor: Color) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(color = color)
            .padding(horizontal = CamaiSpacing.Sm, vertical = CamaiSpacing.Xs),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            color = contentColor,
            style = MaterialTheme.typography.labelMedium,
        )
    }
}

@Composable
private fun ColorRoles() {
    val scheme = MaterialTheme.colorScheme
    Column(verticalArrangement = Arrangement.spacedBy(CamaiSpacing.Xxs)) {
        Swatch("primary", scheme.primary, scheme.onPrimary)
        Swatch("primaryContainer", scheme.primaryContainer, scheme.onPrimaryContainer)
        Swatch("secondary", scheme.secondary, scheme.onSecondary)
        Swatch("secondaryContainer", scheme.secondaryContainer, scheme.onSecondaryContainer)
        Swatch("tertiary", scheme.tertiary, scheme.onTertiary)
        Swatch("tertiaryContainer", scheme.tertiaryContainer, scheme.onTertiaryContainer)
        Swatch("error", scheme.error, scheme.onError)
        Swatch("errorContainer", scheme.errorContainer, scheme.onErrorContainer)
        Swatch("surfaceContainer", scheme.surfaceContainer, scheme.onSurface)
        Swatch("surfaceContainerHigh", scheme.surfaceContainerHigh, scheme.onSurface)
        Swatch("surfaceContainerHighest", scheme.surfaceContainerHighest, scheme.onSurface)
    }
}

@Composable
private fun ExtendedStatusRoles() {
    val extended = LocalCamaiExtendedColors.current
    Column(verticalArrangement = Arrangement.spacedBy(CamaiSpacing.Xxs)) {
        Swatch("success", extended.success, extended.onSuccess)
        Swatch("successContainer", extended.successContainer, extended.onSuccessContainer)
        Swatch("warning", extended.warning, extended.onWarning)
        Swatch("warningContainer", extended.warningContainer, extended.onWarningContainer)
        Swatch("info", extended.info, extended.onInfo)
        Swatch("infoContainer", extended.infoContainer, extended.onInfoContainer)
    }
}

@Composable
private fun TypeScale() {
    val typography = MaterialTheme.typography
    val extensions = LocalCamaiTypographyExtensions.current
    val samples = listOf(
        "Display large" to typography.displayLarge,
        "Display medium" to typography.displayMedium,
        "Display small" to typography.displaySmall,
        "Headline large" to typography.headlineLarge,
        "Headline medium" to typography.headlineMedium,
        "Headline small" to typography.headlineSmall,
        "Title large" to typography.titleLarge,
        "Title medium" to typography.titleMedium,
        "Title small" to typography.titleSmall,
        "Body large" to typography.bodyLarge,
        "Body medium" to typography.bodyMedium,
        "Body small" to typography.bodySmall,
        "Label large" to typography.labelLarge,
        "Label medium" to typography.labelMedium,
        "Label small" to typography.labelSmall,
        "Caption" to extensions.caption,
        "Overline" to extensions.overline,
    )
    Column(verticalArrangement = Arrangement.spacedBy(CamaiSpacing.Xs)) {
        samples.forEach { (label, style) ->
            Text(text = label, style = style)
        }
    }
}

@Composable
private fun TokenScale() {
    val elevation = LocalCamaiElevation.current
    Column(verticalArrangement = Arrangement.spacedBy(CamaiSpacing.Sm)) {
        Row(horizontalArrangement = Arrangement.spacedBy(CamaiSpacing.Xs)) {
            SpacingBlock("2", CamaiSpacing.Xxs)
            SpacingBlock("4", CamaiSpacing.Xs)
            SpacingBlock("8", CamaiSpacing.Sm)
            SpacingBlock("12", CamaiSpacing.Space12)
            SpacingBlock("16", CamaiSpacing.Md)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(CamaiSpacing.Xs)) {
            SpacingBlock("20", CamaiSpacing.Space20)
            SpacingBlock("24", CamaiSpacing.Lg)
            SpacingBlock("40", CamaiSpacing.Space40)
            SpacingBlock("80", CamaiSpacing.Space80)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(CamaiSpacing.Xs)) {
            ShapeBlock("4", MaterialTheme.shapes.extraSmall)
            ShapeBlock("8", MaterialTheme.shapes.small)
            ShapeBlock("12", MaterialTheme.shapes.medium)
            ShapeBlock("16", RoundedCornerShape(CamaiRadii.Lg))
            ShapeBlock("20", MaterialTheme.shapes.large)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(CamaiSpacing.Xs)) {
            ShapeBlock("24", RoundedCornerShape(CamaiRadii.Xxl))
            ShapeBlock("28", MaterialTheme.shapes.extraLarge)
            ShapeBlock("32", RoundedCornerShape(CamaiRadii.Xxxxl))
            ShapeBlock("full", CamaiPillShape)
        }
        Text(
            text = "Elevation none ${elevation.none} · raised ${elevation.raised} · " +
                "floating ${elevation.floating} · modal ${elevation.modal}",
            style = MaterialTheme.typography.bodySmall,
        )
        val iconSize = LocalCamaiIconSize.current
        val motion = LocalCamaiMotion.current
        val glass = LocalCamaiGlass.current
        Text(
            text = "Icons ${iconSize.inline} · ${iconSize.compact} · ${iconSize.default} · " +
                "${iconSize.cameraSecondary} · ${iconSize.feature} · ${iconSize.emptyState} " +
                "(target ${iconSize.touchTarget})",
            style = MaterialTheme.typography.bodySmall,
        )
        Text(
            text = "Motion ${motion.durations.fast} · ${motion.durations.standard} · " +
                "${motion.durations.medium} · ${motion.durations.slow} · " +
                "${motion.durations.exit} · reduced ${motion.isReducedMotion}",
            style = MaterialTheme.typography.bodySmall,
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surfaceVariant)
                .padding(CamaiSpacing.Sm),
        ) {
            Text(
                text = "Glass fill ${glass.panelFill} · border ${glass.border} · " +
                    "blur ${glass.blurRadius} · blur available ${glass.supportsBlur}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier
                    .fillMaxWidth()
                    .background(glass.panelFill, RoundedCornerShape(CamaiRadii.Xl))
                    .border(1.dp, glass.border, RoundedCornerShape(CamaiRadii.Xl))
                    .padding(CamaiSpacing.Sm),
            )
        }
    }
}

@Composable
private fun SpacingBlock(label: String, spacing: Dp) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .size(width = spacing, height = CamaiSpacing.Xl)
                .background(MaterialTheme.colorScheme.primaryContainer),
        )
        Text(text = label, style = MaterialTheme.typography.labelSmall)
    }
}

@Composable
private fun ShapeBlock(label: String, shape: Shape) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .size(CamaiSpacing.Xl)
                .background(MaterialTheme.colorScheme.secondaryContainer, shape)
                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, shape),
        )
        Text(text = label, style = MaterialTheme.typography.labelSmall)
    }
}

@Composable
private fun Gallery(darkTheme: Boolean) {
    CamaiTheme(darkTheme = darkTheme) {
        Surface(color = MaterialTheme.colorScheme.background) {
            Column(
                modifier = Modifier.padding(CamaiSpacing.Md),
                verticalArrangement = Arrangement.spacedBy(CamaiSpacing.Md),
            ) {
                Text(
                    text = "CAMAI tokens",
                    style = MaterialTheme.typography.headlineMedium,
                )
                ColorRoles()
                ExtendedStatusRoles()
                TypeScale()
                TokenScale()
            }
        }
    }
}

@Preview(name = "Tokens dark", showBackground = true)
@Composable
private fun GalleryDarkPreview() {
    Gallery(darkTheme = true)
}

@Preview(name = "Tokens light", showBackground = true)
@Composable
private fun GalleryLightPreview() {
    Gallery(darkTheme = false)
}

@Preview(name = "Tokens dark 200%", showBackground = true, fontScale = 2f)
@Composable
private fun GalleryDarkLargeFontPreview() {
    Gallery(darkTheme = true)
}

@Preview(name = "Tokens light 200%", showBackground = true, fontScale = 2f)
@Composable
private fun GalleryLightLargeFontPreview() {
    Gallery(darkTheme = false)
}
