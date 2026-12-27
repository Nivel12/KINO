package com.example.ui.navigation

import android.net.Uri

object KinoRoutes {
    const val HOME = "home"
    const val DISCOVER = "discover"
    const val WATCHLIST = "watchlist"
    const val DETAIL = "detail/{movieId}"
    const val PLAYER = "player/{movieId}?startFromZero={startFromZero}"

    fun detail(movieId: String): String = "detail/${Uri.encode(movieId)}"

    fun player(movieId: String, startFromZero: Boolean = false): String =
        "player/${Uri.encode(movieId)}?startFromZero=$startFromZero"
}
