package com.example.ui.navigation

import android.content.ContextWrapper
import android.content.res.Configuration
import android.content.res.Resources
import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.ExitTransition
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
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.data.model.AppLanguage
import com.example.ui.components.KinoBottomBar
import com.example.ui.components.KinoNavRail
import com.example.ui.components.MoviePreviewSheet
import com.example.ui.components.PreferencesBottomSheet
import com.example.ui.components.TasteProfileSheet
import com.example.ui.components.TitleRequestSheet
import com.example.ui.screens.AdminScreen
import com.example.ui.screens.AiConciergeScreen
import com.example.ui.screens.DiscoverScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LaunchScreen
import com.example.ui.screens.MovieDetailScreen
import com.example.ui.screens.NovelDetailScreen
import com.example.ui.screens.NovelsScreen
import com.example.ui.screens.PlayerScreen
import com.example.ui.screens.PrivacyNoticeScreen
import com.example.ui.screens.ReaderScreen
import com.example.ui.screens.WatchPartyModeration
import com.example.ui.screens.WatchPartyScreen
import com.example.ui.screens.WatchlistScreen
import com.example.ui.state.AiConciergeViewModel
import com.example.ui.state.KinoViewModel
import com.example.util.LaunchStatePrefs
import java.util.Locale
import kotlinx.coroutines.launch

@Composable
fun KinoApp(
    initialDeepLink: String? = null,
    onDeepLinkConsumed: () -> Unit = {},
    viewModel: KinoViewModel = viewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LocalizedKinoContent(language = state.settings.appLanguage) {
        val navController = rememberNavController()
        val snackbarHostState = remember { SnackbarHostState() }
        val coroutineScope = rememberCoroutineScope()
        val backStackEntry by navController.currentBackStackEntryAsState()
        val currentRoute = backStackEntry?.destination?.route
        val context = LocalContext.current
        val isFirstLaunch = remember(context) { LaunchStatePrefs.isFirstLaunch(context) }
        var showLaunchScreen by rememberSaveable { mutableStateOf(true) }

        val showChrome = currentRoute in setOf(
            KinoRoutes.HOME,
            KinoRoutes.DISCOVER,
            KinoRoutes.NOVELS,
            KinoRoutes.WATCHLIST,
        )

        LaunchedEffect(viewModel) {
            viewModel.events.collect { message ->
                snackbarHostState.showSnackbar(message)
            }
        }

        // Route incoming kino://party/<code>?movie=<id> deep links straight into Watch Party
        LaunchedEffect(initialDeepLink) {
            val link = initialDeepLink ?: return@LaunchedEffect
            val parsedUri = runCatching { Uri.parse(link) }.getOrNull()
            if (parsedUri != null && parsedUri.scheme == "kino" && parsedUri.host == "party") {
                val code = WatchPartyModeration.parseRoomCodeInput(parsedUri.lastPathSegment.orEmpty()).orEmpty()
                val movieId = parsedUri.getQueryParameter("movie")
                    ?.takeIf { viewModel.movieById(it) != null }
                    ?: state.spotlight.id
                showLaunchScreen = false
                navController.navigate(KinoRoutes.watchParty(movieId, code))
                onDeepLinkConsumed()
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

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxSize(),
                    ) {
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
                                    onSurpriseMe = {
                                        val pick = viewModel.pickSurpriseMovie()
                                        navController.navigate(KinoRoutes.detail(pick.id))
                                    },
                                    onPreviewMovie = viewModel::showPreview,
                                    onOpenAi = { navController.navigate(KinoRoutes.AI_CONCIERGE) },
                                    contentPadding = if (useNavRail) PaddingValues(0.dp) else innerPadding,
                                )
                            }

                            composable(KinoRoutes.DISCOVER) {
                                DiscoverScreen(
                                    state = state,
                                    onQueryChange = viewModel::updateSearchQuery,
                                    onSubmitSearch = viewModel::submitSearchQuery,
                                    onRemoveRecentSearch = viewModel::removeRecentSearch,
                                    onClearRecentSearches = viewModel::clearRecentSearches,
                                    onSelectGenre = viewModel::selectGenre,
                                    onClearFilters = viewModel::clearFilters,
                                    onMovieClick = { id -> navController.navigate(KinoRoutes.detail(id)) },
                                    onPlayMovie = { id -> navController.navigate(KinoRoutes.player(id)) },
                                    onOpenTastePicker = { viewModel.setTastePickerVisible(true) },
                                    contentPadding = if (useNavRail) PaddingValues(0.dp) else innerPadding,
                                )
                            }

                            composable(KinoRoutes.NOVELS) {
                                NovelsScreen(
                                    state = state,
                                    onQueryChange = viewModel::updateNovelSearchQuery,
                                    onSelectGenre = viewModel::selectNovelGenre,
                                    onClearFilters = viewModel::clearNovelFilters,
                                    onNovelClick = { id -> navController.navigate(KinoRoutes.novelDetail(id)) },
                                    onContinueReading = { id, ch -> navController.navigate(KinoRoutes.reader(id, ch)) },
                                    onSearchFreeLibrary = viewModel::searchFreeLibrary,
                                    onSelectFreeSource = viewModel::selectFreeLibrarySource,
                                    onSelectFreeTopic = viewModel::selectFreeLibraryTopic,
                                    onLoadMoreFreeLibrary = viewModel::loadMoreFreeLibrary,
                                    onImportLocalEbook = { uri ->
                                        viewModel.importLocalEbook(uri) { novelId ->
                                            navController.navigate(KinoRoutes.novelDetail(novelId))
                                        }
                                    },
                                    onOpenFreeBook = { item ->
                                        viewModel.openOrDownloadFreeBook(item) { novelId ->
                                            navController.navigate(KinoRoutes.novelDetail(novelId))
                                        }
                                    },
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
                                    reaction = state.reactionFor(movie.id),
                                    downloadedInfo = state.downloadedVideos[movie.id],
                                    downloadProgress = state.downloadProgressFor(movie.id),
                                    relatedMovies = viewModel.relatedMovies(movie),
                                    watchlistIds = state.watchlistIds,
                                    progressByMovieId = state.progressByMovieId,
                                    onBack = { navController.popBackStack() },
                                    onPlay = { startFromZero ->
                                        navController.navigate(KinoRoutes.player(movie.id, startFromZero))
                                    },
                                    onToggleWatchlist = { viewModel.toggleWatchlist(movie.id) },
                                    onToggleReaction = { target -> viewModel.toggleMovieReaction(movie.id, target) },
                                    onDownloadClick = { viewModel.downloadMovie(movie) },
                                    onRemoveDownload = { viewModel.cancelOrRemoveDownload(movie.id) },
                                    onExportToDevice = { uri -> viewModel.exportMovieToUri(movie, uri) },
                                    onOpenWatchParty = { navController.navigate(KinoRoutes.watchParty(movie.id)) },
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
                                val offlinePath = remember(movie.id, state.downloadedVideos) {
                                    viewModel.localVideoPath(movie.id)
                                }

                                PlayerScreen(
                                    movie = movie,
                                    initialPositionMs = initialPos,
                                    nextMovie = nextMovie,
                                    settings = state.settings,
                                    onToggleDataSaver = viewModel::setDataSaverEnabled,
                                    onSaveProgress = { pos, dur -> viewModel.savePlaybackProgress(movie.id, pos, dur) },
                                    onPlayNext = { nextId ->
                                        navController.navigate(KinoRoutes.player(nextId, startFromZero = true)) {
                                            popUpTo(KinoRoutes.PLAYER) { inclusive = true }
                                        }
                                    },
                                    onBack = { navController.popBackStack() },
                                    localVideoPath = offlinePath,
                                )
                            }

                            composable(
                                route = KinoRoutes.WATCH_PARTY,
                                arguments = listOf(
                                    navArgument("movieId") { type = NavType.StringType },
                                    navArgument("code") {
                                        type = NavType.StringType
                                        defaultValue = ""
                                    },
                                ),
                            ) { entry ->
                                val movieId = entry.arguments?.getString("movieId").orEmpty()
                                val initialCode = entry.arguments?.getString("code").orEmpty()
                                val movie = viewModel.movieById(movieId) ?: state.spotlight
                                WatchPartyScreen(
                                    movie = movie,
                                    initialCode = initialCode.takeIf { it.isNotBlank() },
                                    onBack = { navController.popBackStack() },
                                    onPlayMovie = { id -> navController.navigate(KinoRoutes.player(id)) },
                                    onShowMessage = { message ->
                                        coroutineScope.launch { snackbarHostState.showSnackbar(message) }
                                    },
                                )
                            }

                            composable(KinoRoutes.ADMIN) {
                                AdminScreen(
                                    onBack = { navController.popBackStack() },
                                    onOpenPrivacyNotice = { navController.navigate(KinoRoutes.PRIVACY_NOTICE) },
                                    onShowMessage = { message ->
                                        coroutineScope.launch { snackbarHostState.showSnackbar(message) }
                                    },
                                )
                            }

                            composable(KinoRoutes.PRIVACY_NOTICE) {
                                PrivacyNoticeScreen(
                                    onBack = { navController.popBackStack() },
                                    onClearLocalData = {
                                        viewModel.clearHistory()
                                        viewModel.clearRecentSearches()
                                        coroutineScope.launch {
                                            snackbarHostState.showSnackbar("On-device history and searches cleared")
                                        }
                                    },
                                )
                            }

                            composable(KinoRoutes.AI_CONCIERGE) {
                                val aiViewModel: AiConciergeViewModel = viewModel()
                                val aiState by aiViewModel.uiState.collectAsStateWithLifecycle()
                                LaunchedEffect(state.allFilms, state.allNovels) {
                                    aiViewModel.updateCatalogContext(state.allFilms, state.allNovels)
                                }
                                AiConciergeScreen(
                                    uiState = aiState,
                                    onBack = { navController.popBackStack() },
                                    onSendMessage = aiViewModel::sendMessage,
                                    onRetry = aiViewModel::retryLastMessage,
                                    onClearChat = aiViewModel::clearConversation,
                                )
                            }

                            composable(
                                route = KinoRoutes.NOVEL_DETAIL,
                                arguments = listOf(navArgument("novelId") { type = NavType.StringType }),
                            ) { entry ->
                                val novelId = entry.arguments?.getString("novelId").orEmpty()
                                val novel = viewModel.novelById(novelId) ?: state.allNovels.first()
                                NovelDetailScreen(
                                    novel = novel,
                                    progress = state.readingProgressFor(novel.id),
                                    bookmarks = state.bookmarksForNovel(novel.id),
                                    isOffline = state.isNovelOffline(novel.id),
                                    onBack = { navController.popBackStack() },
                                    onStartReading = { chIdx ->
                                        navController.navigate(KinoRoutes.reader(novel.id, chIdx))
                                    },
                                    onToggleOffline = { viewModel.toggleNovelOffline(novel) },
                                    onExportToDevice = { uri -> viewModel.exportNovelToUri(novel, uri) },
                                    onRemoveBookmark = viewModel::removeBookmark,
                                )
                            }

                            composable(
                                route = KinoRoutes.READER,
                                arguments = listOf(
                                    navArgument("novelId") { type = NavType.StringType },
                                    navArgument("chapterIndex") {
                                        type = NavType.IntType
                                        defaultValue = 0
                                    },
                                ),
                            ) { entry ->
                                val novelId = entry.arguments?.getString("novelId").orEmpty()
                                val chapterIndex = entry.arguments?.getInt("chapterIndex") ?: 0
                                val novel = viewModel.novelById(novelId) ?: state.allNovels.first()
                                val saved = state.readingProgressFor(novel.id)
                                ReaderScreen(
                                    novel = novel,
                                    initialChapterIndex = chapterIndex,
                                    savedChapterIndex = saved?.safeChapterIndex,
                                    savedScrollOffset = saved?.scrollOffset ?: 0,
                                    isBookmarked = { idx -> state.isChapterBookmarked(novel.id, idx) },
                                    isOffline = state.isNovelOffline(novel.id),
                                    settings = state.settings,
                                    onBack = { navController.popBackStack() },
                                    onToggleBookmark = { idx -> viewModel.toggleNovelBookmark(novel, idx) },
                                    onExportToDevice = { uri -> viewModel.exportNovelToUri(novel, uri) },
                                    onSaveProgress = { chIdx, scroll ->
                                        viewModel.saveReadingProgress(novel.id, chIdx, scroll, novel.chapterCount)
                                    },
                                    onSetFontSize = viewModel::setReaderFontSize,
                                    onSetReaderTheme = viewModel::setReaderTheme,
                                    onSetTtsSpeechRate = viewModel::setTtsSpeechRate,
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
                    onToggleDataSaver = viewModel::setDataSaverEnabled,
                    onToggleHighQuality = viewModel::setPreferHighQuality,
                    onToggleCaptions = viewModel::setCaptionsEnabled,
                    onToggleHaptics = viewModel::setHapticsEnabled,
                    onToggleNotifications = viewModel::setNewReleaseNotificationsEnabled,
                    onSelectLanguage = viewModel::setAppLanguage,
                    onOpenTastePicker = {
                        viewModel.setPreferencesSheetVisible(false)
                        viewModel.setTastePickerVisible(true)
                    },
                    onOpenRequestTitle = {
                        viewModel.setPreferencesSheetVisible(false)
                        viewModel.setRequestSheetVisible(true)
                    },
                    onClearHistory = viewModel::clearHistory,
                    onOpenAdmin = {
                        viewModel.setPreferencesSheetVisible(false)
                        navController.navigate(KinoRoutes.ADMIN)
                    },
                    onOpenPrivacy = {
                        viewModel.setPreferencesSheetVisible(false)
                        navController.navigate(KinoRoutes.PRIVACY_NOTICE)
                    },
                )
            }

            if (state.showTastePickerSheet) {
                TasteProfileSheet(
                    tasteProfile = state.tasteProfile,
                    onSaveGenres = viewModel::savePreferredGenres,
                    onDismiss = { viewModel.setTastePickerVisible(false) },
                )
            }

            state.previewMovie?.let { preview ->
                MoviePreviewSheet(
                    movie = preview,
                    isSaved = state.isSaved(preview.id),
                    isOfflineDownloaded = state.isDownloaded(preview.id),
                    downloadProgress = state.downloadProgressFor(preview.id),
                    onDismiss = { viewModel.showPreview(null) },
                    onPlay = { navController.navigate(KinoRoutes.player(preview.id)) },
                    onToggleSave = { viewModel.toggleWatchlist(preview.id) },
                    onDownloadClick = {
                        if (state.isDownloaded(preview.id) || state.downloadProgressFor(preview.id)?.isDownloading == true) {
                            viewModel.cancelOrRemoveDownload(preview.id)
                        } else {
                            viewModel.downloadMovie(preview)
                        }
                    },
                    onOpenDetails = { navController.navigate(KinoRoutes.detail(preview.id)) },
                )
            }

            if (state.showRequestSheet) {
                TitleRequestSheet(
                    requests = state.titleRequests,
                    onSubmit = viewModel::submitTitleRequest,
                    onDelete = viewModel::deleteTitleRequest,
                    onDismiss = { viewModel.setRequestSheetVisible(false) },
                )
            }

            AnimatedVisibility(
                visible = showLaunchScreen,
                exit = ExitTransition.None,
                modifier = Modifier
                    .fillMaxSize()
                    .zIndex(10f),
            ) {
                LaunchScreen(
                    isFirstLaunch = isFirstLaunch,
                    onFinished = {
                        LaunchStatePrefs.markFirstLaunchCompleted(context)
                        showLaunchScreen = false
                    },
                )
            }
        }
    }
}

/**
 * Switches resources live between English and Kiswahili while keeping Activity ContextWrapper
 * lineage intact for PiP, orientation, and immersive window controls.
 */
@Composable
private fun LocalizedKinoContent(
    language: AppLanguage,
    content: @Composable () -> Unit,
) {
    val baseContext = LocalContext.current
    val baseConfig = LocalConfiguration.current

    if (language == AppLanguage.SYSTEM) {
        content()
        return
    }

    val targetLocale = remember(language) {
        when (language) {
            AppLanguage.KISWAHILI -> Locale.forLanguageTag("sw")
            AppLanguage.ENGLISH -> Locale.ENGLISH
            AppLanguage.SYSTEM -> Locale.getDefault()
        }
    }

    val (localizedConfig, localizedContext) = remember(baseContext, baseConfig, targetLocale) {
        val updatedConfig = Configuration(baseConfig).apply {
            setLocale(targetLocale)
        }
        val configResources = baseContext.createConfigurationContext(updatedConfig).resources
        val wrapped = object : ContextWrapper(baseContext) {
            override fun getResources(): Resources = configResources
        }
        updatedConfig to wrapped
    }

    CompositionLocalProvider(
        LocalConfiguration provides localizedConfig,
        LocalContext provides localizedContext,
    ) {
        content()
    }
}
