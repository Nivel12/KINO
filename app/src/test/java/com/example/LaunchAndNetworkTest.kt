package com.example

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.provider.Settings
import com.example.util.LaunchStatePrefs
import com.example.util.VideoConnectionState
import com.example.util.isInternetValidated
import com.example.util.isSystemAnimationDisabled
import com.example.util.resolveVideoConnectionState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowNetworkCapabilities

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class LaunchAndNetworkTest {

    private lateinit var context: Context

    @Before
    fun setup() {
        context = RuntimeEnvironment.getApplication()
        LaunchStatePrefs.resetForTest(context)
    }

    @Test
    fun firstLaunchFlagTransitionsAfterCompletion() {
        assertTrue(LaunchStatePrefs.isFirstLaunch(context))
        LaunchStatePrefs.markFirstLaunchCompleted(context)
        assertFalse(LaunchStatePrefs.isFirstLaunch(context))
    }

    @Test
    fun systemAnimationScaleZeroMarksReducedMotion() {
        Settings.Global.putFloat(context.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 0f)
        assertTrue(context.isSystemAnimationDisabled())

        Settings.Global.putFloat(context.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f)
        assertFalse(context.isSystemAnimationDisabled())
    }

    @Test
    fun bufferingStaysHiddenBefore300msAndShowsAt300ms() {
        val beforeThreshold = resolveVideoConnectionState(
            isLocalOfflinePlayback = false,
            isValidatedOnline = true,
            isBuffering = true,
            bufferingElapsedMs = 299L,
            hasNonOfflineError = false,
            errorIsOffline = false,
        )
        assertEquals(VideoConnectionState.HIDDEN, beforeThreshold)

        val atThreshold = resolveVideoConnectionState(
            isLocalOfflinePlayback = false,
            isValidatedOnline = true,
            isBuffering = true,
            bufferingElapsedMs = 300L,
            hasNonOfflineError = false,
            errorIsOffline = false,
        )
        assertEquals(VideoConnectionState.BUFFERING, atThreshold)
    }

    @Test
    fun slowInternetTriggersAfter3SecondsWhenOnline() {
        val justBefore = resolveVideoConnectionState(
            isLocalOfflinePlayback = false,
            isValidatedOnline = true,
            isBuffering = true,
            bufferingElapsedMs = 2_999L,
            hasNonOfflineError = false,
            errorIsOffline = false,
        )
        assertEquals(VideoConnectionState.BUFFERING, justBefore)

        val atThreeSeconds = resolveVideoConnectionState(
            isLocalOfflinePlayback = false,
            isValidatedOnline = true,
            isBuffering = true,
            bufferingElapsedMs = 3_000L,
            hasNonOfflineError = false,
            errorIsOffline = false,
        )
        assertEquals(VideoConnectionState.SLOW_INTERNET, atThreeSeconds)
    }

    @Test
    fun offlineVideoKeepsPlayingWhileBufferedThenShowsNoInternetWhenStarved() {
        val stillBuffered = resolveVideoConnectionState(
            isLocalOfflinePlayback = false,
            isValidatedOnline = false,
            isBuffering = false,
            bufferingElapsedMs = 0L,
            hasNonOfflineError = false,
            errorIsOffline = false,
        )
        assertEquals(VideoConnectionState.HIDDEN, stillBuffered)

        val bufferRanOut = resolveVideoConnectionState(
            isLocalOfflinePlayback = false,
            isValidatedOnline = false,
            isBuffering = true,
            bufferingElapsedMs = 0L,
            hasNonOfflineError = false,
            errorIsOffline = false,
        )
        assertEquals(VideoConnectionState.NO_INTERNET, bufferRanOut)

        val offlineError = resolveVideoConnectionState(
            isLocalOfflinePlayback = false,
            isValidatedOnline = false,
            isBuffering = false,
            bufferingElapsedMs = 0L,
            hasNonOfflineError = false,
            errorIsOffline = true,
        )
        assertEquals(VideoConnectionState.NO_INTERNET, offlineError)
    }

    @Test
    fun downloadedLocalVideoNeverShowsNoInternetOrSlowInternet() {
        val offlineBuffering = resolveVideoConnectionState(
            isLocalOfflinePlayback = true,
            isValidatedOnline = false,
            isBuffering = true,
            bufferingElapsedMs = 5_000L,
            hasNonOfflineError = false,
            errorIsOffline = true,
        )
        assertEquals(VideoConnectionState.BUFFERING, offlineBuffering)

        val offlineReady = resolveVideoConnectionState(
            isLocalOfflinePlayback = true,
            isValidatedOnline = false,
            isBuffering = false,
            bufferingElapsedMs = 0L,
            hasNonOfflineError = false,
            errorIsOffline = false,
        )
        assertEquals(VideoConnectionState.HIDDEN, offlineReady)
    }

    @Test
    fun playingAndPausedVideoNeverShowSlowOrBufferingOverlay() {
        val activelyPlaying = resolveVideoConnectionState(
            isLocalOfflinePlayback = false,
            isValidatedOnline = true,
            isBuffering = true,
            bufferingElapsedMs = 8_000L,
            hasNonOfflineError = false,
            errorIsOffline = false,
            isPlaying = true,
            isPlayWhenReady = true,
        )
        assertEquals(VideoConnectionState.HIDDEN, activelyPlaying)

        val pausedWhileBuffering = resolveVideoConnectionState(
            isLocalOfflinePlayback = false,
            isValidatedOnline = true,
            isBuffering = true,
            bufferingElapsedMs = 8_000L,
            hasNonOfflineError = false,
            errorIsOffline = false,
            isPlaying = false,
            isPlayWhenReady = false,
        )
        assertEquals(VideoConnectionState.HIDDEN, pausedWhileBuffering)
    }

    @Test
    fun internetCheckRequiresBothInternetAndValidatedCapabilities() {
        val cm = context.getSystemService(ConnectivityManager::class.java)
        val shadowCm = shadowOf(cm)
        val activeNetwork = cm.activeNetwork
        val caps = ShadowNetworkCapabilities.newInstance()

        shadowOf(caps).addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
        shadowCm.setNetworkCapabilities(activeNetwork, caps)
        assertFalse(context.isInternetValidated())

        shadowOf(caps).addCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
        shadowCm.setNetworkCapabilities(activeNetwork, caps)
        assertTrue(context.isInternetValidated())
    }
}
