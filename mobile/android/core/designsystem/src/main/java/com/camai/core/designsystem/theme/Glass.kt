package com.camai.core.designsystem.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ProvidableCompositionLocal
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Functional glass layer from `DESIGN.md` §3.6 and §6.4.
 *
 * Glass is only for panels over photography, camera preview, or floating
 * chrome. When [supportsBlur] is false (API 26–30), use [panelFill] — the
 * stronger fill — and no blur so text stays readable.
 */
@Immutable
data class CamaiGlass(
    val fill: Color,
    val fillStrong: Color,
    val border: Color,
    val highlight: Color,
    val blurRadius: Dp,
    val supportsBlur: Boolean,
) {
    val panelFill: Color
        get() = if (supportsBlur) fill else fillStrong
}

object CamaiGlassDefaults {
    val Dark: CamaiGlass = CamaiGlass(
        fill = Color(0x8C101C16),
        fillStrong = Color(0xC7101C16),
        border = Color(0x24FFFFFF),
        highlight = Color(0x1AFFFFFF),
        blurRadius = 24.dp,
        supportsBlur = true,
    )

    val Light: CamaiGlass = CamaiGlass(
        fill = Color(0xA6FAFBF6),
        fillStrong = Color(0xD1FAFBF6),
        border = Color(0x1A14261B),
        highlight = Color(0x66FFFFFF),
        blurRadius = 24.dp,
        supportsBlur = true,
    )

    fun forSdk(sdkInt: Int, dark: Boolean = true): CamaiGlass =
        (if (dark) Dark else Light).copy(supportsBlur = sdkInt >= 31)
}

val LocalCamaiGlass: ProvidableCompositionLocal<CamaiGlass> =
    staticCompositionLocalOf {
        error(
            "CamaiGlass is not provided. " +
                "Wrap the content in CamaiTheme before reading this local.",
        )
    }
