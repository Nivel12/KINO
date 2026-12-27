package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.CredentialManager
import com.example.R
import com.example.auth.GoogleSignInButton
import com.example.auth.signOutGoogle
import com.example.data.model.Movie
import com.example.data.remote.KinoCloudRepository
import com.example.data.remote.WatchPartyRoomDoc
import com.example.ui.components.MovieArtwork
import com.example.util.ShareHelper
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.random.Random

enum class ModerationStatus {
    ALLOWED,
    EMPTY,
    TOO_LONG,
    BLOCKED_CONTENT,
    COOLDOWN,
}

data class ModerationResult(
    val status: ModerationStatus,
    val sanitizedMessage: String = "",
)

data class PartyChatMessage(
    val id: String,
    val sender: String,
    val text: String,
    val timestampMs: Long,
)

object WatchPartyModeration {
    const val MAX_MESSAGE_LENGTH = 240
    const val COOLDOWN_MS = 2_000L

    private val blockedTerms = setOf(
        "scam",
        "fraud",
        "phishing",
        "malware",
        "airdrop",
        "free money",
        "crypto giveaway",
        "spam",
        "idiot",
        "hate",
    )

    private val urlPattern = Regex("""(https?://|www\.)\S+""", RegexOption.IGNORE_CASE)
    private val repeatedCharPattern = Regex("""(.)\1{7,}""")

    fun validateMessage(
        rawMessage: String,
        lastSentAtMs: Long,
        nowMs: Long,
    ): ModerationResult {
        val trimmed = rawMessage.trim().replace(Regex("""\s+"""), " ")
        if (trimmed.isBlank()) return ModerationResult(ModerationStatus.EMPTY)
        if (trimmed.length > MAX_MESSAGE_LENGTH) return ModerationResult(ModerationStatus.TOO_LONG)
        if (lastSentAtMs > 0L && nowMs - lastSentAtMs < COOLDOWN_MS) {
            return ModerationResult(ModerationStatus.COOLDOWN)
        }

        val lower = trimmed.lowercase(Locale.US)
        if (blockedTerms.any { term -> lower.contains(term) }) {
            return ModerationResult(ModerationStatus.BLOCKED_CONTENT)
        }
        val urlMatches = urlPattern.findAll(trimmed).count()
        if (urlMatches >= 2 || repeatedCharPattern.containsMatchIn(trimmed)) {
            return ModerationResult(ModerationStatus.BLOCKED_CONTENT)
        }

        return ModerationResult(ModerationStatus.ALLOWED, trimmed)
    }

    fun generateRoomCode(): String {
        val chars = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"
        return buildString(6) {
            repeat(6) { append(chars[Random.nextInt(chars.length)]) }
        }
    }

    fun buildPartyLink(roomCode: String, movieId: String): String =
        "kino://party/${roomCode.uppercase(Locale.US)}?movie=$movieId"

    fun parseRoomCodeInput(raw: String): String? {
        val input = raw.trim()
        if (input.isBlank()) return null
        val fromLink = Regex("""kino://party/([A-Za-z0-9]{4,10})""", RegexOption.IGNORE_CASE)
            .find(input)
            ?.groupValues
            ?.getOrNull(1)
        val candidate = (fromLink ?: input).uppercase(Locale.US).filter { it.isLetterOrDigit() }
        return candidate.takeIf { it.length in 4..10 }
    }
}

@Composable
fun WatchPartyScreen(
    movie: Movie,
    initialCode: String?,
    onBack: () -> Unit,
    onPlayMovie: (movieId: String) -> Unit,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    val repository = remember(context) { KinoCloudRepository(context) }
    val auth = remember { Firebase.auth }
    var currentUser by remember { mutableStateOf(auth.currentUser) }

    DisposableEffect(auth) {
        val listener = FirebaseAuth.AuthStateListener { firebaseAuth ->
            currentUser = firebaseAuth.currentUser
        }
        auth.addAuthStateListener(listener)
        onDispose { auth.removeAuthStateListener(listener) }
    }

    var roomCode by rememberSaveable(movie.id) {
        mutableStateOf(
            WatchPartyModeration.parseRoomCodeInput(initialCode.orEmpty())
                ?: WatchPartyModeration.generateRoomCode(),
        )
    }
    var joinInput by rememberSaveable { mutableStateOf("") }
    var chatDraft by remember { mutableStateOf("") }
    var chatNotice by remember { mutableStateOf<String?>(null) }
    var syncNotice by remember { mutableStateOf<String?>(null) }
    var lastSentMs by remember { mutableLongStateOf(0L) }
    var isSending by remember { mutableStateOf(false) }

    val localMessages = remember { mutableStateListOf<PartyChatMessage>() }
    var cloudMessages by remember(roomCode, currentUser?.uid) {
        mutableStateOf<List<PartyChatMessage>>(emptyList())
    }
    var cloudRoom by remember(roomCode, currentUser?.uid) {
        mutableStateOf<WatchPartyRoomDoc?>(null)
    }

    val userUid = currentUser?.uid
    val isLiveSynced = userUid != null

    LaunchedEffect(roomCode, userUid) {
        if (userUid == null) {
            cloudRoom = null
            syncNotice = null
            return@LaunchedEffect
        }
        try {
            repository.observeWatchPartyRoom(roomCode).collect { room ->
                cloudRoom = room
                syncNotice = null
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            syncNotice = e.localizedMessage ?: "Live room sync unavailable"
        }
    }

    LaunchedEffect(roomCode, userUid) {
        if (userUid == null) {
            cloudMessages = emptyList()
            return@LaunchedEffect
        }
        try {
            repository.observeWatchPartyMessages(roomCode).collect { docs ->
                cloudMessages = docs.map { doc ->
                    PartyChatMessage(
                        id = doc.id.ifBlank { "${doc.senderUid}_${doc.createdAt?.toDate()?.time ?: 0L}" },
                        sender = doc.senderName.ifBlank { "Viewer" },
                        text = doc.text,
                        timestampMs = doc.createdAt?.toDate()?.time ?: System.currentTimeMillis(),
                    )
                }
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            syncNotice = e.localizedMessage ?: "Live chat sync unavailable"
        }
    }

    val displayedMessages = if (isLiveSynced) cloudMessages else localMessages

    val partyLink = remember(roomCode, movie.id) {
        WatchPartyModeration.buildPartyLink(roomCode, movie.id)
    }
    val linkCopiedText = stringResource(R.string.party_link_copied)
    val blockedText = stringResource(R.string.party_chat_blocked)
    val cooldownText = stringResource(R.string.party_chat_cooldown)
    val timeFormatter = remember { SimpleDateFormat("HH:mm", Locale.getDefault()) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding(),
    ) {
        // Header bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.testTag("party_back_button"),
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = stringResource(R.string.cd_back),
                    tint = MaterialTheme.colorScheme.onBackground,
                )
            }
            Spacer(modifier = Modifier.width(4.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.party_title),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Text(
                    text = movie.title,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Surface(
                shape = RoundedCornerShape(999.dp),
                color = MaterialTheme.colorScheme.secondary.copy(alpha = 0.16f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.4f)),
                modifier = Modifier.padding(end = 12.dp),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Groups,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.size(16.dp),
                    )
                    Text(
                        text = roomCode,
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontFamily = FontFamily.Monospace,
                            letterSpacing = 1.sp,
                            fontWeight = FontWeight.Bold,
                        ),
                        color = MaterialTheme.colorScheme.secondary,
                    )
                }
            }
        }

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // Movie preview card & Play Together CTA
            item(key = "movie_card") {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    border = BorderStroke(0.75.dp, MaterialTheme.colorScheme.outlineVariant),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(width = 72.dp, height = 96.dp)
                                .clip(RoundedCornerShape(10.dp)),
                        ) {
                            MovieArtwork(
                                movie = movie,
                                useBackdrop = false,
                                modifier = Modifier.fillMaxSize(),
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = movie.title,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onBackground,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = "${movie.primaryGenre} • ${movie.year} • ${movie.formattedRuntime}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Button(
                                onClick = {
                                    if (isLiveSynced) {
                                        scope.launch {
                                            repository.createOrSyncWatchPartyRoom(
                                                roomCode = roomCode,
                                                movieId = movie.id,
                                                movieTitle = movie.title,
                                                positionMs = 0L,
                                                playing = true,
                                            )
                                        }
                                    }
                                    onPlayMovie(cloudRoom?.movieId?.takeIf { it.isNotBlank() } ?: movie.id)
                                },
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("party_play_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.PlayArrow,
                                    contentDescription = null,
                                    modifier = Modifier.size(20.dp),
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(stringResource(R.string.action_watch_now))
                            }
                        }
                    }
                }
            }

            // Room link + WhatsApp + Copy Link
            item(key = "room_controls") {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    border = BorderStroke(0.75.dp, MaterialTheme.colorScheme.outlineVariant),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Text(
                            text = stringResource(R.string.party_subtitle),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerHigh,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                                Text(
                                    text = stringResource(R.string.party_create_code),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = partyLink,
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontFamily = FontFamily.Monospace,
                                    ),
                                    color = MaterialTheme.colorScheme.onBackground,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            OutlinedButton(
                                onClick = {
                                    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                                    cm?.setPrimaryClip(ClipData.newPlainText("Kino Watch Party", partyLink))
                                    onShowMessage(linkCopiedText)
                                },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("party_copy_link_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.ContentCopy,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = stringResource(R.string.party_copy_link),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            Button(
                                onClick = {
                                    ShareHelper.shareViaWhatsApp(
                                        context = context,
                                        message = "Join my Kino Watch Party for \"${movie.title}\"!\nRoom code: $roomCode\n$partyLink",
                                        chooserTitle = "Kino Watch Party: ${movie.title}",
                                    )
                                },
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("party_share_whatsapp_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Share,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp),
                                    tint = MaterialTheme.colorScheme.onSecondary,
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = stringResource(R.string.action_share_whatsapp),
                                    color = MaterialTheme.colorScheme.onSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }

                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            OutlinedTextField(
                                value = joinInput,
                                onValueChange = { joinInput = it },
                                placeholder = {
                                    Text(
                                        text = stringResource(R.string.party_join_hint),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                },
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = MaterialTheme.colorScheme.secondary,
                                    unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("party_join_input"),
                            )
                            Button(
                                onClick = {
                                    val parsed = WatchPartyModeration.parseRoomCodeInput(joinInput)
                                    if (parsed != null) {
                                        roomCode = parsed
                                        joinInput = ""
                                        localMessages.clear()
                                        onShowMessage("Joined room $parsed")
                                    } else {
                                        onShowMessage("Enter a 4–10 character room code or link")
                                    }
                                },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .height(52.dp)
                                    .testTag("party_join_button"),
                            ) {
                                Text(stringResource(R.string.party_join_action))
                            }
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(
                                imageVector = if (isLiveSynced) Icons.Rounded.CloudDone else Icons.Rounded.Info,
                                contentDescription = null,
                                tint = if (isLiveSynced) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(16.dp),
                            )
                            Text(
                                text = when {
                                    syncNotice != null -> syncNotice.orEmpty()
                                    isLiveSynced && cloudRoom != null ->
                                        "${stringResource(R.string.party_live_sync_active)} • ${cloudRoom?.movieTitle.orEmpty()}"
                                    isLiveSynced -> stringResource(R.string.party_live_sync_active)
                                    else -> stringResource(R.string.party_sync_note)
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = if (isLiveSynced && syncNotice == null) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.weight(1f),
                            )
                            if (isLiveSynced) {
                                IconButton(
                                    onClick = {
                                        scope.launch {
                                            val result = repository.createOrSyncWatchPartyRoom(
                                                roomCode = roomCode,
                                                movieId = movie.id,
                                                movieTitle = movie.title,
                                                positionMs = 0L,
                                                playing = false,
                                            )
                                            result.onSuccess { onShowMessage("Room $roomCode synced") }
                                                .onFailure { onShowMessage(it.localizedMessage ?: "Sync failed") }
                                        }
                                    },
                                    modifier = Modifier.testTag("party_sync_now_button"),
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Sync,
                                        contentDescription = "Sync room now",
                                        tint = MaterialTheme.colorScheme.secondary,
                                        modifier = Modifier.size(18.dp),
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Optional Google Sign-In card for live cloud Watch Party sync
            item(key = "cloud_sync_card") {
                if (userUid == null) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        border = BorderStroke(0.75.dp, MaterialTheme.colorScheme.outlineVariant),
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Text(
                                text = stringResource(R.string.party_sync_sign_in_title),
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onBackground,
                            )
                            Text(
                                text = stringResource(R.string.party_sync_sign_in_body),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            GoogleSignInButton(
                                label = stringResource(R.string.party_sync_sign_in_cta),
                                onAuthSuccess = { onShowMessage("Live Watch Party sync enabled") },
                                onAuthError = { msg -> syncNotice = msg },
                                modifier = Modifier.testTag("party_google_sign_in_button"),
                            )
                        }
                    }
                } else {
                    key(userUid) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                text = currentUser?.displayName?.takeIf { it.isNotBlank() }
                                    ?: currentUser?.email.orEmpty(),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f),
                            )
                            TextButton(
                                onClick = {
                                    signOutGoogle(credentialManager, scope) {
                                        onShowMessage("Switched to local preview room")
                                    }
                                },
                                modifier = Modifier.testTag("party_sign_out_button"),
                            ) {
                                Text(stringResource(R.string.admin_sign_out))
                            }
                        }
                    }
                }
            }

            // Party Chat header
            item(key = "chat_header") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = stringResource(R.string.party_chat_title),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Shield,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(14.dp),
                        )
                        Text(
                            text = "Moderated",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.secondary,
                        )
                    }
                }
            }

            if (displayedMessages.isEmpty()) {
                item(key = "chat_empty") {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        border = BorderStroke(0.75.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = if (isLiveSynced) {
                                stringResource(R.string.party_chat_empty_live, roomCode)
                            } else {
                                stringResource(R.string.party_chat_empty_local, roomCode)
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(16.dp),
                        )
                    }
                }
            } else {
                items(displayedMessages, key = { it.id }) { msg ->
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        border = BorderStroke(0.75.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.Top,
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(30.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = msg.sender.first().uppercase(),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Text(
                                        text = msg.sender,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.secondary,
                                        fontWeight = FontWeight.SemiBold,
                                    )
                                    Text(
                                        text = timeFormatter.format(Date(msg.timestampMs)),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = msg.text,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onBackground,
                                )
                            }
                        }
                    }
                }
            }
        }

        // Chat composer bar
        Surface(
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            border = BorderStroke(0.75.dp, MaterialTheme.colorScheme.outlineVariant),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
            ) {
                if (chatNotice != null) {
                    Text(
                        text = chatNotice.orEmpty(),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.padding(bottom = 6.dp),
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    OutlinedTextField(
                        value = chatDraft,
                        onValueChange = {
                            chatDraft = it
                            if (chatNotice != null) chatNotice = null
                        },
                        placeholder = { Text(stringResource(R.string.party_chat_hint)) },
                        singleLine = true,
                        shape = RoundedCornerShape(999.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("party_chat_input"),
                    )
                    IconButton(
                        enabled = !isSending,
                        onClick = {
                            val now = System.currentTimeMillis()
                            val check = WatchPartyModeration.validateMessage(chatDraft, lastSentMs, now)
                            when (check.status) {
                                ModerationStatus.ALLOWED -> {
                                    if (isLiveSynced) {
                                        isSending = true
                                        val cleanText = check.sanitizedMessage
                                        scope.launch {
                                            val result = repository.sendPartyMessage(roomCode, cleanText)
                                            isSending = false
                                            result.onSuccess {
                                                lastSentMs = now
                                                chatDraft = ""
                                                chatNotice = null
                                            }.onFailure { err ->
                                                chatNotice = err.localizedMessage ?: "Failed to send message"
                                            }
                                        }
                                    } else {
                                        localMessages.add(
                                            PartyChatMessage(
                                                id = "${now}_${localMessages.size}",
                                                sender = "You",
                                                text = check.sanitizedMessage,
                                                timestampMs = now,
                                            ),
                                        )
                                        lastSentMs = now
                                        chatDraft = ""
                                        chatNotice = null
                                    }
                                }
                                ModerationStatus.COOLDOWN -> {
                                    chatNotice = cooldownText
                                }
                                ModerationStatus.BLOCKED_CONTENT -> {
                                    chatNotice = blockedText
                                }
                                ModerationStatus.TOO_LONG -> {
                                    chatNotice = "Message must be ${WatchPartyModeration.MAX_MESSAGE_LENGTH} characters or less."
                                }
                                ModerationStatus.EMPTY -> Unit
                            }
                        },
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary)
                            .testTag("party_chat_send_button"),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.Send,
                            contentDescription = stringResource(R.string.party_chat_send),
                            tint = MaterialTheme.colorScheme.onPrimary,
                        )
                    }
                }
            }
        }
    }
}
