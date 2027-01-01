package com.example.util

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.distinctUntilChanged

/**
 * Overlay states for video buffering and internet connectivity.
 */
enum class VideoConnectionState {
    /** Nothing shown over the video (playing, ready, or within the 300 ms debounce window). */
    HIDDEN,

    /** Online and buffering for at least 300 ms (6 blades spinning around pulsing play triangle). */
    BUFFERING,

    /** Online and buffering for more than 3 s (keeps spinning + slow connection copy). */
    SLOW_INTERNET,

    /** Offline without sufficient buffer or failed offline (animation frozen + no internet copy). */
    NO_INTERNET,
}

/**
 * Pure state resolver for the video player buffering / slow / offline overlay.
 *
 * Rules:
 * - Local downloaded videos (`isLocalOfflinePlayback == true`) never show slow/no-internet alerts.
 * - While the player already has enough buffer (`isBuffering == false && !errorIsOffline`),
 *   keep playing silently even when offline until the buffer actually runs out.
 * - When offline and starved/failed, freeze on [VideoConnectionState.NO_INTERNET].
 * - When online and buffering: wait 300 ms before showing [VideoConnectionState.BUFFERING],
 *   and escalate to [VideoConnectionState.SLOW_INTERNET] after 3 000 ms.
 */
fun resolveVideoConnectionState(
    isLocalOfflinePlayback: Boolean,
    isValidatedOnline: Boolean,
    isBuffering: Boolean,
    bufferingElapsedMs: Long,
    hasNonOfflineError: Boolean,
    errorIsOffline: Boolean,
    isPlaying: Boolean = false,
    isPlayWhenReady: Boolean = true,
    bufferingDelayMs: Long = 300L,
    slowInternetDelayMs: Long = 3_000L,
): VideoConnectionState {
    if (hasNonOfflineError) return VideoConnectionState.HIDDEN

    // Never interrupt active playback while buffered or playing frames
    if (isPlaying && !errorIsOffline) return VideoConnectionState.HIDDEN

    if (!isLocalOfflinePlayback && !isValidatedOnline && (isBuffering || errorIsOffline)) {
        return VideoConnectionState.NO_INTERNET
    }

    if (!isBuffering || !isPlayWhenReady) return VideoConnectionState.HIDDEN

    if (bufferingElapsedMs < bufferingDelayMs) {
        return VideoConnectionState.HIDDEN
    }

    return if (!isLocalOfflinePlayback && isValidatedOnline && bufferingElapsedMs >= slowInternetDelayMs) {
        VideoConnectionState.SLOW_INTERNET
    } else {
        VideoConnectionState.BUFFERING
    }
}

/**
 * Returns true only when the active network declares both [NetworkCapabilities.NET_CAPABILITY_INTERNET]
 * and [NetworkCapabilities.NET_CAPABILITY_VALIDATED].
 */
fun Context.isInternetValidated(): Boolean {
    val cm = getSystemService(ConnectivityManager::class.java) ?: return true
    val activeNetwork = cm.activeNetwork ?: return false
    val capabilities = cm.getNetworkCapabilities(activeNetwork) ?: return false
    return capabilities.hasValidatedInternet()
}

private fun NetworkCapabilities.hasValidatedInternet(): Boolean =
    hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
        hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)

/**
 * Observes validated internet connectivity in real time via [ConnectivityManager.NetworkCallback].
 */
class NetworkConnectivityObserver(private val context: Context) {

    fun observeIsValidatedOnline(): Flow<Boolean> = callbackFlow {
        val cm = context.getSystemService(ConnectivityManager::class.java)
        if (cm == null) {
            trySend(true)
            awaitClose { }
            return@callbackFlow
        }

        // Emit immediate state on subscription
        trySend(context.isInternetValidated())

        val callback = object : ConnectivityManager.NetworkCallback() {
            override fun onAvailable(network: Network) {
                trySend(context.isInternetValidated())
            }

            override fun onLost(network: Network) {
                trySend(context.isInternetValidated())
            }

            override fun onUnavailable() {
                trySend(false)
            }

            override fun onCapabilitiesChanged(
                network: Network,
                networkCapabilities: NetworkCapabilities,
            ) {
                val activeMatches = cm.activeNetwork == network
                val validated = if (activeMatches) {
                    networkCapabilities.hasValidatedInternet()
                } else {
                    context.isInternetValidated()
                }
                trySend(validated)
            }
        }

        val request = NetworkRequest.Builder()
            .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
            .build()

        runCatching {
            cm.registerNetworkCallback(request, callback)
        }.onFailure {
            trySend(context.isInternetValidated())
        }

        awaitClose {
            runCatching { cm.unregisterNetworkCallback(callback) }
        }
    }.distinctUntilChanged()
}
