package com.example.ui.screens

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.net.Uri
import android.os.Handler
import android.os.Looper
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.FileDownload
import androidx.compose.material.icons.rounded.FormatSize
import androidx.compose.material.icons.rounded.OfflinePin
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.R
import com.example.data.local.PlaybackSettings
import com.example.data.model.Novel
import com.example.data.model.ReaderTheme
import java.util.Locale
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.debounce

private data class ReaderColors(
    val background: Color,
    val surface: Color,
    val text: Color,
    val secondaryText: Color,
    val accent: Color,
    val highlight: Color,
    val divider: Color,
    val isLightSurface: Boolean,
)

private fun readerPaletteFor(theme: ReaderTheme): ReaderColors = when (theme) {
    ReaderTheme.LIGHT -> ReaderColors(
        background = Color(0xFFFAF7F2),
        surface = Color(0xFFEEE8DC),
        text = Color(0xFF1D1B18),
        secondaryText = Color(0xFF5F584D),
        accent = Color(0xFFB52B23),
        highlight = Color(0xFFF3DFA2).copy(alpha = 0.55f),
        divider = Color(0xFFDAD2C3),
        isLightSurface = true,
    )
    ReaderTheme.SEPIA -> ReaderColors(
        background = Color(0xFFF2E7D3),
        surface = Color(0xFFE5D6BA),
        text = Color(0xFF3B2F23),
        secondaryText = Color(0xFF6B5946),
        accent = Color(0xFF9C4221),
        highlight = Color(0xFFD9B26F).copy(alpha = 0.42f),
        divider = Color(0xFFCBBBA0),
        isLightSurface = true,
    )
    ReaderTheme.DARK -> ReaderColors(
        background = Color(0xFF0C1013),
        surface = Color(0xFF171D22),
        text = Color(0xFFEAE5DC),
        secondaryText = Color(0xFFA0A8B0),
        accent = Color(0xFFE5B567),
        highlight = Color(0xFFE5B567).copy(alpha = 0.18f),
        divider = Color(0xFF263038),
        isLightSurface = false,
    )
}

@OptIn(ExperimentalMaterial3Api::class, FlowPreview::class)
@Composable
fun ReaderScreen(
    novel: Novel,
    initialChapterIndex: Int,
    savedChapterIndex: Int?,
    savedScrollOffset: Int,
    isBookmarked: (chapterIndex: Int) -> Boolean,
    isOffline: Boolean,
    settings: PlaybackSettings,
    onBack: () -> Unit,
    onToggleBookmark: (chapterIndex: Int) -> Unit,
    onExportToDevice: (Uri) -> Unit = {},
    onSaveProgress: (chapterIndex: Int, scrollOffset: Int) -> Unit,
    onSetFontSize: (Float) -> Unit,
    onSetReaderTheme: (ReaderTheme) -> Unit,
    onSetTtsSpeechRate: (Float) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val view = LocalView.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val mainHandler = remember { Handler(Looper.getMainLooper()) }
    val exportTxtLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/plain"),
    ) { uri ->
        if (uri != null) onExportToDevice(uri)
    }

    val safeInitial = initialChapterIndex.coerceIn(0, (novel.chapterCount - 1).coerceAtLeast(0))
    var currentChapterIndex by remember(novel.id, safeInitial) { mutableIntStateOf(safeInitial) }
    val chapter = novel.chapters.getOrNull(currentChapterIndex) ?: novel.chapters.first()
    val palette = readerPaletteFor(settings.readerTheme)
    val bookmarked = isBookmarked(currentChapterIndex)

    var showChrome by remember { mutableStateOf(true) }
    var showAppearanceSheet by remember { mutableStateOf(false) }

    // On-device Text-to-Speech state
    var ttsReady by remember { mutableStateOf(false) }
    var ttsError by remember { mutableStateOf<String?>(null) }
    var isTtsPlaying by remember { mutableStateOf(false) }
    var activeParagraphIndex by remember { mutableIntStateOf(-1) }
    var ttsInstance by remember { mutableStateOf<TextToSpeech?>(null) }

    val ttsUnavailableText = stringResource(R.string.reader_tts_unavailable)
    val listState = rememberLazyListState(
        initialFirstVisibleItemIndex = if (savedChapterIndex == currentChapterIndex) savedScrollOffset else 0,
    )

    // Update status bar icon contrast for Light / Sepia / Dark themes
    DisposableEffect(view, palette.isLightSurface) {
        val window = context.findReaderActivity()?.window
        val controller = window?.let { WindowCompat.getInsetsController(it, view) }
        val prevLight = controller?.isAppearanceLightStatusBars ?: false
        controller?.isAppearanceLightStatusBars = palette.isLightSurface
        onDispose {
            controller?.isAppearanceLightStatusBars = prevLight
        }
    }

    // Initialize on-device TextToSpeech
    DisposableEffect(context) {
        var engine: TextToSpeech? = null
        engine = TextToSpeech(context.applicationContext) { status ->
            mainHandler.post {
                if (status == TextToSpeech.SUCCESS) {
                    val result = engine?.setLanguage(Locale.getDefault())
                    if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
                        engine?.setLanguage(Locale.ENGLISH)
                    }
                    ttsReady = true
                    ttsError = null
                } else {
                    ttsReady = false
                    ttsError = ttsUnavailableText
                }
            }
        }
        ttsInstance = engine
        onDispose {
            engine.stop()
            engine.shutdown()
            ttsInstance = null
        }
    }

    fun speakParagraph(index: Int) {
        val engine = ttsInstance ?: return
        if (!ttsReady) {
            ttsError = ttsUnavailableText
            return
        }
        val text = chapter.paragraphs.getOrNull(index) ?: run {
            isTtsPlaying = false
            activeParagraphIndex = -1
            return
        }
        activeParagraphIndex = index
        isTtsPlaying = true
        engine.setSpeechRate(settings.ttsSpeechRate)
        engine.speak(text, TextToSpeech.QUEUE_FLUSH, null, "para_$index")
    }

    fun stopTts() {
        ttsInstance?.stop()
        isTtsPlaying = false
        activeParagraphIndex = -1
    }

    // Advance TTS automatically when each paragraph finishes
    DisposableEffect(ttsInstance, currentChapterIndex, settings.ttsSpeechRate) {
        val engine = ttsInstance
        engine?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
            override fun onStart(utteranceId: String?) {}
            override fun onDone(utteranceId: String?) {
                val finishedIdx = utteranceId?.removePrefix("para_")?.toIntOrNull() ?: return
                mainHandler.post {
                    if (!isTtsPlaying) return@post
                    val nextIdx = finishedIdx + 1
                    if (nextIdx < chapter.paragraphs.size) {
                        speakParagraph(nextIdx)
                    } else {
                        isTtsPlaying = false
                        activeParagraphIndex = -1
                    }
                }
            }

            @Deprecated("Deprecated in Java")
            override fun onError(utteranceId: String?) {
                mainHandler.post {
                    isTtsPlaying = false
                    activeParagraphIndex = -1
                }
            }
        })
        onDispose {}
    }

    // Update live speech rate if adjusted while reading
    LaunchedEffect(settings.ttsSpeechRate) {
        ttsInstance?.setSpeechRate(settings.ttsSpeechRate)
    }

    // Save scroll position periodically as the reader scrolls
    LaunchedEffect(listState, currentChapterIndex) {
        snapshotFlow { listState.firstVisibleItemIndex }
            .debounce(450L)
            .collect { itemIndex ->
                onSaveProgress(currentChapterIndex, itemIndex)
            }
    }

    // Reset scroll & stop TTS when switching chapters
    LaunchedEffect(currentChapterIndex) {
        stopTts()
        if (savedChapterIndex == currentChapterIndex && savedScrollOffset > 0) {
            listState.scrollToItem(savedScrollOffset)
        } else {
            listState.scrollToItem(0)
        }
        onSaveProgress(currentChapterIndex, listState.firstVisibleItemIndex)
    }

    // Save position and pause TTS on lifecycle pause/dispose
    DisposableEffect(lifecycleOwner, currentChapterIndex) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_PAUSE || event == Lifecycle.Event.ON_STOP) {
                onSaveProgress(currentChapterIndex, listState.firstVisibleItemIndex)
                stopTts()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            onSaveProgress(currentChapterIndex, listState.firstVisibleItemIndex)
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    // Smooth auto-scroll to active spoken paragraph
    LaunchedEffect(activeParagraphIndex) {
        if (activeParagraphIndex >= 0) {
            // +1 offset accounts for chapter header item at index 0
            listState.animateScrollToItem((activeParagraphIndex + 1).coerceAtLeast(0))
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(palette.background)
            .testTag("reader_screen_root"),
    ) {
        LazyColumn(
            state = listState,
            contentPadding = PaddingValues(
                start = 24.dp,
                end = 24.dp,
                top = 92.dp,
                bottom = 132.dp,
            ),
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxSize()
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                ) {
                    showChrome = !showChrome
                },
        ) {
            item(key = "chapter_header") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 620.dp)
                        .padding(bottom = 26.dp),
                ) {
                    Text(
                        text = "CHAPTER ${chapter.number} OF ${novel.chapterCount}",
                        style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.6.sp),
                        color = palette.accent,
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = chapter.title,
                        style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                        color = palette.text,
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            text = "${chapter.estimatedMinutes} ${stringResource(R.string.novel_read_time_suffix)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.secondaryText,
                        )
                        if (isOffline) {
                            Icon(
                                imageVector = Icons.Rounded.OfflinePin,
                                contentDescription = stringResource(R.string.novel_offline_badge),
                                tint = palette.accent,
                                modifier = Modifier.size(14.dp),
                            )
                            Text(
                                text = stringResource(R.string.novel_offline_badge),
                                style = MaterialTheme.typography.labelSmall,
                                color = palette.accent,
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(18.dp))
                    HorizontalDivider(color = palette.divider)
                }
            }

            itemsIndexed(chapter.paragraphs, key = { idx, _ -> "${chapter.id}_p_$idx" }) { index, paragraph ->
                val isSpeakingThis = index == activeParagraphIndex && isTtsPlaying
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 620.dp)
                        .padding(bottom = 18.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (isSpeakingThis) palette.highlight else Color.Transparent)
                        .padding(horizontal = if (isSpeakingThis) 10.dp else 0.dp, vertical = if (isSpeakingThis) 6.dp else 0.dp),
                ) {
                    Text(
                        text = paragraph,
                        style = MaterialTheme.typography.bodyLarge.copy(
                            fontSize = settings.readerFontSizeSp.sp,
                            lineHeight = (settings.readerFontSizeSp * 1.62f).sp,
                        ),
                        color = palette.text,
                    )
                }
            }

            item(key = "chapter_end_nav") {
                Spacer(modifier = Modifier.height(18.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 620.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (currentChapterIndex > 0) {
                        TextButton(
                            onClick = { currentChapterIndex-- },
                            modifier = Modifier.height(48.dp),
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = null,
                                tint = palette.accent,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(stringResource(R.string.reader_prev_chapter), color = palette.accent)
                        }
                    } else {
                        Spacer(modifier = Modifier.width(1.dp))
                    }

                    if (currentChapterIndex < novel.chapterCount - 1) {
                        TextButton(
                            onClick = { currentChapterIndex++ },
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("reader_inline_next_button"),
                        ) {
                            Text(stringResource(R.string.reader_next_chapter), color = palette.accent)
                            Spacer(modifier = Modifier.width(6.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                contentDescription = null,
                                tint = palette.accent,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }
                }
            }
        }

        // Top reader chrome
        AnimatedVisibility(
            visible = showChrome,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.align(Alignment.TopCenter),
        ) {
            Surface(
                color = palette.surface.copy(alpha = 0.96f),
                shadowElevation = 2.dp,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .statusBarsPadding()
                            .padding(horizontal = 6.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        IconButton(
                            onClick = {
                                onSaveProgress(currentChapterIndex, listState.firstVisibleItemIndex)
                                onBack()
                            },
                            modifier = Modifier.testTag("reader_back_button"),
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = stringResource(R.string.cd_back),
                                tint = palette.text,
                            )
                        }
                        Column(modifier = Modifier.weight(1f).padding(horizontal = 4.dp)) {
                            Text(
                                text = novel.title,
                                style = MaterialTheme.typography.titleSmall,
                                color = palette.text,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = "Ch ${currentChapterIndex + 1} / ${novel.chapterCount} • ${chapter.title}",
                                style = MaterialTheme.typography.labelSmall,
                                color = palette.secondaryText,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        IconButton(
                            onClick = { onToggleBookmark(currentChapterIndex) },
                            modifier = Modifier.testTag("reader_bookmark_button"),
                        ) {
                            Icon(
                                imageVector = if (bookmarked) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                                contentDescription = stringResource(
                                    if (bookmarked) R.string.reader_bookmark_remove else R.string.reader_bookmark_add,
                                ),
                                tint = if (bookmarked) palette.accent else palette.text,
                            )
                        }
                        IconButton(
                            onClick = { exportTxtLauncher.launch(novel.suggestedFileName()) },
                            modifier = Modifier.testTag("reader_download_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.FileDownload,
                                contentDescription = stringResource(R.string.novel_export_txt),
                                tint = palette.text,
                            )
                        }
                        IconButton(
                            onClick = {
                                if (isTtsPlaying) {
                                    stopTts()
                                } else {
                                    speakParagraph(if (activeParagraphIndex >= 0) activeParagraphIndex else 0)
                                }
                            },
                            modifier = Modifier.testTag("reader_tts_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.RecordVoiceOver,
                                contentDescription = stringResource(
                                    if (isTtsPlaying) R.string.reader_tts_pause else R.string.reader_tts_start,
                                ),
                                tint = if (isTtsPlaying) palette.accent else palette.text,
                            )
                        }
                        IconButton(
                            onClick = { showAppearanceSheet = true },
                            modifier = Modifier.testTag("reader_appearance_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.FormatSize,
                                contentDescription = stringResource(R.string.reader_appearance),
                                tint = palette.text,
                            )
                        }
                    }
                    HorizontalDivider(color = palette.divider)
                }
            }
        }

        // TTS mini bar or chapter navigation bottom bar
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth(),
        ) {
            if (ttsError != null && showChrome) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = palette.surface,
                    border = BorderStroke(1.dp, palette.accent.copy(alpha = 0.45f)),
                    modifier = Modifier
                        .padding(horizontal = 20.dp, vertical = 6.dp)
                        .fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = ttsError.orEmpty(),
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.text,
                            modifier = Modifier.weight(1f),
                        )
                        IconButton(onClick = { ttsError = null }) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = stringResource(R.string.cd_clear_search),
                                tint = palette.secondaryText,
                            )
                        }
                    }
                }
            }

            if (isTtsPlaying) {
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = palette.surface.copy(alpha = 0.98f),
                    border = BorderStroke(1.dp, palette.accent.copy(alpha = 0.55f)),
                    shadowElevation = 4.dp,
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .padding(bottom = 10.dp)
                        .testTag("reader_tts_bar"),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(palette.accent.copy(alpha = 0.18f)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Pause,
                                contentDescription = null,
                                tint = palette.accent,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                        Text(
                            text = "Reading ${activeParagraphIndex + 1}/${chapter.paragraphs.size} • ${settings.ttsSpeechRate}x",
                            style = MaterialTheme.typography.labelMedium,
                            color = palette.text,
                        )
                        IconButton(
                            onClick = { stopTts() },
                            modifier = Modifier.testTag("reader_tts_stop_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Stop,
                                contentDescription = stringResource(R.string.reader_tts_stop),
                                tint = palette.accent,
                            )
                        }
                    }
                }
            }

            AnimatedVisibility(
                visible = showChrome,
                enter = fadeIn(),
                exit = fadeOut(),
            ) {
                Surface(
                    color = palette.surface.copy(alpha = 0.96f),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        HorizontalDivider(color = palette.divider)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .navigationBarsPadding()
                                .padding(horizontal = 14.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            TextButton(
                                onClick = { if (currentChapterIndex > 0) currentChapterIndex-- },
                                enabled = currentChapterIndex > 0,
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("reader_prev_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                    contentDescription = null,
                                    tint = if (currentChapterIndex > 0) palette.accent else palette.secondaryText.copy(alpha = 0.45f),
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = stringResource(R.string.reader_prev_chapter),
                                    color = if (currentChapterIndex > 0) palette.text else palette.secondaryText.copy(alpha = 0.45f),
                                )
                            }

                            Text(
                                text = "${currentChapterIndex + 1} / ${novel.chapterCount}",
                                style = MaterialTheme.typography.labelLarge,
                                color = palette.secondaryText,
                            )

                            TextButton(
                                onClick = { if (currentChapterIndex < novel.chapterCount - 1) currentChapterIndex++ },
                                enabled = currentChapterIndex < novel.chapterCount - 1,
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("reader_next_button"),
                            ) {
                                Text(
                                    text = stringResource(R.string.reader_next_chapter),
                                    color = if (currentChapterIndex < novel.chapterCount - 1) palette.text else palette.secondaryText.copy(alpha = 0.45f),
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                    contentDescription = null,
                                    tint = if (currentChapterIndex < novel.chapterCount - 1) palette.accent else palette.secondaryText.copy(alpha = 0.45f),
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        }
                    }
                }
            }
        }

        if (showAppearanceSheet) {
            val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
            ModalBottomSheet(
                onDismissRequest = { showAppearanceSheet = false },
                sheetState = sheetState,
                containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 24.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(18.dp),
                ) {
                    Text(
                        text = stringResource(R.string.reader_appearance),
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onBackground,
                    )

                    // Font size controls
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = stringResource(R.string.reader_font_size),
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onBackground,
                            )
                            Text(
                                text = "${settings.readerFontSizeSp.toInt()} sp",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.secondary,
                            )
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            TextButton(
                                onClick = { onSetFontSize((settings.readerFontSizeSp - 2f).coerceAtLeast(14f)) },
                                modifier = Modifier.testTag("reader_font_decrease"),
                            ) {
                                Text("A-", fontSize = 14.sp, color = MaterialTheme.colorScheme.onBackground)
                            }
                            Slider(
                                value = settings.readerFontSizeSp,
                                onValueChange = { onSetFontSize(it) },
                                valueRange = 14f..28f,
                                colors = SliderDefaults.colors(
                                    thumbColor = MaterialTheme.colorScheme.primary,
                                    activeTrackColor = MaterialTheme.colorScheme.primary,
                                ),
                                modifier = Modifier.weight(1f),
                            )
                            TextButton(
                                onClick = { onSetFontSize((settings.readerFontSizeSp + 2f).coerceAtMost(28f)) },
                                modifier = Modifier.testTag("reader_font_increase"),
                            ) {
                                Text("A+", fontSize = 20.sp, color = MaterialTheme.colorScheme.onBackground)
                            }
                        }
                    }

                    // Reader themes: Light / Sepia / Dark
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = stringResource(R.string.reader_theme),
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onBackground,
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            ReaderTheme.entries.forEach { theme ->
                                val selected = settings.readerTheme == theme
                                val swatch = readerPaletteFor(theme)
                                Surface(
                                    onClick = { onSetReaderTheme(theme) },
                                    shape = RoundedCornerShape(12.dp),
                                    color = swatch.background,
                                    border = BorderStroke(
                                        width = if (selected) 2.dp else 1.dp,
                                        color = if (selected) MaterialTheme.colorScheme.primary else swatch.divider,
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(52.dp)
                                        .testTag("reader_theme_${theme.name.lowercase()}"),
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = theme.label,
                                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                                            color = swatch.text,
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Read-aloud speed
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = stringResource(R.string.reader_listen_speed),
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onBackground,
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(0.8f, 1.0f, 1.25f, 1.5f).forEach { rate ->
                                val selected = kotlin.math.abs(settings.ttsSpeechRate - rate) < 0.05f
                                FilterChip(
                                    selected = selected,
                                    onClick = { onSetTtsSpeechRate(rate) },
                                    label = { Text("${rate}x") },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                                        selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                                    ),
                                )
                            }
                        }
                    }

                    // Quick start TTS from sheet
                    if (!isTtsPlaying) {
                        TextButton(
                            onClick = {
                                showAppearanceSheet = false
                                speakParagraph(if (activeParagraphIndex >= 0) activeParagraphIndex else 0)
                            },
                            modifier = Modifier.align(Alignment.End),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.PlayArrow,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.secondary,
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = stringResource(R.string.reader_tts_start),
                                color = MaterialTheme.colorScheme.secondary,
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))
                }
            }
        }
    }
}

private fun Context.findReaderActivity(): Activity? {
    var current: Context? = this
    while (current is ContextWrapper) {
        if (current is Activity) return current
        current = current.baseContext
    }
    return null
}
