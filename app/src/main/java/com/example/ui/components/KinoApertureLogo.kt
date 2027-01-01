package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.util.VideoConnectionState
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private val KinoGoldLight = Color(0xFFFFE09C)
private val KinoGold = Color(0xFFF5B74F)
private val KinoCrimson = Color(0xFFE53935)
private val KinoCrimsonDeep = Color(0xFFB71C1C)

/**
 * Vector-precision Compose rendering of Kino's original red-and-gold hexagonal aperture logo
 * with a centered play triangle.
 *
 * Supports:
 * - Tracing the outer thin gold hexagon outline ([hexOutlineProgress] 0f..1f)
 * - Staggered per-blade rotational snap-in ([bladeProgresses], 6 entries 0f..1f)
 * - Continuous spinning of the 6 blades ([bladeRotationDeg]) while keeping the play triangle upright
 * - Play triangle snap-in scale, alpha, radial glow, and gentle pulse ([triangleScale], [triangleAlpha], [triangleGlow])
 */
@Composable
fun KinoApertureLogo(
    modifier: Modifier = Modifier,
    size: Dp = 132.dp,
    hexOutlineProgress: Float = 1f,
    bladeProgresses: List<Float> = DEFAULT_FULL_BLADES,
    bladeRotationDeg: Float = 0f,
    triangleScale: Float = 1f,
    triangleAlpha: Float = 1f,
    triangleGlow: Float = 0.45f,
    outlineStrokeDp: Dp = 2.dp,
) {
    val hexPath = remember { Path() }
    val segmentPath = remember { Path() }
    val bladePath = remember { Path() }
    val trianglePath = remember { Path() }
    val pathMeasure = remember { PathMeasure() }

    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val minDim = minOf(w, h)
        val cx = w / 2f
        val cy = h / 2f
        val center = Offset(cx, cy)

        val outerR = minDim * 0.46f
        val bladeOuterR = minDim * 0.425f
        val bladeInnerR = minDim * 0.195f

        // 1. Soft radial glow behind the center triangle
        if (triangleGlow > 0.01f && triangleAlpha > 0.01f) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        KinoGold.copy(alpha = 0.34f * triangleGlow * triangleAlpha),
                        KinoCrimson.copy(alpha = 0.22f * triangleGlow * triangleAlpha),
                        Color.Transparent,
                    ),
                    center = center,
                    radius = minDim * 0.42f,
                ),
                radius = minDim * 0.42f,
                center = center,
            )
        }

        // 2. Six interlocking red-and-gold aperture blades rotated together by bladeRotationDeg
        rotate(degrees = bladeRotationDeg, pivot = center) {
            val gapPx = minDim * 0.018f
            for (i in 0 until 6) {
                val p = bladeProgresses.getOrElse(i) { 1f }.coerceIn(0f, 1f)
                if (p <= 0.005f) continue

                val startAngleRad = ((i * 60.0) - 90.0) * PI / 180.0
                val endAngleRad = (((i + 1) * 60.0) - 90.0) * PI / 180.0
                // Slight shutter twist offset gives the iconic aperture blade look
                val innerStartRad = startAngleRad - 0.16
                val innerEndRad = endAngleRad - 0.16

                val o1 = Offset(
                    cx + (bladeOuterR * cos(startAngleRad)).toFloat(),
                    cy + (bladeOuterR * sin(startAngleRad)).toFloat(),
                )
                val o2 = Offset(
                    cx + (bladeOuterR * cos(endAngleRad)).toFloat(),
                    cy + (bladeOuterR * sin(endAngleRad)).toFloat(),
                )
                val i2 = Offset(
                    cx + (bladeInnerR * cos(innerEndRad)).toFloat(),
                    cy + (bladeInnerR * sin(innerEndRad)).toFloat(),
                )
                val i1 = Offset(
                    cx + (bladeInnerR * cos(innerStartRad)).toFloat(),
                    cy + (bladeInnerR * sin(innerStartRad)).toFloat(),
                )

                bladePath.reset()
                bladePath.moveTo(o1.x, o1.y)
                bladePath.lineTo(o2.x, o2.y)
                bladePath.lineTo(i2.x, i2.y)
                bladePath.lineTo(i1.x, i1.y)
                bladePath.close()

                val bladeTwist = (1f - p) * -42f
                val bladeScale = 0.84f + 0.16f * p

                val colors = when (i % 3) {
                    0 -> listOf(KinoGoldLight, KinoGold, KinoCrimson)
                    1 -> listOf(KinoGold, KinoCrimson, KinoCrimsonDeep)
                    else -> listOf(KinoCrimson, KinoGold, KinoGoldLight)
                }

                rotate(degrees = bladeTwist, pivot = center) {
                    scale(scale = bladeScale, pivot = center) {
                        drawPath(
                            path = bladePath,
                            brush = Brush.linearGradient(
                                colors = colors.map { it.copy(alpha = p) },
                                start = o1,
                                end = i2,
                            ),
                        )
                        // Crisp dark shutter seam between blades
                        drawPath(
                            path = bladePath,
                            color = Color.Black.copy(alpha = 0.9f * p),
                            style = Stroke(width = gapPx, join = StrokeJoin.Round),
                        )
                    }
                }
            }
        }

        // 3. Outer thin gold hexagon outline (traced smoothly on launch)
        val clampedOutline = hexOutlineProgress.coerceIn(0f, 1f)
        if (clampedOutline > 0.005f) {
            hexPath.reset()
            for (i in 0 until 6) {
                val angleRad = ((i * 60.0) - 90.0) * PI / 180.0
                val x = cx + (outerR * cos(angleRad)).toFloat()
                val y = cy + (outerR * sin(angleRad)).toFloat()
                if (i == 0) hexPath.moveTo(x, y) else hexPath.lineTo(x, y)
            }
            hexPath.close()

            val outlineStroke = Stroke(
                width = outlineStrokeDp.toPx(),
                cap = StrokeCap.Round,
                join = StrokeJoin.Round,
            )
            val outlineBrush = Brush.linearGradient(
                colors = listOf(KinoGoldLight, KinoGold, KinoCrimson),
                start = Offset(cx - outerR, cy - outerR),
                end = Offset(cx + outerR, cy + outerR),
            )

            if (clampedOutline >= 0.999f) {
                drawPath(path = hexPath, brush = outlineBrush, style = outlineStroke)
            } else {
                pathMeasure.setPath(hexPath, forceClosed = true)
                segmentPath.reset()
                pathMeasure.getSegment(0f, pathMeasure.length * clampedOutline, segmentPath, true)
                drawPath(path = segmentPath, brush = outlineBrush, style = outlineStroke)
            }
        }

        // 4. Center play triangle (stays upright while blades spin)
        if (triangleAlpha > 0.01f && triangleScale > 0.01f) {
            val triR = minDim * 0.125f
            val shiftX = triR * 0.16f // Optical centering for a right-pointing triangle
            trianglePath.reset()
            trianglePath.moveTo(cx + shiftX - triR * 0.72f, cy - triR * 0.88f)
            trianglePath.lineTo(cx + shiftX + triR * 0.98f, cy)
            trianglePath.lineTo(cx + shiftX - triR * 0.72f, cy + triR * 0.88f)
            trianglePath.close()

            scale(scale = triangleScale, pivot = center) {
                drawPath(
                    path = trianglePath,
                    brush = Brush.linearGradient(
                        colors = listOf(
                            KinoGoldLight.copy(alpha = triangleAlpha),
                            KinoGold.copy(alpha = triangleAlpha),
                            KinoCrimson.copy(alpha = triangleAlpha),
                        ),
                        start = Offset(cx - triR, cy - triR),
                        end = Offset(cx + triR, cy + triR),
                    ),
                )
            }
        }
    }
}

private val DEFAULT_FULL_BLADES = List(6) { 1f }

/**
 * Non-blocking dimmed video overlay showing Kino's six-blade hexagonal aperture loader.
 *
 * - [VideoConnectionState.BUFFERING]: 6 blades spin continuously around a pulsing play triangle.
 * - [VideoConnectionState.SLOW_INTERNET]: keeps spinning + exact slow connection message.
 * - [VideoConnectionState.NO_INTERNET]: animation freezes + exact no internet message.
 * - Respects [isReducedMotion] by keeping the logo static without continuous rotation or pulsing.
 */
@Composable
fun KinoBufferingLoader(
    state: VideoConnectionState,
    isReducedMotion: Boolean,
    modifier: Modifier = Modifier,
) {
    val visible = state != VideoConnectionState.HIDDEN
    val shouldAnimate = visible && state != VideoConnectionState.NO_INTERNET && !isReducedMotion

    val bladeRotationDeg: Float
    val trianglePulse: Float
    val glowPulse: Float

    if (shouldAnimate) {
        val transition = rememberInfiniteTransition(label = "kino_buffering_aperture")
        val rot by transition.animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 2_400, easing = LinearEasing),
                repeatMode = RepeatMode.Restart,
            ),
            label = "blade_spin",
        )
        val pulse by transition.animateFloat(
            initialValue = 0.88f,
            targetValue = 1.12f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 820, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse,
            ),
            label = "triangle_pulse",
        )
        val glow by transition.animateFloat(
            initialValue = 0.35f,
            targetValue = 0.92f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 820, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse,
            ),
            label = "triangle_glow",
        )
        bladeRotationDeg = rot
        trianglePulse = pulse
        glowPulse = glow
    } else {
        bladeRotationDeg = 0f
        trianglePulse = 1f
        glowPulse = if (state == VideoConnectionState.NO_INTERNET) 0.16f else 0.42f
    }

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(animationSpec = tween(durationMillis = if (isReducedMotion) 80 else 220)),
        exit = fadeOut(animationSpec = tween(durationMillis = if (isReducedMotion) 80 else 180)),
        modifier = modifier
            .fillMaxSize()
            .testTag("player_connection_overlay"),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.56f)),
            contentAlignment = Alignment.Center,
        ) {
            Column(
                modifier = Modifier
                    .padding(horizontal = 24.dp)
                    .widthIn(max = 320.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                KinoApertureLogo(
                    size = 80.dp,
                    bladeRotationDeg = bladeRotationDeg,
                    triangleScale = trianglePulse,
                    triangleGlow = glowPulse,
                    outlineStrokeDp = 1.8.dp,
                    modifier = Modifier.testTag(
                        when (state) {
                            VideoConnectionState.NO_INTERNET -> "loader_frozen_offline"
                            VideoConnectionState.SLOW_INTERNET -> "loader_spinning_slow"
                            VideoConnectionState.BUFFERING -> "loader_spinning_buffering"
                            VideoConnectionState.HIDDEN -> "loader_hidden"
                        },
                    ),
                )

                val message = when (state) {
                    VideoConnectionState.SLOW_INTERNET -> stringResource(R.string.player_slow_internet)
                    VideoConnectionState.NO_INTERNET -> stringResource(R.string.player_no_internet)
                    else -> null
                }

                if (message != null) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = message,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontWeight = FontWeight.Medium,
                            letterSpacing = 0.15.sp,
                        ),
                        color = if (state == VideoConnectionState.NO_INTERNET) {
                            Color.White
                        } else {
                            KinoGoldLight
                        },
                        textAlign = TextAlign.Center,
                        modifier = Modifier.testTag(
                            if (state == VideoConnectionState.NO_INTERNET) {
                                "player_no_internet_message"
                            } else {
                                "player_slow_internet_message"
                            },
                        ),
                    )
                }
            }
        }
    }
}
