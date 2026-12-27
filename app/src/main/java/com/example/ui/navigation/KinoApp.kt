package com.example.ui.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ui.components.KinoBottomBar
import com.example.ui.components.KinoNavRail
import com.example.ui.components.PreferencesBottomSheet
import com.example.ui.components.TasteProfileSheet
import com.example.ui.screens.DiscoverScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.MovieDetailScreen
import com.example.ui.screens.PlayerScreen
import com.example.ui.screens.WatchlistScreen
import com.example.ui.state.KinoViewModel

@Composable
fun KinoApp(viewModel: KinoViewModel = viewModel()) {
    val navController = rememberNavController()
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    val showChrome = currentRoute in setOf(KinoRoutes.HOME, KinoRoutes.DISCOVER, KinoRoutes.WATCHLIST)

    LaunchedEffect(viewModel) {
        viewModel.events.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    val navigateTopLevel: (String) -> Unit = { route ->
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        val useNavRail = maxWidth >= 600.dp

        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            bottomBar = {
                if (showChrome && !useNavRail) {
                    KinoBottomBar(
                        currentRoute = currentRoute,
                        onNavigate = navigateTopLevel,
                    )
                }
            },
        ) { innerPadding ->
            Row(modifier = Modifier.fillMaxSize()) {
                if (showChrome && useNavRail) {
                    KinoNavRail(
                        currentRoute = currentRoute,
                        onNavigate = navigateTopLevel,
                    )
                }

                Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                    NavHost(
                        navController = navController,
                        startDestination = KinoRoutes.HOME,
                    ) {
                        composable(KinoRoutes.HOME) {
                            HomeScreen(
                                state = state,
                                onMovieClick = { id -> navController.navigate(KinoRoutes.detail(id)) },
                                onPlayMovie = { id -> navController.navigate(KinoRoutes.player(id)) },
                                onToggleWatchlist = viewModel::toggleWatchlist,
                                onRemoveProgress = viewModel::removeProgress,
                                onOpenDiscover = { navigateTopLevel(KinoRoutes.DISCOVER) },
                                onOpenPreferences = { viewModel.setPreferencesSheetVisible(true) },
                                onOpenTastePicker = { viewModel.setTastePickerVisible(true) },
                                contentPadding = if (useNavRail) PaddingValues(0.dp) else innerPadding,
                            )
                        }

                        composable(KinoRoutes.DISCOVER) {
                            DiscoverScreen(
                                state = state,
                                onQueryChange = viewModel::updateSearchQuery,
                                onSelectGenre = viewModel::selectGenre,
                                onClearFilters = viewModel::clearFilters,
                                onMovieClick = { id -> navController.navigate(KinoRoutes.detail(id)) },
                                onPlayMovie = { id -> navController.navigate(KinoRoutes.player(id)) },
                                onOpenTastePicker = { viewModel.setTastePickerVisible(true) },
                                contentPadding = if (useNavRail) PaddingValues(0.dp) else innerPadding,
                            )
                        }

                        composable(KinoRoutes.WATCHLIST) {
                            WatchlistScreen(
                                state = state,
                                onMovieClick = { id -> navController.navigate(KinoRoutes.detail(id)) },
                                onPlayMovie = { id -> navController.navigate(KinoRoutes.player(id)) },
                                onRemoveProgress = viewModel::removeProgress,
                                onExploreCatalog = { navigateTopLevel(KinoRoutes.DISCOVER) },
                                onOpenPreferences = { viewModel.setPreferencesSheetVisible(true) },
                                contentPadding = if (useNavRail) PaddingValues(0.dp) else innerPadding,
                            )
                        }

                        composable(
                            route = KinoRoutes.DETAIL,
                            arguments = listOf(navArgument("movieId") { type = NavType.StringType }),
                        ) { entry ->
                            val movieId = entry.arguments?.getString("movieId").orEmpty()
                            val movie = viewModel.movieById(movieId) ?: state.spotlight
                            MovieDetailScreen(
                                movie = movie,
                                isSaved = state.isSaved(movie.id),
                                progress = state.progressFor(movie.id),
                                relatedMovies = viewModel.relatedMovies(movie),
                                watchlistIds = state.watchlistIds,
                                progressByMovieId = state.progressByMovieId,
                                onBack = { navController.popBackStack() },
                                onPlay = { startFromZero ->
                                    navController.navigate(KinoRoutes.player(movie.id, startFromZero))
                                },
                                onToggleWatchlist = { viewModel.toggleWatchlist(movie.id) },
                                onOpenRelated = { relId -> navController.navigate(KinoRoutes.detail(relId)) },
                            )
                        }

                        composable(
                            route = KinoRoutes.PLAYER,
                            arguments = listOf(
                                navArgument("movieId") { type = NavType.StringType },
                                navArgument("startFromZero") {
                                    type = NavType.BoolType
                                    defaultValue = false
                                },
                            ),
                        ) { entry ->
                            val movieId = entry.arguments?.getString("movieId").orEmpty()
                            val startFromZero = entry.arguments?.getBoolean("startFromZero") ?: false
                            val movie = viewModel.movieById(movieId) ?: state.spotlight
                            val savedProgress = state.progressFor(movie.id)
                            val initialPos = if (!startFromZero && savedProgress != null && !savedProgress.isCompleted) {
                                savedProgress.positionMs
                            } else {
                                0L
                            }
                            val nextMovie = viewModel.relatedMovies(movie).firstOrNull()

                            PlayerScreen(
                                movie = movie,
                                initialPositionMs = initialPos,
                                nextMovie = nextMovie,
                                settings = state.settings,
                                onSaveProgress = { pos, dur -> viewModel.savePlaybackProgress(movie.id, pos, dur) },
                                onPlayNext = { nextId ->
                                    navController.navigate(KinoRoutes.player(nextId, startFromZero = true)) {
                                        popUpTo(KinoRoutes.PLAYER) { inclusive = true }
                                    }
                                },
                                onBack = { navController.popBackStack() },
                            )
                        }
                    }
                }
            }
        }

        if (state.showPreferencesSheet) {
            PreferencesBottomSheet(
                settings = state.settings,
                hasHistory = state.historyItems.isNotEmpty(),
                onDismiss = { viewModel.setPreferencesSheetVisible(false) },
                onToggleAutoplay = viewModel::setAutoplayNext,
                onToggleHighQuality = viewModel::setPreferHighQuality,
                onToggleCaptions = viewModel::setCaptionsEnabled,
                onToggleHaptics = viewModel::setHapticsEnabled,
                onOpenTastePicker = {
                    viewModel.setPreferencesSheetVisible(false)
                    viewModel.setTastePickerVisible(true)
                },
                onClearHistory = viewModel::clearHistory,
            )
        }

        if (state.showTastePickerSheet) {
            TasteProfileSheet(
                tasteProfile = state.tasteProfile,
                onSaveGenres = viewModel::savePreferredGenres,
                onDismiss = { viewModel.setTastePickerVisible(false) },
            )
        }
    }
}
