package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.model.Movie

@Composable
fun MovieArtwork(
    movie: Movie,
    modifier: Modifier = Modifier,
    useBackdrop: Boolean = false,
    contentDescription: String? = movie.title,
    contentScale: ContentScale = ContentScale.Crop,
    showFallbackTitle: Boolean = true,
) {
    val localRes = if (useBackdrop) movie.backdropRes ?: movie.posterRes else movie.posterRes ?: movie.backdropRes
    val inspectionMode = LocalInspectionMode.current
    var isLoading by remember(movie.id, localRes, movie.artworkUrl) {
        mutableStateOf(!inspectionMode && (localRes != null || movie.artworkUrl != null))
    }

    Box(
        modifier = modifier.background(
            brush = Brush.linearGradient(
                colors = listOf(movie.gradientStart, movie.gradientEnd),
            ),
        ),
    ) {
        if (localRes != null) {
            val previewPainter = if (inspectionMode) painterResource(localRes) else null
            AsyncImage(
                model = localRes,
                contentDescription = contentDescription,
                placeholder = previewPainter,
                error = previewPainter,
                onSuccess = { isLoading = false },
                onError = { isLoading = false },
                contentScale = contentScale,
                modifier = Modifier.fillMaxSize(),
            )
            if (isLoading) {
                ShimmerBox(modifier = Modifier.fillMaxSize())
            }
        } else {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                movie.gradientStart.copy(alpha = 0.9f),
                                movie.gradientEnd,
                            ),
                        ),
                    ),
                contentAlignment = Alignment.Center,
            ) {
                if (showFallbackTitle) {
                    Text(
                        text = movie.title,
                        style = MaterialTheme.typography.headlineMedium,
                        color = Color.White.copy(alpha = 0.16f),
                        textAlign = TextAlign.Center,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(16.dp),
                    )
                } else {
                    Icon(
                        imageVector = Icons.Rounded.Movie,
                        contentDescription = null,
                        tint = Color.White.copy(alpha = 0.22f),
                        modifier = Modifier.size(32.dp),
                    )
                }
            }

            if (movie.artworkUrl != null) {
                AsyncImage(
                    model = movie.artworkUrl,
                    contentDescription = contentDescription,
                    onSuccess = { isLoading = false },
                    onError = { isLoading = false },
                    contentScale = contentScale,
                    modifier = Modifier.fillMaxSize(),
                )
                if (isLoading) {
                    ShimmerBox(modifier = Modifier.fillMaxSize())
                }
            }
        }
    }
}
