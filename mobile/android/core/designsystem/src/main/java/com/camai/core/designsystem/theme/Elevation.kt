package com.camai.core.designsystem.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ProvidableCompositionLocal
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Tonal-elevation scale from `DESIGN.md` §6.3. Levels are flat (0), card (1),
 * floating (2), and modal (4); glass (level 3) is a functional layer defined by
 * [CamaiGlass], not a tonal-elevation value.
 *
 * Elevation is expressed primarily through surface tone and a 1dp hairline.
 * [modal] exceeds the 3dp content-surface ceiling by design and is reserved for
 * scrim-backed sheets and dialogs.
 */
@Immutable
data class CamaiElevation(
    val none: Dp,
    val raised: Dp,
    val floating: Dp,
    val modal: Dp,
) {
    companion object {
        val Default: CamaiElevation = CamaiElevation(
            none = 0.dp,
            raised = 1.dp,
            floating = 2.dp,
            modal = 4.dp,
        )
    }
}

val LocalCamaiElevation: ProvidableCompositionLocal<CamaiElevation> =
    staticCompositionLocalOf { CamaiElevation.Default }
