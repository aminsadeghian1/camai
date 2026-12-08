package com.camai.core.designsystem.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ProvidableCompositionLocal
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Icon sizes from `DESIGN.md` §7.2. [emptyState] is the 32dp illustration
 * accent; [touchTarget] is the minimum 48dp interactive target that wraps
 * smaller glyphs.
 */
@Immutable
data class CamaiIconSize(
    val inline: Dp,
    val compact: Dp,
    val default: Dp,
    val cameraSecondary: Dp,
    val feature: Dp,
    val emptyState: Dp,
    val touchTarget: Dp,
) {
    companion object {
        val Default: CamaiIconSize = CamaiIconSize(
            inline = 16.dp,
            compact = 20.dp,
            default = 24.dp,
            cameraSecondary = 28.dp,
            feature = 32.dp,
            emptyState = 32.dp,
            touchTarget = 48.dp,
        )
    }
}

val LocalCamaiIconSize: ProvidableCompositionLocal<CamaiIconSize> =
    staticCompositionLocalOf { CamaiIconSize.Default }
