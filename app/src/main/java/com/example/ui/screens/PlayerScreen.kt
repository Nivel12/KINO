package com.example.ui.screens

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.content.pm.ActivityInfo
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.annotation.OptIn
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AspectRatio
import androidx.compose.material.icons.rounded.Cast
import androidx.compose.material.icons.rounded.DataSaverOn
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Forward10
import androidx.compose.material.icons.rounded.Fullscreen
import androidx.compose.material.icons.rounded.FullscreenExit
import androidx.compose.material.icons.rounded.HighQuality
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PictureInPictureAlt
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Replay10
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.WifiOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.zIndex
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.MimeTypes
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.TrackSelectionOverride
import androidx.media3.common.Tracks
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.DefaultDataSource
import androidx.media3.datasource.DefaultHttpDataSource
import androidx.media3.datasource.HttpDataSource
import androidx.media3.exoplayer.DefaultLoadControl
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import androidx.media3.exoplayer.trackselection.DefaultTrackSelector
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import com.example.LocalPipController
import com.example.R
import com.example.data.local.LocalAnalyticsTracker
import com.example.data.local.PlaybackSettings
import com.example.data.model.Movie
import com.example.data.remote.KinoCloudRepository
import com.example.util.MediaUrlCheckResult
import com.example.util.NetworkConnectivityObserver
import com.example.util.SignedMediaUrlHelper
import com.example.util.VideoConnectionState
import com.example.util.isInternetValidated
import com.example.util.isSystemAnimationDisabled
import com.example.util.resolveVideoConnectionState
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.example.ui.components.CaptionTrackOption
import com.example.ui.components.CaptionsPickerButton
import com.example.ui.components.CinemaApertureSpinner
import com.example.ui.components.KinoBufferingLoader
import com.example.ui.components.DoubleTapSeekFeedback
import com.example.ui.components.PlayerStatusBanner
import com.example.ui.components.SkipIntroPill
import com.example.ui.components.SleepTimerButton
import com.example.ui.components.SleepTimerOption
import com.example.ui.components.UpNextAutoplayCard
import com.example.ui.components.formatTimestamp
import java.io.File
import java.util.Locale
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(UnstableApi::class)
@Composable
fun PlayerScreen(
    movie: Movie,
    initialPositionMs: Long,
    nextMovie: Movie?,
    settings: PlaybackSettings,
    onToggleDataSaver: (Boolean) -> Unit,
    onSaveProgress: (positionMs: Long, durationMs: Long) -> Unit,
    onPlayNext: (String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    localVideoPath: String? = null,
) {
    val context = LocalContext.current
    val view = LocalView.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val haptics = LocalHapticFeedback.current
    val pipController = LocalPipController.current
    val isInPip = pipController.isInPipMode
    val activity = remember(context) { context.findActivity() }
    val telemetryScope = rememberCoroutineScope()
    val cloudRepo = remember(context) {
        runCatching { KinoCloudRepository(context) }.getOrNull()
    }
    var bufferStartedAtMs by remember(movie.id) { mutableLongStateOf(0L) }
    val validLocalFile = remember(localVideoPath) {
        localVideoPath?.let { path -> File(path).takeIf { it.exists() && it.length() > 0L } }
    }
    val streamUrls = remember(movie.id, validLocalFile) {
        if (validLocalFile != null) {
            listOf(Uri.fromFile(validLocalFile).toString()) + movie.allStreamUrls
        } else {
            movie.allStreamUrls
        }
    }

    val connectivityObserver = remember(context) { NetworkConnectivityObserver(context.applicationContext) }
    val isReducedMotion = remember(context) { context.isSystemAnimationDisabled() }
    var isValidatedOnline by remember(context) { mutableStateOf(context.isInternetValidated()) }

    var controlsVisible by remember { mutableStateOf(true) }
    var isPlaying by remember(movie.id) { mutableStateOf(false) }
    var isPlayWhenReady by remember(movie.id) { mutableStateOf(true) }
    var isBuffering by remember(movie.id) { mutableStateOf(false) }
    var bufferingElapsedMs by remember(movie.id) { mutableLongStateOf(0L) }
    var isEnded by remember(movie.id) { mutableStateOf(false) }
    var errorMessage by remember(movie.id) { mutableStateOf<String?>(null) }
    var errorIsOffline by remember(movie.id) { mutableStateOf(false) }
    var needsResumeOnReconnect by remember(movie.id) { mutableStateOf(false) }
    var offlineResumePositionMs by remember(movie.id) { mutableLongStateOf(initialPositionMs) }
    var currentStreamIndex by remember(movie.id) { mutableIntStateOf(0) }
    var switchingMirrorNotice by remember { mutableStateOf(false) }
    var positionMs by remember { mutableLongStateOf(initialPositionMs) }
    var durationMs by remember { mutableLongStateOf(movie.durationMs) }
    var isScrubbing by remember { mutableStateOf(false) }
    var scrubPositionMs by remember { mutableLongStateOf(initialPositionMs) }
    var isMuted by remember { mutableStateOf(false) }
    var isLandscape by remember { mutableStateOf(false) }
    var resizeMode by remember { mutableIntStateOf(AspectRatioFrameLayout.RESIZE_MODE_FIT) }
    var playbackSpeed by remember { mutableFloatStateOf(1.0f) }
    var showSpeedMenu by remember { mutableStateOf(false) }
    var showCaptionsMenu by remember { mutableStateOf(false) }
    var showSleepMenu by remember { mutableStateOf(false) }
    var interactionTick by remember { mutableIntStateOf(0) }

    // Phase 1 player state
    var captionTracks by remember(movie.id) { mutableStateOf<List<CaptionTrackOption>>(emptyList()) }
    var captionsEnabled by remember(movie.id) { mutableStateOf(settings.captionsEnabled) }
    var selectedCaptionId by remember(movie.id) { mutableStateOf<String?>(null) }
    var sleepOption by remember { mutableStateOf(SleepTimerOption.OFF) }
    var sleepRemainingSec by remember { mutableIntStateOf(0) }
    var statusBannerText by remember { mutableStateOf<String?>(null) }
    var doubleTapSide by remember { mutableIntStateOf(0) }
    var doubleTapTick by remember { mutableIntStateOf(0) }
    var upNextCancelled by remember(movie.id) { mutableStateOf(false) }
    var endedCountdownSec by remember(movie.id) { mutableIntStateOf(5) }

    val sleepTriggeredMessage = stringResource(R.string.player_sleep_triggered)
    val castUnavailableMessage = stringResource(R.string.player_cast_unavailable)

    val trackSelector = remember(movie.id) {
        DefaultTrackSelector(context)
    }

    val exoPlayer = remember(movie.id) {
        val httpDataSourceFactory = DefaultHttpDataSource.Factory()
            .setUserAgent("Mozilla/5.0 (Linux; Android 14) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Mobile Safari/537.36 Kino/1.0")
            .setAllowCrossProtocolRedirects(true)
            .setConnectTimeoutMs(8_000)
            .setReadTimeoutMs(12_000)

        val loadControl = DefaultLoadControl.Builder()
            .setBufferDurationsMs(
                /* minBufferMs = */ 12_000,
                /* maxBufferMs = */ if (settings.dataSaverEnabled) 25_000 else 45_000,
                /* bufferForPlaybackMs = */ 800,
                /* bufferForPlaybackAfterRebufferMs = */ 1_500,
            )
            .setPrioritizeTimeOverSizeThresholds(true)
            .build()

        val dataSourceFactory = DefaultDataSource.Factory(context, httpDataSourceFactory)
        val mediaSourceFactory = DefaultMediaSourceFactory(dataSourceFactory)

        ExoPlayer.Builder(context)
            .setTrackSelector(trackSelector)
            .setLoadControl(loadControl)
            .setMediaSourceFactory(mediaSourceFactory)
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setContentType(C.AUDIO_CONTENT_TYPE_MOVIE)
                    .setUsage(C.USAGE_MEDIA)
                    .build(),
                true,
            )
            .build()
            .apply {
                setMediaItem(buildStreamMediaItem(streamUrls.first()))
                if (initialPositionMs > 1_000L) {
                    seekTo(initialPositionMs)
                }
                playWhenReady = true
                prepare()
            }
    }

    // Apply adaptive quality & Data Saver bitrate/resolution constraints reactively
    LaunchedEffect(trackSelector, settings.dataSaverEnabled, settings.preferHighQuality) {
        val paramsBuilder = trackSelector.buildUponParameters()
        when {
            settings.dataSaverEnabled -> {
                paramsBuilder
                    .setMaxVideoSize(854, 480)
                    .setMaxVideoBitrate(750_000)
            }
            settings.preferHighQuality -> {
                paramsBuilder
                    .clearVideoSizeConstraints()
                    .setMaxVideoBitrate(Int.MAX_VALUE)
            }
            else -> {
                paramsBuilder
                    .setMaxVideoSize(1280, 720)
                    .setMaxVideoBitrate(2_500_000)
            }
        }
        trackSelector.setParameters(paramsBuilder)
    }

    // Apply subtitle / caption track selection reactively
    LaunchedEffect(trackSelector, captionsEnabled, selectedCaptionId, captionTracks) {
        val paramsBuilder = trackSelector.buildUponParameters()
            .clearOverridesOfType(C.TRACK_TYPE_TEXT)
        if (!captionsEnabled) {
            paramsBuilder.setTrackTypeDisabled(C.TRACK_TYPE_TEXT, true)
        } else {
            paramsBuilder
                .setTrackTypeDisabled(C.TRACK_TYPE_TEXT, false)
                .setPreferredTextLanguage("en")
            val match = captionTracks.firstOrNull { it.id == selectedCaptionId }
            if (match != null) {
                paramsBuilder.addOverride(
                    TrackSelectionOverride(match.trackGroup.mediaTrackGroup, listOf(match.trackIndex)),
                )
            }
        }
        trackSelector.setParameters(paramsBuilder)
    }

    fun loadStreamAt(index: Int, resumeAtMs: Long) {
        val url = streamUrls.getOrNull(index) ?: return
        when (val check = SignedMediaUrlHelper.verifyBeforePlayback(url)) {
            is MediaUrlCheckResult.Rejected -> {
                isBuffering = false
                errorIsOffline = false
                errorMessage = check.reason
                controlsVisible = true
                return
            }
            is MediaUrlCheckResult.Allowed -> Unit
        }
        currentStreamIndex = index
        errorMessage = null
        errorIsOffline = false
        bufferingElapsedMs = 0L
        isPlayWhenReady = true
        isBuffering = true
        exoPlayer.stop()
        exoPlayer.setMediaItem(buildStreamMediaItem(url))
        if (resumeAtMs > 1_000L) {
            exoPlayer.seekTo(resumeAtMs)
        }
        exoPlayer.setPlaybackSpeed(playbackSpeed)
        exoPlayer.volume = if (isMuted) 0f else 1f
        exoPlayer.playWhenReady = true
        exoPlayer.prepare()
    }

    fun triggerHaptic() {
        if (settings.hapticsEnabled) {
            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        }
    }

    fun seekBy(deltaMs: Long) {
        val safeMax = durationMs.coerceAtLeast(1L)
        val target = (exoPlayer.currentPosition + deltaMs).coerceIn(0L, safeMax)
        exoPlayer.seekTo(target)
        positionMs = target
    }

    // Sync PiP eligibility with MainActivity
    LaunchedEffect(isPlaying, isEnded, errorMessage) {
        pipController.setAutoPipActive(isPlaying && !isEnded && errorMessage == null)
    }
    DisposableEffect(Unit) {
        onDispose {
            pipController.setAutoPipActive(false)
        }
    }

    // Hide system bars for immersive screening room playback
    DisposableEffect(view, activity) {
        val window = activity?.window
        val controller = window?.let { WindowCompat.getInsetsController(it, view) }
        controller?.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        controller?.hide(WindowInsetsCompat.Type.systemBars())
        onDispose {
            controller?.show(WindowInsetsCompat.Type.systemBars())
            activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
        }
    }

    // Record lightweight view telemetry once per playback session
    LaunchedEffect(movie.id) {
        LocalAnalyticsTracker.recordView(movie.id, movie.title)
        if (Firebase.auth.currentUser != null && cloudRepo != null) {
            telemetryScope.launch {
                cloudRepo.logAnalyticsEvent(movie.id, movie.title, "view", "started", 0L)
            }
        }
    }

    val latestSleepOption by rememberUpdatedState(sleepOption)

    // Listen to ExoPlayer state changes, tracks, and automatic mirror failover
    DisposableEffect(exoPlayer, streamUrls) {
        fun syncFromPlayer() {
            val state = exoPlayer.playbackState
            val playing = exoPlayer.isPlaying
            val wantPlay = exoPlayer.playWhenReady
            isPlaying = playing
            isPlayWhenReady = wantPlay
            isEnded = state == Player.STATE_ENDED
            isBuffering = state == Player.STATE_BUFFERING && wantPlay && !playing
            if (state == Player.STATE_READY || playing) {
                bufferingElapsedMs = 0L
                val realDuration = exoPlayer.duration
                if (realDuration > 0L) durationMs = realDuration
            }
        }

        val listener = object : Player.Listener {
            override fun onPlaybackStateChanged(playbackState: Int) {
                if (playbackState == Player.STATE_BUFFERING && bufferStartedAtMs == 0L) {
                    bufferStartedAtMs = System.currentTimeMillis()
                } else if (playbackState != Player.STATE_BUFFERING && bufferStartedAtMs > 0L) {
                    val elapsed = (System.currentTimeMillis() - bufferStartedAtMs).coerceAtLeast(0L)
                    bufferStartedAtMs = 0L
                    if (elapsed >= 500L) {
                        LocalAnalyticsTracker.recordBuffer(movie.id, movie.title, elapsed)
                        if (Firebase.auth.currentUser != null && cloudRepo != null) {
                            telemetryScope.launch {
                                cloudRepo.logAnalyticsEvent(movie.id, movie.title, "buffer", "Rebuffer", elapsed)
                            }
                        }
                    }
                }
                val playing = exoPlayer.isPlaying
                val wantPlay = exoPlayer.playWhenReady
                isPlaying = playing
                isPlayWhenReady = wantPlay
                isBuffering = playbackState == Player.STATE_BUFFERING && wantPlay && !playing
                isEnded = playbackState == Player.STATE_ENDED
                if (playbackState == Player.STATE_READY) {
                    errorMessage = null
                    errorIsOffline = false
                    needsResumeOnReconnect = false
                    switchingMirrorNotice = false
                    bufferingElapsedMs = 0L
                    val realDuration = exoPlayer.duration
                    if (realDuration > 0L) durationMs = realDuration
                }
                if (playbackState == Player.STATE_ENDED) {
                    controlsVisible = true
                    bufferingElapsedMs = 0L
                    val finalDuration = if (exoPlayer.duration > 0L) exoPlayer.duration else durationMs
                    onSaveProgress(finalDuration, finalDuration)
                    if (latestSleepOption == SleepTimerOption.END_OF_TITLE) {
                        sleepOption = SleepTimerOption.OFF
                        sleepRemainingSec = 0
                        upNextCancelled = true
                        statusBannerText = sleepTriggeredMessage
                    }
                }
            }

            override fun onIsPlayingChanged(playing: Boolean) {
                isPlaying = playing
                if (playing) {
                    isBuffering = false
                    bufferingElapsedMs = 0L
                    switchingMirrorNotice = false
                    errorIsOffline = false
                    needsResumeOnReconnect = false
                } else {
                    isBuffering = exoPlayer.playbackState == Player.STATE_BUFFERING && exoPlayer.playWhenReady
                }
            }

            override fun onPlayWhenReadyChanged(playWhenReady: Boolean, reason: Int) {
                isPlayWhenReady = playWhenReady
                isBuffering = exoPlayer.playbackState == Player.STATE_BUFFERING && playWhenReady && !exoPlayer.isPlaying
                if (!playWhenReady) {
                    bufferingElapsedMs = 0L
                }
            }

            override fun onTracksChanged(tracks: Tracks) {
                val extracted = extractCaptionTracks(tracks)
                captionTracks = extracted
                if (selectedCaptionId == null && extracted.isNotEmpty() && captionsEnabled) {
                    selectedCaptionId = extracted.first().id
                }
            }

            override fun onPlayerError(error: PlaybackException) {
                LocalAnalyticsTracker.recordError(movie.id, movie.title)
                if (Firebase.auth.currentUser != null && cloudRepo != null) {
                    telemetryScope.launch {
                        cloudRepo.logAnalyticsEvent(movie.id, movie.title, "error", error.errorCodeName, 0L)
                    }
                }
                val playingLocal = validLocalFile != null && currentStreamIndex == 0
                val hasInternet = context.isInternetValidated()
                isValidatedOnline = hasInternet
                val nextIndex = currentStreamIndex + 1
                if (hasInternet && nextIndex < streamUrls.size) {
                    switchingMirrorNotice = true
                    val resumePos = exoPlayer.currentPosition.coerceAtLeast(positionMs)
                    loadStreamAt(nextIndex, resumePos)
                    return
                }

                switchingMirrorNotice = false
                isBuffering = false
                bufferingElapsedMs = 0L
                if (!playingLocal && !hasInternet) {
                    offlineResumePositionMs = exoPlayer.currentPosition.coerceAtLeast(positionMs)
                    needsResumeOnReconnect = true
                    errorIsOffline = true
                    errorMessage = null
                } else {
                    errorIsOffline = false
                    controlsVisible = true
                    errorMessage = formatPlaybackError(error)
                }
            }
        }
        exoPlayer.addListener(listener)
        // Reconcile immediately in case prepare() transitioned before the listener attached.
        syncFromPlayer()
        onDispose {
            exoPlayer.removeListener(listener)
        }
    }

    // Pause on lifecycle stop (skip ON_PAUSE when entering PiP) and release on dispose
    DisposableEffect(lifecycleOwner, exoPlayer, activity) {
        val observer = LifecycleEventObserver { _, event ->
            val inPip = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                activity?.isInPictureInPictureMode == true
            } else {
                false
            }
            if (event == Lifecycle.Event.ON_PAUSE && inPip) return@LifecycleEventObserver
            if (event == Lifecycle.Event.ON_PAUSE || event == Lifecycle.Event.ON_STOP) {
                val realDuration = if (exoPlayer.duration > 0L) exoPlayer.duration else durationMs
                onSaveProgress(exoPlayer.currentPosition, realDuration)
                exoPlayer.pause()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            val realDuration = if (exoPlayer.duration > 0L) exoPlayer.duration else durationMs
            onSaveProgress(exoPlayer.currentPosition, realDuration)
            lifecycleOwner.lifecycle.removeObserver(observer)
            exoPlayer.release()
        }
    }

    // Smooth timeline polling + state reconciliation + periodic progress checkpoint
    LaunchedEffect(exoPlayer) {
        var saveCounter = 0
        while (true) {
            val realState = exoPlayer.playbackState
            val realPlaying = exoPlayer.isPlaying
            val realPlayWhenReady = exoPlayer.playWhenReady
            isPlaying = realPlaying
            isPlayWhenReady = realPlayWhenReady
            isEnded = realState == Player.STATE_ENDED
            isBuffering = realState == Player.STATE_BUFFERING && realPlayWhenReady && !realPlaying
            if (realPlaying || realState == Player.STATE_READY) {
                bufferingElapsedMs = 0L
                switchingMirrorNotice = false
            }
            if (!isScrubbing) {
                positionMs = exoPlayer.currentPosition.coerceAtLeast(0L)
            }
            val d = exoPlayer.duration
            if (d > 0L) durationMs = d
            saveCounter++
            if (saveCounter >= 6 && realPlaying) {
                saveCounter = 0
                onSaveProgress(exoPlayer.currentPosition, durationMs)
            }
            delay(350L)
        }
    }

    val isLocalOfflinePlayback = validLocalFile != null && currentStreamIndex == 0

    // Observe validated internet connectivity live via ConnectivityManager.NetworkCallback
    LaunchedEffect(connectivityObserver) {
        connectivityObserver.observeIsValidatedOnline().collect { online ->
            isValidatedOnline = online
        }
    }

    // Track continuous buffering duration so we wait 300 ms before showing the loader
    // and escalate to the slow-internet message only after 3 s of real unbroken buffering.
    LaunchedEffect(isBuffering, isPlaying, isPlayWhenReady, errorMessage, errorIsOffline, currentStreamIndex) {
        if (!isBuffering || isPlaying || !isPlayWhenReady || errorMessage != null) {
            bufferingElapsedMs = 0L
            return@LaunchedEffect
        }
        val startedAt = System.currentTimeMillis()
        bufferingElapsedMs = 0L
        delay(300L)
        if (exoPlayer.playbackState == Player.STATE_BUFFERING && exoPlayer.playWhenReady && !exoPlayer.isPlaying) {
            bufferingElapsedMs = (System.currentTimeMillis() - startedAt).coerceAtLeast(300L)
            delay(2_700L)
            if (exoPlayer.playbackState == Player.STATE_BUFFERING && exoPlayer.playWhenReady && !exoPlayer.isPlaying) {
                bufferingElapsedMs = (System.currentTimeMillis() - startedAt).coerceAtLeast(3_000L)
            }
        }
    }

    val connectionState = resolveVideoConnectionState(
        isLocalOfflinePlayback = isLocalOfflinePlayback,
        isValidatedOnline = isValidatedOnline,
        isBuffering = isBuffering,
        bufferingElapsedMs = bufferingElapsedMs,
        hasNonOfflineError = errorMessage != null,
        errorIsOffline = errorIsOffline,
        isPlaying = isPlaying,
        isPlayWhenReady = isPlayWhenReady,
    )

    // Snapshot position when offline interrupts streaming, and auto-resume from the same
    // position as soon as a validated connection returns — without restarting a healthy stream.
    LaunchedEffect(connectionState, isValidatedOnline, isLocalOfflinePlayback) {
        if (isLocalOfflinePlayback) {
            needsResumeOnReconnect = false
            return@LaunchedEffect
        }
        if (connectionState == VideoConnectionState.NO_INTERNET) {
            offlineResumePositionMs = exoPlayer.currentPosition.coerceAtLeast(positionMs)
            needsResumeOnReconnect = true
        } else if (isValidatedOnline && needsResumeOnReconnect) {
            needsResumeOnReconnect = false
            val shouldReload = errorIsOffline || exoPlayer.playbackState == Player.STATE_IDLE
            errorIsOffline = false
            if (shouldReload) {
                loadStreamAt(currentStreamIndex, offlineResumePositionMs)
            } else if (exoPlayer.playbackState == Player.STATE_READY && !exoPlayer.isPlaying) {
                exoPlayer.play()
            }
        }
    }

    // Sleep timer countdown
    LaunchedEffect(sleepOption) {
        val minutes = sleepOption.minutes ?: run {
            sleepRemainingSec = 0
            return@LaunchedEffect
        }
        sleepRemainingSec = minutes * 60
        while (sleepRemainingSec > 0) {
            delay(1_000L)
            sleepRemainingSec--
        }
        exoPlayer.pause()
        sleepOption = SleepTimerOption.OFF
        controlsVisible = true
        statusBannerText = sleepTriggeredMessage
    }

    // Transient status banner auto-dismiss
    LaunchedEffect(statusBannerText) {
        if (statusBannerText != null) {
            delay(3_200L)
            statusBannerText = null
        }
    }

    // Double-tap seek visual indicator auto-dismiss
    LaunchedEffect(doubleTapTick) {
        if (doubleTapSide != 0) {
            delay(700L)
            doubleTapSide = 0
        }
    }

    // Auto-hide controls while actively playing
    LaunchedEffect(
        controlsVisible,
        isPlaying,
        interactionTick,
        showSpeedMenu,
        showCaptionsMenu,
        showSleepMenu,
        errorMessage,
        isEnded,
    ) {
        val anyMenuOpen = showSpeedMenu || showCaptionsMenu || showSleepMenu
        if (controlsVisible && isPlaying && !anyMenuOpen && errorMessage == null && !isEnded) {
            delay(3_800L)
            controlsVisible = false
        }
    }

    // Autoplay "Up next" post-end countdown
    LaunchedEffect(isEnded, settings.autoplayNext, nextMovie?.id, upNextCancelled, sleepOption) {
        if (isEnded && settings.autoplayNext && nextMovie != null && !upNextCancelled && sleepOption != SleepTimerOption.END_OF_TITLE) {
            endedCountdownSec = 5
            while (endedCountdownSec > 0) {
                delay(1_000L)
                endedCountdownSec--
            }
            onPlayNext(nextMovie.id)
        }
    }

    val displayPosition = if (isScrubbing) scrubPositionMs else positionMs
    val safeDuration = durationMs.coerceAtLeast(1L)
    val anyMenuOpen = showSpeedMenu || showCaptionsMenu || showSleepMenu
    val showSkipIntro = movie.isInIntroWindow(positionMs) && errorMessage == null && !isInPip && !isEnded
    val remainingToEndSec = ((durationMs - positionMs) / 1000L).toInt().coerceAtLeast(0)
    val showUpNextCard = settings.autoplayNext &&
        nextMovie != null &&
        !upNextCancelled &&
        errorMessage == null &&
        !isInPip &&
        sleepOption != SleepTimerOption.END_OF_TITLE &&
        (isEnded || (durationMs > 20_000L && durationMs - positionMs in 1..10_000L))

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black)
            .pointerInput(errorMessage, safeDuration, isInPip) {
                detectTapGestures(
                    onTap = {
                        if (errorMessage == null && !isInPip) {
                            controlsVisible = !controlsVisible
                            interactionTick++
                        }
                    },
                    onDoubleTap = { offset ->
                        if (errorMessage == null && !isInPip) {
                            triggerHaptic()
                            val isLeftHalf = offset.x < size.width / 2f
                            if (isLeftHalf) {
                                seekBy(-10_000L)
                                doubleTapSide = -1
                            } else {
                                seekBy(10_000L)
                                doubleTapSide = 1
                            }
                            doubleTapTick++
                            interactionTick++
                        }
                    },
                )
            }
            .testTag("video_player_root"),
    ) {
        AndroidView(
            factory = { ctx ->
                PlayerView(ctx).apply {
                    useController = false
                    player = exoPlayer
                    this.resizeMode = resizeMode
                    layoutParams = FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT,
                    )
                }
            },
            update = { playerView ->
                if (playerView.player !== exoPlayer) {
                    playerView.player = exoPlayer
                }
                playerView.resizeMode = resizeMode
            },
            modifier = Modifier.fillMaxSize(),
        )

        if (!isInPip) {
            // Double-tap seek visual feedback
            DoubleTapSeekFeedback(
                side = if (doubleTapSide < 0) -1 else 0,
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .padding(start = 42.dp),
            )
            DoubleTapSeekFeedback(
                side = if (doubleTapSide > 0) 1 else 0,
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .padding(end = 42.dp),
            )

            // Transient status banner (sleep timer / cast fallback)
            AnimatedVisibility(
                visible = statusBannerText != null && errorMessage == null,
                enter = fadeIn(),
                exit = fadeOut(),
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .safeDrawingPadding()
                    .padding(top = 68.dp)
                    .zIndex(3f),
            ) {
                PlayerStatusBanner(message = statusBannerText.orEmpty())
            }

            // Subtle mirror switch status chip
            if (switchingMirrorNotice && errorMessage == null) {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = Color.Black.copy(alpha = 0.78f),
                    border = BorderStroke(0.75.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.5f)),
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .safeDrawingPadding()
                        .padding(top = 64.dp),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        CinemaApertureSpinner(
                            size = 18.dp,
                            strokeWidth = 2.dp,
                            primaryColor = MaterialTheme.colorScheme.secondary,
                            accentColor = Color.White,
                        )
                        Text(
                            text = "Switching to backup stream (${currentStreamIndex + 1}/${streamUrls.size})…",
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White,
                        )
                    }
                }
            }

            // Hexagonal aperture buffering / slow-internet / frozen no-internet overlay.
            // Kept below the controls HUD (zIndex 1f vs 3f) and click-transparent so the
            // back button and player controls stay completely usable at all times.
            KinoBufferingLoader(
                state = connectionState,
                isReducedMotion = isReducedMotion,
                modifier = Modifier
                    .fillMaxSize()
                    .zIndex(1f),
            )

            // Persistent back button when controls are hidden during buffering/slow/offline
            // so users can always leave immediately without an extra tap.
            if (!controlsVisible && connectionState != VideoConnectionState.HIDDEN && errorMessage == null) {
                IconButton(
                    onClick = {
                        triggerHaptic()
                        onBack()
                    },
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .safeDrawingPadding()
                        .padding(horizontal = 8.dp, vertical = 6.dp)
                        .zIndex(4f)
                        .testTag("player_back_button_overlay"),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = stringResource(R.string.cd_back),
                        tint = Color.White,
                    )
                }
            }

            // Error overlay with real diagnostics, offline state, retry, and mirror switch
            if (errorMessage != null) {
                Column(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .zIndex(2f)
                        .fillMaxWidth()
                        .padding(horizontal = 28.dp)
                        .background(Color.Black.copy(alpha = 0.88f), RoundedCornerShape(20.dp))
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Icon(
                        imageVector = if (errorIsOffline) Icons.Rounded.WifiOff else Icons.Rounded.ErrorOutline,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(44.dp),
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = if (errorIsOffline) "No Internet Connection" else stringResource(R.string.player_error_title),
                        style = MaterialTheme.typography.titleLarge,
                        color = Color.White,
                        textAlign = TextAlign.Center,
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = errorMessage.orEmpty(),
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White.copy(alpha = 0.82f),
                        textAlign = TextAlign.Center,
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = if (errorIsOffline) {
                            "Connect to Wi-Fi or mobile data and tap retry."
                        } else {
                            "Source ${currentStreamIndex + 1} of ${streamUrls.size} failed to respond."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.56f),
                        textAlign = TextAlign.Center,
                    )
                    Spacer(modifier = Modifier.height(18.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Button(
                            onClick = { loadStreamAt(0, positionMs) },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("player_retry_button"),
                        ) {
                            Text(stringResource(R.string.action_retry))
                        }
                        if (streamUrls.size > 1) {
                            OutlinedButton(
                                onClick = {
                                    val next = (currentStreamIndex + 1) % streamUrls.size
                                    loadStreamAt(next, positionMs)
                                },
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.35f)),
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("player_switch_mirror_button"),
                            ) {
                                Text("Try Backup", color = Color.White)
                            }
                        }
                    }
                }
            }

            // Skip Intro pill visible even when HUD is auto-hidden
            AnimatedVisibility(
                visible = showSkipIntro && !controlsVisible,
                enter = fadeIn(),
                exit = fadeOut(),
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .safeDrawingPadding()
                    .padding(end = 20.dp, bottom = 28.dp),
            ) {
                SkipIntroPill(
                    onClick = {
                        triggerHaptic()
                        exoPlayer.seekTo(movie.introEndMs)
                        positionMs = movie.introEndMs
                    },
                )
            }

            // Up Next autoplay card visible even when HUD is hidden
            AnimatedVisibility(
                visible = showUpNextCard && !controlsVisible && nextMovie != null,
                enter = fadeIn(),
                exit = fadeOut(),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .safeDrawingPadding()
                    .padding(horizontal = 20.dp, vertical = 20.dp),
            ) {
                nextMovie?.let { next ->
                    UpNextAutoplayCard(
                        nextMovie = next,
                        countdownSeconds = if (isEnded) endedCountdownSec else remainingToEndSec,
                        onPlayNow = { onPlayNext(next.id) },
                        onCancel = { upNextCancelled = true },
                    )
                }
            }

            // Luxury cinema HUD overlay
            AnimatedVisibility(
                visible = controlsVisible || anyMenuOpen,
                enter = fadeIn(),
                exit = fadeOut(),
                modifier = Modifier
                    .fillMaxSize()
                    .zIndex(3f),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                0.0f to Color.Black.copy(alpha = 0.8f),
                                0.35f to Color.Black.copy(alpha = 0.16f),
                                0.65f to Color.Black.copy(alpha = 0.25f),
                                1.0f to Color.Black.copy(alpha = 0.9f),
                            ),
                        ),
                ) {
                    // Top bar: Back, title, Cast, PiP, Mute, Fullscreen
                    Row(
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .fillMaxWidth()
                            .safeDrawingPadding()
                            .padding(horizontal = 8.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        IconButton(
                            onClick = {
                                triggerHaptic()
                                onBack()
                            },
                            modifier = Modifier.testTag("player_back_button"),
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = stringResource(R.string.cd_back),
                                tint = Color.White,
                            )
                        }
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .padding(horizontal = 4.dp),
                        ) {
                            Text(
                                text = movie.title,
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            val playingLocal = streamUrls.getOrNull(currentStreamIndex)?.startsWith("file://") == true
                            val qualityTag = when {
                                playingLocal -> stringResource(R.string.download_badge_offline)
                                settings.dataSaverEnabled -> "480p Saver"
                                else -> movie.resolutionBadge
                            }
                            Text(
                                text = "$qualityTag • ${movie.audioBadge} • ${currentStreamIndex + 1}/${streamUrls.size}",
                                style = MaterialTheme.typography.bodySmall,
                                color = if (playingLocal) MaterialTheme.colorScheme.secondary else Color.White.copy(alpha = 0.72f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        IconButton(
                            onClick = {
                                triggerHaptic()
                                val launched = runCatching {
                                    context.startActivity(
                                        Intent(Settings.ACTION_CAST_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
                                    )
                                }.isSuccess
                                if (!launched) {
                                    statusBannerText = castUnavailableMessage
                                }
                                interactionTick++
                            },
                            modifier = Modifier.testTag("player_cast_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Cast,
                                contentDescription = stringResource(R.string.player_cast),
                                tint = Color.White,
                            )
                        }
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                            IconButton(
                                onClick = {
                                    triggerHaptic()
                                    pipController.enterPipNow()
                                },
                                modifier = Modifier.testTag("player_pip_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.PictureInPictureAlt,
                                    contentDescription = stringResource(R.string.player_pip),
                                    tint = Color.White,
                                )
                            }
                        }
                        IconButton(
                            onClick = {
                                triggerHaptic()
                                isMuted = !isMuted
                                exoPlayer.volume = if (isMuted) 0f else 1f
                                interactionTick++
                            },
                            modifier = Modifier.testTag("player_mute_button"),
                        ) {
                            Icon(
                                imageVector = if (isMuted) Icons.AutoMirrored.Rounded.VolumeOff else Icons.AutoMirrored.Rounded.VolumeUp,
                                contentDescription = stringResource(R.string.cd_toggle_mute),
                                tint = Color.White,
                            )
                        }
                        IconButton(
                            onClick = {
                                triggerHaptic()
                                isLandscape = !isLandscape
                                activity?.requestedOrientation = if (isLandscape) {
                                    ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
                                } else {
                                    ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
                                }
                                interactionTick++
                            },
                            modifier = Modifier.testTag("player_fullscreen_button"),
                        ) {
                            Icon(
                                imageVector = if (isLandscape) Icons.Rounded.FullscreenExit else Icons.Rounded.Fullscreen,
                                contentDescription = stringResource(R.string.cd_toggle_fullscreen),
                                tint = Color.White,
                            )
                        }
                    }

                    // Center transport controls
                    if (errorMessage == null) {
                        Row(
                            modifier = Modifier.align(Alignment.Center),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(28.dp),
                        ) {
                            IconButton(
                                onClick = {
                                    triggerHaptic()
                                    seekBy(-10_000L)
                                    interactionTick++
                                },
                                modifier = Modifier
                                    .size(56.dp)
                                    .testTag("player_rewind_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Replay10,
                                    contentDescription = stringResource(R.string.cd_rewind_10),
                                    tint = Color.White,
                                    modifier = Modifier.size(34.dp),
                                )
                            }

                            val showSolidPlayButton = connectionState == VideoConnectionState.HIDDEN
                            Box(
                                modifier = Modifier
                                    .size(74.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (showSolidPlayButton) {
                                            MaterialTheme.colorScheme.primary.copy(alpha = 0.94f)
                                        } else {
                                            Color.Transparent
                                        },
                                    )
                                    .clickable {
                                        triggerHaptic()
                                        if (isEnded) {
                                            upNextCancelled = false
                                            exoPlayer.seekTo(0L)
                                            exoPlayer.playWhenReady = true
                                        } else if (exoPlayer.isPlaying) {
                                            exoPlayer.pause()
                                        } else {
                                            exoPlayer.play()
                                        }
                                        interactionTick++
                                    }
                                    .testTag("player_play_pause_button"),
                                contentAlignment = Alignment.Center,
                            ) {
                                if (showSolidPlayButton) {
                                    Icon(
                                        imageVector = if (isPlaying && !isEnded) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                        contentDescription = if (isPlaying) {
                                            stringResource(R.string.cd_pause_movie)
                                        } else {
                                            stringResource(R.string.cd_play_movie)
                                        },
                                        tint = Color.White,
                                        modifier = Modifier.size(40.dp),
                                    )
                                }
                            }

                            IconButton(
                                onClick = {
                                    triggerHaptic()
                                    seekBy(10_000L)
                                    interactionTick++
                                },
                                modifier = Modifier
                                    .size(56.dp)
                                    .testTag("player_forward_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Forward10,
                                    contentDescription = stringResource(R.string.cd_forward_10),
                                    tint = Color.White,
                                    modifier = Modifier.size(34.dp),
                                )
                            }
                        }
                    }

                    // Bottom scrubber and playback options
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .fillMaxWidth()
                            .safeDrawingPadding()
                            .padding(horizontal = 20.dp, vertical = 14.dp),
                    ) {
                        if (showUpNextCard && nextMovie != null) {
                            UpNextAutoplayCard(
                                nextMovie = nextMovie,
                                countdownSeconds = if (isEnded) endedCountdownSec else remainingToEndSec,
                                onPlayNow = { onPlayNext(nextMovie.id) },
                                onCancel = { upNextCancelled = true },
                                modifier = Modifier.padding(bottom = 12.dp),
                            )
                        } else if (showSkipIntro) {
                            SkipIntroPill(
                                onClick = {
                                    triggerHaptic()
                                    exoPlayer.seekTo(movie.introEndMs)
                                    positionMs = movie.introEndMs
                                    interactionTick++
                                },
                                modifier = Modifier
                                    .align(Alignment.End)
                                    .padding(bottom = 10.dp),
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                text = formatTimestamp(displayPosition),
                                style = MaterialTheme.typography.labelMedium,
                                color = Color.White,
                            )
                            Text(
                                text = formatTimestamp(durationMs),
                                style = MaterialTheme.typography.labelMedium,
                                color = Color.White.copy(alpha = 0.72f),
                            )
                        }

                        Slider(
                            value = (displayPosition.toFloat() / safeDuration.toFloat()).coerceIn(0f, 1f),
                            onValueChange = { fraction ->
                                isScrubbing = true
                                scrubPositionMs = (fraction * safeDuration).toLong()
                                interactionTick++
                            },
                            onValueChangeFinished = {
                                isScrubbing = false
                                exoPlayer.seekTo(scrubPositionMs)
                                positionMs = scrubPositionMs
                                interactionTick++
                            },
                            colors = SliderDefaults.colors(
                                thumbColor = MaterialTheme.colorScheme.primary,
                                activeTrackColor = MaterialTheme.colorScheme.primary,
                                inactiveTrackColor = Color.White.copy(alpha = 0.28f),
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("player_scrubber"),
                        )

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            // Speed selector
                            Box {
                                Surface(
                                    onClick = {
                                        showSpeedMenu = true
                                        interactionTick++
                                    },
                                    shape = RoundedCornerShape(10.dp),
                                    color = Color.White.copy(alpha = 0.14f),
                                    modifier = Modifier
                                        .height(48.dp)
                                        .testTag("player_speed_button"),
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Speed,
                                            contentDescription = stringResource(R.string.player_speed_label),
                                            tint = Color.White,
                                            modifier = Modifier.size(16.dp),
                                        )
                                        Text(
                                            text = "${formatSpeed(playbackSpeed)}x",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = Color.White,
                                        )
                                    }
                                }
                                DropdownMenu(
                                    expanded = showSpeedMenu,
                                    onDismissRequest = { showSpeedMenu = false },
                                    containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                                ) {
                                    listOf(0.75f, 1.0f, 1.25f, 1.5f, 2.0f).forEach { speed ->
                                        DropdownMenuItem(
                                            text = {
                                                Text(
                                                    text = "${formatSpeed(speed)}x",
                                                    color = if (playbackSpeed == speed) {
                                                        MaterialTheme.colorScheme.primary
                                                    } else {
                                                        MaterialTheme.colorScheme.onBackground
                                                    },
                                                )
                                            },
                                            onClick = {
                                                playbackSpeed = speed
                                                exoPlayer.setPlaybackSpeed(speed)
                                                showSpeedMenu = false
                                                interactionTick++
                                            },
                                        )
                                    }
                                }
                            }

                            // Captions picker
                            CaptionsPickerButton(
                                tracks = captionTracks,
                                selectedTrackId = selectedCaptionId,
                                captionsEnabled = captionsEnabled,
                                expanded = showCaptionsMenu,
                                onExpandedChange = {
                                    showCaptionsMenu = it
                                    interactionTick++
                                },
                                onSelectOff = {
                                    captionsEnabled = false
                                    interactionTick++
                                },
                                onSelectTrack = { option ->
                                    captionsEnabled = true
                                    selectedCaptionId = option.id
                                    interactionTick++
                                },
                            )

                            // Data Saver quick toggle
                            Surface(
                                onClick = {
                                    triggerHaptic()
                                    onToggleDataSaver(!settings.dataSaverEnabled)
                                    interactionTick++
                                },
                                shape = RoundedCornerShape(10.dp),
                                color = if (settings.dataSaverEnabled) {
                                    MaterialTheme.colorScheme.secondary.copy(alpha = 0.25f)
                                } else {
                                    Color.White.copy(alpha = 0.14f)
                                },
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("player_data_saver_button"),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Icon(
                                        imageVector = if (settings.dataSaverEnabled) Icons.Rounded.DataSaverOn else Icons.Rounded.HighQuality,
                                        contentDescription = null,
                                        tint = if (settings.dataSaverEnabled) MaterialTheme.colorScheme.secondary else Color.White,
                                        modifier = Modifier.size(16.dp),
                                    )
                                    Text(
                                        text = if (settings.dataSaverEnabled) {
                                            stringResource(R.string.player_data_saver_on)
                                        } else {
                                            stringResource(R.string.player_auto_quality)
                                        },
                                        style = MaterialTheme.typography.labelLarge,
                                        color = Color.White,
                                    )
                                }
                            }

                            // Sleep timer
                            SleepTimerButton(
                                selectedOption = sleepOption,
                                remainingMinutes = if (sleepRemainingSec > 0) (sleepRemainingSec + 59) / 60 else null,
                                expanded = showSleepMenu,
                                onExpandedChange = {
                                    showSleepMenu = it
                                    interactionTick++
                                },
                                onSelectOption = { option ->
                                    sleepOption = option
                                    interactionTick++
                                },
                            )

                            // Fit / Fill aspect toggle
                            Surface(
                                onClick = {
                                    triggerHaptic()
                                    resizeMode = if (resizeMode == AspectRatioFrameLayout.RESIZE_MODE_FIT) {
                                        AspectRatioFrameLayout.RESIZE_MODE_ZOOM
                                    } else {
                                        AspectRatioFrameLayout.RESIZE_MODE_FIT
                                    }
                                    interactionTick++
                                },
                                shape = RoundedCornerShape(10.dp),
                                color = Color.White.copy(alpha = 0.14f),
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("player_aspect_button"),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.AspectRatio,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(16.dp),
                                    )
                                    Text(
                                        text = if (resizeMode == AspectRatioFrameLayout.RESIZE_MODE_FIT) "Fit" else "Fill",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = Color.White,
                                    )
                                }
                            }

                            if (nextMovie != null) {
                                Surface(
                                    onClick = {
                                        triggerHaptic()
                                        onPlayNext(nextMovie.id)
                                    },
                                    shape = RoundedCornerShape(10.dp),
                                    color = Color.White.copy(alpha = 0.14f),
                                    modifier = Modifier
                                        .height(48.dp)
                                        .testTag("player_next_button"),
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    ) {
                                        Text(
                                            text = stringResource(R.string.player_auto_next),
                                            style = MaterialTheme.typography.labelLarge,
                                            color = Color.White,
                                        )
                                        Icon(
                                            imageVector = Icons.Rounded.SkipNext,
                                            contentDescription = null,
                                            tint = Color.White,
                                            modifier = Modifier.size(18.dp),
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(UnstableApi::class)
private fun extractCaptionTracks(tracks: Tracks): List<CaptionTrackOption> {
    val result = mutableListOf<CaptionTrackOption>()
    tracks.groups.forEachIndexed { groupIdx, group ->
        if (group.type == C.TRACK_TYPE_TEXT) {
            for (trackIdx in 0 until group.length) {
                if (!group.isTrackSupported(trackIdx)) continue
                val format = group.getTrackFormat(trackIdx)
                val langDisplay = format.language?.let { code ->
                    Locale.forLanguageTag(code).displayLanguage.takeIf { it.isNotBlank() && it != code }
                        ?: code.uppercase()
                }
                val label = format.label?.takeIf { it.isNotBlank() }
                    ?: langDisplay
                    ?: "Subtitle ${result.size + 1}"
                result.add(
                    CaptionTrackOption(
                        id = "${groupIdx}_$trackIdx",
                        label = label,
                        trackGroup = group,
                        trackIndex = trackIdx,
                    ),
                )
            }
        }
    }
    return result
}

private fun buildStreamMediaItem(url: String): MediaItem {
    val builder = MediaItem.Builder().setUri(url)
    when {
        url.contains(".m3u8", ignoreCase = true) -> builder.setMimeType(MimeTypes.APPLICATION_M3U8)
        url.contains(".mpd", ignoreCase = true) -> builder.setMimeType(MimeTypes.APPLICATION_MPD)
        url.contains(".mp4", ignoreCase = true) -> builder.setMimeType(MimeTypes.VIDEO_MP4)
    }
    return builder.build()
}

@OptIn(UnstableApi::class)
private fun formatPlaybackError(error: PlaybackException): String {
    val cause = error.cause
    if (cause is HttpDataSource.InvalidResponseCodeException) {
        return "The streaming server returned HTTP ${cause.responseCode}. Tap retry or try a backup source."
    }
    return when (error.errorCode) {
        PlaybackException.ERROR_CODE_IO_NETWORK_CONNECTION_FAILED ->
            "Could not reach the streaming server. Check your connection or firewall and tap retry."
        PlaybackException.ERROR_CODE_IO_NETWORK_CONNECTION_TIMEOUT ->
            "Connection to the video server timed out. Tap retry or switch to a backup stream."
        PlaybackException.ERROR_CODE_IO_BAD_HTTP_STATUS ->
            "Video source is temporarily unavailable. Try switching to a backup stream."
        else -> error.errorCodeName.replace('_', ' ').lowercase().replaceFirstChar { it.uppercase() }
    }
}

private fun formatSpeed(speed: Float): String =
    if (speed == speed.toInt().toFloat()) speed.toInt().toString() else speed.toString()

private fun Context.findActivity(): Activity? {
    var current: Context? = this
    while (current is ContextWrapper) {
        if (current is Activity) return current
        current = current.baseContext
    }
    return null
}
