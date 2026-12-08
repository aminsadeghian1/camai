package com.camai.core.designsystem.component

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.progressSemantics
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.camai.core.designsystem.theme.CamaiMotionDefaults
import com.camai.core.designsystem.theme.CamaiPillShape
import com.camai.core.designsystem.theme.CamaiRadii
import com.camai.core.designsystem.theme.LocalCamaiMotion
import kotlin.math.roundToInt

/**
 * Progress tokens from `DESIGN.md` §9.7: a 6dp pill bar, a 4dp stroke ring on a
 * track, a 24dp loading indicator, and a 1.2s skeleton shimmer.
 */
object CamaiProgressDefaults {
    val BarHeight = 6.dp
    val CircularSize = 24.dp
    val RingStroke = 4.dp
    val ScoreRingSize = 96.dp
    val ScoreStroke = 4.dp
    val AnimationMillis = 400
    val SkeletonShimmerMillis = 1200
    val SkeletonRadius = CamaiRadii.Md
}

@Composable
fun CamaiLinearProgress(
    progress: Float?,
    modifier: Modifier = Modifier,
    animated: Boolean = true,
) {
    val colors = MaterialTheme.colorScheme
    if (progress == null) {
        LinearProgressIndicator(
            modifier = modifier
                .fillMaxWidth()
                .height(CamaiProgressDefaults.BarHeight)
                .clip(CamaiPillShape),
            color = colors.primary,
            trackColor = colors.surfaceContainerHighest,
            strokeCap = StrokeCap.Round,
        )
        return
    }

    val target = progress.coerceIn(0f, 1f)
    val motion = LocalCamaiMotion.current
    val duration = motion.duration(
        CamaiMotionDefaults.Standard.durations.slow,
    ).inWholeMilliseconds.toInt()
    val value by animateFloatAsState(
        targetValue = target,
        animationSpec = tween(
            durationMillis = if (animated) duration else 0,
            easing = motion.easings.standard,
        ),
        label = "CamaiLinearProgress",
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(CamaiProgressDefaults.BarHeight)
            .clip(CamaiPillShape)
            .background(colors.surfaceContainerHighest)
            .progressSemantics(target),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(value)
                .height(CamaiProgressDefaults.BarHeight)
                .clip(CamaiPillShape)
                .background(colors.primary),
        )
    }
}

@Composable
fun CamaiCircularProgress(
    progress: Float?,
    modifier: Modifier = Modifier,
    size: Dp = CamaiProgressDefaults.CircularSize,
    strokeWidth: Dp = CamaiProgressDefaults.RingStroke,
) {
    val colors = MaterialTheme.colorScheme
    if (progress == null) {
        CircularProgressIndicator(
            modifier = modifier.size(size),
            color = colors.primary,
            trackColor = colors.surfaceContainerHighest,
            strokeWidth = strokeWidth,
            strokeCap = StrokeCap.Round,
        )
        return
    }

    val target = progress.coerceIn(0f, 1f)
    val motion = LocalCamaiMotion.current
    val duration = motion.duration(
        CamaiMotionDefaults.Standard.durations.slow,
    ).inWholeMilliseconds.toInt()
    val value by animateFloatAsState(
        targetValue = target,
        animationSpec = tween(
            durationMillis = duration,
            easing = motion.easings.standard,
        ),
        label = "CamaiCircularProgress",
    )

    Canvas(
        modifier = modifier
            .size(size)
            .progressSemantics(target),
    ) {
        val stroke = strokeWidth.toPx()
        val inset = stroke / 2f
        val arcSize = Size(this.size.width - stroke, this.size.height - stroke)
        drawArc(
            color = colors.surfaceContainerHighest,
            startAngle = -90f,
            sweepAngle = 360f,
            useCenter = false,
            topLeft = Offset(inset, inset),
            size = arcSize,
            style = Stroke(width = stroke, cap = StrokeCap.Round),
        )
        drawArc(
            color = colors.primary,
            startAngle = -90f,
            sweepAngle = 360f * value,
            useCenter = false,
            topLeft = Offset(inset, inset),
            size = arcSize,
            style = Stroke(width = stroke, cap = StrokeCap.Round),
        )
    }
}

/**
 * A score ring with the numeric value at its centre. [progress] is 0..1 and
 * [valueLabel] is rendered verbatim so callers control formatting.
 */
@Composable
fun CamaiScoreRing(
    progress: Float,
    modifier: Modifier = Modifier,
    size: Dp = CamaiProgressDefaults.ScoreRingSize,
    strokeWidth: Dp = CamaiProgressDefaults.ScoreStroke,
    valueLabel: String = (progress.coerceIn(0f, 1f) * 100).roundToInt().toString(),
) {
    val colors = MaterialTheme.colorScheme
    val target = progress.coerceIn(0f, 1f)
    val motion = LocalCamaiMotion.current
    val duration = motion.duration(
        CamaiMotionDefaults.Standard.durations.slow,
    ).inWholeMilliseconds.toInt()
    val value by animateFloatAsState(
        targetValue = target,
        animationSpec = tween(
            durationMillis = duration,
            easing = motion.easings.standard,
        ),
        label = "CamaiScoreRing",
    )

    Box(
        modifier = modifier
            .size(size)
            .progressSemantics(target),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.size(size)) {
            val stroke = strokeWidth.toPx()
            val inset = stroke / 2f
            val arcSize = Size(this.size.width - stroke, this.size.height - stroke)
            drawArc(
                color = colors.surfaceContainerHighest,
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = arcSize,
                style = Stroke(width = stroke, cap = StrokeCap.Round),
            )
            drawArc(
                color = colors.primary,
                startAngle = -90f,
                sweepAngle = 360f * value,
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = arcSize,
                style = Stroke(width = stroke, cap = StrokeCap.Round),
            )
        }
        Text(
            text = valueLabel,
            style = MaterialTheme.typography.displaySmall,
            color = colors.onSurface,
            textAlign = TextAlign.Center,
        )
    }
}

/**
 * A loading placeholder block with a 1.2s shimmer. Under reduced motion it
 * renders a static surface with no animation.
 */
@Composable
fun CamaiSkeleton(
    modifier: Modifier = Modifier,
    shape: Shape = CamaiPillShape,
) {
    val colors = MaterialTheme.colorScheme
    val motion = LocalCamaiMotion.current
    val base = colors.surfaceContainerHigh
    val highlight = colors.surfaceContainerHighest

    if (motion.isReducedMotion) {
        Box(
            modifier = modifier
                .clip(shape)
                .background(base)
                .clearAndSetSemantics {},
        )
        return
    }

    val transition = rememberInfiniteTransition(label = "CamaiSkeleton")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = CamaiProgressDefaults.SkeletonShimmerMillis,
                easing = LinearEasing,
            ),
        ),
        label = "CamaiSkeletonShimmer",
    )

    Box(
        modifier = modifier
            .clip(shape)
            .background(
                Brush.linearGradient(
                    colors = listOf(base, highlight, base),
                    start = Offset(phase * 800f - 400f, 0f),
                    end = Offset(phase * 800f, 400f),
                ),
            )
            .clearAndSetSemantics {},
    )
}
