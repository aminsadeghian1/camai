package com.camai.core.designsystem.theme

import android.content.ContentResolver
import android.database.ContentObserver
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ProvidableCompositionLocal
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalContext
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds

@Immutable
data class CamaiDurations(
    val instant: Duration = Duration.ZERO,
    val fast: Duration = 120.milliseconds,
    val standard: Duration = 200.milliseconds,
    val medium: Duration = 300.milliseconds,
    val slow: Duration = 400.milliseconds,
    val exit: Duration = 160.milliseconds,
)

@Immutable
data class CamaiEasings(
    val standard: Easing = CubicBezierEasing(0.2f, 0f, 0f, 1f),
    val emphasized: Easing = CubicBezierEasing(0.05f, 0.7f, 0.1f, 1f),
    val decelerate: Easing = CubicBezierEasing(0f, 0f, 0f, 1f),
    val accelerate: Easing = CubicBezierEasing(0.3f, 0f, 1f, 1f),
    val linear: Easing = LinearEasing,
)

/**
 * Motion tokens from `DESIGN.md` §10. Route durations through [duration] so the
 * reduced-motion contract collapses every transition to [CamaiDurations.instant].
 * [sheetSpringStiffness] and [sheetSpringDamping] describe the sheet-drag spring.
 */
@Immutable
data class CamaiMotion(
    val isReducedMotion: Boolean,
    val durations: CamaiDurations = CamaiDurations(),
    val easings: CamaiEasings = CamaiEasings(),
    val sheetSpringStiffness: Float = 420f,
    val sheetSpringDamping: Float = 42f,
) {
    fun duration(base: Duration): Duration =
        if (isReducedMotion) durations.instant else base
}

object CamaiMotionDefaults {
    val Standard: CamaiMotion = CamaiMotion(isReducedMotion = false)
}

val LocalCamaiMotion: ProvidableCompositionLocal<CamaiMotion> =
    staticCompositionLocalOf { CamaiMotionDefaults.Standard }

@Composable
internal fun rememberSystemReducedMotion(): Boolean {
    val resolver = LocalContext.current.contentResolver
    var reducedMotion by remember(resolver) {
        mutableStateOf(resolver.isAnimatorDurationScaleZero())
    }

    DisposableEffect(resolver) {
        val observer = object : ContentObserver(Handler(Looper.getMainLooper())) {
            override fun onChange(selfChange: Boolean) {
                reducedMotion = resolver.isAnimatorDurationScaleZero()
            }
        }
        val uri = Settings.Global.getUriFor(Settings.Global.ANIMATOR_DURATION_SCALE)
        resolver.registerContentObserver(uri, false, observer)
        onDispose { resolver.unregisterContentObserver(observer) }
    }

    return reducedMotion
}

private fun ContentResolver.isAnimatorDurationScaleZero(): Boolean =
    Settings.Global.getFloat(this, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) == 0f
