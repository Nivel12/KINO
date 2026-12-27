package com.example.ui.screens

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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.PrivacyTip
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.auth.GoogleSignInButton
import com.example.auth.attemptAutoSignIn
import com.example.auth.signOutGoogle
import com.example.data.local.LocalAnalyticsTracker
import com.example.data.remote.CloudChapter
import com.example.data.remote.CloudNovel
import com.example.data.remote.CloudVideo
import com.example.data.remote.KinoCloudRepository
import com.example.data.remote.MovieAnalyticsSummary
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

@Composable
fun AdminScreen(
    onBack: () -> Unit,
    onOpenPrivacyNotice: () -> Unit,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    val repository = remember(context) { KinoCloudRepository(context) }

    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }
    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth -> currentUser = auth.currentUser }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    LaunchedEffect(Unit) {
        if (currentUser == null) {
            attemptAutoSignIn(
                context = context,
                credentialManager = credentialManager,
                onAuthSuccess = { currentUser = Firebase.auth.currentUser },
                onUnauthenticated = {},
                scope = scope,
            )
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.testTag("admin_back_button"),
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = stringResource(R.string.cd_back),
                    tint = MaterialTheme.colorScheme.onBackground,
                )
            }
            Icon(
                imageVector = Icons.Rounded.AdminPanelSettings,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.secondary,
                modifier = Modifier.size(22.dp),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = stringResource(R.string.admin_title),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.weight(1f),
            )
            if (currentUser != null) {
                IconButton(
                    onClick = {
                        signOutGoogle(credentialManager, scope) {
                            onShowMessage("Signed out")
                        }
                    },
                    modifier = Modifier.testTag("admin_sign_out_button"),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.Logout,
                        contentDescription = stringResource(R.string.admin_sign_out),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }

        val user = currentUser
        if (user == null) {
            AdminSignInGate(
                onAuthSuccess = { currentUser = Firebase.auth.currentUser },
                onAuthError = onShowMessage,
                onOpenPrivacyNotice = onOpenPrivacyNotice,
            )
        } else {
            key(user.uid) {
                AdminAuthenticatedContent(
                    email = user.email.orEmpty(),
                    repository = repository,
                    onSignOut = {
                        signOutGoogle(credentialManager, scope) {
                            onShowMessage("Signed out")
                        }
                    },
                    onShowMessage = onShowMessage,
                )
            }
        }
    }
}

@Composable
private fun AdminSignInGate(
    onAuthSuccess: () -> Unit,
    onAuthError: (String) -> Unit,
    onOpenPrivacyNotice: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Icon(
            imageVector = Icons.Rounded.Lock,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.secondary,
            modifier = Modifier.size(52.dp),
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = stringResource(R.string.admin_gate_title),
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = stringResource(R.string.admin_gate_body),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(24.dp))
        GoogleSignInButton(
            onAuthSuccess = onAuthSuccess,
            onAuthError = onAuthError,
            label = stringResource(R.string.admin_sign_in_google),
        )
        Spacer(modifier = Modifier.height(12.dp))
        TextButton(
            onClick = onOpenPrivacyNotice,
            modifier = Modifier.testTag("admin_privacy_link"),
        ) {
            Icon(
                imageVector = Icons.Rounded.PrivacyTip,
                contentDescription = null,
                modifier = Modifier.size(16.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(stringResource(R.string.privacy_title))
        }
    }
}

@Composable
private fun AdminAuthenticatedContent(
    email: String,
    repository: KinoCloudRepository,
    onSignOut: () -> Unit,
    onShowMessage: (String) -> Unit,
) {
    var checkingRole by remember { mutableStateOf(true) }
    var isAdmin by remember { mutableStateOf(false) }
    var roleError by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        checkingRole = true
        val result = repository.verifyCurrentUserIsAdmin()
        result.onSuccess { allowed ->
            isAdmin = allowed
            roleError = null
        }.onFailure { err ->
            isAdmin = false
            roleError = err.message
        }
        checkingRole = false
    }

    when {
        checkingRole -> {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
            }
        }
        !isAdmin -> {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(28.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.Security,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.error,
                    modifier = Modifier.size(48.dp),
                )
                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = stringResource(R.string.admin_denied_title),
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = roleError ?: stringResource(R.string.admin_denied_body, email),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
                Spacer(modifier = Modifier.height(20.dp))
                OutlinedButton(onClick = onSignOut, modifier = Modifier.height(48.dp)) {
                    Text(stringResource(R.string.admin_sign_out))
                }
            }
        }
        else -> {
            AdminDashboardTabs(repository = repository, email = email, onShowMessage = onShowMessage)
        }
    }
}

private sealed class AdminListState<out T> {
    data object Loading : AdminListState<Nothing>()
    data class Ready<T>(val items: List<T>) : AdminListState<T>()
    data class Error(val message: String) : AdminListState<Nothing>()
}

@Composable
private fun AdminDashboardTabs(
    repository: KinoCloudRepository,
    email: String,
    onShowMessage: (String) -> Unit,
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf(
        stringResource(R.string.admin_tab_videos) to Icons.Rounded.Movie,
        stringResource(R.string.admin_tab_novels) to Icons.Rounded.MenuBook,
        stringResource(R.string.admin_tab_analytics) to Icons.Rounded.BarChart,
    )

    Column(modifier = Modifier.fillMaxSize()) {
        // Safeguards strip
        Surface(
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            border = BorderStroke(0.75.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 6.dp),
            shape = RoundedCornerShape(12.dp),
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Security,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.size(18.dp),
                )
                Text(
                    text = "Admin: $email • HTTPS-only • Rate limited • No client secrets",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }

        PrimaryTabRow(
            selectedTabIndex = selectedTab,
            containerColor = MaterialTheme.colorScheme.background,
            contentColor = MaterialTheme.colorScheme.primary,
        ) {
            tabs.forEachIndexed { idx, (label, icon) ->
                Tab(
                    selected = selectedTab == idx,
                    onClick = { selectedTab = idx },
                    text = { Text(label, maxLines = 1) },
                    icon = { Icon(icon, contentDescription = null, modifier = Modifier.size(18.dp)) },
                    modifier = Modifier.testTag("admin_tab_$idx"),
                )
            }
        }

        when (selectedTab) {
            0 -> AdminVideosTab(repository = repository, onShowMessage = onShowMessage)
            1 -> AdminNovelsTab(repository = repository, onShowMessage = onShowMessage)
            else -> AdminAnalyticsTab(repository = repository)
        }
    }
}

@Composable
private fun AdminVideosTab(
    repository: KinoCloudRepository,
    onShowMessage: (String) -> Unit,
) {
    val scope = rememberCoroutineScope()
    val videoFlow = remember(repository) {
        repository.observeAdminVideos()
            .map<List<CloudVideo>, AdminListState<CloudVideo>> { AdminListState.Ready(it) }
            .catch { err ->
                val fs = generateSequence(err) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (fs == null && err is CancellationException) throw err
                emit(AdminListState.Error((fs ?: err).message ?: "Could not load cloud videos"))
            }
    }
    val state by videoFlow.collectAsStateWithLifecycle(initialValue = AdminListState.Loading)

    var title by remember { mutableStateOf("") }
    var director by remember { mutableStateOf("") }
    var synopsis by remember { mutableStateOf("") }
    var streamUrl by remember { mutableStateOf("") }
    var downloadUrl by remember { mutableStateOf("") }
    var durationMin by remember { mutableStateOf("12") }
    var maturity by remember { mutableStateOf("PG") }
    var allowOffline by remember { mutableStateOf(false) }
    var published by remember { mutableStateOf(true) }
    var saving by remember { mutableStateOf(false) }

    LazyColumn(
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item(key = "add_video_form") {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                border = BorderStroke(0.75.dp, MaterialTheme.colorScheme.outlineVariant),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text(
                        text = stringResource(R.string.admin_add_video),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("Title") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("admin_video_title_input"),
                    )
                    OutlinedTextField(
                        value = director,
                        onValueChange = { director = it },
                        label = { Text("Director") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    OutlinedTextField(
                        value = synopsis,
                        onValueChange = { synopsis = it },
                        label = { Text("Synopsis (10+ chars)") },
                        minLines = 2,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    OutlinedTextField(
                        value = streamUrl,
                        onValueChange = { streamUrl = it },
                        label = { Text("HTTPS stream URL (.m3u8 / .mpd / .mp4)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("admin_video_url_input"),
                    )
                    OutlinedTextField(
                        value = downloadUrl,
                        onValueChange = { downloadUrl = it },
                        label = { Text("Optional HTTPS download URL (.mp4)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        OutlinedTextField(
                            value = durationMin,
                            onValueChange = { durationMin = it.filter(Char::isDigit).take(3) },
                            label = { Text("Minutes") },
                            singleLine = true,
                            modifier = Modifier.weight(1f),
                        )
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            listOf("G", "PG", "PG-13").forEach { r ->
                                FilterChip(
                                    selected = maturity == r,
                                    onClick = { maturity = r },
                                    label = { Text(r) },
                                )
                            }
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text("Allow offline download", style = MaterialTheme.typography.bodyMedium)
                        Switch(checked = allowOffline, onCheckedChange = { allowOffline = it })
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text("Published", style = MaterialTheme.typography.bodyMedium)
                        Switch(checked = published, onCheckedChange = { published = it })
                    }
                    Button(
                        onClick = {
                            saving = true
                            scope.launch {
                                val res = repository.saveCloudVideo(
                                    title = title,
                                    director = director,
                                    synopsis = synopsis,
                                    streamUrl = streamUrl,
                                    downloadUrl = downloadUrl,
                                    posterUrl = "",
                                    genres = listOf("Drama"),
                                    year = 2026,
                                    durationMinutes = durationMin.toIntOrNull() ?: 10,
                                    maturityRating = maturity,
                                    allowOffline = allowOffline,
                                    published = published,
                                )
                                saving = false
                                res.onSuccess {
                                    title = ""; director = ""; synopsis = ""; streamUrl = ""; downloadUrl = ""
                                    onShowMessage("Video saved to cloud catalog")
                                }.onFailure { err ->
                                    onShowMessage(err.message ?: "Validation failed")
                                }
                            }
                        },
                        enabled = !saving,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("admin_save_video_button"),
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (saving) "Validating & saving…" else "Save Video")
                    }
                }
            }
        }

        when (val current = state) {
            AdminListState.Loading -> item { CircularProgressIndicator() }
            is AdminListState.Error -> item {
                Text(current.message, color = MaterialTheme.colorScheme.error)
            }
            is AdminListState.Ready -> {
                if (current.items.isEmpty()) {
                    item {
                        Text(
                            "No cloud videos uploaded yet.",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            style = MaterialTheme.typography.bodySmall,
                        )
                    }
                } else {
                    items(current.items, key = { it.id }) { video ->
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surfaceContainer,
                            border = BorderStroke(0.75.dp, MaterialTheme.colorScheme.outlineVariant),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = video.title,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.onBackground,
                                    )
                                    Text(
                                        text = "${video.director} • ${video.durationMinutes}m • ${if (video.allowOffline) "Downloadable" else "Stream only"}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                                IconButton(
                                    onClick = {
                                        scope.launch {
                                            repository.toggleVideoPublished(video.id, !video.published)
                                                .onFailure { onShowMessage(it.message ?: "Update failed") }
                                        }
                                    },
                                ) {
                                    Icon(
                                        imageVector = if (video.published) Icons.Rounded.Visibility else Icons.Rounded.VisibilityOff,
                                        contentDescription = "Toggle published",
                                        tint = if (video.published) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                                IconButton(
                                    onClick = {
                                        scope.launch {
                                            repository.deleteCloudVideo(video.id)
                                                .onSuccess { onShowMessage("Video removed") }
                                                .onFailure { onShowMessage(it.message ?: "Delete failed") }
                                        }
                                    },
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.DeleteOutline,
                                        contentDescription = "Delete video",
                                        tint = MaterialTheme.colorScheme.error,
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

@Composable
private fun AdminNovelsTab(
    repository: KinoCloudRepository,
    onShowMessage: (String) -> Unit,
) {
    val scope = rememberCoroutineScope()
    val novelFlow = remember(repository) {
        repository.observeAdminNovels()
            .map<List<CloudNovel>, AdminListState<CloudNovel>> { AdminListState.Ready(it) }
            .catch { err ->
                val fs = generateSequence(err) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (fs == null && err is CancellationException) throw err
                emit(AdminListState.Error((fs ?: err).message ?: "Could not load cloud novels"))
            }
    }
    val state by novelFlow.collectAsStateWithLifecycle(initialValue = AdminListState.Loading)

    var title by remember { mutableStateOf("") }
    var author by remember { mutableStateOf("") }
    var synopsis by remember { mutableStateOf("") }
    var selectedNovelId by remember { mutableStateOf<String?>(null) }
    var chapterTitle by remember { mutableStateOf("") }
    var chapterBody by remember { mutableStateOf("") }
    var chapterNumber by remember { mutableStateOf("1") }

    LazyColumn(
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item(key = "add_novel") {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                border = BorderStroke(0.75.dp, MaterialTheme.colorScheme.outlineVariant),
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text(
                        text = stringResource(R.string.admin_add_novel),
                        style = MaterialTheme.typography.titleMedium,
                    )
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Novel title") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = author, onValueChange = { author = it }, label = { Text("Author") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = synopsis, onValueChange = { synopsis = it }, label = { Text("Synopsis (10+ chars)") }, minLines = 2, modifier = Modifier.fillMaxWidth())
                    Button(
                        onClick = {
                            scope.launch {
                                repository.createCloudNovel(title, author, synopsis, "", listOf("Fiction"), 2026, true)
                                    .onSuccess { id ->
                                        title = ""; author = ""; synopsis = ""
                                        selectedNovelId = id
                                        onShowMessage("Novel created")
                                    }
                                    .onFailure { onShowMessage(it.message ?: "Validation failed") }
                            }
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().height(48.dp),
                    ) {
                        Text("Create Novel")
                    }
                }
            }
        }

        if (selectedNovelId != null) {
            item(key = "add_chapter") {
                val activeNovelId = selectedNovelId!!
                val chaptersFlow = remember(activeNovelId) {
                    repository.observeChapters(activeNovelId)
                        .catch { emit(emptyList()) }
                }
                val chapters by chaptersFlow.collectAsStateWithLifecycle(initialValue = emptyList())

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.4f)),
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Text(
                            text = "Chapters for $activeNovelId (${chapters.size})",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.secondary,
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = chapterNumber,
                                onValueChange = { chapterNumber = it.filter(Char::isDigit).take(3) },
                                label = { Text("#") },
                                singleLine = true,
                                modifier = Modifier.width(72.dp),
                            )
                            OutlinedTextField(
                                value = chapterTitle,
                                onValueChange = { chapterTitle = it },
                                label = { Text("Chapter title") },
                                singleLine = true,
                                modifier = Modifier.weight(1f),
                            )
                        }
                        OutlinedTextField(
                            value = chapterBody,
                            onValueChange = { chapterBody = it },
                            label = { Text("Chapter text (20+ chars)") },
                            minLines = 3,
                            modifier = Modifier.fillMaxWidth(),
                        )
                        Button(
                            onClick = {
                                scope.launch {
                                    val chNum = chapterNumber.toIntOrNull() ?: 1
                                    repository.addNovelChapter(
                                        novelId = activeNovelId,
                                        number = chNum,
                                        title = chapterTitle,
                                        body = chapterBody,
                                        estimatedMinutes = ((chapterBody.length / 900).coerceAtLeast(1)),
                                        published = true,
                                    ).onSuccess {
                                        chapterTitle = ""; chapterBody = ""
                                        chapterNumber = (chNum + 1).toString()
                                        onShowMessage("Chapter added")
                                    }.onFailure { onShowMessage(it.message ?: "Validation failed") }
                                }
                            },
                            modifier = Modifier.fillMaxWidth().height(48.dp),
                        ) {
                            Text("Add Chapter")
                        }
                        chapters.forEach { ch: CloudChapter ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = "Ch. ${ch.number}: ${ch.title}",
                                    style = MaterialTheme.typography.bodySmall,
                                    modifier = Modifier.weight(1f),
                                )
                                IconButton(
                                    onClick = {
                                        scope.launch {
                                            repository.deleteNovelChapter(activeNovelId, ch.id)
                                        }
                                    },
                                ) {
                                    Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete chapter")
                                }
                            }
                        }
                    }
                }
            }
        }

        when (val current = state) {
            AdminListState.Loading -> item { CircularProgressIndicator() }
            is AdminListState.Error -> item { Text(current.message, color = MaterialTheme.colorScheme.error) }
            is AdminListState.Ready -> {
                items(current.items, key = { it.id }) { novel ->
                    Surface(
                        onClick = { selectedNovelId = novel.id },
                        shape = RoundedCornerShape(14.dp),
                        color = if (selectedNovelId == novel.id) MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.3f) else MaterialTheme.colorScheme.surfaceContainer,
                        border = BorderStroke(0.75.dp, MaterialTheme.colorScheme.outlineVariant),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(novel.title, style = MaterialTheme.typography.titleSmall)
                                Text(novel.author, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            IconButton(
                                onClick = {
                                    scope.launch {
                                        repository.deleteCloudNovel(novel.id)
                                            .onSuccess {
                                                if (selectedNovelId == novel.id) selectedNovelId = null
                                                onShowMessage("Novel removed")
                                            }
                                            .onFailure { onShowMessage(it.message ?: "Delete failed") }
                                    }
                                },
                            ) {
                                Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete novel", tint = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminAnalyticsTab(repository: KinoCloudRepository) {
    val cloudFlow = remember(repository) {
        repository.observeAnalyticsSummaries()
            .map<List<MovieAnalyticsSummary>, AdminListState<MovieAnalyticsSummary>> { AdminListState.Ready(it) }
            .catch { err ->
                val fs = generateSequence(err) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (fs == null && err is CancellationException) throw err
                emit(AdminListState.Error((fs ?: err).message ?: "Could not load analytics"))
            }
    }
    val cloudState by cloudFlow.collectAsStateWithLifecycle(initialValue = AdminListState.Loading)
    val sessionMap by LocalAnalyticsTracker.sessionSummaries.collectAsStateWithLifecycle()
    val sessionList = remember(sessionMap) { sessionMap.values.sortedByDescending { it.views + it.errorCount } }

    LazyColumn(
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item(key = "cloud_header") {
            Text(
                text = "Cloud Telemetry (last 200 events)",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground,
            )
        }
        when (val current = cloudState) {
            AdminListState.Loading -> item { CircularProgressIndicator() }
            is AdminListState.Error -> item {
                Text(current.message, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }
            is AdminListState.Ready -> {
                if (current.items.isEmpty()) {
                    item {
                        Text(
                            "No cloud telemetry events recorded yet. Events are logged automatically when signed-in users play video.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                } else {
                    items(current.items, key = { "cloud_${it.movieId}" }) { summary ->
                        AnalyticsSummaryCard(summary)
                    }
                }
            }
        }

        item(key = "session_header") {
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "This Device Session (privacy-safe local counters)",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground,
            )
        }
        if (sessionList.isEmpty()) {
            item {
                Text(
                    "No playback events on this device session yet.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        } else {
            items(sessionList, key = { "local_${it.movieId}" }) { summary ->
                AnalyticsSummaryCard(summary)
            }
        }
    }
}

@Composable
private fun AnalyticsSummaryCard(summary: MovieAnalyticsSummary) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(0.75.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = summary.movieTitle,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onBackground,
            )
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                MetricPill(label = "Views", value = summary.views.toString())
                MetricPill(label = "Buffers", value = "${summary.bufferCount} (${summary.totalBufferMs / 1000}s)")
                MetricPill(label = "Errors", value = summary.errorCount.toString())
            }
        }
    }
}

@Composable
private fun MetricPill(label: String, value: String) {
    Column {
        Text(text = label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(text = value, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.secondary)
    }
}
