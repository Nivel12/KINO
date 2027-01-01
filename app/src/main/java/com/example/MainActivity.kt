package com.example

import android.app.PictureInPictureParams
import android.content.Intent
import android.content.res.Configuration
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import android.util.Rational
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import com.example.ui.navigation.KinoApp
import com.example.ui.theme.KinoTheme
import com.example.util.configureAppCheck

class PipController(
    val isInPipMode: Boolean,
    val setAutoPipActive: (Boolean) -> Unit,
    val enterPipNow: () -> Boolean,
)

val LocalPipController = staticCompositionLocalOf {
    PipController(
        isInPipMode = false,
        setAutoPipActive = {},
        enterPipNow = { false },
    )
}

class MainActivity : ComponentActivity() {
    private var autoPipActive: Boolean = false
    private var isInPipModeState by mutableStateOf(false)
    private var incomingDeepLink by mutableStateOf<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        configureAppCheck(this, intent)
        incomingDeepLink = intent?.data?.toString()
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
        )
        setContent {
            val pipController = PipController(
                isInPipMode = isInPipModeState,
                setAutoPipActive = { active -> autoPipActive = active },
                enterPipNow = { enterVideoPip() },
            )
            CompositionLocalProvider(LocalPipController provides pipController) {
                KinoTheme {
                    KinoApp(
                        initialDeepLink = incomingDeepLink,
                        onDeepLinkConsumed = { incomingDeepLink = null },
                    )
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        incomingDeepLink = intent.data?.toString()
    }

    override fun onUserLeaveHint() {
        super.onUserLeaveHint()
        if (autoPipActive) {
            enterVideoPip()
        }
    }

    override fun onPictureInPictureModeChanged(
        isInPictureInPictureMode: Boolean,
        newConfig: Configuration,
    ) {
        super.onPictureInPictureModeChanged(isInPictureInPictureMode, newConfig)
        isInPipModeState = isInPictureInPictureMode
    }

    private fun enterVideoPip(): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return false
        return runCatching {
            val params = PictureInPictureParams.Builder()
                .setAspectRatio(Rational(16, 9))
                .build()
            enterPictureInPictureMode(params)
        }.getOrDefault(false)
    }
}
