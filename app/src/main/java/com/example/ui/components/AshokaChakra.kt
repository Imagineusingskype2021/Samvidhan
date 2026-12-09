package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.HighlightAntiqueGold
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

/**
 * 24-spoke Ashoka Chakra rendered with Canvas.
 * Can be drawn as a subtle watermark or as an animated progress indicator.
 */
@Composable
fun AshokaChakra(
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.primary,
    alpha: Float = 0.07f,
    strokeWidth: Dp = 1.5.dp,
    activeSpokesCount: Int = 24, // 0 to 24
    activeSpokeColor: Color = HighlightAntiqueGold,
    inactiveSpokeColor: Color = color.copy(alpha = 0.15f)
) {
    Canvas(modifier = modifier) {
        val diameter = min(size.width, size.height)
        val radius = diameter / 2f
        val center = Offset(size.width / 2f, size.height / 2f)
        val strokePx = strokeWidth.toPx()
        val hubRadius = radius * 0.16f
        val spokeLength = radius * 0.90f

        // Outer rim
        drawCircle(
            color = color.copy(alpha = alpha),
            radius = radius - strokePx,
            center = center,
            style = Stroke(width = strokePx)
        )

        // Secondary inner rim
        drawCircle(
            color = color.copy(alpha = alpha * 0.75f),
            radius = radius * 0.88f,
            center = center,
            style = Stroke(width = strokePx * 0.75f)
        )

        // Center hub
        drawCircle(
            color = color.copy(alpha = alpha * 1.5f),
            radius = hubRadius,
            center = center,
            style = Stroke(width = strokePx)
        )
        drawCircle(
            color = color.copy(alpha = alpha),
            radius = hubRadius * 0.45f,
            center = center
        )

        // 24 Spokes (15 degrees each)
        for (i in 0 until 24) {
            val angle = Math.toRadians((i * 15.0) - 90.0)
            val cosA = cos(angle).toFloat()
            val sinA = sin(angle).toFloat()

            val startX = center.x + hubRadius * cosA
            val startY = center.y + hubRadius * sinA
            val endX = center.x + spokeLength * cosA
            val endY = center.y + spokeLength * sinA

            val isSpokeActive = i < activeSpokesCount
            val spokeColor = if (activeSpokesCount < 24) {
                if (isSpokeActive) activeSpokeColor else inactiveSpokeColor
            } else {
                color.copy(alpha = alpha)
            }

            drawLine(
                color = spokeColor,
                start = Offset(startX, startY),
                end = Offset(endX, endY),
                strokeWidth = if (isSpokeActive && activeSpokesCount < 24) strokePx * 1.5f else strokePx,
                cap = StrokeCap.Round
            )
        }
    }
}

/**
 * Animated Chakra Progress Ring for the Quiz Results screen.
 * Spokes light up sequentially up to the target score percentage.
 */
@Composable
fun AnimatedChakraScoreRing(
    percentage: Int, // 0 to 100
    modifier: Modifier = Modifier,
    size: Dp = 150.dp
) {
    val targetSpokes = ((percentage / 100f) * 24f).toInt().coerceIn(0, 24)
    val animatedSpokes = remember { Animatable(0f) }

    LaunchedEffect(targetSpokes) {
        animatedSpokes.animateTo(
            targetValue = targetSpokes.toFloat(),
            animationSpec = tween(durationMillis = 1400, easing = FastOutSlowInEasing)
        )
    }

    AshokaChakra(
        modifier = modifier.size(size),
        color = MaterialTheme.colorScheme.primary,
        alpha = 0.25f,
        strokeWidth = 2.dp,
        activeSpokesCount = animatedSpokes.value.toInt(),
        activeSpokeColor = HighlightAntiqueGold,
        inactiveSpokeColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)
    )
}

/**
 * Ornamental section divider with centered diamond accent.
 */
@Composable
fun OrnamentalDivider(
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.outlineVariant
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(18.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        HorizontalDivider(
            modifier = Modifier.weight(1f),
            thickness = 0.8.dp,
            color = color.copy(alpha = 0.6f)
        )
        Spacer(modifier = Modifier.width(10.dp))
        Box(
            modifier = Modifier.size(7.dp),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.size(7.dp)) {
                val half = size.width / 2f
                val path = androidx.compose.ui.graphics.Path().apply {
                    moveTo(half, 0f)
                    lineTo(size.width, half)
                    lineTo(half, size.height)
                    lineTo(0f, half)
                    close()
                }
                drawPath(path = path, color = HighlightAntiqueGold)
            }
        }
        Spacer(modifier = Modifier.width(10.dp))
        HorizontalDivider(
            modifier = Modifier.weight(1f),
            thickness = 0.8.dp,
            color = color.copy(alpha = 0.6f)
        )
    }
}
