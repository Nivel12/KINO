package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Casino
import androidx.compose.material.icons.rounded.DataSaverOn
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.Movie
import com.example.ui.components.ContinueWatchingCard
import com.example.ui.components.MovieArtwork
import com.example.ui.components.PosterCard
import com.example.ui.components.QuickReelCard
import com.example.ui.components.RatingInline
import com.example.ui.components.RecommendedMovieCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.SpotlightHeroCard
import com.example.ui.components.TasteSetupBanner
import com.example.ui.state.KinoUiState
import androidx.compose.material3.TextButton

@Composable
fun HomeScreen(
    state: KinoUiState,
    onMovieClick: (String) -> Unit,
    onPlayMovie: (String) -> Unit,
    onToggleWatchlist: (String) -> Unit,
    onRemoveProgress: (String) -> Unit,
    onOpenDiscover: () -> Unit,
    onOpenPreferences: () -> Unit,
    onOpenTastePicker: () -> Unit,
    onSurpriseMe: () -> Unit = {},
    onPreviewMovie: (Movie) -> Unit = {},
    onOpenAi: () -> Unit = {},
    contentPadding: PaddingValues,
    modifier: Modifier = Modifier,
) {
    val listState = rememberLazyListState()
    val showSolidHeader by remember {
        derivedStateOf {
            listState.firstVisibleItemIndex > 0 || listState.firstVisibleItemScrollOffset > 140
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        LazyColumn(
            state = listState,
            contentPadding = PaddingValues(bottom = contentPadding.calculateBottomPadding() + 28.dp),
            modifier = Modifier
                .fillMaxSize()
                .testTag("home_feed"),
        ) {
            item(key = "spotlight") {
                SpotlightHeroCard(
                    movie = state.spotlight,
                    isSaved = state.isSaved(state.spotlight.id),
                    progress = state.progressFor(state.spotlight.id),
                    onWatchClick = { onPlayMovie(state.spotlight.id) },
                    onToggleSave = { onToggleWatchlist(state.spotlight.id) },
                    onDetailsClick = { onMovieClick(state.spotlight.id) },
                )
            }

            if (state.continueWatching.isNotEmpty()) {
                item(key = "continue_section") {
                    Spacer(modifier = Modifier.height(14.dp))
                    SectionHeader(
                        title = stringResource(R.string.section_continue_watching),
                        subtitle = "${state.continueWatching.size}",
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 20.dp),
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        items(state.continueWatching, key = { it.movie.id }) { item ->
                            ContinueWatchingCard(
                                item = item,
                                onPlayClick = { onPlayMovie(item.movie.id) },
                                onRemoveClick = { onRemoveProgress(item.movie.id) },
                            )
                        }
                    }
                }
            }

            item(key = "recommended_for_you") {
                Spacer(modifier = Modifier.height(22.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 20.dp, end = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .width(3.dp)
                                .height(18.dp)
                                .clip(RoundedCornerShape(2.dp))
                                .background(MaterialTheme.colorScheme.secondary),
                        )
                        Text(
                            text = stringResource(R.string.section_recommended_for_you),
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onBackground,
                        )
                    }
                    TextButton(
                        onClick = onOpenTastePicker,
                        modifier = Modifier.testTag("home_tune_taste_button"),
                    ) {
                        Text(
                            text = stringResource(R.string.action_tune_taste),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.secondary,
                        )
                    }
                }

                if (!state.hasPersonalizationSignal) {
                    Spacer(modifier = Modifier.height(6.dp))
                    TasteSetupBanner(onChooseGenres = onOpenTastePicker)
                    Spacer(modifier = Modifier.height(14.dp))
                } else {
                    if (state.tasteProfile.topGenres.isNotEmpty()) {
                        Text(
                            text = "Tailored to ${state.tasteProfile.topGenres.joinToString(" • ") { it.label }}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 20.dp),
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                }

                LazyRow(
                    contentPadding = PaddingValues(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    modifier = Modifier.testTag("recommended_carousel"),
                ) {
                    items(state.recommendations, key = { "rec_${it.movie.id}" }) { rec ->
                        RecommendedMovieCard(
                            item = rec,
                            isSaved = state.isSaved(rec.movie.id),
                            onClick = { onMovieClick(rec.movie.id) },
                            onPlayClick = { onPlayMovie(rec.movie.id) },
                        )
                    }
                }
            }

            if (state.popularThisWeek.isNotEmpty()) {
                item(key = "popular_this_week") {
                    Spacer(modifier = Modifier.height(24.dp))
                    SectionHeader(
                        title = stringResource(R.string.section_popular_week),
                        subtitle = "${state.popularThisWeek.size} picks",
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 20.dp),
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                        modifier = Modifier.testTag("popular_week_carousel"),
                    ) {
                        items(state.popularThisWeek, key = { "pop_${it.id}" }) { movie ->
                            PosterCard(
                                movie = movie,
                                isSaved = state.isSaved(movie.id),
                                progress = state.progressFor(movie.id),
                                onClick = { onMovieClick(movie.id) },
                                onLongClick = { onPreviewMovie(movie) },
                            )
                        }
                    }
                }
            }

            if (state.trendingFilms.isNotEmpty()) {
                item(key = "trending_now") {
                    Spacer(modifier = Modifier.height(24.dp))
                    SectionHeader(
                        title = stringResource(R.string.section_trending),
                        subtitle = "${state.trendingFilms.size} films",
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 20.dp),
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                        modifier = Modifier.testTag("trending_carousel"),
                    ) {
                        items(state.trendingFilms, key = { "trend_${it.id}" }) { movie ->
                            PosterCard(
                                movie = movie,
                                isSaved = state.isSaved(movie.id),
                                progress = state.progressFor(movie.id),
                                onClick = { onMovieClick(movie.id) },
                                onLongClick = { onPreviewMovie(movie) },
                            )
                        }
                    }
                }
            }

            if (state.newReleases.isNotEmpty()) {
                item(key = "new_releases") {
                    Spacer(modifier = Modifier.height(24.dp))
                    SectionHeader(
                        title = stringResource(R.string.section_new_releases),
                        subtitle = "${state.newReleases.size} titles",
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 20.dp),
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                        modifier = Modifier.testTag("new_releases_carousel"),
                    ) {
                        items(state.newReleases, key = { "new_${it.id}" }) { movie ->
                            QuickReelCard(
                                movie = movie,
                                onClick = { onMovieClick(movie.id) },
                            )
                        }
                    }
                }
            }

            item(key = "open_cinema_originals") {
                Spacer(modifier = Modifier.height(24.dp))
                SectionHeader(
                    title = stringResource(R.string.section_blender_originals),
                    subtitle = "${state.openCinemaOriginals.size} films",
                )
                Spacer(modifier = Modifier.height(12.dp))
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    items(state.openCinemaOriginals, key = { it.id }) { movie ->
                        PosterCard(
                            movie = movie,
                            isSaved = state.isSaved(movie.id),
                            progress = state.progressFor(movie.id),
                            onClick = { onMovieClick(movie.id) },
                        )
                    }
                }
            }

            item(key = "top_rated_ranked") {
                Spacer(modifier = Modifier.height(28.dp))
                SectionHeader(
                    title = stringResource(R.string.section_top_rated),
                    subtitle = "Top 5",
                )
                Spacer(modifier = Modifier.height(12.dp))
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(20.dp),
                ) {
                    itemsIndexed(state.topRated.take(5), key = { _, m -> "rank_${m.id}" }) { index, movie ->
                        RankedPosterCard(
                            rank = index + 1,
                            movie = movie,
                            onClick = { onMovieClick(movie.id) },
                        )
                    }
                }
            }

            item(key = "quick_reels") {
                Spacer(modifier = Modifier.height(28.dp))
                SectionHeader(
                    title = stringResource(R.string.section_short_escapes),
                    subtitle = "Under 2m",
                )
                Spacer(modifier = Modifier.height(12.dp))
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    items(state.quickReels, key = { "reel_${it.id}" }) { movie ->
                        QuickReelCard(
                            movie = movie,
                            onClick = { onMovieClick(movie.id) },
                        )
                    }
                }
            }

            item(key = "scifi_surreal") {
                Spacer(modifier = Modifier.height(28.dp))
                SectionHeader(
                    title = stringResource(R.string.section_scifi_thrillers),
                )
                Spacer(modifier = Modifier.height(12.dp))
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    items(state.sciFiAndSurreal, key = { "scifi_${it.id}" }) { movie ->
                        PosterCard(
                            movie = movie,
                            isSaved = state.isSaved(movie.id),
                            progress = state.progressFor(movie.id),
                            onClick = { onMovieClick(movie.id) },
                        )
                    }
                }
            }

            item(key = "now_streaming") {
                Spacer(modifier = Modifier.height(28.dp))
                SectionHeader(
                    title = stringResource(R.string.section_now_streaming),
                    subtitle = "Documentaries",
                )
                Spacer(modifier = Modifier.height(12.dp))
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    items(state.documentaries, key = { "doc_${it.id}" }) { movie ->
                        QuickReelCard(
                            movie = movie,
                            onClick = { onMovieClick(movie.id) },
                        )
                    }
                }
            }
        }

        // Floating editorial header bar
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.TopCenter),
        ) {
            AnimatedVisibility(
                visible = showSolidHeader,
                enter = fadeIn(),
                exit = fadeOut(),
            ) {
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(MaterialTheme.colorScheme.background.copy(alpha = 0.92f)),
                )
            }
            if (!showSolidHeader) {
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    Color.Black.copy(alpha = 0.65f),
                                    Color.Transparent,
                                ),
                            ),
                        ),
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary),
                    )
                    Text(
                        text = "KINO",
                        style = MaterialTheme.typography.titleLarge.copy(
                            letterSpacing = 3.2.sp,
                            fontWeight = FontWeight.Bold,
                        ),
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (state.settings.dataSaverEnabled) {
                        Surface(
                            onClick = onOpenPreferences,
                            shape = RoundedCornerShape(999.dp),
                            color = MaterialTheme.colorScheme.secondary.copy(alpha = 0.2f),
                            border = BorderStroke(
                                width = 1.dp,
                                color = MaterialTheme.colorScheme.secondary.copy(alpha = 0.65f),
                            ),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("home_data_saver_badge"),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.DataSaverOn,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.secondary,
                                    modifier = Modifier.size(14.dp),
                                )
                                Text(
                                    text = stringResource(R.string.badge_data_saver),
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        letterSpacing = 0.8.sp,
                                        fontWeight = FontWeight.SemiBold,
                                    ),
                                    color = MaterialTheme.colorScheme.secondary,
                                )
                            }
                        }
                    }
                    IconButton(
                        onClick = onOpenAi,
                        modifier = Modifier.testTag("home_ai_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = stringResource(R.string.ai_open_cd),
                            tint = MaterialTheme.colorScheme.secondary,
                        )
                    }
                    IconButton(
                        onClick = onSurpriseMe,
                        modifier = Modifier.testTag("home_surprise_me_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Casino,
                            contentDescription = stringResource(R.string.action_surprise_me),
                            tint = MaterialTheme.colorScheme.secondary,
                        )
                    }
                    IconButton(
                        onClick = onOpenDiscover,
                        modifier = Modifier.testTag("home_search_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = stringResource(R.string.cd_search_movies),
                            tint = MaterialTheme.colorScheme.onBackground,
                        )
                    }
                    IconButton(
                        onClick = onOpenPreferences,
                        modifier = Modifier.testTag("home_settings_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Tune,
                            contentDescription = stringResource(R.string.cd_open_settings),
                            tint = MaterialTheme.colorScheme.onBackground,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun RankedPosterCard(
    rank: Int,
    movie: Movie,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .width(164.dp)
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .testTag("ranked_card_${movie.id}"),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Bottom,
        ) {
            Spacer(modifier = Modifier.width(34.dp))
            Column(modifier = Modifier.weight(1f)) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    border = BorderStroke(0.75.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(0.7f),
                ) {
                    MovieArtwork(
                        movie = movie,
                        useBackdrop = false,
                        modifier = Modifier.fillMaxSize(),
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = movie.title,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onBackground,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                RatingInline(rating = movie.rating)
            }
        }

        // Overlapping bold editorial numeral
        Text(
            text = "$rank",
            style = MaterialTheme.typography.displayLarge.copy(
                fontSize = 68.sp,
                lineHeight = 68.sp,
                fontWeight = FontWeight.Bold,
            ),
            color = MaterialTheme.colorScheme.secondary.copy(alpha = 0.92f),
            modifier = Modifier
                .align(Alignment.BottomStart)
                .offset(x = 2.dp, y = (-30).dp),
        )
    }
}
