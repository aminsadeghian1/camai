package com.camai.core.designsystem.component

import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Shared interaction contract: every interactive surface exposes a visible
 * keyboard/D-pad focus ring in `primary`, per `DESIGN.md` §9 and WCAG 2.4.7.
 */
internal object CamaiInteractionDefaults {
    val FocusRingWidth = 2.dp
}

@Composable
internal fun Modifier.camaiFocusRing(
    interactionSource: InteractionSource,
    shape: Shape,
    width: Dp = CamaiInteractionDefaults.FocusRingWidth,
): Modifier {
    val focused by interactionSource.collectIsFocusedAsState()
    return if (focused) {
        border(width, MaterialTheme.colorScheme.primary, shape)
    } else {
        this
    }
}
