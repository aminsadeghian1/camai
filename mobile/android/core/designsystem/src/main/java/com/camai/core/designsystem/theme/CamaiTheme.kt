package com.camai.core.designsystem.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember

/**
 * Provides the CAMAI semantic token layers to the composition.
 *
 * Consumers read semantic roles only: `MaterialTheme.colorScheme.*`,
 * [LocalCamaiExtendedColors], [LocalCamaiElevation], [LocalCamaiMotion],
 * [LocalCamaiIconSize], and [LocalCamaiGlass]. Primitive values in
 * [CamaiPrimitives] are internal to this module, and component-specific values
 * stay private to their component.
 */
@Composable
fun CamaiTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) CamaiDarkColorScheme else CamaiLightColorScheme
    val extendedColors = if (darkTheme) CamaiDarkExtendedColors else CamaiLightExtendedColors
    val glass = remember(darkTheme) {
        CamaiGlassDefaults.forSdk(sdkInt = Build.VERSION.SDK_INT, dark = darkTheme)
    }
    val isReducedMotion = rememberSystemReducedMotion()
    val motion = remember(isReducedMotion) {
        CamaiMotionDefaults.Standard.copy(isReducedMotion = isReducedMotion)
    }

    CompositionLocalProvider(
        LocalCamaiMotion provides motion,
        LocalCamaiElevation provides CamaiElevation.Default,
        LocalCamaiExtendedColors provides extendedColors,
        LocalCamaiIconSize provides CamaiIconSize.Default,
        LocalCamaiGlass provides glass,
        LocalCamaiTypographyExtensions provides CamaiTypographyExtensionValues,
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = CamaiTypography,
            shapes = CamaiShapes,
            content = content,
        )
    }
}
