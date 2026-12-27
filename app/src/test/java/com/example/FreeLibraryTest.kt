package com.example

import com.example.data.model.Genre
import com.example.data.model.MovieCatalog
import com.example.data.model.NovelGenre
import com.example.data.remote.FreeEbookItem
import com.example.data.remote.FreeLibraryService
import com.example.data.remote.GutenbergChapterParser
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class FreeLibraryTest {

    @Test
    fun stripsGutenbergHeaderAndFooterAndSplitsChapters() {
        val raw = """
            The Project Gutenberg eBook of Sample Tale
            *** START OF THE PROJECT GUTENBERG EBOOK SAMPLE TALE ***

            CHAPTER I. The Harbor

            ${"Morning mist settled quietly over the stone pier as fishermen prepared sails for the tide. ".repeat(5)}

            CHAPTER II. The Storm

            ${"Dark thunder rolled from the eastern horizon while lanterns flickered safely inside every door. ".repeat(5)}

            CHAPTER III. The Return

            ${"Calm silver dawn revealed returning boats lined neatly along the harbor wall once again. ".repeat(5)}

            *** END OF THE PROJECT GUTENBERG EBOOK SAMPLE TALE ***
            Legal license footer that must not appear in chapters.
        """.trimIndent()

        val item = FreeEbookItem(
            pgId = 999999,
            title = "Sample Tale",
            author = "Test Author",
            genre = NovelGenre.CLASSICS,
            year = 1900,
            chapterHint = "3 ch",
            synopsis = "A sample.",
            textUrl = "https://www.gutenberg.org/cache/epub/999999/pg999999.txt",
        )
        val novel = GutenbergChapterParser.parseToNovel(item, raw)

        assertEquals(3, novel.chapters.size)
        assertTrue(novel.chapters[0].title.contains("CHAPTER I"))
        assertTrue(novel.chapters[2].title.contains("CHAPTER III"))
        assertFalse(novel.toOfflineBundleText().contains("Legal license footer"))
        assertEquals("pg_999999", novel.id)
    }

    @Test
    fun allowsOnlyTrustedHttpsGutenbergHosts() {
        assertTrue(FreeLibraryService.isAllowedUrl("https://www.gutenberg.org/cache/epub/1342/pg1342.txt"))
        assertTrue(FreeLibraryService.isAllowedUrl("https://gutendex.com/books/?search=austen"))
        assertFalse(FreeLibraryService.isAllowedUrl("http://www.gutenberg.org/cache/epub/1342/pg1342.txt"))
        assertFalse(FreeLibraryService.isAllowedUrl("https://evil.example.com/book.txt"))
        assertFalse(FreeLibraryService.isAllowedUrl("https://127.0.0.1/internal"))
    }

    @Test
    fun curatedClassicsAndDocumentariesAndSeriesArePresent() {
        assertTrue(FreeLibraryService.curatedClassics.size >= 10)
        assertTrue(FreeLibraryService.curatedClassics.all { FreeLibraryService.isAllowedUrl(it.textUrl) })

        val docs = MovieCatalog.films.filter { Genre.DOCUMENTARY in it.genres && it.durationMs >= 25 * 60_000L }
        assertTrue("Expected at least 4 full-length documentaries", docs.size >= 4)

        val seriesEps = MovieCatalog.films.filter { it.id.startsWith("sherlock_holmes_1954") }
        assertEquals(2, seriesEps.size)
    }
}
