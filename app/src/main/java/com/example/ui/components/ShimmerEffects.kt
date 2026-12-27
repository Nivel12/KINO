package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

@Composable
fun rememberCinemaShimmerBrush(): Brush {
    val transition = rememberInfiniteTransition(label = "kino_shimmer")
    val translate by transition.animateFloat(
        initialValue = -300f,
        targetValue = 900f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1250, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "shimmer_translate",
    )
    return Brush.linearGradient(
        colors = listOf(
            Color(0xFF151821),
            Color(0xFF232836),
            Color(0xFF151821),
        ),
        start = Offset(translate, 0f),
        end = Offset(translate + 280f, 180f),
    )
}

@Composable
fun ShimmerBox(modifier: Modifier = Modifier) {
    val brush = rememberCinemaShimmerBrush()
    Box(modifier = modifier.background(brush))
}
