package com.example.util

import android.content.Context
import android.provider.Settings

/**
 * Checks the system animator duration scale so Kino respects reduced or disabled animations.
 */
fun Context.isSystemAnimationDisabled(): Boolean {
    return runCatching {
        Settings.Global.getFloat(
            contentResolver,
            Settings.Global.ANIMATOR_DURATION_SCALE,
            1f,
        ) == 0f
    }.getOrDefault(false)
}

/**
 * Synchronous SharedPreferences flag so launch animation mode is known on frame 0 with zero delay.
 */
object LaunchStatePrefs {
    private const val PREFS_NAME = "kino_launch_prefs"
    private const val KEY_FIRST_LAUNCH_DONE = "has_completed_first_launch"

    fun isFirstLaunch(context: Context): Boolean {
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return !prefs.getBoolean(KEY_FIRST_LAUNCH_DONE, false)
    }

    fun markFirstLaunchCompleted(context: Context) {
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().putBoolean(KEY_FIRST_LAUNCH_DONE, true).apply()
    }

    /** Utility for unit tests or QA reset. */
    fun resetForTest(context: Context) {
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().remove(KEY_FIRST_LAUNCH_DONE).commit()
    }
}
