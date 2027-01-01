package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Compact dual-ring spinner used inside small status chips (such as backup stream switching).
 */
@Composable
fun CinemaApertureSpinner(
    modifier: Modifier = Modifier,
    size: Dp = 20.dp,
    primaryColor: Color = MaterialTheme.colorScheme.primary,
    accentColor: Color = MaterialTheme.colorScheme.secondary,
    strokeWidth: Dp = 2.5.dp,
) {
    val transition = rememberInfiniteTransition(label = "cinema_aperture_chip")
    val outerAngle by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1250, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "outer_angle",
    )
    val pulse by transition.animateFloat(
        initialValue = 0.72f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "aperture_pulse",
    )

    Canvas(modifier = modifier) {
        val strokePx = strokeWidth.toPx()
        val inset = strokePx / 2f
        val drawDim = minOf(this.size.width, this.size.height, size.toPx())
        val offsetX = (this.size.width - drawDim) / 2f
        val offsetY = (this.size.height - drawDim) / 2f
        val outerSize = Size(drawDim - strokePx, drawDim - strokePx)
        val center = Offset(this.size.width / 2f, this.size.height / 2f)

        drawCircle(
            color = Color.White.copy(alpha = 0.14f),
            radius = (drawDim - strokePx) / 2f,
            center = center,
            style = Stroke(width = strokePx),
        )
        drawArc(
            color = primaryColor,
            startAngle = outerAngle,
            sweepAngle = 120f,
            useCenter = false,
            topLeft = Offset(offsetX + inset, offsetY + inset),
            size = outerSize,
            style = Stroke(width = strokePx, cap = StrokeCap.Round),
        )
        drawArc(
            color = accentColor.copy(alpha = 0.85f * pulse),
            startAngle = outerAngle + 185f,
            sweepAngle = 70f,
            useCenter = false,
            topLeft = Offset(offsetX + inset, offsetY + inset),
            size = outerSize,
            style = Stroke(width = strokePx, cap = StrokeCap.Round),
        )
    }
}
