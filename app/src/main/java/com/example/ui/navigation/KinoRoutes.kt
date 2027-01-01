package com.example.ui.navigation

import android.net.Uri

object KinoRoutes {
    const val HOME = "home"
    const val DISCOVER = "discover"
    const val NOVELS = "novels"
    const val WATCHLIST = "watchlist"
    const val DETAIL = "detail/{movieId}"
    const val PLAYER = "player/{movieId}?startFromZero={startFromZero}"
    const val NOVEL_DETAIL = "novel/{novelId}"
    const val READER = "reader/{novelId}/{chapterIndex}"
    const val WATCH_PARTY = "party/{movieId}?code={code}"
    const val ADMIN = "admin"
    const val PRIVACY_NOTICE = "privacy"
    const val AI_CONCIERGE = "ai_concierge"

    fun detail(movieId: String): String = "detail/${Uri.encode(movieId)}"

    fun player(movieId: String, startFromZero: Boolean = false): String =
        "player/${Uri.encode(movieId)}?startFromZero=$startFromZero"

    fun novelDetail(novelId: String): String = "novel/${Uri.encode(novelId)}"

    fun reader(novelId: String, chapterIndex: Int = 0): String =
        "reader/${Uri.encode(novelId)}/$chapterIndex"

    fun watchParty(movieId: String, code: String = ""): String =
        "party/${Uri.encode(movieId)}?code=${Uri.encode(code)}"
}

