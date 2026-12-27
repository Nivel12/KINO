package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.PrivacyTip
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R

@Composable
fun PrivacyNoticeScreen(
    onBack: () -> Unit,
    onClearLocalData: () -> Unit,
    modifier: Modifier = Modifier,
) {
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
                modifier = Modifier.testTag("privacy_back_button"),
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = stringResource(R.string.cd_back),
                    tint = MaterialTheme.colorScheme.onBackground,
                )
            }
            Icon(
                imageVector = Icons.Rounded.PrivacyTip,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.secondary,
                modifier = Modifier.size(22.dp),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = stringResource(R.string.privacy_title),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground,
            )
        }

        LazyColumn(
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                PrivacySectionCard(
                    title = "1. Kenya Data Protection Act, 2019",
                    body = "Kino is designed with privacy-by-default and data minimization principles under Kenya's Data Protection Act, 2019 (KDPA). Regular viewers do not need an account or payment method to watch films or read novels.",
                )
            }
            item {
                PrivacySectionCard(
                    title = "2. Data Stored On Your Device",
                    body = "Watch history, My List, reading positions, bookmarks, thumbs up/down reactions, title requests, language preferences, Data Saver settings, and offline downloads are stored strictly on your device using Android Room and DataStore.",
                )
            }
            item {
                PrivacySectionCard(
                    title = "3. Optional Cloud Services & Sign-In",
                    body = "Google Sign-In (Firebase Auth) is used solely for the protected Admin Studio and optional synced Watch Party rooms. When signed in, playback diagnostics (views, buffering duration, and error codes without personal details) and chat messages may be processed by Google Cloud Firestore outside Kenya.",
                )
            }
            item {
                PrivacySectionCard(
                    title = "4. Media Security & Data Protection",
                    body = "Media streams require HTTPS connections. Short-lived signed URLs expire automatically and signing secrets are never stored inside this app. Admin access is enforced server-side via Firestore Security Rules.",
                )
            }
            item {
                PrivacySectionCard(
                    title = "5. Your Rights (Section 26, KDPA)",
                    body = "You have the right to be informed, access your data, correct inaccurate information, delete your on-device data at any time, withdraw consent for optional notifications, and lodge a complaint with Kenya's Office of the Data Protection Commissioner (ODPC) at odpc.go.ke.",
                )
            }
            item {
                PrivacySectionCard(
                    title = "6. Retention & Control",
                    body = "On-device data remains only until you clear it below or uninstall Kino. You can disable New Release notifications or Data Saver anytime under Preferences.",
                )
            }
            item {
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedButton(
                    onClick = onClearLocalData,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.6f)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("privacy_clear_local_data_button"),
                ) {
                    Icon(Icons.Rounded.DeleteSweep, contentDescription = null, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(stringResource(R.string.privacy_clear_data))
                }
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}

@Composable
private fun PrivacySectionCard(title: String, body: String) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(0.75.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.secondary,
            )
            Text(
                text = body,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
