package com.example.data.remote

import android.content.Context
import androidx.compose.runtime.Immutable
import com.example.data.model.CoverMotif
import com.example.data.model.CoverPalette
import com.example.data.model.Novel
import com.example.data.model.NovelChapter
import com.example.data.model.NovelGenre
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.util.Locale

@Immutable
data class FreeEbookItem(
    val pgId: Int,
    val title: String,
    val author: String,
    val genre: NovelGenre,
    val year: Int,
    val chapterHint: String,
    val synopsis: String,
    val textUrl: String,
) {
    val novelId: String get() = "pg_$pgId"
}

object GutenbergChapterParser {
    private const val MAX_CHAPTERS = 120
    private const val WORDS_PER_MINUTE = 200
    private const val FALLBACK_WORDS_PER_CHAPTER = 1_100

    private val startMarkers = listOf(
        Regex("""\*\*\*\s*START OF (THE|THIS) PROJECT GUTENBERG EBOOK.*?\*\*\*""", RegexOption.IGNORE_CASE),
    )
    private val endMarkers = listOf(
        Regex("""\*\*\*\s*END OF (THE|THIS) PROJECT GUTENBERG EBOOK.*?\*\*\*""", RegexOption.IGNORE_CASE),
        Regex("""End of the Project Gutenberg EBook""", RegexOption.IGNORE_CASE),
        Regex("""End of Project Gutenberg's""", RegexOption.IGNORE_CASE),
    )
    private val chapterHeadingRegex = Regex(
        """^(CHAPTER|PART|BOOK|STAVE|LETTER|VOLUME)\s+([IVXLCDM]+|\d+|ONE|TWO|THREE|FOUR|FIVE|SIX|SEVEN|EIGHT|NINE|TEN|ELEVEN|TWELVE)\b.*$""",
        RegexOption.IGNORE_CASE,
    )

    fun stripGutenbergBoilerplate(raw: String): String {
        var text = raw.replace("\r\n", "\n").replace("\r", "\n")
        for (marker in startMarkers) {
            val match = marker.find(text)
            if (match != null) {
                text = text.substring(match.range.last + 1)
                break
            }
        }
        for (marker in endMarkers) {
            val match = marker.find(text)
            if (match != null) {
                text = text.substring(0, match.range.first)
                break
            }
        }
        return text.trim()
    }

    fun parseToNovel(item: FreeEbookItem, rawText: String): Novel {
        val clean = stripGutenbergBoilerplate(rawText)
        val rawParagraphs = clean
            .split(Regex("""\n{2,}"""))
            .map { block ->
                block.lines()
                    .map { it.trim() }
                    .filter { it.isNotEmpty() }
                    .joinToString(" ")
            }
            .filter { it.isNotBlank() }

        val grouped = mutableListOf<Pair<String, MutableList<String>>>()
        var currentTitle: String? = null
        var currentParas = mutableListOf<String>()

        for (para in rawParagraphs) {
            val looksLikeHeading = para.length in 5..96 && chapterHeadingRegex.matches(para)
            if (looksLikeHeading) {
                if (currentTitle != null && currentParas.isNotEmpty()) {
                    grouped.add(currentTitle to currentParas)
                }
                currentTitle = para.replace(Regex("""\s+"""), " ").trimEnd('.')
                currentParas = mutableListOf()
            } else if (para.length >= 2) {
                if (currentTitle == null) {
                    currentTitle = "Opening"
                }
                currentParas.add(para)
            }
        }
        if (currentTitle != null && currentParas.isNotEmpty()) {
            grouped.add(currentTitle to currentParas)
        }

        // Remove tiny table-of-contents entries when real chapters exist
        val substantial = grouped.filter { it.second.isNotEmpty() && it.second.sumOf { p -> p.length } >= 180 }

        val finalPairs: List<Pair<String, List<String>>> = if (substantial.size >= 3) {
            substantial.take(MAX_CHAPTERS).map { it.first to it.second.toList() }
        } else {
            // Fallback chunking into readable multi-minute sections
            val chunks = mutableListOf<Pair<String, List<String>>>()
            var buf = mutableListOf<String>()
            var wordCount = 0
            for (para in rawParagraphs) {
                buf.add(para)
                wordCount += para.split(' ').count { it.isNotBlank() }
                if (wordCount >= FALLBACK_WORDS_PER_CHAPTER) {
                    chunks.add("Part ${chunks.size + 1}" to buf.toList())
                    buf = mutableListOf()
                    wordCount = 0
                    if (chunks.size >= MAX_CHAPTERS) break
                }
            }
            if (buf.isNotEmpty() && chunks.size < MAX_CHAPTERS) {
                chunks.add("Part ${chunks.size + 1}" to buf.toList())
            }
            chunks.ifEmpty { listOf("Chapter 1" to listOf(clean.take(4_000).ifBlank { "Text unavailable." })) }
        }

        val chapters = finalPairs.mapIndexed { idx, (heading, paras) ->
            val words = paras.sumOf { p -> p.count { it == ' ' } + 1 }
            val estMinutes = (words / WORDS_PER_MINUTE).coerceIn(2, 45)
            NovelChapter(
                id = "${item.novelId}_ch_${idx + 1}",
                number = idx + 1,
                title = heading.take(72),
                estimatedMinutes = estMinutes,
                paragraphs = paras,
            )
        }

        val palette = paletteForGenre(item.genre, item.pgId)
        return Novel(
            id = item.novelId,
            title = item.title,
            author = item.author,
            synopsis = item.synopsis.ifBlank {
                "Public-domain classic from Project Gutenberg (${chapters.size} chapters). Cached locally on your device for offline reading."
            },
            genres = listOf(item.genre, NovelGenre.CLASSICS).distinct(),
            year = item.year,
            rating = 4.7,
            isTrending = false,
            coverPalette = palette,
            coverMotif = motifForGenre(item.genre),
            chapters = chapters,
        )
    }

    private fun paletteForGenre(genre: NovelGenre, seed: Int): CoverPalette = when (genre) {
        NovelGenre.MYSTERY -> CoverPalette(0xFF202433, 0xFF0A0C12, 0xFFDDA15E)
        NovelGenre.SCI_FI -> CoverPalette(0xFF152536, 0xFF080D14, 0xFF7FD1E8)
        NovelGenre.FANTASY -> CoverPalette(0xFF2A1D33, 0xFF0E0913, 0xFFE8B474)
        else -> when (seed % 3) {
            0 -> CoverPalette(0xFF261E24, 0xFF0C090C, 0xFFE0B36E)
            1 -> CoverPalette(0xFF1B2B28, 0xFF08100E, 0xFF98D4B8)
            else -> CoverPalette(0xFF2B221A, 0xFF0E0A07, 0xFFF0A868)
        }
    }

    private fun motifForGenre(genre: NovelGenre): CoverMotif = when (genre) {
        NovelGenre.SCI_FI -> CoverMotif.ORBIT
        NovelGenre.MYSTERY -> CoverMotif.LANTERN
        NovelGenre.FANTASY -> CoverMotif.PRISM
        NovelGenre.AFRICAN_FICTION -> CoverMotif.BAOBAB
        else -> CoverMotif.COMPASS
    }
}

object FreeLibraryService {
    private const val GUTENDEX_BASE = "https://gutendex.com/books/"
    private const val MAX_BYTES = 3_500_000 // 3.5 MB safety cap for mobile data & RAM
    private const val CONNECT_TIMEOUT_MS = 12_000
    private const val READ_TIMEOUT_MS = 20_000
    private val ALLOWED_HOSTS = setOf("gutendex.com", "www.gutenberg.org", "gutenberg.org")

    /** Instant, curated Project Gutenberg public-domain epics (20–117 chapters each). */
    val curatedClassics: List<FreeEbookItem> = listOf(
        FreeEbookItem(
            pgId = 1342,
            title = "Pride and Prejudice",
            author = "Jane Austen",
            genre = NovelGenre.CLASSICS,
            year = 1813,
            chapterHint = "61 ch",
            synopsis = "Jane Austen's sparkling classic of wit, independence, and first impressions across Regency England. Full public-domain text via Project Gutenberg.",
            textUrl = "https://www.gutenberg.org/cache/epub/1342/pg1342.txt",
        ),
        FreeEbookItem(
            pgId = 345,
            title = "Dracula",
            author = "Bram Stoker",
            genre = NovelGenre.MYSTERY,
            year = 1897,
            chapterHint = "27 ch",
            synopsis = "Told through journals, letters, and ship logs from Transylvania to London, Bram Stoker's immortal gothic thriller spans twenty-seven gripping chapters.",
            textUrl = "https://www.gutenberg.org/cache/epub/345/pg345.txt",
        ),
        FreeEbookItem(
            pgId = 84,
            title = "Frankenstein",
            author = "Mary Shelley",
            genre = NovelGenre.SCI_FI,
            year = 1818,
            chapterHint = "24 ch",
            synopsis = "The foundational science-fiction novel tracing ambition, loneliness, and responsibility from Geneva to the Arctic ice.",
            textUrl = "https://www.gutenberg.org/cache/epub/84/pg84.txt",
        ),
        FreeEbookItem(
            pgId = 120,
            title = "Treasure Island",
            author = "Robert Louis Stevenson",
            genre = NovelGenre.FANTASY,
            year = 1883,
            chapterHint = "34 ch",
            synopsis = "A timeless sea adventure packed with treasure maps, mutiny, and unforgettable characters across thirty-four crisp chapters.",
            textUrl = "https://www.gutenberg.org/cache/epub/120/pg120.txt",
        ),
        FreeEbookItem(
            pgId = 1661,
            title = "The Adventures of Sherlock Holmes",
            author = "Arthur Conan Doyle",
            genre = NovelGenre.MYSTERY,
            year = 1892,
            chapterHint = "12 cases",
            synopsis = "Twelve classic detective mysteries solved by Sherlock Holmes and Dr. John Watson in fog-wrapped Victorian London.",
            textUrl = "https://www.gutenberg.org/cache/epub/1661/pg1661.txt",
        ),
        FreeEbookItem(
            pgId = 98,
            title = "A Tale of Two Cities",
            author = "Charles Dickens",
            genre = NovelGenre.CLASSICS,
            year = 1859,
            chapterHint = "45 ch",
            synopsis = "Love, sacrifice, and upheaval spanning London and Paris during the French Revolution in one of literature's most sweeping novels.",
            textUrl = "https://www.gutenberg.org/cache/epub/98/pg98.txt",
        ),
        FreeEbookItem(
            pgId = 1260,
            title = "Jane Eyre",
            author = "Charlotte Brontë",
            genre = NovelGenre.CLASSICS,
            year = 1847,
            chapterHint = "38 ch",
            synopsis = "An orphaned governess charts her own fiercely honest path through Thornfield Hall's secrets and storms.",
            textUrl = "https://www.gutenberg.org/cache/epub/1260/pg1260.txt",
        ),
        FreeEbookItem(
            pgId = 35,
            title = "The Time Machine",
            author = "H. G. Wells",
            genre = NovelGenre.SCI_FI,
            year = 1895,
            chapterHint = "12 ch",
            synopsis = "A bold Victorian inventor travels far into humanity's distant future in the classic novella that launched modern time-travel fiction.",
            textUrl = "https://www.gutenberg.org/cache/epub/35/pg35.txt",
        ),
        FreeEbookItem(
            pgId = 2701,
            title = "Moby-Dick",
            author = "Herman Melville",
            genre = NovelGenre.CLASSICS,
            year = 1851,
            chapterHint = "120 ch",
            synopsis = "Ishmael joins Captain Ahab aboard the Pequod on an epic ocean voyage across the globe. A monumental multi-week read.",
            textUrl = "https://www.gutenberg.org/cache/epub/2701/pg2701.txt",
        ),
        FreeEbookItem(
            pgId = 64317,
            title = "The Great Gatsby",
            author = "F. Scott Fitzgerald",
            genre = NovelGenre.CLASSICS,
            year = 1925,
            chapterHint = "9 ch",
            synopsis = "Jazz-age ambition, illusion, and yearning along Long Island's gleaming bay—now in the public domain.",
            textUrl = "https://www.gutenberg.org/cache/epub/64317/pg64317.txt",
        ),
        FreeEbookItem(
            pgId = 11,
            title = "Alice's Adventures in Wonderland",
            author = "Lewis Carroll",
            genre = NovelGenre.FANTASY,
            year = 1865,
            chapterHint = "12 ch",
            synopsis = "Follow Alice down the rabbit hole into a whimsical dreamworld of riddles, tea parties, and unforgettable wordplay.",
            textUrl = "https://www.gutenberg.org/cache/epub/11/pg11.txt",
        ),
        FreeEbookItem(
            pgId = 1184,
            title = "The Count of Monte Cristo",
            author = "Alexandre Dumas",
            genre = NovelGenre.MYSTERY,
            year = 1844,
            chapterHint = "117 ch",
            synopsis = "Betrayal, daring escape, hidden island treasure, and patient justice—one of the longest, most addictive adventure novels ever written.",
            textUrl = "https://www.gutenberg.org/cache/epub/1184/pg1184.txt",
        ),
    )

    suspend fun searchGutendex(query: String): Result<List<FreeEbookItem>> = withContext(Dispatchers.IO) {
        val trimmed = query.trim()
        val encoded = URLEncoder.encode(trimmed, "UTF-8")
        val endpoint = if (trimmed.isEmpty()) {
            "$GUTENDEX_BASE?languages=en&copyright=false&sort=popular"
        } else {
            "$GUTENDEX_BASE?languages=en&copyright=false&search=$encoded"
        }
        runCatching {
            val body = fetchAllowedHttpsString(endpoint)
            parseGutendexResponse(body)
        }
    }

    private fun parseGutendexResponse(jsonText: String): List<FreeEbookItem> {
        val root = JSONObject(jsonText)
        val results = root.optJSONArray("results") ?: return emptyList()
        val items = mutableListOf<FreeEbookItem>()
        for (i in 0 until results.length()) {
            val obj = results.optJSONObject(i) ?: continue
            val pgId = obj.optInt("id", -1)
            if (pgId <= 0) continue
            val title = obj.optString("title").trim()
            if (title.isBlank()) continue
            val authorsArr = obj.optJSONArray("authors")
            val author = if (authorsArr != null && authorsArr.length() > 0) {
                authorsArr.optJSONObject(0)?.optString("name")?.trim().orEmpty()
                    .ifBlank { "Unknown Author" }
            } else {
                "Unknown Author"
            }
            val formats = obj.optJSONObject("formats") ?: continue
            val textUrl = formats.optString("text/plain; charset=utf-8")
                .ifBlank { formats.optString("text/plain; charset=us-ascii") }
                .ifBlank { formats.optString("text/plain") }
                .ifBlank { "https://www.gutenberg.org/cache/epub/$pgId/pg$pgId.txt" }
            if (!isAllowedUrl(textUrl)) continue

            val subjects = buildString {
                val arr = obj.optJSONArray("subjects") ?: JSONArray()
                for (j in 0 until arr.length()) append(arr.optString(j)).append(' ')
            }.lowercase(Locale.US)
            val genre = when {
                "science fiction" in subjects || "sci-fi" in subjects -> NovelGenre.SCI_FI
                "mystery" in subjects || "detective" in subjects || "horror" in subjects -> NovelGenre.MYSTERY
                "fantasy" in subjects || "adventure" in subjects || "fairy" in subjects -> NovelGenre.FANTASY
                "africa" in subjects -> NovelGenre.AFRICAN_FICTION
                else -> NovelGenre.CLASSICS
            }
            val firstSummary = obj.optJSONArray("summaries")?.optString(0).orEmpty()
                .ifBlank { "Public-domain classic from Project Gutenberg. Downloads once as lightweight text for offline reading." }

            items.add(
                FreeEbookItem(
                    pgId = pgId,
                    title = title,
                    author = author,
                    genre = genre,
                    year = 0,
                    chapterHint = "Full book",
                    synopsis = firstSummary.take(260),
                    textUrl = textUrl,
                ),
            )
            if (items.size >= 16) break
        }
        return items
    }

    suspend fun downloadAndParse(context: Context, item: FreeEbookItem): Result<Novel> =
        withContext(Dispatchers.IO) {
            runCatching {
                val cache = FreeEbookCache(context)
                val cachedText = cache.readRawText(item.pgId)
                val rawText = if (!cachedText.isNullOrBlank()) {
                    cachedText
                } else {
                    val downloaded = fetchAllowedHttpsString(item.textUrl)
                    cache.saveBook(item, downloaded)
                    downloaded
                }
                GutenbergChapterParser.parseToNovel(item, rawText)
            }
        }

    fun isAllowedUrl(urlString: String): Boolean {
        return try {
            val u = URL(urlString)
            u.protocol.equals("https", ignoreCase = true) &&
                u.host.lowercase(Locale.US) in ALLOWED_HOSTS
        } catch (_: Exception) {
            false
        }
    }

    private fun fetchAllowedHttpsString(initialUrl: String): String {
        var currentUrl = initialUrl
        var redirects = 0
        while (redirects <= 3) {
            require(isAllowedUrl(currentUrl)) { "Untrusted ebook host blocked" }
            val conn = (URL(currentUrl).openConnection() as HttpURLConnection).apply {
                instanceFollowRedirects = false
                connectTimeout = CONNECT_TIMEOUT_MS
                readTimeout = READ_TIMEOUT_MS
                requestMethod = "GET"
                setRequestProperty("User-Agent", "KinoReader/1.0 (Android; Public Domain Library)")
            }
            try {
                val code = conn.responseCode
                if (code in 301..308) {
                    val location = conn.getHeaderField("Location")
                        ?: throw IllegalStateException("Redirect missing location")
                    currentUrl = URL(URL(currentUrl), location).toString()
                    redirects++
                    continue
                }
                if (code !in 200..299) {
                    throw IllegalStateException("Server returned HTTP $code")
                }
                val out = ByteArrayOutputStream()
                val buf = ByteArray(8_192)
                var total = 0
                conn.inputStream.use { stream ->
                    while (true) {
                        val read = stream.read(buf)
                        if (read <= 0) break
                        total += read
                        if (total > MAX_BYTES) break // Safely truncate gigantic multi-MB anthologies
                        out.write(buf, 0, read)
                    }
                }
                return out.toString("UTF-8")
            } finally {
                conn.disconnect()
            }
        }
        throw IllegalStateException("Too many redirects while fetching ebook")
    }
}

class FreeEbookCache(context: Context) {
    private val dir = File(context.applicationContext.filesDir, "free_library")
    private val indexFile = File(dir, "index.json")

    private fun textFile(pgId: Int): File = File(dir, "pg_$pgId.txt")

    fun saveBook(item: FreeEbookItem, rawText: String) {
        if (!dir.exists()) dir.mkdirs()
        textFile(item.pgId).writeText(rawText, Charsets.UTF_8)
        val entries = loadIndex().filterNot { it.pgId == item.pgId }.toMutableList()
        entries.add(0, item)
        saveIndex(entries)
    }

    fun readRawText(pgId: Int): String? {
        val f = textFile(pgId)
        return if (f.exists() && f.length() > 100L) f.readText(Charsets.UTF_8) else null
    }

    fun deleteBook(pgId: Int) {
        textFile(pgId).delete()
        val entries = loadIndex().filterNot { it.pgId == pgId }
        saveIndex(entries)
    }

    fun loadAllCachedNovels(): List<Novel> {
        return loadIndex().mapNotNull { item ->
            val raw = readRawText(item.pgId) ?: return@mapNotNull null
            runCatching { GutenbergChapterParser.parseToNovel(item, raw) }.getOrNull()
        }
    }

    fun loadIndex(): List<FreeEbookItem> {
        if (!indexFile.exists()) return emptyList()
        return runCatching {
            val arr = JSONArray(indexFile.readText(Charsets.UTF_8))
            buildList {
                for (i in 0 until arr.length()) {
                    val o = arr.optJSONObject(i) ?: continue
                    val pgId = o.optInt("pgId", -1)
                    if (pgId <= 0) continue
                    add(
                        FreeEbookItem(
                            pgId = pgId,
                            title = o.optString("title"),
                            author = o.optString("author"),
                            genre = runCatching { NovelGenre.valueOf(o.optString("genre")) }
                                .getOrDefault(NovelGenre.CLASSICS),
                            year = o.optInt("year", 0),
                            chapterHint = o.optString("chapterHint", "Full book"),
                            synopsis = o.optString("synopsis"),
                            textUrl = o.optString("textUrl"),
                        ),
                    )
                }
            }
        }.getOrDefault(emptyList())
    }

    private fun saveIndex(items: List<FreeEbookItem>) {
        if (!dir.exists()) dir.mkdirs()
        val arr = JSONArray()
        items.forEach { item ->
            arr.put(
                JSONObject().apply {
                    put("pgId", item.pgId)
                    put("title", item.title)
                    put("author", item.author)
                    put("genre", item.genre.name)
                    put("year", item.year)
                    put("chapterHint", item.chapterHint)
                    put("synopsis", item.synopsis)
                    put("textUrl", item.textUrl)
                },
            )
        }
        indexFile.writeText(arr.toString(), Charsets.UTF_8)
    }
}
