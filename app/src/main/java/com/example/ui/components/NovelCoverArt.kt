package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.OfflinePin
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.CoverMotif
import com.example.data.model.Novel

/**
 * Lightweight, zero-data editorial hardcover jacket rendered cleanly with Compose Canvas.
 * Matches Kino's Velvet Midnight Cinema aesthetic and loads instantly offline.
 */
@Composable
fun NovelCoverArt(
    novel: Novel,
    modifier: Modifier = Modifier,
    isOffline: Boolean = false,
    compact: Boolean = false,
) {
    val topColor = Color(novel.coverPalette.topHex)
    val bottomColor = Color(novel.coverPalette.bottomHex)
    val accent = Color(novel.coverPalette.accentHex)
    val textColor = Color(novel.coverPalette.textHex)

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = bottomColor,
        border = BorderStroke(0.85.dp, accent.copy(alpha = 0.35f)),
        modifier = modifier.aspectRatio(0.68f),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(topColor, bottomColor),
                    ),
                ),
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height

                // Hairline inner editorial border
                drawRect(
                    color = accent.copy(alpha = 0.22f),
                    topLeft = Offset(w * 0.06f, h * 0.045f),
                    size = androidx.compose.ui.geometry.Size(w * 0.88f, h * 0.91f),
                    style = Stroke(width = 1.dp.toPx()),
                )

                // Soft atmospheric motif glow
                when (novel.coverMotif) {
                    CoverMotif.LANTERN -> {
                        val center = Offset(w * 0.5f, h * 0.64f)
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(accent.copy(alpha = 0.38f), Color.Transparent),
                                center = center,
                                radius = w * 0.48f,
                            ),
                            center = center,
                            radius = w * 0.48f,
                        )
                        drawCircle(
                            color = accent.copy(alpha = 0.55f),
                            center = center,
                            radius = w * 0.14f,
                            style = Stroke(width = 1.5.dp.toPx()),
                        )
                        drawLine(
                            color = accent.copy(alpha = 0.4f),
                            start = Offset(w * 0.5f, h * 0.44f),
                            end = Offset(w * 0.5f, h * 0.52f),
                            strokeWidth = 1.5.dp.toPx(),
                        )
                    }
                    CoverMotif.CALDERA -> {
                        val center = Offset(w * 0.5f, h * 0.72f)
                        listOf(0.42f, 0.30f, 0.18f).forEachIndexed { i, r ->
                            drawCircle(
                                color = accent.copy(alpha = 0.22f + i * 0.12f),
                                center = center,
                                radius = w * r,
                                style = Stroke(width = 1.4.dp.toPx()),
                            )
                        }
                    }
                    CoverMotif.PRISM -> {
                        val path = Path().apply {
                            moveTo(w * 0.5f, h * 0.48f)
                            lineTo(w * 0.76f, h * 0.78f)
                            lineTo(w * 0.24f, h * 0.78f)
                            close()
                        }
                        drawPath(path, color = accent.copy(alpha = 0.18f))
                        drawPath(path, color = accent.copy(alpha = 0.6f), style = Stroke(width = 1.5.dp.toPx()))
                        drawLine(
                            color = accent.copy(alpha = 0.38f),
                            start = Offset(w * 0.12f, h * 0.66f),
                            end = Offset(w * 0.88f, h * 0.60f),
                            strokeWidth = 1.2.dp.toPx(),
                        )
                    }
                    CoverMotif.HORIZON -> {
                        val y = h * 0.68f
                        drawLine(
                            color = accent.copy(alpha = 0.55f),
                            start = Offset(w * 0.14f, y),
                            end = Offset(w * 0.86f, y),
                            strokeWidth = 1.5.dp.toPx(),
                        )
                        drawLine(
                            color = accent.copy(alpha = 0.3f),
                            start = Offset(w * 0.26f, y + h * 0.08f),
                            end = Offset(w * 0.74f, y + h * 0.08f),
                            strokeWidth = 1.dp.toPx(),
                        )
                        drawCircle(
                            color = accent.copy(alpha = 0.28f),
                            center = Offset(w * 0.5f, y),
                            radius = w * 0.2f,
                        )
                    }
                    CoverMotif.MOUNTAIN -> {
                        val ridge = Path().apply {
                            moveTo(w * 0.1f, h * 0.80f)
                            lineTo(w * 0.38f, h * 0.55f)
                            lineTo(w * 0.55f, h * 0.66f)
                            lineTo(w * 0.72f, h * 0.50f)
                            lineTo(w * 0.90f, h * 0.80f)
                            close()
                        }
                        drawPath(ridge, color = accent.copy(alpha = 0.2f))
                        drawPath(ridge, color = accent.copy(alpha = 0.55f), style = Stroke(width = 1.4.dp.toPx()))
                    }
                    CoverMotif.ORBIT -> {
                        val center = Offset(w * 0.5f, h * 0.66f)
                        drawCircle(
                            color = accent.copy(alpha = 0.25f),
                            center = center,
                            radius = w * 0.19f,
                        )
                        drawOval(
                            color = accent.copy(alpha = 0.55f),
                            topLeft = Offset(w * 0.16f, h * 0.58f),
                            size = androidx.compose.ui.geometry.Size(w * 0.68f, h * 0.16f),
                            style = Stroke(width = 1.3.dp.toPx()),
                        )
                    }
                    CoverMotif.COMPASS -> {
                        val center = Offset(w * 0.5f, h * 0.66f)
                        val r = w * 0.24f
                        drawCircle(
                            color = accent.copy(alpha = 0.52f),
                            center = center,
                            radius = r,
                            style = Stroke(width = 1.4.dp.toPx()),
                        )
                        drawCircle(
                            color = accent.copy(alpha = 0.25f),
                            center = center,
                            radius = r * 0.62f,
                            style = Stroke(width = 1.dp.toPx()),
                        )
                        val needle = Path().apply {
                            moveTo(center.x, center.y - r * 1.15f)
                            lineTo(center.x + r * 0.18f, center.y)
                            lineTo(center.x, center.y + r * 1.15f)
                            lineTo(center.x - r * 0.18f, center.y)
                            close()
                        }
                        drawPath(needle, color = accent.copy(alpha = 0.28f))
                        drawPath(needle, color = accent.copy(alpha = 0.7f), style = Stroke(width = 1.2.dp.toPx()))
                    }
                    CoverMotif.BAOBAB -> {
                        val trunk = Path().apply {
                            moveTo(w * 0.36f, h * 0.84f)
                            lineTo(w * 0.43f, h * 0.62f)
                            lineTo(w * 0.57f, h * 0.62f)
                            lineTo(w * 0.64f, h * 0.84f)
                            close()
                        }
                        drawPath(trunk, color = accent.copy(alpha = 0.22f))
                        drawPath(trunk, color = accent.copy(alpha = 0.58f), style = Stroke(width = 1.4.dp.toPx()))
                        drawOval(
                            color = accent.copy(alpha = 0.38f),
                            topLeft = Offset(w * 0.18f, h * 0.49f),
                            size = androidx.compose.ui.geometry.Size(w * 0.64f, h * 0.16f),
                            style = Stroke(width = 1.3.dp.toPx()),
                        )
                    }
                    CoverMotif.RIFT -> {
                        val crack = Path().apply {
                            moveTo(w * 0.20f, h * 0.80f)
                            lineTo(w * 0.44f, h * 0.67f)
                            lineTo(w * 0.50f, h * 0.72f)
                            lineTo(w * 0.64f, h * 0.56f)
                            lineTo(w * 0.82f, h * 0.48f)
                        }
                        drawPath(crack, color = accent.copy(alpha = 0.72f), style = Stroke(width = 1.8.dp.toPx()))
                        listOf(0.56f, 0.66f, 0.76f).forEach { yf ->
                            drawLine(
                                color = accent.copy(alpha = 0.22f),
                                start = Offset(w * 0.14f, h * yf),
                                end = Offset(w * 0.86f, h * yf),
                                strokeWidth = 1.dp.toPx(),
                            )
                        }
                    }
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(if (compact) 12.dp else 16.dp),
                verticalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = novel.primaryGenre.uppercase(),
                        style = MaterialTheme.typography.labelSmall.copy(
                            letterSpacing = 1.1.sp,
                            fontSize = if (compact) 9.sp else 10.sp,
                        ),
                        color = accent,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                    if (isOffline) {
                        Icon(
                            imageVector = Icons.Rounded.OfflinePin,
                            contentDescription = stringResource(R.string.novel_offline_badge),
                            tint = accent,
                            modifier = Modifier.size(if (compact) 14.dp else 16.dp),
                        )
                    }
                }

                Spacer(modifier = Modifier.height(if (compact) 4.dp else 8.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = novel.title,
                        style = (if (compact) MaterialTheme.typography.titleSmall else MaterialTheme.typography.titleLarge).copy(
                            fontWeight = FontWeight.Bold,
                            lineHeight = if (compact) 18.sp else 24.sp,
                        ),
                        color = textColor,
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.32f)
                            .height(1.dp)
                            .clip(RoundedCornerShape(1.dp))
                            .background(accent.copy(alpha = 0.7f)),
                    )
                    Text(
                        text = novel.author,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = if (compact) 10.sp else 11.sp,
                        ),
                        color = textColor.copy(alpha = 0.82f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}
