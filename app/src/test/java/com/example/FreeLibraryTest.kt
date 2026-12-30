package com.example

import com.example.data.model.Genre
import com.example.data.model.MovieCatalog
import com.example.data.model.NovelGenre
import com.example.data.remote.FreeBookSource
import com.example.data.remote.FreeBookTopic
import com.example.data.remote.FreeEbookItem
import com.example.data.remote.FreeLibraryService
import com.example.data.remote.GutenbergChapterParser
import com.example.data.remote.OpenLibraryService
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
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
    fun allowsOnlyTrustedHttpsGutenbergAndOpenLibraryHosts() {
        assertTrue(FreeLibraryService.isAllowedUrl("https://www.gutenberg.org/cache/epub/1342/pg1342.txt"))
        assertTrue(FreeLibraryService.isAllowedUrl("https://gutendex.com/books/?search=austen"))
        assertTrue(FreeLibraryService.isAllowedUrl("https://openlibrary.org/search.json?q=verne"))
        assertTrue(FreeLibraryService.isAllowedUrl("https://archive.org/download/junglebook00kipliala/junglebook00kipliala_djvu.txt"))
        assertTrue(FreeLibraryService.isAllowedUrl("https://ia801402.us.archive.org/0/items/example/example_djvu.txt"))
        assertFalse(FreeLibraryService.isAllowedUrl("http://www.gutenberg.org/cache/epub/1342/pg1342.txt"))
        assertFalse(FreeLibraryService.isAllowedUrl("http://archive.org/download/example/example_djvu.txt"))
        assertFalse(FreeLibraryService.isAllowedUrl("https://evil-archive.org/book.txt"))
        assertFalse(FreeLibraryService.isAllowedUrl("https://evil.example.com/book.txt"))
        assertFalse(FreeLibraryService.isAllowedUrl("https://127.0.0.1/internal"))
    }

    @Test
    fun parsesOpenLibraryPublicScansOnly() {
        val sampleJson = """
            {
              "docs": [
                {
                  "title": "Public Adventure",
                  "author_name": ["Jane Writer"],
                  "first_publish_year": 1889,
                  "public_scan_b": true,
                  "ia": ["publicadventure00jane"],
                  "subject": ["Adventure", "Classic"]
                },
                {
                  "title": "Restricted Book",
                  "author_name": ["Modern Author"],
                  "public_scan_b": false,
                  "ia": ["restrictedbook2024"]
                },
                {
                  "title": "Missing Archive ID",
                  "author_name": ["No Scan"],
                  "public_scan_b": true
                }
              ]
            }
        """.trimIndent()

        val parsed = OpenLibraryService.parseSearchResponse(sampleJson, FreeBookTopic.ADVENTURE)
        assertEquals(1, parsed.size)
        assertEquals("ol_publicadventure00jane", parsed[0].novelId)
        assertEquals(FreeBookSource.OPEN_LIBRARY, parsed[0].source)
        assertEquals(
            "https://archive.org/download/publicadventure00jane/publicadventure00jane_djvu.txt",
            parsed[0].textUrl,
        )
        assertTrue(FreeLibraryService.isAllowedUrl(parsed[0].textUrl))
    }

    @Test
    fun parsesLocalImportedTextIntoChapters() {
        val raw = """
            CHAPTER 1: Arrival

            ${"Sunlight flashed over the corrugated roofs as the morning train slowed beside the red platform. ".repeat(5)}

            CHAPTER 2: The Map

            ${"Inside the cedar drawer waited a folded linen chart marked with careful ink bearings and dates. ".repeat(5)}

            CHAPTER 3: Departure

            ${"Before dusk they packed notebooks, lanterns, and water flasks for the long climb up the ridge. ".repeat(5)}
        """.trimIndent()

        val novel = GutenbergChapterParser.parseLocalText("My Travel Notes", "Personal Import", raw)
        assertTrue(novel.id.startsWith("local_"))
        assertEquals("My Travel Notes", novel.title)
        assertEquals(3, novel.chapters.size)
    }

    @Test
    fun curatedClassicsAndOpenLibraryAndDocumentariesAndSeriesArePresent() {
        assertTrue(FreeLibraryService.curatedClassics.size >= 10)
        assertTrue(FreeLibraryService.curatedClassics.all { FreeLibraryService.isAllowedUrl(it.textUrl) })
        assertTrue(OpenLibraryService.curatedOpenLibraryBooks.size >= 5)
        assertTrue(OpenLibraryService.curatedOpenLibraryBooks.all { FreeLibraryService.isAllowedUrl(it.textUrl) })
        assertTrue(FreeBookTopic.entries.size >= 6)

        val docs = MovieCatalog.films.filter { Genre.DOCUMENTARY in it.genres && it.durationMs >= 25 * 60_000L }
        assertTrue("Expected at least 4 full-length documentaries", docs.size >= 4)

        val seriesEps = MovieCatalog.films.filter { it.id.startsWith("sherlock_holmes_1954") }
        assertEquals(2, seriesEps.size)
    }

    @Test
    fun downloadableUrlsAndSuggestedFileNamesAreValid() {
        val sintel = MovieCatalog.byId("sintel")!!
        assertTrue(sintel.allDownloadableUrls().size >= 2)
        assertTrue(sintel.allDownloadableUrls().all { it.contains(".mp4", ignoreCase = true) })
        assertEquals("sintel.mp4", sintel.suggestedFileName())

        val streamingOnly = MovieCatalog.byId("tears_of_steel")!!
        assertTrue(streamingOnly.allDownloadableUrls().isEmpty())

        val sampleNovel = GutenbergChapterParser.parseLocalText(
            "Pride & Prejudice!",
            "Jane Austen",
            "CHAPTER 1\n\n" + "Opening paragraph text for testing filename export. ".repeat(5),
        )
        assertEquals("pride_prejudice.txt", sampleNovel.suggestedFileName())
    }
}
