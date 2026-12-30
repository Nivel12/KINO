package com.example.data.remote

import com.example.data.model.NovelGenre
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.URLEncoder
import java.util.Locale

/**
 * Queries Open Library's public-domain search API and resolves full-text plain UTF-8 scans
 * hosted on Internet Archive (archive.org). All URLs are strictly HTTPS and host-allowlisted.
 */
object OpenLibraryService {
    private const val SEARCH_BASE = "https://openlibrary.org/search.json"
    private const val PAGE_LIMIT = 14

    val curatedOpenLibraryBooks: List<FreeEbookItem> = listOf(
        FreeEbookItem(
            pgId = 100001,
            title = "Around the World in Eighty Days",
            author = "Jules Verne",
            genre = NovelGenre.FANTASY,
            year = 1873,
            chapterHint = "37 ch",
            synopsis = "Phileas Fogg wagers he can circle the globe in eighty days by steamship, rail, and sheer determination. Public-domain scan via Open Library / Internet Archive.",
            textUrl = "https://archive.org/download/aroundworldineig00vern/aroundworldineig00vern_djvu.txt",
            source = FreeBookSource.OPEN_LIBRARY,
            customId = "ol_aroundworldineig00vern",
        ),
        FreeEbookItem(
            pgId = 100002,
            title = "The Three Musketeers",
            author = "Alexandre Dumas",
            genre = NovelGenre.CLASSICS,
            year = 1844,
            chapterHint = "67 ch",
            synopsis = "Young d'Artagnan joins Athos, Porthos, and Aramis in a legendary swashbuckling saga of friendship and intrigue.",
            textUrl = "https://archive.org/download/threemusketeers00dumaiala/threemusketeers00dumaiala_djvu.txt",
            source = FreeBookSource.OPEN_LIBRARY,
            customId = "ol_threemusketeers00dumaiala",
        ),
        FreeEbookItem(
            pgId = 100003,
            title = "The Jungle Book",
            author = "Rudyard Kipling",
            genre = NovelGenre.FANTASY,
            year = 1894,
            chapterHint = "14 ch",
            synopsis = "Timeless interwoven fables following Mowgli, Baloo, and Bagheera through the monsoon forests.",
            textUrl = "https://archive.org/download/junglebook00kipliala/junglebook00kipliala_djvu.txt",
            source = FreeBookSource.OPEN_LIBRARY,
            customId = "ol_junglebook00kipliala",
        ),
        FreeEbookItem(
            pgId = 100004,
            title = "Journey to the Center of the Earth",
            author = "Jules Verne",
            genre = NovelGenre.SCI_FI,
            year = 1864,
            chapterHint = "45 ch",
            synopsis = "A coded Icelandic manuscript leads explorers down a volcanic crater into an astonishing subterranean world.",
            textUrl = "https://archive.org/download/journeytocentero00vern/journeytocentero00vern_djvu.txt",
            source = FreeBookSource.OPEN_LIBRARY,
            customId = "ol_journeytocentero00vern",
        ),
        FreeEbookItem(
            pgId = 100005,
            title = "The Odyssey",
            author = "Homer",
            genre = NovelGenre.CLASSICS,
            year = 1899,
            chapterHint = "24 books",
            synopsis = "The ancient epic recounting Odysseus's ten-year voyage home across stormy seas and mythic islands.",
            textUrl = "https://archive.org/download/odysseyhomer00butlgoog/odysseyhomer00butlgoog_djvu.txt",
            source = FreeBookSource.OPEN_LIBRARY,
            customId = "ol_odysseyhomer00butlgoog",
        ),
        FreeEbookItem(
            pgId = 100006,
            title = "King Solomon's Mines",
            author = "H. Rider Haggard",
            genre = NovelGenre.AFRICAN_FICTION,
            year = 1885,
            chapterHint = "20 ch",
            synopsis = "A classic nineteenth-century adventure novel set across dramatic African plains and uncharted mountains. Public domain.",
            textUrl = "https://archive.org/download/kingsolomonsmine00hagg/kingsolomonsmine00hagg_djvu.txt",
            source = FreeBookSource.OPEN_LIBRARY,
            customId = "ol_kingsolomonsmine00hagg",
        ),
    )

    suspend fun search(
        query: String,
        topic: FreeBookTopic,
        page: Int = 1,
    ): Result<FreeLibraryPage> = withContext(Dispatchers.IO) {
        val effectiveQuery = query.trim().ifBlank { topic.openLibraryQuery }
        val encoded = URLEncoder.encode(effectiveQuery, "UTF-8")
        val endpoint = "$SEARCH_BASE?q=$encoded&has_fulltext=true&public_scan_b=true&language=eng" +
            "&fields=key,title,author_name,first_publish_year,ia,subject,public_scan_b" +
            "&limit=$PAGE_LIMIT&page=$page"
        runCatching {
            val body = FreeLibraryService.fetchAllowedHttpsString(endpoint)
            val items = parseSearchResponse(body, topic)
            val nextUrl = if (items.size >= PAGE_LIMIT) "openlibrary:page:${page + 1}:$effectiveQuery" else null
            FreeLibraryPage(items = items, nextPageToken = nextUrl)
        }
    }

    fun parseSearchResponse(jsonText: String, fallbackTopic: FreeBookTopic): List<FreeEbookItem> {
        val root = JSONObject(jsonText)
        val docs = root.optJSONArray("docs") ?: return emptyList()
        val results = mutableListOf<FreeEbookItem>()

        for (i in 0 until docs.length()) {
            val doc = docs.optJSONObject(i) ?: continue
            if (!doc.optBoolean("public_scan_b", false)) continue
            val title = doc.optString("title").trim()
            if (title.isBlank()) continue

            val iaArr = doc.optJSONArray("ia") ?: continue
            var iaId: String? = null
            for (j in 0 until iaArr.length()) {
                val candidate = iaArr.optString(j).trim()
                if (candidate.matches(Regex("""^[A-Za-z0-9._\-]{4,120}$"""))) {
                    iaId = candidate
                    break
                }
            }
            if (iaId == null) continue

            val authorsArr = doc.optJSONArray("author_name")
            val author = if (authorsArr != null && authorsArr.length() > 0) {
                authorsArr.optString(0).trim().ifBlank { "Unknown Author" }
            } else {
                "Unknown Author"
            }

            val year = doc.optInt("first_publish_year", 0).coerceAtLeast(0)
            val subjectsLower = buildString {
                val sub = doc.optJSONArray("subject") ?: return@buildString
                for (k in 0 until minOf(sub.length(), 10)) append(sub.optString(k)).append(' ')
            }.lowercase(Locale.US)

            val genre = when {
                "africa" in subjectsLower -> NovelGenre.AFRICAN_FICTION
                "science fiction" in subjectsLower || "sci-fi" in subjectsLower -> NovelGenre.SCI_FI
                "mystery" in subjectsLower || "detective" in subjectsLower || "horror" in subjectsLower -> NovelGenre.MYSTERY
                "fantasy" in subjectsLower || "adventure" in subjectsLower || "fairy" in subjectsLower -> NovelGenre.FANTASY
                fallbackTopic == FreeBookTopic.SCI_FI -> NovelGenre.SCI_FI
                fallbackTopic == FreeBookTopic.MYSTERY -> NovelGenre.MYSTERY
                fallbackTopic == FreeBookTopic.AFRICA -> NovelGenre.AFRICAN_FICTION
                fallbackTopic == FreeBookTopic.ADVENTURE -> NovelGenre.FANTASY
                else -> NovelGenre.CLASSICS
            }

            val textUrl = "https://archive.org/download/$iaId/${iaId}_djvu.txt"
            if (!FreeLibraryService.isAllowedUrl(textUrl)) continue

            results.add(
                FreeEbookItem(
                    pgId = (iaId.hashCode() and 0x7FFFFFFF).coerceAtLeast(200_000),
                    title = title.take(120),
                    author = author.take(80),
                    genre = genre,
                    year = year,
                    chapterHint = "Full scan",
                    synopsis = "Public-domain full-text scan from Open Library / Internet Archive. Downloads once for offline reading in Kino.",
                    textUrl = textUrl,
                    source = FreeBookSource.OPEN_LIBRARY,
                    customId = "ol_$iaId",
                ),
            )
            if (results.size >= PAGE_LIMIT) break
        }
        return results
    }
}
