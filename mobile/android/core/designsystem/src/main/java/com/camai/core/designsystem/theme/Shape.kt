package com.camai.core.designsystem.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

/**
 * Corner-radius scale from `DESIGN.md` §6.1.
 *
 * Component mapping: tags use [Xs], thumbnails [Sm], inputs [Md], buttons
 * [Lg], cards [Xl], hero cards [Xxl], navigation and dialogs [Xxxl], glass
 * sheets [Xxxxl], and pills/chips [Full].
 */
object CamaiRadii {
    val Xs = 4.dp
    val Sm = 8.dp
    val Md = 12.dp
    val Lg = 16.dp
    val Xl = 20.dp
    val Xxl = 24.dp
    val Xxxl = 28.dp
    val Xxxxl = 32.dp
    val Full = 999.dp
}

val CamaiShapes = Shapes(
    extraSmall = RoundedCornerShape(CamaiRadii.Xs),
    small = RoundedCornerShape(CamaiRadii.Sm),
    medium = RoundedCornerShape(CamaiRadii.Md),
    large = RoundedCornerShape(CamaiRadii.Xl),
    extraLarge = RoundedCornerShape(CamaiRadii.Xxxl),
)

val CamaiPillShape = RoundedCornerShape(CamaiRadii.Full)
