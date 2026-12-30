package com.example.data.model

import androidx.compose.runtime.Immutable

enum class NovelGenre(val label: String) {
    ALL("All"),
    AFRICAN_FICTION("African Fiction"),
    SCI_FI("Sci-Fi"),
    MYSTERY("Mystery"),
    FANTASY("Fantasy"),
    CLASSICS("Classics"),
    ESSAYS("Essays"),
}

enum class ReaderTheme(val label: String) {
    LIGHT("Light"),
    SEPIA("Sepia"),
    DARK("Dark"),
}

enum class CoverMotif {
    LANTERN,
    CALDERA,
    PRISM,
    HORIZON,
    MOUNTAIN,
    ORBIT,
    COMPASS,
    BAOBAB,
    RIFT,
}

@Immutable
data class CoverPalette(
    val topHex: Long,
    val bottomHex: Long,
    val accentHex: Long,
    val textHex: Long = 0xFFF7F2E8,
)

@Immutable
data class NovelChapter(
    val id: String,
    val number: Int,
    val title: String,
    val estimatedMinutes: Int,
    val paragraphs: List<String>,
)

@Immutable
data class Novel(
    val id: String,
    val title: String,
    val author: String,
    val synopsis: String,
    val genres: List<NovelGenre>,
    val year: Int,
    val rating: Double,
    val isTrending: Boolean,
    val coverPalette: CoverPalette,
    val coverMotif: CoverMotif,
    val chapters: List<NovelChapter>,
) {
    val primaryGenre: String
        get() = genres.firstOrNull { it != NovelGenre.ALL }?.label ?: "Fiction"

    val totalReadingMinutes: Int
        get() = chapters.sumOf { it.estimatedMinutes }

    val formattedReadingTime: String
        get() {
            val mins = totalReadingMinutes
            return if (mins >= 60) {
                val hours = mins / 60
                val rem = mins % 60
                if (rem == 0) "${hours}h" else "${hours}h ${rem}m"
            } else {
                "${mins}m"
            }
        }

    val isLongRead: Boolean
        get() = chapterCount >= 20

    val chapterCount: Int
        get() = chapters.size

    fun estimatedOfflineKb(): Int {
        val totalChars = title.length + author.length + synopsis.length +
            chapters.sumOf { ch -> ch.title.length + ch.paragraphs.sumOf { it.length } }
        return ((totalChars / 1024.0).toInt()).coerceAtLeast(1)
    }

    fun toOfflineBundleText(): String = buildString {
        appendLine(title)
        appendLine("By $author ($year)")
        appendLine()
        appendLine(synopsis)
        chapters.forEach { chapter ->
            appendLine()
            appendLine("--- Chapter ${chapter.number}: ${chapter.title} ---")
            chapter.paragraphs.forEach { para ->
                appendLine()
                appendLine(para)
            }
        }
    }

    fun suggestedFileName(): String {
        val slug = title.lowercase()
            .replace(Regex("""[^a-z0-9]+"""), "_")
            .trim('_')
            .take(48)
            .ifBlank { id }
        return "$slug.txt"
    }
}

@Immutable
data class ReadingProgress(
    val novelId: String,
    val chapterIndex: Int,
    val scrollOffset: Int,
    val chapterCount: Int,
    val updatedAtMs: Long,
) {
    val safeChapterIndex: Int
        get() = chapterIndex.coerceIn(0, (chapterCount - 1).coerceAtLeast(0))

    val progressFraction: Float
        get() = if (chapterCount <= 0) 0f
        else ((safeChapterIndex + 1).toFloat() / chapterCount.toFloat()).coerceIn(0f, 1f)
}

@Immutable
data class NovelBookmark(
    val id: String,
    val novelId: String,
    val chapterIndex: Int,
    val chapterTitle: String,
    val note: String,
    val createdAtMs: Long,
) {
    companion object {
        fun idFor(novelId: String, chapterIndex: Int): String = "${novelId}_ch_$chapterIndex"
    }
}
